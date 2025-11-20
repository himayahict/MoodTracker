package com.example.moodtracker_h.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.barchart.BarChart
import co.yml.charts.ui.barchart.models.BarChartData
import co.yml.charts.ui.barchart.models.BarData
import co.yml.charts.ui.barchart.models.BarStyle
import com.example.moodtracker_h.ui.viewmodel.MoodViewModel
import kotlin.random.Random

@Composable
fun WeeklyReportScreen(
    viewModel: MoodViewModel,
    onNavigateBack: () -> Unit
) {
    val weeklyEntries by viewModel.moodEntries.collectAsState()

    // Count mood frequencies
    val moodCounts = viewModel.availableMoods.keys.associateWith { mood ->
        weeklyEntries.count { it.mood == mood }.toFloat()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(16.dp)
    ) {
        Text(
            text = "Weekly Mood Report",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (weeklyEntries.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .padding(32.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No data available",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Log some moods to see your weekly report!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onNavigateBack) {
                        Text("Add a Mood")
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Mood Frequency (Last 7 Days)",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    val barDataList = viewModel.availableMoods.toList().mapIndexed { index, (mood, color) ->
                        BarData(
                            point = Point(
                                x = index.toFloat(),
                                y = moodCounts[mood] ?: 0f
                            ),
                            label = mood.split(" ")[0],
                            color = androidx.compose.ui.graphics.Color(color)
                        )
                    }

                    val maxYValue = (moodCounts.values.maxOrNull() ?: 0f) + 1

                    val xAxisData = AxisData.Builder()
                        .axisStepSize(30.dp)
                        .steps(barDataList.size - 1)
                        .labelData { index -> barDataList[index].label }
                        .build()

                    val yAxisData = AxisData.Builder()
                        .steps(5)
                        .labelAndAxisLinePadding(20.dp)
                        .axisOffset(20.dp)
                        .backgroundColor(MaterialTheme.colorScheme.background)
                        .labelData { index -> (index * (maxYValue / 5)).toInt().toString() }
                        .build()

                    val barChartData = BarChartData(
                        chartData = barDataList,
                        xAxisData = xAxisData,
                        yAxisData = yAxisData,
                        barStyle = BarStyle(
                            paddingBetweenBars = 20.dp,
                            barWidth = 30.dp
                        ),
                        showYAxis = true,
                        showXAxis = true
                    )

                    BarChart(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        barChartData = barChartData
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mood statistics
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Summary",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "Total entries: ${weeklyEntries.size}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    val mostFrequentMood = moodCounts.maxByOrNull { it.value }?.key ?: "None"
                    Text(
                        text = "Most frequent mood: $mostFrequentMood",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to Main Screen")
            }
        }
    }
}