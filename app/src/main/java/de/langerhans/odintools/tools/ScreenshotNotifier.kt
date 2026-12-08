package de.langerhans.odintools.tools

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import de.langerhans.odintools.R

/**
 * Posts the screenshot result as a notification so it is visible while a game
 * is in the foreground (background toasts are suppressed by Android).
 */
object ScreenshotNotifier {
    private const val CHANNEL_ID = "screenshots"
    private const val NOTIFICATION_ID = 1001

    fun notifySaved(context: Context, uri: Uri?, fileName: String) {
        post(context, context.getString(R.string.screenshotSaved), fileName, uri)
    }

    fun notifyFailed(context: Context) {
        post(
            context,
            context.getString(R.string.screenshotFailed),
            context.getString(R.string.screenshotFailedText),
            null,
        )
    }

    private fun post(context: Context, title: String, text: String?, uri: Uri?) {
        if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            // No notification permission: keep a toast as a last resort.
            Toast.makeText(context, title, Toast.LENGTH_SHORT).show()
            return
        }

        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        ensureChannel(context, manager)

        val builder = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_file_save)
            .setContentTitle(title)
            .setAutoCancel(true)

        if (text != null) {
            builder.setContentText(text)
        }
        buildPendingIntent(context, uri)?.let { builder.setContentIntent(it) }

        manager.notify(NOTIFICATION_ID, builder.build())
    }

    private fun ensureChannel(context: Context, manager: NotificationManager) {
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.screenshotChannelName),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.screenshotChannelDescription)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildPendingIntent(context: Context, uri: Uri?): PendingIntent? {
        val intent = if (uri != null) {
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "image/png")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
