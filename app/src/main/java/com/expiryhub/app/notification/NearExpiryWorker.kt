package com.expiryhub.app.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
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
import com.expiryhub.app.domain.model.ExpiryItem
import com.expiryhub.app.domain.repository.ExpiryRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltWorker
class NearExpiryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: ExpiryRepository,
    private val preferences: UserPreferences,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val item = repository.get(inputData.getString(KEY_ITEM_ID) ?: return Result.success()) ?: return Result.success()
        val minutes = inputData.getInt(KEY_MINUTES, -1)
        val settings = preferences.settings.first()
        if (!settings.notifications || minutes !in settings.reminderMinutes || item.expiryDateTime == null) return Result.success()
        createChannel()
        if (Build.VERSION.SDK_INT >= 33 && ActivityCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return Result.success()
        val text = if (minutes == 60) "${item.name} expires in about one hour" else "${item.name} expires in about 30 minutes"
        NotificationManagerCompat.from(applicationContext).notify((item.id + minutes).hashCode(),
            NotificationCompat.Builder(applicationContext, CHANNEL).setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("ExpiryHub reminder").setContentText(text).setAutoCancel(true).build())
        return Result.success()
    }

    private fun createChannel() = (applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
        .createNotificationChannel(NotificationChannel(CHANNEL, "Expiry reminders", NotificationManager.IMPORTANCE_DEFAULT))

    companion object { const val KEY_ITEM_ID = "item_id"; const val KEY_MINUTES = "minutes"; const val CHANNEL = "expiry_reminders" }
}

class NearExpiryScheduler @Inject constructor(@ApplicationContext private val context: Context) {
    fun schedule(item: ExpiryItem) {
        val work = WorkManager.getInstance(context)
        work.cancelAllWorkByTag(tag(item.id))
        val expiry = item.expiryDateTime ?: return
        setOf(60, 30).forEach { minutes ->
            val delay = Duration.between(LocalDateTime.now(), expiry.minusMinutes(minutes.toLong())).toMillis()
            if (delay > 0) work.enqueue(OneTimeWorkRequestBuilder<NearExpiryWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS).setInputData(workDataOf(
                    NearExpiryWorker.KEY_ITEM_ID to item.id, NearExpiryWorker.KEY_MINUTES to minutes))
                .addTag(tag(item.id)).build())
        }
    }
    fun cancel(itemId: String) = WorkManager.getInstance(context).cancelAllWorkByTag(tag(itemId))
    private fun tag(itemId: String) = "near-expiry-$itemId"
}
