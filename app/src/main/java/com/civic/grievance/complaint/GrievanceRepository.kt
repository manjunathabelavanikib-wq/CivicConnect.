package com.civic.grievance.complaint

import android.content.Context
import android.net.Uri
import com.google.firebase.Timestamp
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Date

class GrievanceRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            "ai-studio-civicgridsmartci-479af104-1c35-48fd-966a-e215df3c4dce"
        )
) {

    fun currentUserId(): String? = auth.currentUser?.uid

    // CITIZEN: Submit complaint
    suspend fun submit(context: Context, draft: ComplaintDraft): Complaint {
        val userId = currentUserId()
            ?: throw IllegalStateException("Please sign in before submitting a complaint.")

        val imageUrl = draft.imageUri?.let { uri ->
            encodePhoto(context, Uri.parse(uri))
        }

        if (imageUrl != null && imageUrl.length > ComplaintImages.MAX_DATA_URL_CHARS) {
            throw IllegalStateException(
                "This photo is too large to save in Firestore. Choose a smaller or simpler photo."
            )
        }

        val nowMillis = System.currentTimeMillis()
        val complaint = Complaint(
            complaintId = draft.complaintId,
            userId = userId,
            title = draft.title.trim(),
            description = draft.description.trim(),
            category = draft.category.label,
            imageUrl = imageUrl,
            latitude = draft.latitude,
            longitude = draft.longitude,
            address = draft.address.trim(),
            submittedAtMillis = nowMillis,
            status = STATUS_PENDING,
            assignedDepartment = draft.category.department,
            priority = draft.priority.name,
            adminResponse = "",
            updatedAtMillis = nowMillis
        )

        val estimatedDocBytes =
            complaint.complaintId.toByteArray(Charsets.UTF_8).size +
                complaint.userId.toByteArray(Charsets.UTF_8).size +
                complaint.title.toByteArray(Charsets.UTF_8).size +
                complaint.description.toByteArray(Charsets.UTF_8).size +
                complaint.category.toByteArray(Charsets.UTF_8).size +
                complaint.address.toByteArray(Charsets.UTF_8).size +
                complaint.assignedDepartment.toByteArray(Charsets.UTF_8).size +
                complaint.priority.toByteArray(Charsets.UTF_8).size +
                (complaint.imageUrl?.toByteArray(Charsets.UTF_8)?.size ?: 0) +
                2048 // field names + metadata overhead

        if (estimatedDocBytes > MAX_FIRESTORE_DOC_BYTES) {
            throw IllegalStateException(
                "This complaint and photo exceed the maximum allowed size for Firestore. Choose a smaller photo or shorten the description."
            )
        }

        val complaintRef = firestore.collection(COLLECTION)
            .document(complaint.complaintId)
        val initialHistoryRef = complaintRef
            .collection(HISTORY_SUBCOLLECTION)
            .document(INITIAL_HISTORY_DOC_ID)

        val initialHistory = mapOf(
            "status" to STATUS_PENDING,
            "adminResponse" to "",
            "timestamp" to FieldValue.serverTimestamp(),
            "adminUserId" to "",
            "updatedBy" to userId,
            "updatedByRole" to ROLE_CITIZEN,
            "assignedDepartment" to complaint.assignedDepartment
        )

        try {
            firestore.runBatch { batch ->
                batch.set(complaintRef, complaint.toDocument())
                batch.set(initialHistoryRef, initialHistory)
            }.await()
        } catch (error: Exception) {
            throw IllegalStateException(
                saveMessage(error),
                error
            )
        }

        return complaint
    }

    // CITIZEN: Get own complaint
    suspend fun getOwnComplaint(complaintId: String): Complaint? {
        val userId = currentUserId() ?: return null

        val snapshot = firestore.collection(COLLECTION)
            .document(complaintId)
            .get()
            .await()

        if (!snapshot.exists() || snapshot.getString("userId") != userId) {
            return null
        }

        return snapshot.toComplaint()
    }

    // CITIZEN: Complaints submitted by the signed-in user only
    suspend fun getMyComplaints(): List<Complaint> {
        val userId = currentUserId()
            ?: throw IllegalStateException("Please sign in to view your complaints.")

        return try {
            firestore.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .await()
                .documents
                .mapNotNull { document ->
                    if (!document.exists()) {
                        null
                    } else {
                        document.toComplaint().takeIf { it.userId == userId }
                    }
                }
                .sortedByDescending { it.submittedAtMillis }
        } catch (error: Exception) {
            throw IllegalStateException(
                "Could not load your complaints. Check your connection and try again.",
                error
            )
        }
    }

    // CITIZEN: Real-time stream of own complaints (client-side sorted to avoid composite index)
    fun observeMyComplaints(): Flow<List<Complaint>> = callbackFlow {
        val userId = currentUserId()
        if (userId == null) {
            close(IllegalStateException("Please sign in to view your complaints."))
            return@callbackFlow
        }

        val registration = firestore.collection(COLLECTION)
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(
                        IllegalStateException(
                            "Could not load your complaints. Check your connection and try again.",
                            error
                        )
                    )
                    return@addSnapshotListener
                }

                val list = snapshot?.documents
                    .orEmpty()
                    .mapNotNull { document ->
                        if (!document.exists()) {
                            null
                        } else {
                            document.toComplaint().takeIf { it.userId == userId }
                        }
                    }
                    .sortedByDescending { it.submittedAtMillis }

                trySend(list)
            }

        awaitClose { registration.remove() }
    }

    // CITIZEN: Real-time stream of a single complaint owned by the signed-in user
    fun observeOwnComplaint(complaintId: String): Flow<Complaint?> = callbackFlow {
        val userId = currentUserId()
        if (userId == null) {
            close(IllegalStateException("Please sign in to view this complaint."))
            return@callbackFlow
        }

        val registration = firestore.collection(COLLECTION)
            .document(complaintId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(
                        IllegalStateException(
                            "Could not load complaint updates. Check your connection and try again.",
                            error
                        )
                    )
                    return@addSnapshotListener
                }

                if (snapshot == null || !snapshot.exists() || snapshot.getString("userId") != userId) {
                    trySend(null)
                    return@addSnapshotListener
                }

                trySend(snapshot.toComplaint())
            }

        awaitClose { registration.remove() }
    }

    // CITIZEN / ADMIN: Real-time stream of a complaint's timestamped status history
    fun observeComplaintHistory(complaintId: String): Flow<List<ComplaintStatusUpdate>> =
        callbackFlow {
            if (currentUserId() == null) {
                close(IllegalStateException("Please sign in to view complaint history."))
                return@callbackFlow
            }

            val registration = firestore.collection(COLLECTION)
                .document(complaintId)
                .collection(HISTORY_SUBCOLLECTION)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(
                            IllegalStateException(
                                "Could not load complaint status history.",
                                error
                            )
                        )
                        return@addSnapshotListener
                    }

                    val entries = snapshot?.documents
                        .orEmpty()
                        .mapNotNull { document ->
                            if (!document.exists()) null else document.toStatusUpdate()
                        }
                        .sortedWith(
                            compareBy<ComplaintStatusUpdate>(
                                { if (it.timestampMillis == 0L) Long.MAX_VALUE else it.timestampMillis },
                                { if (it.historyId == INITIAL_HISTORY_DOC_ID) 0 else 1 }
                            )
                        )

                    trySend(entries)
                }

            awaitClose { registration.remove() }
        }

    // ADMIN: Get all complaints
    suspend fun getAllComplaints(): List<Complaint> {
        if (currentUserId() == null) {
            throw IllegalStateException("Please sign in as an admin.")
        }

        return try {
            firestore.collection(COLLECTION)
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .await()
                .documents
                .mapNotNull { document ->
                    if (document.exists()) document.toComplaint() else null
                }

        } catch (error: Exception) {
            throw IllegalStateException(
                "Could not load complaints. Check your admin access and Firestore rules.",
                error
            )
        }
    }

    // ADMIN: Real-time stream of all complaints
    fun observeAllComplaints(): Flow<List<Complaint>> = callbackFlow {
        if (currentUserId() == null) {
            close(IllegalStateException("Please sign in as an admin."))
            return@callbackFlow
        }

        val registration = firestore.collection(COLLECTION)
            .orderBy("submittedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(
                        IllegalStateException(
                            "Could not load complaints. Check your admin access and Firestore rules.",
                            error
                        )
                    )
                    return@addSnapshotListener
                }

                val list = snapshot?.documents
                    .orEmpty()
                    .mapNotNull { document ->
                        if (document.exists()) document.toComplaint() else null
                    }

                trySend(list)
            }

        awaitClose { registration.remove() }
    }

    // ADMIN: Atomically update complaint status/response and append a statusHistory entry
    suspend fun updateComplaintStatus(
        complaintId: String,
        status: String,
        adminResponse: String,
        assignedDepartment: String? = null,
        context: Context? = null,
        resolutionImageUri: String? = null
    ) {
        val currentUser = auth.currentUser
            ?: throw IllegalStateException("Please sign in as an admin.")

        val role = try {
            val token = currentUser.getIdToken(false).await()
            token.claims["role"] as? String
        } catch (_: Exception) {
            null
        }

        if (role != ROLE_ADMIN && role != ROLE_SUPER_ADMIN) {
            throw IllegalStateException("Only authorized administrators can update complaint status.")
        }

        if (!ComplaintStatus.isValid(status)) {
            throw IllegalArgumentException("Invalid complaint status.")
        }

        val trimmedResolutionUri = resolutionImageUri?.trim()?.takeIf { it.isNotEmpty() }
        val encodedResolutionImage = if (trimmedResolutionUri != null) {
            val appContext = context?.applicationContext
                ?: throw IllegalArgumentException("Context is required to process the resolution photo.")
            val dataUrl = encodePhoto(appContext, Uri.parse(trimmedResolutionUri))
            if (dataUrl.length > ComplaintImages.MAX_DATA_URL_CHARS) {
                throw IllegalStateException(
                    "This resolution photo is too large to save in Firestore. Choose a smaller or simpler photo."
                )
            }
            dataUrl
        } else {
            null
        }

        val trimmedResponse = adminResponse.trim()
        val trimmedDepartment = assignedDepartment?.trim()?.takeIf { it.isNotEmpty() }
        val adminUid = currentUser.uid

        val complaintRef = firestore.collection(COLLECTION).document(complaintId)
        val historyRef = complaintRef.collection(HISTORY_SUBCOLLECTION).document()

        try {
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(complaintRef)
                if (!snapshot.exists()) {
                    throw IllegalStateException("Complaint not found.")
                }

                val effectiveDepartment =
                    trimmedDepartment ?: snapshot.getString("assignedDepartment").orEmpty()

                if (encodedResolutionImage != null) {
                    val existingImageBytes =
                        snapshot.getString("imageUrl")?.toByteArray(Charsets.UTF_8)?.size ?: 0
                    val estimatedDocBytes =
                        complaintId.toByteArray(Charsets.UTF_8).size +
                            snapshot.getString("userId").orEmpty().toByteArray(Charsets.UTF_8).size +
                            snapshot.getString("title").orEmpty().toByteArray(Charsets.UTF_8).size +
                            snapshot.getString("description").orEmpty().toByteArray(Charsets.UTF_8).size +
                            snapshot.getString("category").orEmpty().toByteArray(Charsets.UTF_8).size +
                            snapshot.getString("address").orEmpty().toByteArray(Charsets.UTF_8).size +
                            snapshot.getString("priority").orEmpty().toByteArray(Charsets.UTF_8).size +
                            status.toByteArray(Charsets.UTF_8).size +
                            effectiveDepartment.toByteArray(Charsets.UTF_8).size +
                            trimmedResponse.toByteArray(Charsets.UTF_8).size +
                            existingImageBytes +
                            encodedResolutionImage.toByteArray(Charsets.UTF_8).size +
                            2048

                    if (estimatedDocBytes > MAX_FIRESTORE_DOC_BYTES) {
                        throw IllegalStateException(
                            "This complaint and resolution photo exceed the maximum allowed size for Firestore. Choose a smaller photo."
                        )
                    }
                }

                val updates = mutableMapOf<String, Any>(
                    "status" to status,
                    "adminResponse" to trimmedResponse,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (trimmedDepartment != null) {
                    updates["assignedDepartment"] = trimmedDepartment
                }
                if (encodedResolutionImage != null) {
                    updates["resolutionImageUrl"] = encodedResolutionImage
                }

                val historyEntry = mapOf(
                    "status" to status,
                    "adminResponse" to trimmedResponse,
                    "timestamp" to FieldValue.serverTimestamp(),
                    "adminUserId" to adminUid,
                    "updatedBy" to adminUid,
                    "updatedByRole" to role,
                    "assignedDepartment" to effectiveDepartment
                )

                transaction.update(complaintRef, updates)
                transaction.set(historyRef, historyEntry)
            }.await()

        } catch (error: IllegalStateException) {
            throw error
        } catch (error: Exception) {
            throw IllegalStateException(
                "Could not update complaint. Check your admin permissions.",
                error
            )
        }
    }

    // Compress and encode complaint photo as a Base64 JPEG data URL for Firestore storage
    private suspend fun encodePhoto(
        context: Context,
        source: Uri
    ): String {
        return try {
            withContext(Dispatchers.IO) {
                ComplaintImages.encodeToDataUrl(context, source)
            }
        } catch (error: IllegalStateException) {
            throw error
        } catch (error: OutOfMemoryError) {
            throw IllegalStateException(
                "This photo is too large to process. Choose a smaller photo.",
                error
            )
        } catch (error: Exception) {
            throw IllegalStateException(
                "Could not process the selected photo. Choose it again, then submit.",
                error
            )
        }
    }

    private fun saveMessage(
        error: Exception
    ): String {
        val raw = error.message.orEmpty()

        val denied = (
            error is FirebaseFirestoreException &&
                error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
            ) ||
            raw.contains("PERMISSION_DENIED", ignoreCase = true)

        val tooLarge = raw.contains("maximum size", ignoreCase = true) ||
            raw.contains("too large", ignoreCase = true) ||
            (error is FirebaseFirestoreException &&
                error.code == FirebaseFirestoreException.Code.INVALID_ARGUMENT &&
                raw.contains("size", ignoreCase = true))

        val offline = error is IOException ||
            raw.contains("network", ignoreCase = true) ||
            raw.contains("UNAVAILABLE", ignoreCase = true)

        val retry =
            "Submit again to retry. The same complaint ID is reused, so this will not create a duplicate."

        return when {
            denied ->
                "Firebase refused to save this complaint. Check the Firestore security rules."

            tooLarge ->
                "This complaint and photo are too large to save. Choose a smaller photo and submit again."

            offline ->
                "Network error. The complaint was not saved. $retry"

            else ->
                "The complaint could not be saved. $retry"
        }
    }

    // Convert complaint to Firestore document
    private fun Complaint.toDocument(): Map<String, Any?> {
        return mapOf(
            "complaintId" to complaintId,
            "userId" to userId,
            "title" to title,
            "description" to description,
            "category" to category,
            "imageUrl" to imageUrl,
            "latitude" to latitude,
            "longitude" to longitude,
            "address" to address,
            "submittedAt" to Timestamp(Date(submittedAtMillis)),
            "status" to status,
            "assignedDepartment" to assignedDepartment,
            "priority" to priority,
            "adminResponse" to adminResponse,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    // Convert Firestore document to Complaint
    private fun DocumentSnapshot.toComplaint(): Complaint {
        val submittedMillis = getTimestamp("submittedAt")?.toDate()?.time ?: 0L
        val updatedMillis = getTimestamp("updatedAt", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time ?: submittedMillis
        return Complaint(
            complaintId = getString("complaintId").orEmpty(),
            userId = getString("userId").orEmpty(),
            title = getString("title").orEmpty(),
            description = getString("description").orEmpty(),
            category = getString("category").orEmpty(),
            imageUrl = getString("imageUrl")?.takeIf { it.isNotBlank() },
            resolutionImageUrl = getString("resolutionImageUrl")?.takeIf { it.isNotBlank() },
            latitude = (get("latitude") as? Number)?.toDouble(),
            longitude = (get("longitude") as? Number)?.toDouble(),
            address = getString("address").orEmpty(),
            submittedAtMillis = submittedMillis,
            status = getString("status") ?: STATUS_PENDING,
            assignedDepartment = getString("assignedDepartment").orEmpty(),
            priority = ComplaintPriority.fromString(getString("priority")).name,
            adminResponse = getString("adminResponse").orEmpty(),
            updatedAtMillis = updatedMillis
        )
    }

    // Convert Firestore statusHistory document to ComplaintStatusUpdate
    private fun DocumentSnapshot.toStatusUpdate(): ComplaintStatusUpdate {
        val timestampMillis = getTimestamp("timestamp", ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time ?: 0L
        return ComplaintStatusUpdate(
            historyId = id,
            status = getString("status") ?: STATUS_PENDING,
            adminResponse = getString("adminResponse").orEmpty(),
            timestampMillis = timestampMillis,
            adminUserId = getString("adminUserId").orEmpty(),
            updatedBy = getString("updatedBy").orEmpty(),
            updatedByRole = getString("updatedByRole").orEmpty(),
            assignedDepartment = getString("assignedDepartment").orEmpty()
        )
    }

    companion object {
        const val COLLECTION = "complaints"
        const val HISTORY_SUBCOLLECTION = "statusHistory"
        const val INITIAL_HISTORY_DOC_ID = "initial"

        const val STATUS_PENDING = ComplaintStatus.PENDING
        const val STATUS_IN_PROGRESS = ComplaintStatus.IN_PROGRESS
        const val STATUS_RESOLVED = ComplaintStatus.RESOLVED

        const val ROLE_CITIZEN = "citizen"
        const val ROLE_ADMIN = "admin"
        const val ROLE_SUPER_ADMIN = "super_admin"

        // Keep comfortably below Firestore's 1 MiB (1,048,576 bytes) document limit.
        const val MAX_FIRESTORE_DOC_BYTES = 900_000
    }
}