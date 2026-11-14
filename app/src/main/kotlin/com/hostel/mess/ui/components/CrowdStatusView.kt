package com.hostel.mess.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostel.mess.data.model.CrowdDensity
import com.hostel.mess.ui.theme.ForestGreenDark
import com.hostel.mess.ui.theme.ForestGreenPrimary
import com.hostel.mess.ui.theme.GoldenAmber
import com.hostel.mess.ui.theme.SageGreenAccent
import com.hostel.mess.ui.theme.TerracottaAccent

data class StudentReview(
    val studentName: String,
    val hostelRoom: String,
    val timeAgo: String,
    val dish: String,
    val comment: String,
    val rating: Int
)

@Composable
fun CrowdStatusView(
    crowdDensity: CrowdDensity,
    modifier: Modifier = Modifier
) {
    val reviews = remember {
        mutableStateListOf(
            StudentReview(
                "Aman Sharma",
                "Block B - 304",
                "10 mins ago",
                "Pindi Chhole & Bhatura",
                "Bhaturas are coming out steaming hot right now! Line is moderate, totally worth going.",
                5
            ),
            StudentReview(
                "Karthik R.",
                "Block A - 112",
                "25 mins ago",
                "Mysore Sambhar",
                "Sambhar has great flavor today, authentic South taste. Rice counter is completely empty.",
                5
            ),
            StudentReview(
                "Rohan Verma",
                "Block D - 208",
                "45 mins ago",
                "Gulab Jamun",
                "Dessert counter is moving super fast. Two warm jamuns per student!",
                5
            ),
            StudentReview(
                "Siddharth M.",
                "Block C - 401",
                "1 hr ago",
                "Dal Makhni",
                "Slow-simmered perfection. Best dinner this week.",
                4
            )
        )
    }

    var newCommentText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Live Rush Gauge Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Mess Rush Meter",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when (crowdDensity) {
                            CrowdDensity.LOW -> Color(0xFFDCFCE7)
                            CrowdDensity.MODERATE -> Color(0xFFFEF3C7)
                            CrowdDensity.HIGH -> Color(0xFFFEE2E2)
                        }
                    ) {
                        Text(
                            text = crowdDensity.label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (crowdDensity) {
                                CrowdDensity.LOW -> Color(0xFF166534)
                                CrowdDensity.MODERATE -> Color(0xFF92400E)
                                CrowdDensity.HIGH -> Color(0xFF991B1B)
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val rushProgress = when (crowdDensity) {
                    CrowdDensity.LOW -> 0.25f
                    CrowdDensity.MODERATE -> 0.60f
                    CrowdDensity.HIGH -> 0.90f
                }

                LinearProgressIndicator(
                    progress = { rushProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = when (crowdDensity) {
                        CrowdDensity.LOW -> SageGreenAccent
                        CrowdDensity.MODERATE -> GoldenAmber
                        CrowdDensity.HIGH -> TerracottaAccent
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = crowdDensity.advice,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Queue breakdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CounterWaitChip(
                        counter = "Roti Counter",
                        wait = "3 mins wait",
                        modifier = Modifier.weight(1f)
                    )
                    CounterWaitChip(
                        counter = "Rice & Dal",
                        wait = "Instant access",
                        modifier = Modifier.weight(1f)
                    )
                    CounterWaitChip(
                        counter = "Dessert Counter",
                        wait = "Fast line",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Peak Hours Heatmap Timeline Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = ForestGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Best Times to Visit Today",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                ScheduleSlotRow("11:30 AM - 12:15 PM", "🟢 Very Calm", "Fresh batches just served")
                ScheduleSlotRow("12:30 PM - 01:45 PM", "🔴 Peak Rush", "Post-lecture class rush")
                ScheduleSlotRow("02:00 PM - 03:00 PM", "🟢 Easy Seating", "Counters quiet, plenty of food")
                ScheduleSlotRow("07:30 PM - 08:15 PM", "🟡 Moderate", "Dinner opening")
                ScheduleSlotRow("08:15 PM - 09:15 PM", "🔴 High Rush", "Peak dinner attendance")
            }
        }

        // Student Live Reviews Section (Food Reviewer Style from Image 2)
        Text(
            text = "Live Student Dish Reviews",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Write a review box
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newCommentText,
                    onValueChange = { newCommentText = it },
                    placeholder = { Text("How is the food right now?", fontSize = 12.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreenPrimary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (newCommentText.isNotBlank()) {
                            reviews.add(
                                0,
                                StudentReview(
                                    studentName = "You",
                                    hostelRoom = "Boys Hostel",
                                    timeAgo = "Just now",
                                    dish = "Today's Meal",
                                    comment = newCommentText,
                                    rating = 5
                                )
                            )
                            newCommentText = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreenPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Post",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Reviews list
        reviews.forEach { review ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = ForestGreenPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = review.studentName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${review.hostelRoom} • ${review.timeAgo}",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Rating Stars
                        Row {
                            (1..review.rating).forEach { _ ->
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = GoldenAmber,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = review.comment,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Reviewed dish: ${review.dish}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SageGreenAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun CounterWaitChip(
    counter: String,
    wait: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = counter,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = wait,
                fontSize = 10.sp,
                color = ForestGreenPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ScheduleSlotRow(
    time: String,
    status: String,
    note: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = time,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = note,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = status,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
