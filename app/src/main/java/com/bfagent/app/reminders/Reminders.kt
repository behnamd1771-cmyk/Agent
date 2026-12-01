package com.bfagent.app.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.Manifest
import android.app.Notification
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.bfagent.app.MainActivity
import com.bfagent.app.R
import com.bfagent.app.data.Task
import com.bfagent.app.data.TaskRepo
import java.util.Calendar

/** ساخت و نمایش نوتیفیکیشن یادآوری روی کانال اختصاصی. */
object NotificationHelper {

    const val CHANNEL_ID = "reminders"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "یادآوری کارها",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = "هشدار زمان انجام کارها" }
        manager.createNotificationChannel(channel)
    }

    fun show(context: Context, task: Task) {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return // مجوز داده نشده؛ هشدار نمایش داده نمی‌شود
        }
        val tapIntent = PendingIntent.getActivity(
            context,
            (task.id % Int.MAX_VALUE).toInt(),
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("یادآوری: ${task.title}")
            .setContentText("زمان انجام این کار رسیده است.")
            .setStyle(NotificationCompat.BigTextStyle().bigText("زمان انجام «${task.title}» رسیده است."))
            .setContentIntent(tapIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify((task.id % Int.MAX_VALUE).toInt(), notification)
    }
}

/** زمان‌بندی هشدار با AlarmManager؛ در اندروید ۱۲+ اگر مجوز هشدار دقیق نبود، حالت تقریبی. */
object ReminderScheduler {

    private fun pendingIntent(context: Context, task: Task): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            (task.id % Int.MAX_VALUE).toInt(),
            Intent(context, AlarmReceiver::class.java).putExtra("taskId", task.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    fun schedule(context: Context, task: Task) {
        if (task.due <= 0L) return
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val canExact = Build.VERSION.SDK_INT < 31 || alarm.canScheduleExactAlarms()
        if (canExact) {
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, task.due, pendingIntent(context, task))
        } else {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, task.due, pendingIntent(context, task))
        }
    }

    fun cancel(context: Context, task: Task) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        alarm.cancel(pendingIntent(context, task))
    }

    /** بعد از ری‌استارت گوشی، همهٔ یادآوری‌های آینده و روزانه‌ها را دوباره می‌چیند. */
    fun rescheduleAll(context: Context) {
        val tasks = TaskRepo(context).load() ?: return
        val now = System.currentTimeMillis()
        tasks.filter { !it.done && it.due > 0L }.forEach { task ->
            when {
                task.due > now -> schedule(context, task)
                task.repeatDaily -> schedule(context, task.copy(due = nextDaily(task.due, now)))
            }
        }
    }

    /** ساعتِ یک روزِ دیگر را حفظ می‌کند و به فردا (یا بعد) می‌برد. */
    fun nextDaily(due: Long, from: Long = System.currentTimeMillis()): Long {
        val base = Calendar.getInstance().apply { timeInMillis = from }
        val old = Calendar.getInstance().apply { timeInMillis = due }
        base.set(Calendar.HOUR_OF_DAY, old.get(Calendar.HOUR_OF_DAY))
        base.set(Calendar.MINUTE, old.get(Calendar.MINUTE))
        base.set(Calendar.SECOND, 0)
        base.set(Calendar.MILLISECOND, 0)
        if (base.timeInMillis <= from) base.add(Calendar.DAY_OF_YEAR, 1)
        return base.timeInMillis
    }
}

/** هشدار رسید؛ نوتیفیکیشن می‌سازد و اگر «هر روز» باشد، روز بعد را دوباره می‌چیند. */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("taskId", -1L)
        if (id == -1L) return
        val task = TaskRepo(context).load()?.firstOrNull { it.id == id } ?: return
        if (task.done) return
        NotificationHelper.show(context, task)
        if (task.repeatDaily) {
            ReminderScheduler.schedule(context, task.copy(due = ReminderScheduler.nextDaily(task.due)))
        }
    }
}

/** بعد از ری‌استارت سیستم، یادآوری‌ها را بازیابی می‌کند. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.rescheduleAll(context)
        }
    }
}
