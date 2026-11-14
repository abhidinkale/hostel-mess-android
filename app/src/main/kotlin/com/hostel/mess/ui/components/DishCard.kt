package com.hostel.mess.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.BreakfastDining
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hostel.mess.data.model.DishCategory
import com.hostel.mess.data.model.DishItem
import com.hostel.mess.ui.theme.ForestGreenDark
import com.hostel.mess.ui.theme.ForestGreenPrimary
import com.hostel.mess.ui.theme.GoldenAmber
import com.hostel.mess.ui.theme.SageGreenAccent
import com.hostel.mess.ui.theme.TerracottaAccent
import com.hostel.mess.ui.theme.WarmSandBorder
import com.hostel.mess.ui.theme.WarmSandCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DishCard(
    dish: DishItem,
    isFavorite: Boolean,
    onToggleFavorite: (String) -> Unit,
    onClick: (DishItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick(dish) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row: Category Pill & Favorite button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = getCategoryBgColor(dish.category),
                    border = BorderStroke(0.5.dp, getCategoryBorderColor(dish.category))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = getDishIcon(dish.category),
                            contentDescription = null,
                            tint = getCategoryTextColor(dish.category),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = dish.category.label,
                            color = getCategoryTextColor(dish.category),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Favorite Heart Button
                IconButton(
                    onClick = { onToggleFavorite(dish.id) },
                    modifier = Modifier.size(32.dp)
                ) {
                    val heartColor by animateColorAsState(
                        targetValue = if (isFavorite) TerracottaAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        label = "heart"
                    )
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = heartColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dish Name
            Text(
                text = dish.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Description
            if (dish.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dish.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Accompaniments pill if any
            if (dish.accompaniments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Accompanied by: ",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = dish.accompaniments.joinToString(", "),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Metrics: Calories, Protein & Student Rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Nutrition Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Calories
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFFFF7ED), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = GoldenAmber,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${dish.caloriesKcal} kcal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldenAmber
                        )
                    }

                    // Protein
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFECFDF5), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${dish.proteinGrams}g pro",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreenPrimary
                        )
                    }
                }

                // Rating & Review count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFFEF3C7), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "%.1f".format(dish.rating),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                    Text(
                        text = " (${dish.reviewCount})",
                        fontSize = 10.sp,
                        color = Color(0xFFB45309)
                    )
                }
            }
        }
    }
}

fun getDishIcon(category: DishCategory): ImageVector {
    return when (category) {
        DishCategory.NORTH_INDIAN -> Icons.Default.DinnerDining
        DishCategory.SOUTH_INDIAN -> Icons.Default.LunchDining
        DishCategory.HEALTHY_FIT -> Icons.Default.FitnessCenter
        DishCategory.STAPLE_CARBS -> Icons.Default.RamenDining
        DishCategory.INDIAN_BREAD -> Icons.Default.BakeryDining
        DishCategory.SNACK -> Icons.Default.BreakfastDining
        DishCategory.BEVERAGE -> Icons.Default.LocalCafe
        DishCategory.DESSERT -> Icons.Default.Cake
        DishCategory.ACCOMPANIMENT -> Icons.Default.LunchDining
    }
}

fun getCategoryBgColor(category: DishCategory): Color {
    return when (category) {
        DishCategory.NORTH_INDIAN -> Color(0xFFFEF3C7) // warm saffron
        DishCategory.SOUTH_INDIAN -> Color(0xFFDCFCE7) // fresh green
        DishCategory.HEALTHY_FIT -> Color(0xFFE0F2FE) // light sky blue
        DishCategory.STAPLE_CARBS -> Color(0xFFF3E8FF) // soft purple
        DishCategory.INDIAN_BREAD -> Color(0xFFFED7AA) // soft orange
        DishCategory.SNACK -> Color(0xFFFFEDD5) // peach
        DishCategory.BEVERAGE -> Color(0xFFE2E8F0) // slate
        DishCategory.DESSERT -> Color(0xFFFCE7F3) // light rose
        DishCategory.ACCOMPANIMENT -> Color(0xFFF1F5F9)
    }
}

fun getCategoryBorderColor(category: DishCategory): Color {
    return when (category) {
        DishCategory.NORTH_INDIAN -> Color(0xFFFDE68A)
        DishCategory.SOUTH_INDIAN -> Color(0xFFBBF7D0)
        DishCategory.HEALTHY_FIT -> Color(0xFFBAE6FD)
        DishCategory.STAPLE_CARBS -> Color(0xFFE9D5FF)
        DishCategory.INDIAN_BREAD -> Color(0xFFFDBA74)
        DishCategory.SNACK -> Color(0xFFFDBA74)
        DishCategory.BEVERAGE -> Color(0xFFCBD5E1)
        DishCategory.DESSERT -> Color(0xFFFBCFE8)
        DishCategory.ACCOMPANIMENT -> Color(0xFFE2E8F0)
    }
}

fun getCategoryTextColor(category: DishCategory): Color {
    return when (category) {
        DishCategory.NORTH_INDIAN -> Color(0xFF92400E)
        DishCategory.SOUTH_INDIAN -> Color(0xFF166534)
        DishCategory.HEALTHY_FIT -> Color(0xFF0369A1)
        DishCategory.STAPLE_CARBS -> Color(0xFF6B21A8)
        DishCategory.INDIAN_BREAD -> Color(0xFF9A3412)
        DishCategory.SNACK -> Color(0xFFC2410C)
        DishCategory.BEVERAGE -> Color(0xFF334155)
        DishCategory.DESSERT -> Color(0xFF9D174D)
        DishCategory.ACCOMPANIMENT -> Color(0xFF475569)
    }
}
