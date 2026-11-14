package com.hostel.mess.data.model

enum class WeekCycle(val displayName: String) {
    WEEK_1("Week 1"),
    WEEK_2("Week 2")
}

enum class Day(val shortName: String, val fullName: String) {
    MONDAY("Mon", "Monday"),
    TUESDAY("Tue", "Tuesday"),
    WEDNESDAY("Wed", "Wednesday"),
    THURSDAY("Thu", "Thursday"),
    FRIDAY("Fri", "Friday"),
    SATURDAY("Sat", "Saturday"),
    SUNDAY("Sun", "Sunday")
}

enum class MealType(val displayName: String, val timeHint: String) {
    BREAKFAST("Breakfast", "07:30 - 09:30 AM"),
    LUNCH("Lunch", "11:30 AM - 03:00 PM"),
    SNACKS("Evening Snacks", "05:00 - 06:30 PM"),
    DINNER("Dinner", "07:30 - 09:30 PM")
}

enum class DishCategory(val label: String) {
    NORTH_INDIAN("North Indian"),
    SOUTH_INDIAN("South Indian"),
    HEALTHY_FIT("Healthy Choice"),
    STAPLE_CARBS("Rice & Carbs"),
    INDIAN_BREAD("Breads"),
    SNACK("Snack"),
    BEVERAGE("Beverage"),
    DESSERT("Dessert & Sweet"),
    ACCOMPANIMENT("Side & Salad")
}

data class DishItem(
    val id: String,
    val name: String,
    val category: DishCategory,
    val subcategory: String = "",
    val description: String = "",
    val caloriesKcal: Int = 180,
    val proteinGrams: Int = 6,
    val isSpicy: Boolean = false,
    val isSweet: Boolean = false,
    val accompaniments: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val rating: Float = 4.5f,
    val reviewCount: Int = 42,
    val isCrowdFavorite: Boolean = false
)

data class MealMenu(
    val mealType: MealType,
    val timings: String,
    val highlights: String,
    val dishes: List<DishItem>
)

data class DayMenu(
    val day: Day,
    val week: WeekCycle,
    val meals: Map<MealType, MealMenu>
)

enum class CrowdDensity(val label: String, val advice: String) {
    LOW("Low Rush", "Peaceful right now. Grab your plate without waiting!"),
    MODERATE("Moderate Queue", "3-5 mins counter wait. Good time to go."),
    HIGH("Peak Rush", "Long queues. Wait 20 mins if possible.")
}

data class SpecialService(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val iconName: String,
    val eligibility: String,
    val umsPath: String
)
