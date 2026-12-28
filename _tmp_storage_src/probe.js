const auth = require("firebase-tools/lib/auth");
const { Client } = require("firebase-tools/lib/apiv2");

function brief(e) {
  const status = e.status || e.context?.response?.statusCode || "";
  const body = e.context?.body;
  const msg = body?.error?.message || e.message || "";
  return status + " " + String(msg).slice(0, 500);
}

function walk(obj, prefix, names) {
  for (const [k, v] of Object.entries(obj || {})) {
    if (v.methods) {
      for (const [mn, m] of Object.entries(v.methods)) {
        names.push(prefix + k + "." + mn + " " + m.httpMethod + " " + m.path);
      }
    }
    if (v.resources) walk(v.resources, prefix + k + ".", names);
  }
}

(async () => {
  const account = auth.getGlobalDefaultAccount();
  auth.setRefreshToken(account.tokens.refresh_token);
  const client = new Client({ urlPrefix: "https://firebasestorage.googleapis.com" });
  for (const version of ["v1beta", "v1alpha", "v1"]) {
    try {
      const res = await client.get("/$discovery/rest", { queryParams: { version } });
      if (version !== "v1beta") continue;
      const method = res.body.resources.projects.resources.defaultBucket.methods.create;
      console.log("CREATE", JSON.stringify(method, null, 2).slice(0, 4000));
      const schemas = res.body.schemas || {};
      for (const key of Object.keys(schemas)) {
        if (/bucket|location|default/i.test(key)) {
          console.log("SCHEMA", key, JSON.stringify(schemas[key]).slice(0, 800));
        }
      }
    } catch (e) {
      console.log("DISC_ERR", version, brief(e));
    }
  }
})().catch((e) => {
  console.error("FATAL", e.message);
  process.exit(1);
});
