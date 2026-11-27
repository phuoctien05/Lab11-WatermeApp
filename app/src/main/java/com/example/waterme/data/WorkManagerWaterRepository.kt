
package com.example.waterme.data

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.waterme.model.Plant
import com.example.waterme.worker.WaterReminderWorker
import java.util.concurrent.TimeUnit

class WorkManagerWaterRepository(context: Context) : WaterRepository {

    private val appContext = context.applicationContext
    private val workManager = WorkManager.getInstance(appContext)

    private val preferences = appContext.getSharedPreferences(
        "watering_preferences",
        Context.MODE_PRIVATE
    )

    override val plants: List<Plant>
        get() = DataSource.plants

    override fun getWateringDeadlines(): Map<String, Long> {
        return preferences.all
            .filterKeys { it.startsWith("deadline_") }
            .mapNotNull { (key, value) ->
                val plantName = key.removePrefix("deadline_")
                val deadline = value as? Long
                if (deadline != null) plantName to deadline else null
            }
            .toMap()
    }

    override fun scheduleReminder(
        duration: Long,
        unit: TimeUnit,
        plantName: String
    ) {
        val durationMillis = unit.toMillis(duration)
        val deadline = System.currentTimeMillis() + durationMillis

        // Lưu chu kỳ và thời điểm tưới tiếp theo
        preferences.edit()
            .putLong("interval_$plantName", durationMillis)
            .putLong("deadline_$plantName", deadline)
            .apply()

        enqueueReminder(duration, unit, plantName)
    }

    override fun markPlantWatered(plantName: String) {
        // Lấy chu kỳ tưới đã chọn trước đó
        val interval = preferences.getLong("interval_$plantName", 0L)

        if (interval <= 0L) return

        val newDeadline = System.currentTimeMillis() + interval

        // Cập nhật thời điểm tưới tiếp theo
        preferences.edit()
            .putLong("deadline_$plantName", newDeadline)
            .apply()

        // Đặt lại thông báo cho chu kỳ mới
        enqueueReminder(interval, TimeUnit.MILLISECONDS, plantName)
    }

    private fun enqueueReminder(
        duration: Long,
        unit: TimeUnit,
        plantName: String
    ) {
        val reminderData = Data.Builder()
            .putString(WaterReminderWorker.nameKey, plantName)
            .build()

        val reminderRequest =
            OneTimeWorkRequestBuilder<WaterReminderWorker>()
                .setInputData(reminderData)
                .setInitialDelay(duration, unit)
                .build()

        workManager.enqueueUniqueWork(
            plantName,
            ExistingWorkPolicy.REPLACE,
            reminderRequest
        )
    }
}
