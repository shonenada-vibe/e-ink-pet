package com.shonenada.pet.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.shonenada.pet.R
import com.shonenada.pet.engine.GameEngine
import com.shonenada.pet.storage.SharedPreferencesPetStorage
import com.shonenada.pet.view.MainActivity

/**
 * WorkManager worker that checks pet stats and sends notifications
 * when any stat is below the threshold.
 */
class PetCheckWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        // Check if notifications are enabled
        val prefs = applicationContext.getSharedPreferences("digital_pet_settings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("notifications_enabled", true)) {
            return Result.success()
        }

        val storage = SharedPreferencesPetStorage(applicationContext)
        val pet = storage.load() ?: return Result.success()

        // Calculate current stats based on elapsed time
        val updatedPet = GameEngine.update(pet)

        val lowStats = NotificationHelper.getLowStats(updatedPet)
        if (lowStats.isNotEmpty()) {
            sendNotification(NotificationHelper.buildMessage(lowStats))
        }

        return Result.success()
    }

    private fun sendNotification(message: String) {
        val context = applicationContext
        val channelId = "pet_needs"

        // Create notification channel for API 26+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Pet Needs",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications when your pet needs attention"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        // Intent to open app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Digital Pet")
            .setContentText(message)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1, notification)
    }

    companion object {
        const val WORK_NAME = "pet_check_work"
    }
}
