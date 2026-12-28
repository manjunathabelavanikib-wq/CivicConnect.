const {setGlobalOptions} = require("firebase-functions");
const {onCall, HttpsError} = require("firebase-functions/v2/https");

const {initializeApp} = require("firebase-admin/app");
const {getAuth} = require("firebase-admin/auth");
const {
  getFirestore,
  FieldValue
} = require("firebase-admin/firestore");

const app = initializeApp();

const db = getFirestore(
  app,
  "ai-studio-civicgridsmartci-479af104-1c35-48fd-966a-e215df3c4dce"
);

setGlobalOptions({maxInstances: 10});

// APPROVE ADMIN REGISTRATION
exports.approveAdminRequest = onCall(async (request) => {

  if (!request.auth) {
    throw new HttpsError(
      "unauthenticated",
      "Please login first."
    );
  }

  const role = request.auth.token.role;

  // Super Admin and approved Admin can approve requests.
  if (role !== "super_admin" && role !== "admin") {
    throw new HttpsError(
      "permission-denied",
      "Only approved administrators can approve requests."
    );
  }

  const targetUid = request.data.uid;

  if (!targetUid || typeof targetUid !== "string") {
    throw new HttpsError(
      "invalid-argument",
      "Invalid admin UID."
    );
  }

  if (targetUid === request.auth.uid) {
    throw new HttpsError(
      "permission-denied",
      "You cannot approve your own request."
    );
  }

  const requestRef = db
    .collection("adminRegistrationRequests")
    .doc(targetUid);

  try {
    const requestDoc = await requestRef.get();

    if (!requestDoc.exists) {
      throw new HttpsError(
        "not-found",
        "Admin request not found."
      );
    }

    const requestData = requestDoc.data();

    if (requestData.status !== "Pending") {
      throw new HttpsError(
        "failed-precondition",
        "This request is not pending."
      );
    }

    const user = await getAuth().getUser(targetUid);

    const existingClaims = user.customClaims || {};

    await getAuth().setCustomUserClaims(targetUid, {
      ...existingClaims,
      role: "admin"
    });

    await db.collection("admins").doc(targetUid).set({
      uid: targetUid,
      email: user.email,
      displayName: requestData.fullName,
      role: "admin",
      department: "Unassigned",
      createdBy: request.auth.uid,
      createdAt: FieldValue.serverTimestamp()
    });

    await requestRef.update({
      status: "Approved",
      approvedBy: request.auth.uid,
      approvedAt: FieldValue.serverTimestamp()
    });

    return {
      success: true,
      message: "Admin approved successfully."
    };

  } catch (error) {
    console.error("Admin approval error:", error);

    if (error instanceof HttpsError) {
      throw error;
    }

    throw new HttpsError(
      "internal",
      "Unable to approve admin request."
    );
  }
});