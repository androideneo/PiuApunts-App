package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.db.CalendarEventEntity
import com.example.data.db.TaskEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.EducationCatalog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val PREFS_NAME = "piuapunts_widget_snapshot"

object WidgetSyncHelper {
    fun syncAndRefresh(
        context: Context,
        user: UserProfileEntity?,
        tasks: List<TaskEntity>,
        events: List<CalendarEventEntity>
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val dateFmt = SimpleDateFormat("EEE d MMM", Locale.forLanguageTag("ca-ES"))

        val pendingTasks = tasks.filter { it.status != "Completada" }.sortedBy { it.dueDateMillis }
        val upcomingExams = events.filter { it.type == "Examen" || it.type == "Entrega" }.sortedBy { it.dateMillis }

        data class WidgetItem(val title: String, val sub: String, val timeMs: Long)
        val combined = mutableListOf<WidgetItem>()
        pendingTasks.forEach { t ->
            val subj = EducationCatalog.subjectById(t.subjectId)?.shortName ?: "General"
            combined.add(WidgetItem("• ${t.title}", "$subj · ${dateFmt.format(Date(t.dueDateMillis))} · ${t.priority}", t.dueDateMillis))
        }
        upcomingExams.forEach { e ->
            val subj = EducationCatalog.subjectById(e.subjectId)?.shortName ?: "General"
            combined.add(WidgetItem("★ ${e.title}", "$subj · ${e.type} · ${dateFmt.format(Date(e.dateMillis))}", e.dateMillis))
        }
        val sortedItems = combined.sortedBy { it.timeMs }.take(3)

        val editor = prefs.edit()
        editor.putInt("streak_days", user?.streakDays ?: 0)
        editor.putInt("points", user?.points ?: 0)
        editor.putInt("today_done", user?.completedActivitiesToday ?: 0)
        editor.putInt("today_target", user?.dailyGoalTarget ?: 3)
        editor.putInt("pending_count", pendingTasks.size)

        val nextReminder = sortedItems.firstOrNull()?.let { "${it.title} (${it.sub})" }
            ?: "Tot al dia! Cap entrega urgent pendent."
        editor.putString("next_reminder", nextReminder)

        for (i in 0 until 3) {
            val item = sortedItems.getOrNull(i)
            editor.putString("row_${i}_title", item?.title ?: "")
            editor.putString("row_${i}_sub", item?.sub ?: "")
        }
        editor.apply()

        val manager = AppWidgetManager.getInstance(context)
        val streakIds = manager.getAppWidgetIds(ComponentName(context, PiuStreakWidgetProvider::class.java))
        if (streakIds.isNotEmpty()) {
            PiuStreakWidgetProvider().onUpdate(context, manager, streakIds)
        }
        val homeworkIds = manager.getAppWidgetIds(ComponentName(context, PiuHomeworkWidgetProvider::class.java))
        if (homeworkIds.isNotEmpty()) {
            PiuHomeworkWidgetProvider().onUpdate(context, manager, homeworkIds)
        }
    }

    internal fun launchAppIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class PiuStreakWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val streak = prefs.getInt("streak_days", 0)
        val points = prefs.getInt("points", 0)
        val done = prefs.getInt("today_done", 0)
        val target = prefs.getInt("today_target", 3)
        val next = prefs.getString("next_reminder", "Obre PiuApunts per veure els teus recordatoris.") ?: ""
        val pending = WidgetSyncHelper.launchAppIntent(context, 1001)

        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_streak_reminders).apply {
                setTextViewText(R.id.widget_streak_value, if (streak == 1) "1 dia seguit" else "$streak dies seguits")
                setTextViewText(R.id.widget_points_pill, "$points pts")
                setTextViewText(R.id.widget_goal_text, "Objectiu d'avui: ${done.coerceAtMost(target)}/$target activitats")
                setTextViewText(R.id.widget_next_reminder, next)
                setOnClickPendingIntent(R.id.widget_streak_root, pending)
            }
            appWidgetManager.updateAppWidget(id, views)
        }
    }
}

class PiuHomeworkWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val pendingCount = prefs.getInt("pending_count", 0)
        val titleIds = listOf(R.id.widget_hw_row1, R.id.widget_hw_row2, R.id.widget_hw_row3)
        val subIds = listOf(R.id.widget_hw_row1_sub, R.id.widget_hw_row2_sub, R.id.widget_hw_row3_sub)
        val pendingIntent = WidgetSyncHelper.launchAppIntent(context, 1002)

        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_homework_calendar).apply {
                setTextViewText(R.id.widget_pending_badge, "$pendingCount pend.")
                var hasAny = false
                for (i in 0 until 3) {
                    val t = prefs.getString("row_${i}_title", "").orEmpty()
                    val s = prefs.getString("row_${i}_sub", "").orEmpty()
                    if (t.isNotBlank()) {
                        hasAny = true
                        setTextViewText(titleIds[i], t)
                        setTextViewText(subIds[i], s)
                        setViewVisibility(titleIds[i], View.VISIBLE)
                        setViewVisibility(subIds[i], View.VISIBLE)
                    } else {
                        setViewVisibility(titleIds[i], View.GONE)
                        setViewVisibility(subIds[i], View.GONE)
                    }
                }
                if (!hasAny) {
                    setTextViewText(R.id.widget_hw_row1, "Genial! Tot al dia.")
                    setTextViewText(R.id.widget_hw_row1_sub, "Cap entrega ni examen proper.")
                    setViewVisibility(R.id.widget_hw_row1, View.VISIBLE)
                    setViewVisibility(R.id.widget_hw_row1_sub, View.VISIBLE)
                }
                setOnClickPendingIntent(R.id.widget_homework_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(id, views)
        }
    }
}
