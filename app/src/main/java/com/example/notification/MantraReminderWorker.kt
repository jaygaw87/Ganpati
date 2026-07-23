package com.example.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import java.util.Calendar

class MantraReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        try {
            sendMantraNotification()
            return Result.success()
        } catch (e: Exception) {
            return Result.retry()
        }
    }

    private fun sendMantraNotification() {
        val channelId = "ganesha_daily_mantra_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Ganesha Mantras",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily reminders with sacred Ganesha Mantras"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // List of divine Ganesha mantras of the day
        val dailyMantras = listOf(
            DailyMantra(
                "Ganesh Mool Mantra 🌺",
                "Om Gam Ganapataye Namah",
                "The fundamental Ganesha mantra to remove all obstacles and bring success."
            ),
            DailyMantra(
                "Ganesh Prarthana 🙏",
                "Vakratunda Mahakaya Suryakoti Samaprabha",
                "O Lord of the curved trunk and massive body, shine your brilliant light on my path."
            ),
            DailyMantra(
                "Ganesha Gayatri Mantra 🏵️",
                "Om Ekadantaya Vidmahe Vakratundaya Dheemahi",
                "We pray to the single-tusked Lord of wisdom to guide our minds and intellect."
            ),
            DailyMantra(
                "Mantra for Blessings ✨",
                "Om Kshipra Prasadaya Namah",
                "Chant this for quick blessings, inner peace, and divine support in all endeavors."
            ),
            DailyMantra(
                "Mantra for Prosperity 🥮",
                "Om Shreem Hreem Kleem Glaum Gam Ganapataye",
                "The Ganesha Lakshmi mantra to invoke wealth, abundance, and auspiciousness."
            ),
            DailyMantra(
                "Mantra for Harmony 🌸",
                "Om Vighna Nashanaya Namah",
                "Invoke Lord Ganesha to dissolve all negative energies and obstructions in life."
            ),
            DailyMantra(
                "Mantra for Intellect 📚",
                "Om Bhalachandraya Namah",
                "Connect with the calming and intellectual power of the crescent moon-bearing Lord."
            )
        )

        // Select a mantra based on the current day of the week
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val index = (dayOfWeek - 1) % dailyMantras.size
        val mantraOfTheDay = dailyMantras[index]

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Mantra of the Day: ${mantraOfTheDay.title}")
            .setContentText(mantraOfTheDay.mantra)
            .setStyle(NotificationCompat.BigTextStyle()
                .setBigContentTitle("Ganesha Mantra of the Day 🌺")
                .bigText("${mantraOfTheDay.title}\n\nChant:\n\"${mantraOfTheDay.mantra}\"\n\nMeaning:\n${mantraOfTheDay.meaning}")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1008, notification)
    }

    private data class DailyMantra(
        val title: String,
        val mantra: String,
        val meaning: String
    )
}
