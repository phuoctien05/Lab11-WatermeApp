
package com.example.waterme.data

import com.example.waterme.model.Plant
import java.util.concurrent.TimeUnit

interface WaterRepository {
    val plants: List<Plant>

    // Đặt lịch tưới lần đầu hoặc thay đổi lịch tưới
    fun scheduleReminder(
        duration: Long,
        unit: TimeUnit,
        plantName: String
    )

    // Ghi nhận đã tưới cây và đặt lại chu kỳ
    fun markPlantWatered(plantName: String)

    // Lấy thời điểm tưới tiếp theo của từng cây
    fun getWateringDeadlines(): Map<String, Long>
}
