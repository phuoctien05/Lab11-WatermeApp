
package com.example.waterme.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.waterme.WaterMeApplication
import com.example.waterme.data.Reminder
import com.example.waterme.data.WaterRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class WaterViewModel(
    private val waterRepository: WaterRepository
) : ViewModel() {

    internal val plants = waterRepository.plants

    // Thời điểm tưới tiếp theo của từng cây
    var wateringDeadlines by mutableStateOf(
        waterRepository.getWateringDeadlines()
    )
        private set

    // Thời gian hiện tại, cập nhật mỗi giây
    var currentTimeMillis by mutableStateOf(System.currentTimeMillis())
        private set

    init {
        // Bộ đếm ngược tự cập nhật mỗi giây
        viewModelScope.launch {
            while (true) {
                currentTimeMillis = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    // Đặt lịch tưới cây
    fun scheduleReminder(reminder: Reminder) {
        waterRepository.scheduleReminder(
            reminder.duration,
            reminder.unit,
            reminder.plantName
        )

        wateringDeadlines = waterRepository.getWateringDeadlines()
    }

    // Ghi nhận đã tưới cây
    fun markPlantWatered(plantName: String) {
        waterRepository.markPlantWatered(plantName)

        wateringDeadlines = waterRepository.getWateringDeadlines()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val waterRepository =
                    (this[APPLICATION_KEY] as WaterMeApplication)
                        .container.waterRepository

                WaterViewModel(
                    waterRepository = waterRepository
                )
            }
        }
    }
}
