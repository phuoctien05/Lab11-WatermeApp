
package com.example.waterme.ui

import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.waterme.FIVE_SECONDS
import com.example.waterme.ONE_DAY
import com.example.waterme.SEVEN_DAYS
import com.example.waterme.THIRTY_DAYS
import com.example.waterme.R
import com.example.waterme.data.DataSource
import com.example.waterme.data.Reminder
import com.example.waterme.model.Plant
import com.example.waterme.ui.theme.WaterMeTheme
import java.util.concurrent.TimeUnit

private val BackgroundColor = Color(0xFFF5F7F0)
private val PrimaryGreen = Color(0xFF315C43)
private val LightGreen = Color(0xFFE4EEDF)
private val DryBackground = Color(0xFFFFE8D8)
private val DryColor = Color(0xFF9A4D2B)

@Composable
fun WaterMeApp(
    waterViewModel: WaterViewModel = viewModel(factory = WaterViewModel.Factory)
) {
    WaterMeTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = BackgroundColor
        ) {
            PlantListContent(
                plants = waterViewModel.plants,
                wateringDeadlines = waterViewModel.wateringDeadlines,
                currentTimeMillis = waterViewModel.currentTimeMillis,
                onScheduleReminder = { waterViewModel.scheduleReminder(it) },
                onWaterPlant = { waterViewModel.markPlantWatered(it) }
            )
        }
    }
}

@Composable
fun PlantListContent(
    plants: List<Plant>,
    wateringDeadlines: Map<String, Long>,
    currentTimeMillis: Long,
    onScheduleReminder: (Reminder) -> Unit,
    onWaterPlant: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPlant by remember { mutableStateOf<Plant?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeaderSection()
        }

        item {
            OverviewCard(numberOfPlants = plants.size)
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bộ sưu tập của bạn",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "${plants.size} cây",
                    color = PrimaryGreen,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        items(plants) { plant ->
            val plantName = stringResource(plant.name)

            PlantListItem(
                plant = plant,
                deadline = wateringDeadlines[plantName],
                currentTimeMillis = currentTimeMillis,
                onItemSelect = { selectedPlant = it },
                onWaterPlant = { onWaterPlant(plantName) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                text = "Chăm sóc cây mỗi ngày 🌱",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                color = PrimaryGreen,
                fontWeight = FontWeight.Medium
            )
        }
    }

    selectedPlant?.let { plant ->
        ReminderDialogContent(
            onDialogDismiss = { selectedPlant = null },
            plantName = stringResource(plant.name),
            onScheduleReminder = onScheduleReminder
        )
    }
}

@Composable
private fun HeaderSection() {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "GOOD MORNING ☀️",
            color = PrimaryGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Khu vườn của tôi",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen
        )

        Text(
            text = "Hãy dành một chút thời gian chăm sóc cây nhé!",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
private fun OverviewCard(numberOfPlants: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryGreen
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Khu vườn xanh",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Bạn đang quản lý $numberOfPlants chậu cây",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Chăm sóc tốt, cây sẽ luôn xanh!",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Text(
                text = "🪴",
                fontSize = 55.sp
            )
        }
    }
}

@Composable
fun PlantListItem(
    plant: Plant,
    deadline: Long?,
    currentTimeMillis: Long,
    onItemSelect: (Plant) -> Unit,
    onWaterPlant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val plantName = stringResource(plant.name)

    val emoji = when {
        plantName.contains("lithop", ignoreCase = true) -> "🪨"
        plantName.contains("carrot", ignoreCase = true) -> "🥕"
        plantName.contains("peony", ignoreCase = true) -> "🌸"
        plantName.contains("pothos", ignoreCase = true) -> "🌿"
        plantName.contains("fiddle", ignoreCase = true) -> "🪴"
        plantName.contains("strawberry", ignoreCase = true) -> "🍓"
        else -> "🌱"
    }

    val remainingMillis = deadline?.minus(currentTimeMillis)
    val isDue = remainingMillis != null && remainingMillis <= 0L

    val cardColor = if (isDue) DryBackground else Color.White
    val plantColor = if (isDue) DryColor else PrimaryGreen
    val plantBackground = if (isDue) Color(0xFFFFD6BD) else LightGreen

    Card(
    onClick = { onItemSelect(plant) },
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(plantBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isDue) "🥀" else emoji,
                        fontSize = 38.sp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = plantName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = plantColor
                    )

                    Text(
                        text = stringResource(plant.type),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    Text(
                        text = stringResource(plant.schedule),
                        style = MaterialTheme.typography.bodyMedium,
                        color = plantColor,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "›",
                    fontSize = 30.sp,
                    color = plantColor
                )
            }

            when {
                deadline == null -> {
                    Text(
                        text = "Chưa đặt lịch tưới",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                isDue -> {
                    Text(
                        text = "⚠ ĐÃ ĐẾN GIỜ TƯỚI - CÂY ĐANG THIẾU NƯỚC",
                        color = DryColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Button(
                        onClick = onWaterPlant,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("💧 Tưới cây")
                    }
                }

                else -> {
                    Text(
                        text = "💧 Còn ${formatRemainingTime(remainingMillis!!)} đến lần tưới tiếp theo",
                        color = PrimaryGreen,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

private fun formatRemainingTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds / 1000L).coerceAtLeast(0L)

    val days = totalSeconds / 86400L
    val hours = (totalSeconds % 86400L) / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L

    return if (days > 0) {
        "${days} ngày ${hours.toString().padStart(2, '0')}:${
            minutes.toString().padStart(2, '0')
        }:${seconds.toString().padStart(2, '0')}"
    } else {
        "${hours.toString().padStart(2, '0')}:${
            minutes.toString().padStart(2, '0')
        }:${seconds.toString().padStart(2, '0')}"
    }
}

@Composable
fun ReminderDialogContent(
    onDialogDismiss: () -> Unit,
    plantName: String,
    onScheduleReminder: (Reminder) -> Unit,
    modifier: Modifier = Modifier
) {
    val reminders = listOf(
        Reminder(R.string.five_seconds, FIVE_SECONDS, TimeUnit.SECONDS, plantName),
        Reminder(R.string.one_day, ONE_DAY, TimeUnit.DAYS, plantName),
        Reminder(R.string.one_week, SEVEN_DAYS, TimeUnit.DAYS, plantName),
        Reminder(R.string.one_month, THIRTY_DAYS, TimeUnit.DAYS, plantName)
    )

    AlertDialog(
        onDismissRequest = onDialogDismiss,
        modifier = modifier,
        title = {
            Text(
                text = "Nhắc tưới cây 🌱",
                color = PrimaryGreen,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "Bạn muốn nhắc tưới $plantName sau bao lâu?",
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(12.dp))

                reminders.forEach { reminder ->
                    TextButton(
                        onClick = {
                            onScheduleReminder(reminder)
                            onDialogDismiss()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(reminder.durationRes),
                            color = PrimaryGreen
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDialogDismiss) {
                Text("Đóng", color = PrimaryGreen)
            }
        },
        containerColor = Color.White
    )
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun PlantListContentPreview() {
    WaterMeTheme {
        PlantListContent(
            plants = DataSource.plants,
            wateringDeadlines = emptyMap(),
            currentTimeMillis = System.currentTimeMillis(),
            onScheduleReminder = {},
            onWaterPlant = {}
        )
    }
}
