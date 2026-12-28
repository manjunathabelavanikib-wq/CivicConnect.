package com.civic.grievance.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.civic.grievance.MainActivity
import com.civic.grievance.R
import com.civic.grievance.complaint.Complaint
import com.civic.grievance.complaint.ComplaintStatus
import com.civic.grievance.i18n.LanguagePreferences
import com.civic.grievance.i18n.stringsFor
import org.json.JSONArray
import org.json.JSONObject

object NotificationHelper {

    private const val TAG = "CivicNotify"
    const val CHANNEL_ID = "civicconnect_updates"
    private const val CHANNEL_NAME = "CivicConnect Updates"
    private const val CHANNEL_DESCRIPTION =
        "Notifications when your submitted complaints are resolved."

    const val EXTRA_NOTIFICATION_TARGET = "extra_notification_target"
    const val EXTRA_COMPLAINT_ID = "extra_complaint_id"
    const val TARGET_TRACK_COMPLAINT = "track_complaint"
    const val TARGET_ADMIN_DASHBOARD = "admin_dashboard"

    private const val PREFS_NAME = "civicconnect_notification_prefs"
    private const val KEY_NOTIFIED_EVENTS = "notified_events"
    private const val KEY_LAST_SEEN_STATUS_PREFIX = "last_seen_status_"
    private const val MAX_STORED_EVENTS = 200

    // Matches CivicConnect Teal theme token (0xFF20BFA9)
    private const val NOTIFICATION_ACCENT_COLOR = 0xFF20BFA9.toInt()

    fun createNotificationChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
            enableLights(true)
            lightColor = NOTIFICATION_ACCENT_COLOR
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun needsRuntimePermission(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    }

    fun notifyComplaintResolved(
        context: Context,
        complaint: Complaint
    ): Boolean {
        val id = complaint.complaintId.ifBlank {
            Log.w(TAG, "notifyComplaintResolved skipped: blank complaintId")
            return false
        }
        val ownerId = complaint.userId.ifBlank {
            Log.w(TAG, "notifyComplaintResolved skipped for $id: blank userId")
            return false
        }
        val strings = stringsFor(LanguagePreferences.getLanguage(context))
        val stamp = complaint.updatedAtMillis.takeIf { it > 0L }?.toString() ?: "done"
        return postNotification(
            context = context,
            eventKey = "resolved:$ownerId:$id:$stamp",
            title = strings.notificationResolvedTitle,
            body = strings.notificationResolvedBody,
            target = TARGET_TRACK_COMPLAINT,
            complaintId = id
        )
    }

    fun notifyAdminNewComplaint(
        context: Context,
        adminUserId: String,
        complaint: Complaint
    ): Boolean {
        val id = complaint.complaintId.ifBlank {
            Log.w(TAG, "notifyAdminNewComplaint skipped: blank complaintId")
            return false
        }
        if (adminUserId.isBlank()) {
            Log.w(TAG, "notifyAdminNewComplaint skipped for $id: blank adminUserId")
            return false
        }
        return postNotification(
            context = context,
            eventKey = "admin_new:$adminUserId:$id",
            title = "New Complaint Received!",
            body = "A citizen has submitted a new complaint. Tap to view complaint details.",
            target = TARGET_ADMIN_DASHBOARD,
            complaintId = id
        )
    }

    fun extractNotificationTarget(intent: Intent?): Pair<String, String?>? {
        val target = intent?.getStringExtra(EXTRA_NOTIFICATION_TARGET)?.takeIf { it.isNotBlank() }
            ?: return null
        val complaintId = intent.getStringExtra(EXTRA_COMPLAINT_ID)?.takeIf { it.isNotBlank() }
        return target to complaintId
    }

    fun clearNotificationExtras(intent: Intent?) {
        intent?.removeExtra(EXTRA_NOTIFICATION_TARGET)
        intent?.removeExtra(EXTRA_COMPLAINT_ID)
    }

    fun getLastSeenComplaintStatuses(context: Context, userId: String): Map<String, String> {
        if (userId.isBlank()) return emptyMap()
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString("$KEY_LAST_SEEN_STATUS_PREFIX$userId", null) ?: return emptyMap()
        return try {
            val json = JSONObject(raw)
            val result = mutableMapOf<String, String>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = json.optString(key, ComplaintStatus.PENDING)
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveLastSeenComplaintStatuses(
        context: Context,
        userId: String,
        complaints: List<Complaint>
    ) {
        if (userId.isBlank()) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = JSONObject()
        complaints.forEach { complaint ->
            if (complaint.complaintId.isNotBlank() && complaint.userId == userId) {
                json.put(complaint.complaintId, complaint.status)
            }
        }
        prefs.edit().putString("$KEY_LAST_SEEN_STATUS_PREFIX$userId", json.toString()).apply()
    }

    @Synchronized
    private fun postNotification(
        context: Context,
        eventKey: String,
        title: String,
        body: String,
        target: String,
        complaintId: String?
    ): Boolean {
        val appContext = context.applicationContext
        createNotificationChannel(appContext)

        if (!hasNotificationPermission(appContext)) {
            Log.w(TAG, "Notification suppressed ($eventKey): POST_NOTIFICATIONS or app notifications disabled.")
            return false
        }

        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val channelImportance = manager?.getNotificationChannel(CHANNEL_ID)?.importance
        if (channelImportance == NotificationManager.IMPORTANCE_NONE) {
            Log.w(TAG, "Notification suppressed ($eventKey): channel $CHANNEL_ID is disabled.")
            return false
        }

        if (!claimEventKey(appContext, eventKey)) {
            Log.d(TAG, "Notification deduplicated ($eventKey): already delivered.")
            return true
        }

        val notificationId = eventKey.hashCode() and 0x7FFFFFFF
        val launchIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NOTIFICATION_TARGET, target)
            if (!complaintId.isNullOrBlank()) {
                putExtra(EXTRA_COMPLAINT_ID, complaintId)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            appContext,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_civicconnect)
            .setColor(NOTIFICATION_ACCENT_COLOR)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(appContext).notify(notificationId, notification)
            Log.i(TAG, "Posted notification id=$notificationId key=$eventKey title='$title'")
            true
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException posting notification $eventKey", e)
            false
        }
    }

    private fun claimEventKey(context: Context, eventKey: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_NOTIFIED_EVENTS, null)
        val existing = mutableListOf<String>()
        if (!raw.isNullOrBlank()) {
            try {
                val json = JSONArray(raw)
                for (i in 0 until json.length()) {
                    existing.add(json.getString(i))
                }
            } catch (_: Exception) {
                existing.clear()
            }
        }

        if (existing.contains(eventKey)) {
            return false
        }

        existing.add(eventKey)
        while (existing.size > MAX_STORED_EVENTS) {
            existing.removeAt(0)
        }

        val updated = JSONArray()
        existing.forEach { updated.put(it) }
        prefs.edit().putString(KEY_NOTIFIED_EVENTS, updated.toString()).apply()
        return true
    }
}
