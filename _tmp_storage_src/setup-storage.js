const auth = require("firebase-tools/lib/auth");
const { Client } = require("firebase-tools/lib/apiv2");
const rules = require("firebase-tools/lib/gcp/rules");
const fs = require("fs");

function brief(e) {
  const status = e.status || e.context?.response?.statusCode || "";
  const body = e.context?.body;
  const msg = (body && body.error && body.error.message) || e.message || "";
  return status + " " + String(msg).slice(0, 800);
}

(async () => {
  const account = auth.getGlobalDefaultAccount();
  auth.setRefreshToken(account.tokens.refresh_token);
  const project = "civicconnect-5cabe";
  const fsClient = new Client({
    urlPrefix: "https://firestore.googleapis.com",
    apiVersion: "v1",
  });
  try {
    const dbs = await fsClient.get(`/projects/${project}/databases`);
    const list = dbs.body.databases || [];
    for (const db of list) {
      console.log("DB", db.name, db.locationId, db.type);
    }
  } catch (e) {
    console.log("DB_ERR", brief(e));
  }

  const storage = new Client({
    urlPrefix: "https://firebasestorage.googleapis.com",
    apiVersion: "v1beta",
  });
  try {
    const current = await storage.get(`/projects/${project}/defaultBucket`);
    console.log("ALREADY", JSON.stringify(current.body).slice(0, 500));
    return;
  } catch (e) {
    console.log("BEFORE", brief(e));
  }
})().catch((e) => {
  console.error("FATAL", e.message);
  process.exit(1);
});
