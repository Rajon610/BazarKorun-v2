package com.example.util

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.LocalCustomerPrefs
import com.example.data.model.ChatThread
import com.example.data.model.Order
import com.example.data.model.SenderRole
import com.example.data.model.formatTaka
import com.example.data.repository.BazarRepository
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AdminAlertJobService : JobService() {

    private var jobHandle: Job? = null

    override fun onStartJob(params: JobParameters?): Boolean {
        val appContext = applicationContext
        if (!LocalCustomerPrefs.isAdminAlertsEnabled(appContext)) {
            return false
        }

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        jobHandle = scope.launch {
            try {
                if (FirebaseApp.getApps(appContext).isEmpty()) {
                    FirebaseApp.initializeApp(appContext)
                }
                val user = Firebase.auth.currentUser
                if (user == null) {
                    jobFinished(params, false)
                    return@launch
                }

                val dbId = appContext.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                val normalizedEmail = user.email?.trim()?.lowercase().orEmpty()
                val isAdmin = (user.isEmailVerified && normalizedEmail in BazarRepository.BOOTSTRAP_ADMIN_EMAILS) ||
                    try {
                        db.collection("admins").document(user.uid).get().await().exists()
                    } catch (_: Exception) {
                        false
                    }

                if (!isAdmin) {
                    jobFinished(params, false)
                    return@launch
                }

                // Check for new unseen orders newer than stored watermark
                val lastOrderMs = LocalCustomerPrefs.getLastSeenOrderMs(appContext)
                val ordersSnap = db.collection("orders").get().await()
                val orders = ordersSnap.toObjects(
                    Order::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                var maxOrderMs = lastOrderMs
                val newOrders = orders.filter { order ->
                    val tsMs = order.createdAt?.toDate()?.time ?: 0L
                    if (tsMs > maxOrderMs) maxOrderMs = tsMs
                    !order.seenByAdmin && tsMs > lastOrderMs && lastOrderMs > 0L
                }
                if (maxOrderMs > lastOrderMs) {
                    LocalCustomerPrefs.setLastSeenOrderMs(appContext, maxOrderMs)
                }
                newOrders.take(3).forEach { ord ->
                    val locationPart = ord.deliveryArea.ifBlank {
                        ord.addressNote.ifBlank { "নতুন ডেলিভারি" }
                    }
                    NotificationHelper.showNotification(
                        context = appContext,
                        title = "নতুন অর্ডার: ${ord.customerName.ifBlank { "কাস্টমার" }}",
                        body = "$locationPart • ${formatTaka(ord.totalAmount)}",
                        notificationId = ("bg_order_${ord.id}").hashCode(),
                        playImmediateSound = true
                    )
                }

                // Check for unread customer messages newer than watermark
                val lastThreadMs = LocalCustomerPrefs.getLastSeenThreadMs(appContext)
                val threadsSnap = db.collection("threads").get().await()
                val threads = threadsSnap.toObjects(
                    ChatThread::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                var maxThreadMs = lastThreadMs
                val newThreads = threads.filter { thread ->
                    val tsMs = thread.updatedAt?.toDate()?.time ?: 0L
                    if (tsMs > maxThreadMs) maxThreadMs = tsMs
                    thread.unreadByAdmin > 0L &&
                        thread.lastSenderRole == SenderRole.CUSTOMER.name &&
                        tsMs > lastThreadMs && lastThreadMs > 0L
                }
                if (maxThreadMs > lastThreadMs) {
                    LocalCustomerPrefs.setLastSeenThreadMs(appContext, maxThreadMs)
                }
                newThreads.take(3).forEach { thread ->
                    NotificationHelper.showNotification(
                        context = appContext,
                        title = "নতুন মেসেজ: ${thread.customerName.ifBlank { "কাস্টমার" }}",
                        body = thread.lastMessageText,
                        notificationId = ("bg_thread_${thread.id}").hashCode(),
                        playImmediateSound = true
                    )
                }
            } catch (e: Exception) {
                Log.w(TAG, "Background admin alert poll failed", e)
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        jobHandle?.cancel()
        return true
    }

    companion object {
        private const val TAG = "AdminAlertJobService"
        private const val JOB_ID = 41082
        private const val INTERVAL_MS = 15 * 60 * 1000L

        fun schedule(context: Context) {
            val appCtx = context.applicationContext
            val scheduler = appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
            val existing = scheduler.getPendingJob(JOB_ID)
            if (existing != null) return
            val component = ComponentName(appCtx, AdminAlertJobService::class.java)
            val info = JobInfo.Builder(JOB_ID, component)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(INTERVAL_MS)
                .setPersisted(true)
                .build()
            scheduler.schedule(info)
        }

        fun cancel(context: Context) {
            val appCtx = context.applicationContext
            val scheduler = appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
            scheduler.cancel(JOB_ID)
        }
    }
}
