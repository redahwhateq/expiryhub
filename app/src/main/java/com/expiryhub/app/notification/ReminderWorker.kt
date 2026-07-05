package com.expiryhub.app.notification

import android.Manifest
import android.app.*
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.expiryhub.app.R
import com.expiryhub.app.data.settings.UserPreferences
import com.expiryhub.app.domain.repository.ExpiryRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

@HiltWorker
class ReminderWorker @AssistedInject constructor(@Assisted context: Context, @Assisted params: WorkerParameters,
    private val repository: ExpiryRepository, private val preferences: UserPreferences) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = runCatching {
        val settings = preferences.settings.first()
        if (!settings.notifications) return Result.success()
        createChannel()
        val today = LocalDate.now()
        repository.observeAll().first().forEach { item ->
            val days = ChronoUnit.DAYS.between(today, item.expiryDate).toInt()
            if (days in settings.reminderDays || (days == -1 && settings.notifyAfter)) notify(item.id.hashCode(), item.name, days)
        }
        Result.success()
    }.getOrElse { Result.retry() }

    private fun createChannel() = (applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
        .createNotificationChannel(NotificationChannel(CHANNEL, "Expiry reminders", NotificationManager.IMPORTANCE_DEFAULT))
    private fun notify(id: Int, name: String, days: Int) {
        if (Build.VERSION.SDK_INT >= 33 && ActivityCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val message = when { days > 1 -> "$name expires in $days days"; days == 1 -> "$name expires tomorrow"; days == 0 -> "$name expires today"; else -> "$name has expired" }
        NotificationManagerCompat.from(applicationContext).notify(id, NotificationCompat.Builder(applicationContext, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification).setContentTitle("ExpiryHub reminder").setContentText(message).setAutoCancel(true).build())
    }
    companion object {
        private const val CHANNEL = "expiry_reminders"
        fun schedule(context: Context) = WorkManager.getInstance(context).enqueueUniquePeriodicWork("daily_expiry_check",
            ExistingPeriodicWorkPolicy.UPDATE, PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS).build())
    }
}
