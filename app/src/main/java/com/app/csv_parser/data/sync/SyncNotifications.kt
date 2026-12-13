package com.app.csv_parser.data.sync

import android.Manifest
import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ForegroundInfo
import com.app.csv_parser.domain.model.SyncError
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject


class SyncNotifications @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val manager = NotificationManagerCompat.from(context)

    fun progress(importedRows: Int): ForegroundInfo {
        val notification = build(
            title = "Importing CSV File",
            text = if (importedRows == 0) "Downloading…" else "$importedRows rows imported",
            icon = android.R.drawable.stat_sys_download,
        ) {
            setProgress(0, 0, true)

            setOngoing(true)
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(PROGRESS_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(PROGRESS_ID, notification)
        }
    }

    fun showFinished(imported: Int, skipped: Int) {
        val text = "Imported rows $imported " + if (skipped > 0) ", skipped $skipped invalid rows" else ""
        showResult(text, android.R.drawable.stat_sys_download_done)
    }

    fun showFailed(error: SyncError) {
        showResult("Import failed: ${error.name.lowercase().replace('_', ' ')}", android.R.drawable.stat_notify_error)
    }

    private fun showResult(text: String, icon: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        manager.notify(RESULT_ID, build(title = "CSV Rows", text = text, icon = icon) { setAutoCancel(true) })
    }

    private fun build(title: String, text: String, icon: Int, extra: NotificationCompat.Builder.() -> Unit): Notification {
        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("Data import")
                .build(),
        )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(text)
            .setSilent(true)
            .apply(extra)
            .build()
    }

    private companion object {
        const val CHANNEL_ID = "data_import"
        const val PROGRESS_ID = 1
        const val RESULT_ID = 2
    }
}