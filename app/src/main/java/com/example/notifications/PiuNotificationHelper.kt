package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

private const val TAG = "PiuNotifications"
const val EXTRA_OPEN_ROUTE = "open_route"
const val EXTRA_CONVERSATION_ID = "open_conversation_id"

object PiuNotificationHelper {
    const val CHANNEL_STREAK = "piu_streak_reminders"
    const val CHANNEL_SOCIAL = "piu_social_invites"
    const val CHANNEL_AI = "piu_ai_results"
    private const val STREAK_ALARM_REQUEST = 4001
    private const val STREAK_NOTIFICATION_ID = 4002
    private const val AI_QUIZ_NOTIFICATION_ID = 4003
    private const val STUDY_SESSION_NOTIFICATION_ID = 4004

    fun hasDndPolicyAccess(context: Context): Boolean {
        return try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.isNotificationPolicyAccessGranted
        } catch (_: Exception) {
            false
        }
    }

    fun buildDndPermissionIntent(): Intent =
        Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

    fun setFocusDndEnabled(context: Context, enabled: Boolean) {
        runCatching {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (!nm.isNotificationPolicyAccessGranted) return
            nm.setInterruptionFilter(
                if (enabled) NotificationManager.INTERRUPTION_FILTER_PRIORITY
                else NotificationManager.INTERRUPTION_FILTER_ALL
            )
        }.onFailure { Log.w(TAG, "Unable to toggle DND filter", it) }
    }

    fun showStudySessionCompletedNotification(
        context: Context,
        minutesCompleted: Int,
        newStreakDays: Int
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return
        val body = "Has completat la sessió d'estudi de $minutesCompleted minuts! Ratxa actual: $newStreakDays dies."
        val notification = NotificationCompat.Builder(context, CHANNEL_STREAK)
            .setSmallIcon(R.drawable.piu_app_icon)
            .setContentTitle("Sessió d'estudi completada!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildLaunchIntent(context, "home"))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(STUDY_SESSION_NOTIFICATION_ID, notification)
        }.onFailure { Log.w(TAG, "Unable to show study session completed notification", it) }
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val streakChannel = NotificationChannel(
                CHANNEL_STREAK,
                "Recordatoris de ratxa i estudi",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisos suaus per mantenir la teva ratxa diària i no oblidar el test del dia."
            }
            val socialChannel = NotificationChannel(
                CHANNEL_SOCIAL,
                "Invitacions i missatges de companys",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "T'avisa quan un company t'invita a un repte o t'envia una sol·licitud d'amistat."
            }
            val aiChannel = NotificationChannel(
                CHANNEL_AI,
                "Respostes d'Estudi IA",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "T'avisa quan la IA acaba una explicació, resum o test mentre ets fora del xat."
            }
            manager.createNotificationChannel(streakChannel)
            manager.createNotificationChannel(socialChannel)
            manager.createNotificationChannel(aiChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun buildLaunchIntent(
        context: Context,
        route: String,
        conversationId: String? = null
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ROUTE, route)
            if (!conversationId.isNullOrBlank()) {
                putExtra(EXTRA_CONVERSATION_ID, conversationId)
            }
        }
        val reqCode = (route + (conversationId.orEmpty())).hashCode()
        return PendingIntent.getActivity(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showAiResponseReadyNotification(
        context: Context,
        conversationId: String,
        conversationTitle: String,
        subjectName: String,
        previewText: String
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return
        val cleanPreview = previewText
            .replace(Regex("[#*_`>]+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(140)
        val body = if (cleanPreview.isNotBlank()) {
            "$subjectName · $cleanPreview"
        } else {
            "$subjectName · «$conversationTitle» ja té la resposta preparada."
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_AI)
            .setSmallIcon(R.drawable.piu_app_icon)
            .setContentTitle("Estudi IA ha acabat!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildLaunchIntent(context, "ai_studio", conversationId))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(("ai_$conversationId").hashCode(), notification)
        }.onFailure { Log.w(TAG, "Unable to show AI response notification", it) }
    }

    fun showAiQuizReadyNotification(
        context: Context,
        subjectName: String,
        topicTitle: String
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return
        val body = "El teu qüestionari de $subjectName ($topicTitle) ja està llest per jugar!"
        val notification = NotificationCompat.Builder(context, CHANNEL_AI)
            .setSmallIcon(R.drawable.piu_app_icon)
            .setContentTitle("Test IA preparat!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildLaunchIntent(context, "ai_quiz"))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(AI_QUIZ_NOTIFICATION_ID, notification)
        }.onFailure { Log.w(TAG, "Unable to show AI quiz notification", it) }
    }

    fun showStreakReminder(context: Context, streakDays: Int) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return
        val body = if (streakDays > 0) {
            "Portes $streakDays dies seguits! Completa el test diari amb IA en 3 minuts i mantén la ratxa."
        } else {
            "Avui t'espera el nou test diari generat amb IA. Comença la teva ratxa a PiuApunts!"
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_STREAK)
            .setSmallIcon(R.drawable.piu_app_icon)
            .setContentTitle("No perdis la teva ratxa!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(buildLaunchIntent(context, "daily_challenge"))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(STREAK_NOTIFICATION_ID, notification)
        }.onFailure { Log.w(TAG, "Unable to show streak notification", it) }
    }

    fun showChallengeInviteNotification(
        context: Context,
        challengeId: String,
        fromName: String,
        topicTitle: String
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return
        val body = "$fromName t'ha convidat a un repte real: «$topicTitle». Entra per acceptar-lo!"
        val notification = NotificationCompat.Builder(context, CHANNEL_SOCIAL)
            .setSmallIcon(R.drawable.piu_app_icon)
            .setContentTitle("Nova invitació a un repte!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildLaunchIntent(context, "social_challenges"))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(challengeId.hashCode(), notification)
        }.onFailure { Log.w(TAG, "Unable to show challenge invite notification", it) }
    }

    fun showFriendRequestNotification(
        context: Context,
        requestId: String,
        fromName: String
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return
        val body = "$fromName vol afegir-te a la seva llista de companys a PiuApunts."
        val notification = NotificationCompat.Builder(context, CHANNEL_SOCIAL)
            .setSmallIcon(R.drawable.piu_app_icon)
            .setContentTitle("Nova sol·licitud de company/a")
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildLaunchIntent(context, "social_friends"))
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(requestId.hashCode(), notification)
        }.onFailure { Log.w(TAG, "Unable to show friend request notification", it) }
    }

    fun scheduleDailyStreakReminder(context: Context, enabled: Boolean, streakDays: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PiuReminderReceiver::class.java).apply {
            putExtra("streak_days", streakDays)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            STREAK_ALARM_REQUEST,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            alarmManager.cancel(pi)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 19)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        runCatching {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pi
            )
        }.onFailure { Log.w(TAG, "Failed to schedule daily streak reminder", it) }
    }
}

class PiuReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val streak = intent?.getIntExtra("streak_days", 0) ?: 0
        PiuNotificationHelper.showStreakReminder(context, streak)
    }
}
