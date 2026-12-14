package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.NotificationCategory
import com.example.data.NotificationEntity

object FixFlowNotificationManager {

    const val CHANNEL_REQUESTS = "fixflow_requests_channel"
    const val CHANNEL_PAYMENTS = "fixflow_payments_channel"

    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_REFERENCE_ID = "extra_reference_id"
    const val EXTRA_TARGET_ACTION = "extra_target_action"
    const val EXTRA_RECIPIENT_USER_ID = "extra_recipient_user_id"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            val requestsChannel = NotificationChannel(
                CHANNEL_REQUESTS,
                context.getString(R.string.notification_channel_requests_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notification_channel_requests_desc)
                enableVibration(true)
            }

            val paymentsChannel = NotificationChannel(
                CHANNEL_PAYMENTS,
                context.getString(R.string.notification_channel_payments_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notification_channel_payments_desc)
                enableVibration(true)
            }

            manager.createNotificationChannel(requestsChannel)
            manager.createNotificationChannel(paymentsChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNotification(context: Context, notification: NotificationEntity) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val channelId = when (notification.category) {
            NotificationCategory.PAYMENT_DUE,
            NotificationCategory.PAYMENT_SUBMITTED,
            NotificationCategory.PAYMENT_CONFIRMED,
            -> CHANNEL_PAYMENTS

            NotificationCategory.NEW_REQUEST,
            NotificationCategory.REQUEST_STATUS,
            NotificationCategory.SERVICE_PUBLISHED,
            -> CHANNEL_REQUESTS
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NOTIFICATION_ID, notification.id)
            putExtra(EXTRA_REFERENCE_ID, notification.referenceId)
            putExtra(EXTRA_TARGET_ACTION, notification.targetAction.name)
            putExtra(EXTRA_RECIPIENT_USER_ID, notification.recipientUserId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notification.id.hashCode(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(notification.title)
            .setContentText(notification.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notification.message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            NotificationManagerCompat.from(context).notify(
                notification.id.hashCode(),
                builder.build(),
            )
        } catch (_: SecurityException) {
            // Permission was revoked between check and notify
        }
    }
}
