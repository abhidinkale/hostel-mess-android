package com.hostel.mess.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostel.mess.data.model.Day
import com.hostel.mess.data.model.MealType
import com.hostel.mess.data.model.WeekCycle
import com.hostel.mess.ui.theme.ForestGreenDark
import com.hostel.mess.ui.theme.ForestGreenPrimary
import com.hostel.mess.ui.theme.SageGreenAccent
import com.hostel.mess.ui.theme.WarmSandBorder
import com.hostel.mess.ui.theme.WarmSandCard

@Composable
fun DaySelector(
    selectedWeek: WeekCycle,
    selectedDay: Day,
    todayDay: Day,
    onWeekSelected: (WeekCycle) -> Unit,
    onDaySelected: (Day) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Week Cycle Toggle Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Hostel Menu Rotation",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            // Week Switcher Pill
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    WeekCycle.values().forEach { week ->
                        val isSelected = week == selectedWeek
                        val bgColor by animateColorAsState(
                            targetValue = if (isSelected) ForestGreenPrimary else Color.Transparent,
                            label = "weekBg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            label = "weekText"
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(bgColor)
                                .clickable { onWeekSelected(week) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = week.displayName,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Days Scrollable Row
        val daysList = listOf(
            Day.MONDAY,
            Day.TUESDAY,
            Day.WEDNESDAY,
            Day.THURSDAY,
            Day.FRIDAY,
            Day.SATURDAY,
            Day.SUNDAY
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            daysList.forEach { day ->
                val isSelected = day == selectedDay
                val isToday = day == todayDay

                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) ForestGreenPrimary else MaterialTheme.colorScheme.surface,
                    label = "dayBg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    label = "dayText"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) ForestGreenPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    label = "dayBorder"
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = chipBg,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onDaySelected(day) }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = day.shortName,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = textColor
                            )
                            if (isToday) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(if (isSelected) SageGreenAccent else ForestGreenPrimary, CircleShape)
                                )
                            }
                        }
                        if (day == Day.SUNDAY || day == Day.SATURDAY) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Weekend",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color(0xFFD8F3DC) else Color(0xFFD97706)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MealTypeTabs(
    selectedMeal: MealType,
    onMealSelected: (MealType) -> Unit,
    modifier: Modifier = Modifier
) {
    val meals = listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.SNACKS, MealType.DINNER)

    TabRow(
        selectedTabIndex = meals.indexOf(selectedMeal),
        modifier = modifier.fillMaxWidth(),
        containerColor = Color.Transparent,
        contentColor = ForestGreenPrimary,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[meals.indexOf(selectedMeal)]),
                height = 3.dp,
                color = ForestGreenPrimary
            )
        },
        divider = {}
    ) {
        meals.forEach { meal ->
            val isSelected = meal == selectedMeal
            Tab(
                selected = isSelected,
                onClick = { onMealSelected(meal) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = meal.displayName,
                            fontSize = 13.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) ForestGreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = meal.timeHint,
                            fontSize = 9.5.sp,
                            color = if (isSelected) SageGreenAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            )
        }
    }
}
