package com.hostel.mess.data

import com.hostel.mess.data.model.CrowdDensity
import com.hostel.mess.data.model.Day
import com.hostel.mess.data.model.DayMenu
import com.hostel.mess.data.model.DishCategory
import com.hostel.mess.data.model.DishItem
import com.hostel.mess.data.model.MealMenu
import com.hostel.mess.data.model.MealType
import com.hostel.mess.data.model.SpecialService
import com.hostel.mess.data.model.WeekCycle
import java.time.LocalDate
import java.time.LocalTime

interface MessRepository {
    fun getDayMenu(week: WeekCycle, day: Day): DayMenu
    fun getFullWeekMenu(week: WeekCycle): List<DayMenu>
    fun getCurrentActiveMeal(): Pair<MealType, String>
    fun getCrowdStatus(): CrowdDensity
    fun getSpecialServices(): List<SpecialService>
    fun getSeasonalVegetableInfo(): Map<String, List<String>>
    fun toggleFavorite(dishId: String): Boolean
    fun isFavorite(dishId: String): Boolean
    fun voteDishRating(dishId: String, newRating: Float): DishItem?
}

class HostelMessRepository : MessRepository {

    private val favoriteIds = mutableSetOf<String>("chhole_bhature", "pav_bhaji", "gulab_jamun", "paneer_butter_masala", "vada_pav")
    private val ratingsMap = mutableMapOf<String, Pair<Float, Int>>()

    override fun toggleFavorite(dishId: String): Boolean {
        return if (favoriteIds.contains(dishId)) {
            favoriteIds.remove(dishId)
            false
        } else {
            favoriteIds.add(dishId)
            true
        }
    }

    override fun isFavorite(dishId: String): Boolean = favoriteIds.contains(dishId)

    override fun voteDishRating(dishId: String, newRating: Float): DishItem? {
        val current = ratingsMap.getOrDefault(dishId, Pair(4.5f, 40))
        val newCount = current.second + 1
        val updatedRating = ((current.first * current.second) + newRating) / newCount
        ratingsMap[dishId] = Pair(updatedRating, newCount)
        return null
    }

    override fun getCurrentActiveMeal(): Pair<MealType, String> {
        val now = LocalTime.now()
        val hour = now.hour
        val minute = now.minute
        val timeVal = hour * 60 + minute

        // 7:30 - 9:30 AM: Breakfast
        if (timeVal in 450..585) {
            return MealType.BREAKFAST to "Serving Breakfast right now (ends at 9:30 AM)"
        }
        // 9:30 - 11:30 AM: Preparing Lunch
        if (timeVal in 586..689) {
            return MealType.LUNCH to "Lunch counters open at 11:30 AM"
        }
        // 11:30 AM - 3:00 PM: Lunch
        if (timeVal in 690..900) {
            return MealType.LUNCH to "Lunch service active now (ends at 3:00 PM)"
        }
        // 3:00 PM - 5:00 PM: Tea Prep
        if (timeVal in 901..1019) {
            return MealType.SNACKS to "Evening snacks start at 5:00 PM"
        }
        // 5:00 PM - 6:30 PM: Snacks
        if (timeVal in 1020..1110) {
            return MealType.SNACKS to "Hot snacks & tea being served now"
        }
        // 6:30 PM - 7:30 PM: Dinner Prep
        if (timeVal in 1111..1169) {
            return MealType.DINNER to "Dinner starts at 7:30 PM"
        }
        // 7:30 PM - 9:30 PM: Dinner
        if (timeVal in 1170..1290) {
            return MealType.DINNER to "Dinner service active now (ends at 9:30 PM)"
        }
        // Night
        return MealType.BREAKFAST to "Mess closed for the night. Tomorrow's breakfast at 7:30 AM"
    }

    override fun getCrowdStatus(): CrowdDensity {
        val now = LocalTime.now()
        val hour = now.hour
        val minute = now.minute
        val timeVal = hour * 60 + minute

        return when {
            // Peak lunch (12:30 - 1:45 PM) or peak dinner (8:00 - 9:00 PM)
            (timeVal in 750..825) || (timeVal in 1200..1260) -> CrowdDensity.HIGH
            // Moderate during beginning/end of meals
            (timeVal in 480..570) || (timeVal in 690..749) || (timeVal in 826..880) || (timeVal in 1030..1100) || (timeVal in 1170..1199) -> CrowdDensity.MODERATE
            else -> CrowdDensity.LOW
        }
    }

    override fun getSpecialServices(): List<SpecialService> {
        return listOf(
            SpecialService(
                id = "soft_food",
                title = "Soft Food Facility",
                subtitle = "For Sick & Recovering Students",
                description = "Light, easy-to-digest khichdi, clear soups, and boiled vegetables prepared separately for students feeling unwell.",
                iconName = "LocalHospital",
                eligibility = "Available every day upon request on UMS portal",
                umsPath = "UMS > Administrative > Residential Services > Special Food Services > Soft Food"
            ),
            SpecialService(
                id = "packed_breakfast",
                title = "Packed Breakfast Grab-&-Go",
                subtitle = "For 8:00 AM Early Lectures",
                description = "Quick pre-packed sandwich/paratha, banana, and juice box ready at 7:15 AM so you never miss class or breakfast.",
                iconName = "TakeoutDining",
                eligibility = "Opt-in previous night before 10:00 PM",
                umsPath = "UMS > Administrative > Residential Services > Special Food Services > Packed Breakfast"
            ),
            SpecialService(
                id = "lunch_box_delivery",
                title = "Lunch Box Delivery",
                subtitle = "Direct to Academic Blocks",
                description = "Have your hot thali delivered to your departmental common room during packed continuous lab schedules.",
                iconName = "ElectricMoped",
                eligibility = "Registered academic block students",
                umsPath = "UMS > Administrative > Residential Services > Special Food Services > Lunch Box Delivery"
            ),
            SpecialService(
                id = "satvik_fasting",
                title = "Fasting & Satvik Meals",
                subtitle = "For Navratri / Ekadashi / Vrat",
                description = "Specially prepared Sendha Namak meals with Sabudana Khichdi, Kuttu Poori, Fruits, and Curd.",
                iconName = "Spa",
                eligibility = "Select your fasting dates on the student portal",
                umsPath = "UMS > Administrative > Residential Services > Special Food Services > Satvik Meals"
            ),
            SpecialService(
                id = "warm_water",
                title = "Warm Water Facility",
                subtitle = "Winter Season Wellness",
                description = "Warm drinking water dispenser stations active at mess entrance for student comfort and health throughout winter.",
                iconName = "Thermostat",
                eligibility = "Available at all counters during Oct - March",
                umsPath = "Walk-in access at all Mess dining halls"
            )
        )
    }

    override fun getSeasonalVegetableInfo(): Map<String, List<String>> {
        return mapOf(
            "North Cuisine (Nov - Feb)" to listOf("Jimikand Matar", "Shalgam Matar", "Gobhi Gajar Matar", "Aloo Gobhi Matar", "Aloo Methi", "Sarso Saag + Makai Roti"),
            "South Cuisine (Nov - Feb)" to listOf("Cauliflower Poriyal", "Turnip Peas Curry", "Beans Dum Fry", "Kundru Masala", "Chikkudukaya Curry", "Drumstick Tomato")
        )
    }

    override fun getDayMenu(week: WeekCycle, day: Day): DayMenu {
        return menuCatalog[week]?.get(day) ?: createDefaultDayMenu(week, day)
    }

    override fun getFullWeekMenu(week: WeekCycle): List<DayMenu> {
        val days = listOf(Day.MONDAY, Day.TUESDAY, Day.WEDNESDAY, Day.THURSDAY, Day.FRIDAY, Day.SATURDAY, Day.SUNDAY)
        return days.map { getDayMenu(week, it) }
    }

    // Comprehensive catalog built from Boys Hostel Mess Menu (Week 1 & Week 2)
    private val menuCatalog: Map<WeekCycle, Map<Day, DayMenu>> by lazy {
        mapOf(
            WeekCycle.WEEK_1 to mapOf(
                Day.MONDAY to buildDay(
                    week = WeekCycle.WEEK_1,
                    day = Day.MONDAY,
                    bDishes = listOf(
                        dish("m1_b1", "Aloo Prantha", DishCategory.NORTH_INDIAN, "Crispy whole-wheat flatbread stuffed with spiced potato mash", 280, 7, isSpicy = true, acc = listOf("Pickle", "Butter Sachet"), tags = listOf("Chef Special", "Filling")),
                        dish("m1_b2", "Veg. Stuffed Toast", DishCategory.NORTH_INDIAN, "Golden toasted bread with vegetable stuffing", 190, 5, acc = listOf("Tomato Ketchup")),
                        dish("m1_b3", "Idli with Sambhar", DishCategory.SOUTH_INDIAN, "Steamed soft rice cakes with lentil stew", 160, 6, acc = listOf("Coconut Chutney"), tags = listOf("Light", "Fermented")),
                        dish("m1_b4", "Milk Dalia", DishCategory.HEALTHY_FIT, "Sweet broken wheat porridge in hot milk", 150, 6, tags = listOf("High Fiber", "Healthy")),
                        dish("m1_b5", "Brown Bread & Jam", DishCategory.STAPLE_CARBS, "Two slices of brown bread with mixed fruit jam", 140, 4),
                        dish("m1_b6", "Hot Masala Tea & Coffee", DishCategory.BEVERAGE, "Freshly brewed Indian spiced tea or South Indian filter coffee", 60, 1),
                        dish("m1_b7", "Fresh Banana", DishCategory.HEALTHY_FIT, "Whole ripe banana", 90, 1, tags = listOf("Potassium", "Fruit"))
                    ),
                    lDishes = listOf(
                        dish("m1_l1", "Mudha Pappu", DishCategory.SOUTH_INDIAN, "Classic Andhra thick cooked toor dal with ghee", 170, 9, tags = listOf("Comfort Food")),
                        dish("m1_l2", "Tomato Meal Maker", DishCategory.SOUTH_INDIAN, "Soya chunks cooked in tangy spiced tomato gravy", 190, 15, tags = listOf("High Protein")),
                        dish("m1_l3", "Dal Milijuli", DishCategory.NORTH_INDIAN, "Mixed lentils slow-simmered with aromatic tadka", 180, 10),
                        dish("m1_l4", "Bhindi Masala (Seasonal Veg)", DishCategory.NORTH_INDIAN, "Crisp okra stir-fried with onions and amchur", 130, 3, tags = listOf("Seasonal Special")),
                        dish("m1_l5", "Veg Pulao & Plain Rice", DishCategory.STAPLE_CARBS, "Long-grain fragrant rice with green peas and cumin", 210, 4),
                        dish("m1_l6", "Plain Fresh Curd", DishCategory.ACCOMPANIMENT, "Probiotic chilled curd", 80, 4, tags = listOf("Probiotic")),
                        dish("m1_l7", "Tawa Roti & Green Salad", DishCategory.INDIAN_BREAD, "Freshly puffed whole-wheat rotis with crunchy cucumber and carrot salad", 160, 5)
                    ),
                    sDishes = listOf(
                        dish("m1_s1", "Bread Roll", DishCategory.SNACK, "Crispy fried golden bread roll stuffed with herbed potato", 240, 4, isSpicy = true, acc = listOf("Tomato Ketchup")),
                        dish("m1_s2", "Masala Chai & Lemon Water", DishCategory.BEVERAGE, "Kadak cardamom tea and chilled refreshing nimbu pani", 50, 0)
                    ),
                    dDishes = listOf(
                        dish("m1_d1", "Palak Paneer / Kadai Paneer", DishCategory.NORTH_INDIAN, "Cottage cheese cubes simmered in fresh spinach gravy", 270, 14, tags = listOf("Rich", "High Protein", "Crowd Favorite")),
                        dish("m1_d2", "Yellow Dal Fry", DishCategory.NORTH_INDIAN, "Yellow toor dal tempered with garlic, tomato, and cumin", 160, 8),
                        dish("m1_d3", "Majjiga Pulusu", DishCategory.SOUTH_INDIAN, "Traditional buttermilk stew with vegetable fritters", 110, 3),
                        dish("m1_d4", "Donda Kaya Fry", DishCategory.SOUTH_INDIAN, "Tindora (ivy gourd) shallow-fried with roasted peanuts", 130, 3),
                        dish("m1_d5", "Soya Biryani & Plain Rice", DishCategory.STAPLE_CARBS, "Layered spiced dum biryani with marinated soya", 230, 8),
                        dish("m1_d6", "Roti & Missi Roti", DishCategory.INDIAN_BREAD, "Whole-wheat roti and spiced gram flour missi roti", 170, 6),
                        dish("m1_d7", "Semiya Kheer", DishCategory.DESSERT, "Sweet roasted vermicelli pudding garnished with cardamom and nuts", 220, 5, isSweet = true, tags = listOf("Sweet Treat"))
                    )
                ),
                Day.TUESDAY to buildDay(
                    week = WeekCycle.WEEK_1,
                    day = Day.TUESDAY,
                    bDishes = listOf(
                        dish("t1_b1", "Poori with Aloo Curry", DishCategory.NORTH_INDIAN, "Golden puffed wheat pooris served with spiced potato curry", 340, 7, isSpicy = true, tags = listOf("Crowd Favorite", "Festive")),
                        dish("t1_b2", "Black Chana Masala", DishCategory.NORTH_INDIAN, "Desi black chickpeas dry-roasted with onions and ginger", 180, 11, tags = listOf("High Protein")),
                        dish("t1_b3", "Tomato Bath", DishCategory.SOUTH_INDIAN, "Karnataka-style spiced tomato semolina bath", 190, 4, acc = listOf("Peanut Chutney")),
                        dish("t1_b4", "Bread Jam & Milk/Tea", DishCategory.BEVERAGE, "Toast with fruit jam, hot masala tea or fresh milk", 140, 4)
                    ),
                    lDishes = listOf(
                        dish("t1_l1", "Punjabi Rajma Masala", DishCategory.NORTH_INDIAN, "Slow-cooked red kidney beans in rich onion-tomato gravy", 220, 12, tags = listOf("Hostel Legend", "High Protein")),
                        dish("t1_l2", "Vankaya Curry", DishCategory.SOUTH_INDIAN, "Eggplant curry with coastal spices", 140, 3),
                        dish("t1_l3", "Mor Kuzhambu", DishCategory.SOUTH_INDIAN, "Cooling spiced yogurt gravy with coconut and cumin", 110, 4),
                        dish("t1_l4", "Mix Veg & Lemon Rice", DishCategory.STAPLE_CARBS, "Zesty lemon rice with roasted peanuts and curry leaves", 220, 5),
                        dish("t1_l5", "Fruit Raita & Rotis", DishCategory.ACCOMPANIMENT, "Sweet & salty curd with diced apples and pomegranate", 120, 3),
                        dish("t1_l6", "Crispy Fryums", DishCategory.ACCOMPANIMENT, "Crunchy fried crackers", 90, 1)
                    ),
                    sDishes = listOf(
                        dish("t1_s1", "Authentic Mumbai Vada Pav", DishCategory.SNACK, "Spicy batata vada inside pav with red garlic chutney and fried green chili", 280, 6, isSpicy = true, tags = listOf("Top Rated", "Street Food")),
                        dish("t1_s2", "Hot Tea & South Filter Coffee", DishCategory.BEVERAGE, "Strong filter coffee / ginger tea", 60, 1)
                    ),
                    dDishes = listOf(
                        dish("t1_d1", "Mushroom Matar / Methi Malai Matar", DishCategory.NORTH_INDIAN, "Fresh mushrooms and tender peas in rich cashew-cream gravy", 240, 9, tags = listOf("Chef Special")),
                        dish("t1_d2", "Sabut Masoor Dal", DishCategory.NORTH_INDIAN, "Whole brown lentils simmered with garlic tadka", 170, 10),
                        dish("t1_d3", "Beerakaya Pappu & Vada Curry", DishCategory.SOUTH_INDIAN, "Ridge gourd lentil dal with spiced lentil patties in gravy", 180, 8),
                        dish("t1_d4", "Veg Dum Biryani & Plain Rice", DishCategory.STAPLE_CARBS, "Slow-cooked dum biryani with fragrant spices", 240, 6),
                        dish("t1_d5", "Hot Phulkas (Roti)", DishCategory.INDIAN_BREAD, "Soft wheat rotis with ghee", 150, 4),
                        dish("t1_d6", "Besan Burfi", DishCategory.DESSERT, "Traditional gram flour sweet made with pure ghee", 230, 4, isSweet = true)
                    )
                ),
                Day.WEDNESDAY to buildDay(
                    week = WeekCycle.WEEK_1,
                    day = Day.WEDNESDAY,
                    bDishes = listOf(
                        dish("w1_b1", "Toasted Kulcha with Chana/Matar Gravy", DishCategory.NORTH_INDIAN, "Amritsari style kulcha with rich matar gravy", 310, 10, isSpicy = true),
                        dish("w1_b2", "Mix Veg Utthapam", DishCategory.SOUTH_INDIAN, "Thick rice pancake topped with onions, tomatoes and coriander", 180, 5, acc = listOf("Coconut Chutney")),
                        dish("w1_b3", "Vermicelli Upma", DishCategory.NORTH_INDIAN, "Roasted seviyan cooked with mustard seeds and carrots", 160, 4, acc = listOf("Tomato Ketchup")),
                        dish("w1_b4", "Vegetable Dalia", DishCategory.HEALTHY_FIT, "Savory cracked wheat with green peas and beans", 130, 5, tags = listOf("High Fiber")),
                        dish("w1_b5", "Brown Bread, Masala Tea, Coffee", DishCategory.BEVERAGE, "Daily breakfast beverages and breads", 120, 3)
                    ),
                    lDishes = listOf(
                        dish("w1_l1", "Tomato Pappu", DishCategory.SOUTH_INDIAN, "Andhra comfort dal made with ripe tomatoes and red chilies", 160, 8),
                        dish("w1_l2", "Veg 65 / Mirchi Bajji", DishCategory.SOUTH_INDIAN, "Crispy batter-fried spiced vegetables and chili fritters", 210, 4, isSpicy = true, tags = listOf("Crispy", "Popular")),
                        dish("w1_l3", "Bisi Belle Bath", DishCategory.SOUTH_INDIAN, "Karnataka hot lentil rice preparation with tamarind and vegetables", 240, 7),
                        dish("w1_l4", "Yellow Dal Fry & Seasonal Veg", DishCategory.NORTH_INDIAN, "Louki / Tori Lababdar curry with toor dal", 160, 6),
                        dish("w1_l5", "Jeera Onion Pulao & Plain Rice", DishCategory.STAPLE_CARBS, "Cumin and caramelized onion rice", 190, 4),
                        dish("w1_l6", "Lauki Mint Raita & Rotis", DishCategory.ACCOMPANIMENT, "Grated bottle gourd raita with fresh mint", 100, 3)
                    ),
                    sDishes = listOf(
                        dish("w1_s1", "Bombay Grilled Sandwich", DishCategory.SNACK, "Triple layer sandwich with potato, beetroot, cheese and green chutney", 260, 6, tags = listOf("Student Favorite")),
                        dish("w1_s2", "Hot Tea & Chilled Rooh Afza", DishCategory.BEVERAGE, "Refreshing rose cooler / cardamom tea", 80, 0)
                    ),
                    dDishes = listOf(
                        dish("w1_d1", "Aloo Bengan Chokha / Curry", DishCategory.NORTH_INDIAN, "Smoky roasted eggplant and potato mash with mustard oil", 180, 4, tags = listOf("Bihari Special")),
                        dish("w1_d2", "Maah Ki Dal (Urad Dal)", DishCategory.NORTH_INDIAN, "Creamy whole black lentils slow-cooked overnight", 210, 11),
                        dish("w1_d3", "Tamarind Rasam & Potato Peas Poriyal", DishCategory.SOUTH_INDIAN, "Tangy peppery rasam with dry tempered potatoes", 150, 4),
                        dish("w1_d4", "Roti / Litti & Jeera Rice", DishCategory.INDIAN_BREAD, "Traditional whole-wheat flatbreads", 180, 5),
                        dish("w1_d5", "Bengali Spongy Rasgulla", DishCategory.DESSERT, "Juicy cottage cheese dumplings in sugar syrup", 190, 4, isSweet = true, tags = listOf("Sweet Treat"))
                    )
                ),
                Day.THURSDAY to buildDay(
                    week = WeekCycle.WEEK_1,
                    day = Day.THURSDAY,
                    bDishes = listOf(
                        dish("th1_b1", "Plain Prantha with Aloo Bhujia", DishCategory.NORTH_INDIAN, "Flaky parathas with spicy potato bhujia", 260, 6),
                        dish("th1_b2", "Vegetable Macaroni", DishCategory.NORTH_INDIAN, "Desi masala pasta with diced bell peppers and onions", 210, 6, acc = listOf("Tomato Ketchup")),
                        dish("th1_b3", "Minapa Punugulu", DishCategory.SOUTH_INDIAN, "Crispy urad dal fritters from Coastal Andhra", 190, 6, acc = listOf("South Tomato Chutney")),
                        dish("th1_b4", "Bread, Tea, Coffee & Milk", DishCategory.BEVERAGE, "Morning hot drinks", 120, 3)
                    ),
                    lDishes = listOf(
                        dish("th1_l1", "Punjabi Kadhi Pakoda", DishCategory.NORTH_INDIAN, "Gram flour and sour yogurt curry with soft onion pakodas", 230, 9, tags = listOf("Hostel Legend")),
                        dish("th1_l2", "Aloo Matar Gravy", DishCategory.NORTH_INDIAN, "Potatoes and tender green peas in homestyle cumin gravy", 170, 5),
                        dish("th1_l3", "Pachi Pulusu", DishCategory.SOUTH_INDIAN, "Raw tamarind soup with roasted onions and green chilies", 90, 2),
                        dish("th1_l4", "Seasonal Veg Poriyal", DishCategory.SOUTH_INDIAN, "Stir-fried beans and carrots with grated coconut", 120, 3),
                        dish("th1_l5", "Majjiga Pulusu & Steamed Rice", DishCategory.STAPLE_CARBS, "Comforting curd gravy with white rice", 190, 5),
                        dish("th1_l6", "Hot Rotis & Pickled Salad", DishCategory.INDIAN_BREAD, "Whole wheat rotis with vinegar onions", 150, 4)
                    ),
                    sDishes = listOf(
                        dish("th1_s1", "Desi Veg Hakka Noodles", DishCategory.SNACK, "Wok-tossed noodles with shredded cabbage, carrots, and spring onions", 270, 6, isSpicy = true, tags = listOf("Super Popular")),
                        dish("th1_s2", "Hot Tea & Coffee", DishCategory.BEVERAGE, "Chai time beverages", 60, 1)
                    ),
                    dDishes = listOf(
                        dish("th1_d1", "Paneer Do Pyaza", DishCategory.NORTH_INDIAN, "Cottage cheese chunks cooked with double-diced onions and whole spices", 280, 15, tags = listOf("Chef Special", "High Protein")),
                        dish("th1_d2", "Dal Palak", DishCategory.NORTH_INDIAN, "Lentils tempered with farm fresh spinach leaves", 160, 9),
                        dish("th1_d3", "Kandhi Pappu & Meal Maker Curry", DishCategory.SOUTH_INDIAN, "Traditional toor dal and soya nugget curry", 190, 12),
                        dish("th1_d4", "Matar Pulao & Plain Rice", DishCategory.STAPLE_CARBS, "Green pea rice with ghee", 200, 4),
                        dish("th1_d5", "Tawa Rotis & Green Salad", DishCategory.INDIAN_BREAD, "Fresh rotis", 150, 4),
                        dish("th1_d6", "Moong Dal Halwa / Vanilla Ice Cream", DishCategory.DESSERT, "Rich roasted moong dal halwa or chilled ice cream cup", 260, 6, isSweet = true, tags = listOf("Top Rated", "Special Dessert"))
                    )
                ),
                Day.FRIDAY to buildDay(
                    week = WeekCycle.WEEK_1,
                    day = Day.FRIDAY,
                    bDishes = listOf(
                        dish("f1_b1", "Stuffed Mooli / Onion Prantha", DishCategory.NORTH_INDIAN, "Grated radish and onion stuffed paratha", 270, 6, isSpicy = true, acc = listOf("Packed Curd")),
                        dish("f1_b2", "Aloo Bonda", DishCategory.NORTH_INDIAN, "Golden chickpea flour battered potato dumpling", 210, 5, acc = listOf("Tomato Ketchup")),
                        dish("f1_b3", "Vegetable Rawa Upma", DishCategory.SOUTH_INDIAN, "Roasted semolina upma with veggies and curry leaves", 170, 5, acc = listOf("Tomato Gojju")),
                        dish("f1_b4", "Mix Dal Sprouts", DishCategory.HEALTHY_FIT, "Sprouted moong and chana with lemon and chaat masala", 120, 9, tags = listOf("High Protein", "Fitness")),
                        dish("f1_b5", "Brown Bread, Mixed Cut Fruits & Tea", DishCategory.HEALTHY_FIT, "Fresh papaya, melon and banana pieces", 130, 2)
                    ),
                    lDishes = listOf(
                        dish("f1_l1", "Black Chana Masala (North)", DishCategory.NORTH_INDIAN, "Dark chickpeas in thick Punjabi onion gravy", 210, 11),
                        dish("f1_l2", "Mix Veg Kofta Curry", DishCategory.NORTH_INDIAN, "Vegetable dumplings in rich velvety spiced gravy", 240, 6),
                        dish("f1_l3", "South Indian Drumstick Sambhar", DishCategory.SOUTH_INDIAN, "Traditional lentil stew with drumsticks and shallots", 150, 7),
                        dish("f1_l4", "Bagara Baingan", DishCategory.SOUTH_INDIAN, "Hyderabadi spiced eggplants cooked with sesame and peanut paste", 180, 4),
                        dish("f1_l5", "Veg Pulao & Plain Rice", DishCategory.STAPLE_CARBS, "Aromatic rice", 210, 4),
                        dish("f1_l6", "Mix-Veg Raita, Rotis, Imly Chutney", DishCategory.ACCOMPANIMENT, "Chilled cucumber-carrot curd and tamarind chutney", 140, 4)
                    ),
                    sDishes = listOf(
                        dish("f1_s1", "Crispy Bread Pakoda", DishCategory.SNACK, "Stuffed potato sandwich dipped in besan and deep fried golden", 290, 6, isSpicy = true, acc = listOf("Tomato Ketchup")),
                        dish("f1_s2", "Masala Tea & Fresh Aam Panna", DishCategory.BEVERAGE, "Chilled green mango drink with roasted cumin", 70, 0, tags = listOf("Cooling"))
                    ),
                    dDishes = listOf(
                        dish("f1_d1", "Arhar Dal Tadka", DishCategory.NORTH_INDIAN, "Pigeon pea dal tempered with ghee, garlic and dry red chilies", 170, 9),
                        dish("f1_d2", "Mix Veg Curry", DishCategory.NORTH_INDIAN, "Cauliflower, green beans, carrots and peas in tomato gravy", 150, 4),
                        dish("f1_d3", "Tomato Rasam & Tomato Rice", DishCategory.SOUTH_INDIAN, "Peppery clear tomato broth and tempered rice", 180, 4),
                        dish("f1_d4", "Roti & Ajwain Roti", DishCategory.INDIAN_BREAD, "Carom seed scented hot rotis", 150, 4),
                        dish("f1_d5", "Crunchy Fryums", DishCategory.ACCOMPANIMENT, "Papads and fryums", 80, 1),
                        dish("f1_d6", "Traditional Balushahi", DishCategory.DESSERT, "Crisp glazed flaky Indian doughnut sweet", 250, 3, isSweet = true, tags = listOf("Sweet Treat"))
                    )
                ),
                Day.SATURDAY to buildDay(
                    week = WeekCycle.WEEK_1,
                    day = Day.SATURDAY,
                    bDishes = listOf(
                        dish("s1_b1", "Soya Paneer Prantha", DishCategory.NORTH_INDIAN, "Paratha loaded with crumbled paneer and soya keema", 290, 13, isSpicy = true, acc = listOf("Pickle", "Packed Curd"), tags = listOf("High Protein")),
                        dish("s1_b2", "Indori Poha", DishCategory.NORTH_INDIAN, "Steamed flattened rice tempered with mustard, fennel seeds and sev", 190, 5, acc = listOf("Tomato Ketchup")),
                        dish("s1_b3", "Medu Vada with Sambhar", DishCategory.SOUTH_INDIAN, "Crispy fried lentil doughnuts with vegetable sambhar", 220, 8, acc = listOf("Peanut Chutney"), tags = listOf("South Classic")),
                        dish("s1_b4", "Bread Jam, Tea, Milk", DishCategory.BEVERAGE, "Daily beverages", 120, 3)
                    ),
                    lDishes = listOf(
                        dish("s1_l1", "Matar Paneer / Matar Mushroom", DishCategory.NORTH_INDIAN, "Cottage cheese and peas in rich tomato gravy", 260, 12, tags = listOf("Weekend Special")),
                        dish("s1_l2", "Senaga Pappu (Chana Dal)", DishCategory.SOUTH_INDIAN, "Bengal gram lentils tempered with curry leaves", 170, 9),
                        dish("s1_l3", "Paruppu Urundai Kulambu", DishCategory.SOUTH_INDIAN, "Steamed lentil balls simmered in spicy tamarind gravy", 190, 10),
                        dish("s1_l4", "Khuska (Spiced Biryani Rice)", DishCategory.STAPLE_CARBS, "Aromatic ghee rice infused with whole spices", 220, 4),
                        dish("s1_l5", "Dahi Bhalla", DishCategory.ACCOMPANIMENT, "Soft lentil dumplings soaked in sweet yogurt with cumin", 180, 6, tags = listOf("Crowd Favorite")),
                        dish("s1_l6", "Hot Rotis & Green Salad", DishCategory.INDIAN_BREAD, "Whole wheat breads", 150, 4)
                    ),
                    sDishes = listOf(
                        dish("s1_s1", "Hot Crispy Samosa", DishCategory.SNACK, "Flaky pastry stuffed with spicy potato, cashews and green peas", 280, 5, isSpicy = true, acc = listOf("Tomato Ketchup")),
                        dish("s1_s2", "Special Masala Chai & Coffee", DishCategory.BEVERAGE, "Weekend special chai", 70, 1)
                    ),
                    dDishes = listOf(
                        dish("s1_d1", "Rajma Masala (Dinner)", DishCategory.NORTH_INDIAN, "North Indian red kidney beans slow cooked with spices", 210, 11),
                        dish("s1_d2", "Aloo Shimla Mirch", DishCategory.NORTH_INDIAN, "Potatoes and bell peppers dry-tossed with amchur", 140, 3),
                        dish("s1_d3", "Vengaya Sambhar (Shallots)", DishCategory.SOUTH_INDIAN, "Rich Madras style sambhar with pearl onions", 140, 6),
                        dish("s1_d4", "Soya & Matar Dum Biryani", DishCategory.STAPLE_CARBS, "Fragrant spiced rice with soya nuggets", 240, 8),
                        dish("s1_d5", "Tawa Rotis & Green Salad", DishCategory.INDIAN_BREAD, "Fresh rotis", 150, 4),
                        dish("s1_d6", "Rich Rice Kheer", DishCategory.DESSERT, "Slow-reduced milk pudding with basmati rice, raisins and saffron", 230, 6, isSweet = true, tags = listOf("Sweet Treat"))
                    )
                ),
                Day.SUNDAY to buildDay(
                    week = WeekCycle.WEEK_1,
                    day = Day.SUNDAY,
                    bDishes = listOf(
                        dish("su1_b1", "Stuffed Mix Prantha", DishCategory.NORTH_INDIAN, "Multi-veggie stuffed parathas with cauliflower, paneer and potato", 300, 8, isSpicy = true, acc = listOf("Packed Curd", "Butter Sachet"), tags = listOf("Sunday Special")),
                        dish("su1_b2", "Cold Sandwich", DishCategory.NORTH_INDIAN, "Chilled cucumber, tomato and mint mayonnaise sandwich", 170, 4, acc = listOf("Tomato Ketchup")),
                        dish("su1_b3", "Mysore Bonda", DishCategory.SOUTH_INDIAN, "Deep fried crispy flour and curd dumplings", 210, 5, acc = listOf("South Tomato Chutney")),
                        dish("su1_b4", "Bread Jam, Tea, Coffee & Milk", DishCategory.BEVERAGE, "Sunday breakfast hot beverages", 120, 3)
                    ),
                    lDishes = listOf(
                        dish("su1_l1", "Pindi Chhole with Bhatura", DishCategory.NORTH_INDIAN, "Dark dry-roasted rawalpindi chickpeas served with fluffy bhaturas", 380, 14, isSpicy = true, tags = listOf("Top Rated", "Sunday Feast", "Crowd Favorite")),
                        dish("su1_l2", "Aloo Pyaz Masaledar", DishCategory.NORTH_INDIAN, "Homestyle spiced potato and onion curry", 160, 3),
                        dish("su1_l3", "Kara Kuzhambu & Cabbage Poriyal", DishCategory.SOUTH_INDIAN, "Spicy garlic tamarind curry with sautéed cabbage", 140, 4),
                        dish("su1_l4", "Puliyodharai (Tamarind Rice)", DishCategory.STAPLE_CARBS, "Temple style tangy tamarind rice with peanuts", 220, 5),
                        dish("su1_l5", "Boondi Raita & Pickled Salad", DishCategory.ACCOMPANIMENT, "Crispy gram flour pearls in spiced whipped curd", 110, 3),
                        dish("su1_l6", "Crispy Fryums & Steamed Rice", DishCategory.ACCOMPANIMENT, "Accompaniments", 120, 2)
                    ),
                    sDishes = listOf(
                        dish("su1_s1", "Kulcha with Nutri Gravy", DishCategory.SNACK, "Soft kulcha bread with spicy soya chunk gravy", 270, 9, isSpicy = true),
                        dish("su1_s2", "Evening Tea & Filter Coffee", DishCategory.BEVERAGE, "Evening tea break", 60, 1)
                    ),
                    dDishes = listOf(
                        dish("su1_d1", "Moong Chhilka Dal", DishCategory.NORTH_INDIAN, "Split green gram dal with roasted garlic tadka", 160, 9),
                        dish("su1_d2", "Matar Nutri Curry", DishCategory.NORTH_INDIAN, "Green peas and soya chunks in onion gravy", 190, 13),
                        dish("su1_d3", "Mysore Sambhar & Plain Rice", DishCategory.SOUTH_INDIAN, "Sambhar with roasted spices and coconut", 160, 7),
                        dish("su1_d4", "Bhuna Onion Pulao & Rotis", DishCategory.STAPLE_CARBS, "Caramelized onion pulao and wheat rotis", 210, 5),
                        dish("su1_d5", "Fryums & Green Salad", DishCategory.ACCOMPANIMENT, "Dinner salad and papad", 70, 1),
                        dish("su1_d6", "Warm Gulab Jamun (2 pcs)", DishCategory.DESSERT, "Deep fried mawa dumplings soaked in rose sugar syrup", 280, 4, isSweet = true, tags = listOf("Top Rated", "Sunday Special"))
                    )
                )
            ),
            WeekCycle.WEEK_2 to mapOf(
                Day.MONDAY to buildDay(
                    week = WeekCycle.WEEK_2,
                    day = Day.MONDAY,
                    bDishes = listOf(
                        dish("m2_b1", "Stuffed Aloo / Mooli Methi Prantha", DishCategory.NORTH_INDIAN, "Paratha filled with spiced potato, radish and fresh fenugreek", 280, 7, isSpicy = true, acc = listOf("Packed Curd")),
                        dish("m2_b2", "Vermicelli Upma", DishCategory.NORTH_INDIAN, "Seviyan upma with mustard and curry leaves", 160, 4, acc = listOf("Tomato Ketchup")),
                        dish("m2_b3", "Minapa Punugulu", DishCategory.SOUTH_INDIAN, "Crisp golden urad dal bites", 190, 6, acc = listOf("South Tomato Chutney")),
                        dish("m2_b4", "Moong Sprouts", DishCategory.HEALTHY_FIT, "Fresh sprouted green gram with chaat masala", 110, 8, tags = listOf("High Protein", "Fitness")),
                        dish("m2_b5", "White Bread, Jam, Banana, Tea & Coffee", DishCategory.BEVERAGE, "Breakfast spread with fresh banana", 140, 3)
                    ),
                    lDishes = listOf(
                        dish("m2_l1", "Dal Makhni", DishCategory.NORTH_INDIAN, "Creamy whole black lentils and kidney beans slow cooked with butter", 260, 12, tags = listOf("Top Rated", "Rich")),
                        dish("m2_l2", "Bhindi Do Pyaza (Seasonal Veg)", DishCategory.NORTH_INDIAN, "Okra with double sautéed onions", 140, 3),
                        dish("m2_l3", "Chamagadda Pulusu", DishCategory.SOUTH_INDIAN, "Taro root (arbi) cooked in sweet and sour tamarind sauce", 150, 3),
                        dish("m2_l4", "Vegetable Sagu", DishCategory.SOUTH_INDIAN, "Mixed vegetables in spiced coconut-poppy seed gravy", 170, 5),
                        dish("m2_l5", "Curd Rice & Plain Rice", DishCategory.STAPLE_CARBS, "Cooling temple style curd rice with mustard tempering", 190, 5, tags = listOf("Cooling")),
                        dish("m2_l6", "Cucumber / Ghiya Raita & Rotis", DishCategory.ACCOMPANIMENT, "Refreshing cucumber raita and phulkas", 120, 3)
                    ),
                    sDishes = listOf(
                        dish("m2_s1", "Crispy Veg Bajji", DishCategory.SNACK, "Potato and onion fritters in crispy besan batter", 250, 5, isSpicy = true, acc = listOf("Green Chutney")),
                        dish("m2_s2", "Masala Chai & Coffee", DishCategory.BEVERAGE, "Afternoon refreshments", 60, 1)
                    ),
                    dDishes = listOf(
                        dish("m2_d1", "Aloo Gadda Vepudu", DishCategory.SOUTH_INDIAN, "Andhra crispy spiced potato fry with garlic", 170, 3, tags = listOf("Crispy")),
                        dish("m2_d2", "Tomato Pappu & Chitranna Rice", DishCategory.SOUTH_INDIAN, "Tomato dal paired with lemon turmeric rice", 210, 7),
                        dish("m2_d3", "Yellow Moong Dal", DishCategory.NORTH_INDIAN, "Light yellow dal with hing and jeera tadka", 150, 8),
                        dish("m2_d4", "Aloo Parwal / Shimla Mirch", DishCategory.NORTH_INDIAN, "Stir-fried pointed gourd and potato", 130, 3),
                        dish("m2_d5", "Hot Rotis & Green Salad", DishCategory.INDIAN_BREAD, "Whole wheat rotis", 150, 4),
                        dish("m2_d6", "Coconut Laddu", DishCategory.DESSERT, "Grated coconut sweet made with condensed milk and cardamom", 210, 3, isSweet = true)
                    )
                ),
                Day.TUESDAY to buildDay(
                    week = WeekCycle.WEEK_2,
                    day = Day.TUESDAY,
                    bDishes = listOf(
                        dish("t2_b1", "Plain Prantha with Hing Jeera Aloo", DishCategory.NORTH_INDIAN, "Crispy parathas with cumin asafoetida dry potatoes", 260, 6),
                        dish("t2_b2", "Sweet Dalia", DishCategory.HEALTHY_FIT, "Broken wheat porridge with jaggery and milk", 160, 6, tags = listOf("High Fiber")),
                        dish("t2_b3", "Masala Vegetable Idli", DishCategory.SOUTH_INDIAN, "Tempered semolina idli loaded with grated carrots and mustard", 170, 5, acc = listOf("Coconut Chutney")),
                        dish("t2_b4", "Brown Bread, Masala Tea, Coffee", DishCategory.BEVERAGE, "Hot tea, coffee and toast", 120, 3)
                    ),
                    lDishes = listOf(
                        dish("t2_l1", "Lobia Dal (Black Eyed Peas)", DishCategory.NORTH_INDIAN, "Tender black eyed peas simmered in onion-tomato gravy", 190, 11, tags = listOf("High Protein")),
                        dish("t2_l2", "Mix Veg Curry", DishCategory.NORTH_INDIAN, "Assorted vegetable melange in mild gravy", 150, 4),
                        dish("t2_l3", "Drumstick Sambhar", DishCategory.SOUTH_INDIAN, "Rich lentil broth with fresh drumstick pods", 140, 6),
                        dish("t2_l4", "Potato 65 & Coconut Rice", DishCategory.SOUTH_INDIAN, "Spicy crisp potato cubes with aromatic coconut rice", 240, 5, isSpicy = true),
                        dish("t2_l5", "Mix-Veg Raita, Rotis & Green Salad", DishCategory.ACCOMPANIMENT, "Daily fresh sides and rotis", 140, 4)
                    ),
                    sDishes = listOf(
                        dish("t2_s1", "Chaat Special Bhel Poori", DishCategory.SNACK, "Puffed rice tossed with potatoes, sev, onions, tangy imly chutney", 210, 4, isSpicy = true, acc = listOf("Imly Chutney"), tags = listOf("Top Rated")),
                        dish("t2_s2", "Masala Tea & Lemon Water", DishCategory.BEVERAGE, "Refreshing tea and nimbu pani", 50, 0)
                    ),
                    dDishes = listOf(
                        dish("t2_d1", "Paneer Butter Masala", DishCategory.NORTH_INDIAN, "Tender paneer cubes in creamy buttery tomato-cashew makhani gravy", 290, 14, tags = listOf("Top Rated", "Chef Special")),
                        dish("t2_d2", "Maah Chana Dal", DishCategory.NORTH_INDIAN, "Traditional Punjabi blend of black gram and split chickpea dal", 180, 10),
                        dish("t2_d3", "Hyderabadi Veg Biryani", DishCategory.STAPLE_CARBS, "Fragrant basmati rice dum-cooked with saffron, mint and fried onions", 250, 7),
                        dish("t2_d4", "Beerakaya Pappu & Vegetable Kurma", DishCategory.SOUTH_INDIAN, "Ridge gourd dal with southern coconut vegetable kurma", 170, 6),
                        dish("t2_d5", "Roti & Spinach Roti (Palak Roti)", DishCategory.INDIAN_BREAD, "Nutritious spinach-infused rotis", 160, 5),
                        dish("t2_d6", "Warm Gulab Jamun", DishCategory.DESSERT, "Sweet mawa dumplings", 250, 4, isSweet = true)
                    )
                ),
                Day.WEDNESDAY to buildDay(
                    week = WeekCycle.WEEK_2,
                    day = Day.WEDNESDAY,
                    bDishes = listOf(
                        dish("w2_b1", "Poori with Aloo Chana Curry", DishCategory.NORTH_INDIAN, "Crispy pooris with spiced potato and chickpea curry", 350, 8, isSpicy = true, tags = listOf("Crowd Favorite")),
                        dish("w2_b2", "Cold Sandwich", DishCategory.NORTH_INDIAN, "Cucumber tomato sandwich with pickled onions", 170, 4, acc = listOf("Pickled Onion")),
                        dish("w2_b3", "Vegetable Rawa Upma", DishCategory.SOUTH_INDIAN, "Semolina upma with green peas and mustard", 160, 4, acc = listOf("Tomato Chutney")),
                        dish("w2_b4", "Soyaseed Sprouts", DishCategory.HEALTHY_FIT, "High-protein sprouted soybeans with herbs", 130, 11, tags = listOf("High Protein")),
                        dish("w2_b5", "White Bread, Tea & Coffee", DishCategory.BEVERAGE, "Breakfast drinks", 120, 3)
                    ),
                    lDishes = listOf(
                        dish("w2_l1", "Sabut Masoor Dal", DishCategory.NORTH_INDIAN, "Whole brown lentils with tomato tadka", 180, 10),
                        dish("w2_l2", "Nutri Keema Matar (Seasonal Veg)", DishCategory.NORTH_INDIAN, "Granulated soya keema cooked with green peas and Punjabi spices", 210, 15, tags = listOf("High Protein")),
                        dish("w2_l3", "Mushroom Chettinad Curry", DishCategory.SOUTH_INDIAN, "Spicy Chettinad style mushroom curry with roasted coconut and black pepper", 180, 6, isSpicy = true, tags = listOf("Spicy Delight")),
                        dish("w2_l4", "Tamarind Rasam & Pudina Rice", DishCategory.SOUTH_INDIAN, "Cooling fresh mint rice and pepper rasam", 210, 5),
                        dish("w2_l5", "Boondi Raita, Rotis & Fryums", DishCategory.ACCOMPANIMENT, "Sides and breads", 140, 4)
                    ),
                    sDishes = listOf(
                        dish("w2_s1", "Street-Style Pav Bhaji", DishCategory.SNACK, "Butter-toasted pav with spicy mashed vegetable bhaji, lemon and onions", 320, 8, isSpicy = true, tags = listOf("Hostel Legend", "Super Popular")),
                        dish("w2_s2", "Hot Tea & Coffee", DishCategory.BEVERAGE, "Hot tea & coffee", 60, 1)
                    ),
                    dDishes = listOf(
                        dish("w2_d1", "Rajma Rasila", DishCategory.NORTH_INDIAN, "Kidney beans in slow-simmered rich onion gravy", 220, 11),
                        dish("w2_d2", "Aloo Matar Dry", DishCategory.NORTH_INDIAN, "Stir-fried spiced potatoes and green peas", 160, 4),
                        dish("w2_d3", "Pasi Paruppu Sambar & Donda Kaya Fry", DishCategory.SOUTH_INDIAN, "Moong dal sambhar with crispy fried ivy gourd", 160, 7),
                        dish("w2_d4", "Puliyodharai & Veg Pulao", DishCategory.STAPLE_CARBS, "Tamarind rice and vegetable pulao", 220, 5),
                        dish("w2_d5", "Tawa Rotis & Green Salad", DishCategory.INDIAN_BREAD, "Whole wheat flatbreads", 150, 4),
                        dish("w2_d6", "Besan Barfi", DishCategory.DESSERT, "Rich roasted gram flour fudge", 220, 4, isSweet = true)
                    )
                ),
                Day.THURSDAY to buildDay(
                    week = WeekCycle.WEEK_2,
                    day = Day.THURSDAY,
                    bDishes = listOf(
                        dish("th2_b1", "Missa Prantha", DishCategory.NORTH_INDIAN, "Spiced gram flour and whole-wheat paratha with ajwain and kasoori methi", 270, 8, isSpicy = true, acc = listOf("Pickle")),
                        dish("th2_b2", "Vegetable Macaroni", DishCategory.NORTH_INDIAN, "Indian style pasta with vegetables", 210, 6, acc = listOf("Tomato Ketchup")),
                        dish("th2_b3", "Idli with Sambhar", DishCategory.SOUTH_INDIAN, "Steamed soft idlis with lentil sambhar", 160, 6, acc = listOf("Coconut Chutney")),
                        dish("th2_b4", "Brown Bread, Masala Tea & Plain Milk", DishCategory.BEVERAGE, "Breakfast drinks", 120, 3)
                    ),
                    lDishes = listOf(
                        dish("th2_l1", "Punjabi Kadhi Pakoda", DishCategory.NORTH_INDIAN, "Tangy kadhi with crispy onion dumplings", 230, 9),
                        dish("th2_l2", "Dum Aloo Masala", DishCategory.NORTH_INDIAN, "Baby potatoes simmered in Kashmiri spiced yogurt gravy", 190, 4),
                        dish("th2_l3", "Pappu Charu", DishCategory.SOUTH_INDIAN, "Traditional Andhra style fragrant lentil soup with shallots", 130, 5),
                        dish("th2_l4", "Soya Biryani & Steamed Rice", DishCategory.STAPLE_CARBS, "Soya nugget biryani and plain white rice", 230, 9),
                        dish("th2_l5", "Majjiga Pulusu & Green Salad", DishCategory.ACCOMPANIMENT, "Buttermilk stew and salad", 100, 3),
                        dish("th2_l6", "Hot Rotis", DishCategory.INDIAN_BREAD, "Whole wheat rotis", 150, 4)
                    ),
                    sDishes = listOf(
                        dish("th2_s1", "Khasta Kachori with Aloo Sabji", DishCategory.SNACK, "Flaky crispy kachori filled with spiced lentils served with tangy potato gravy", 310, 7, isSpicy = true, tags = listOf("Top Rated")),
                        dish("th2_s2", "Hot Tea & Rooh Afza", DishCategory.BEVERAGE, "Cardamom tea and chilled rose drink", 70, 0)
                    ),
                    dDishes = listOf(
                        dish("th2_d1", "Veg Manchurian & Fried Rice / Noodles", DishCategory.NORTH_INDIAN, "Indo-Chinese vegetable dumplings in dark soy gravy with wok fried rice", 310, 8, isSpicy = true, tags = listOf("Top Rated", "Student Favorite")),
                        dish("th2_d2", "White Chana Masala", DishCategory.NORTH_INDIAN, "Spiced kabuli chana in aromatic gravy", 210, 11),
                        dish("th2_d3", "Senaga Pappu & Kerala Avial", DishCategory.SOUTH_INDIAN, "Bengal gram dal and traditional mixed vegetable coconut stew", 180, 7),
                        dish("th2_d4", "Tawa Rotis & Green Salad", DishCategory.INDIAN_BREAD, "Whole wheat rotis", 150, 4),
                        dish("th2_d5", "Boondi Laddu", DishCategory.DESSERT, "Sweet golden gram flour pearls with cashews and cardamom", 240, 4, isSweet = true)
                    )
                ),
                Day.FRIDAY to buildDay(
                    week = WeekCycle.WEEK_2,
                    day = Day.FRIDAY,
                    bDishes = listOf(
                        dish("f2_b1", "Plain Prantha with Soya Paneer Bhurji", DishCategory.NORTH_INDIAN, "Scrambled paneer and soya with green chillies and paratha", 300, 15, isSpicy = true, tags = listOf("High Protein")),
                        dish("f2_b2", "Aloo Bonda", DishCategory.NORTH_INDIAN, "Potato stuffed golden batter fritter", 200, 4, acc = listOf("Coconut Chutney")),
                        dish("f2_b3", "Vermicelli Upma", DishCategory.SOUTH_INDIAN, "Upma with roasted veggies", 160, 4, acc = listOf("Tomato Ketchup")),
                        dish("f2_b4", "Mixed Cut Fruits & Hot Beverages", DishCategory.HEALTHY_FIT, "Fresh fruit platter with milk, tea, coffee", 120, 2, tags = listOf("Fruit Platter"))
                    ),
                    lDishes = listOf(
                        dish("f2_l1", "Dal Palak", DishCategory.NORTH_INDIAN, "Lentils simmered with fresh chopped spinach", 160, 9),
                        dish("f2_l2", "Soya Chaap Masala", DishCategory.NORTH_INDIAN, "Tender soya chaap chunks cooked in dhaba-style rich onion gravy", 250, 16, tags = listOf("High Protein", "Dhaba Style")),
                        dish("f2_l3", "Mysore Sambhar & Plain Rice", DishCategory.SOUTH_INDIAN, "Aromatic Mysore style sambhar with vegetables", 150, 6),
                        dish("f2_l4", "Veg 65 / Cabbage 65", DishCategory.SOUTH_INDIAN, "Crispy seasoned vegetable fritters", 200, 4, isSpicy = true),
                        dish("f2_l5", "Jeera Rice & Plain Curd", DishCategory.STAPLE_CARBS, "Cumin rice with chilled curd", 190, 5),
                        dish("f2_l6", "Hot Rotis & Fryums", DishCategory.INDIAN_BREAD, "Phulkas and crackers", 150, 4)
                    ),
                    sDishes = listOf(
                        dish("f2_s1", "Kutchi Dabeli", DishCategory.SNACK, "Sweet and spicy potato mash inside bun topped with masala peanuts, sev, pomegranate", 270, 6, isSpicy = true, acc = listOf("Imly Chutney"), tags = listOf("Popular")),
                        dish("f2_s2", "Masala Chai & Coffee", DishCategory.BEVERAGE, "Evening tea", 60, 1)
                    ),
                    dDishes = listOf(
                        dish("f2_d1", "Dal Makhni (Dinner)", DishCategory.NORTH_INDIAN, "Slow cooked black lentils with cream and butter", 250, 11),
                        dish("f2_d2", "Bhindi Masala / Palak Corn", DishCategory.NORTH_INDIAN, "Crisp spiced okra or sweet corn in spinach gravy", 170, 5),
                        dish("f2_d3", "Kerala Urulai Roast & Meal Maker Curry", DishCategory.SOUTH_INDIAN, "Spiced roasted potatoes with soya nugget curry", 190, 9),
                        dish("f2_d4", "Vegetable Khichdi & Plain Rice", DishCategory.STAPLE_CARBS, "Comforting Moong dal and rice khichdi with ghee", 210, 7),
                        dish("f2_d5", "Roti & Ajwain Roti", DishCategory.INDIAN_BREAD, "Fresh rotis", 150, 4),
                        dish("f2_d6", "Gajar Ka Halwa / Ice Cream", DishCategory.DESSERT, "Winter red carrot halwa cooked in pure mawa or ice cream scoop", 270, 5, isSweet = true, tags = listOf("Top Rated", "Special Dessert"))
                    )
                ),
                Day.SATURDAY to buildDay(
                    week = WeekCycle.WEEK_2,
                    day = Day.SATURDAY,
                    bDishes = listOf(
                        dish("s2_b1", "Stuffed Gobhi / Onion Prantha", DishCategory.NORTH_INDIAN, "Cauliflower and onion spiced paratha", 270, 6, isSpicy = true, acc = listOf("Packed Curd")),
                        dish("s2_b2", "Indori Poha", DishCategory.NORTH_INDIAN, "Turmeric flattened rice with roasted peanuts and sev", 190, 5, acc = listOf("Tomato Ketchup")),
                        dish("s2_b3", "Medu Vada with Sambhar", DishCategory.SOUTH_INDIAN, "Crispy savory lentil donuts with sambhar", 220, 8, acc = listOf("Peanut Chutney")),
                        dish("s2_b4", "Mix Dal Sprouts", DishCategory.HEALTHY_FIT, "Nutrient-packed mixed dal sprouts", 110, 9, tags = listOf("High Protein")),
                        dish("s2_b5", "Brown Bread, Masala Tea & Plain Milk", DishCategory.BEVERAGE, "Breakfast drinks", 120, 3)
                    ),
                    lDishes = listOf(
                        dish("s2_l1", "Punjabi Kadai Paneer", DishCategory.NORTH_INDIAN, "Paneer cubes and bell peppers tossed with freshly ground coriander and red chilies", 280, 14, tags = listOf("Top Rated", "High Protein")),
                        dish("s2_l2", "Rajma Masala", DishCategory.NORTH_INDIAN, "Homestyle red kidney bean curry", 210, 11),
                        dish("s2_l3", "Cabbage Pappu & Aloo Gadda Vepudu", DishCategory.SOUTH_INDIAN, "Cabbage dal with crisp spiced potato stir-fry", 170, 7),
                        dish("s2_l4", "Andhra Veg Biryani", DishCategory.STAPLE_CARBS, "Spicy Andhra style vegetable biryani with aromatic herbs", 240, 6),
                        dish("s2_l5", "Dahi Bhalla & Imly Chutney", DishCategory.ACCOMPANIMENT, "Lentil dumplings soaked in creamy sweet yogurt", 180, 6),
                        dish("s2_l6", "Hot Rotis & Green Salad", DishCategory.INDIAN_BREAD, "Whole wheat rotis", 150, 4)
                    ),
                    sDishes = listOf(
                        dish("s2_s1", "Desi Veg Hakka Noodles", DishCategory.SNACK, "Wok tossed noodles with vegetables and chili garlic sauce", 270, 6, isSpicy = true),
                        dish("s2_s2", "Hot Tea & Refreshing Tang", DishCategory.BEVERAGE, "Tea and chilled orange drink", 70, 0)
                    ),
                    dDishes = listOf(
                        dish("s2_d1", "Panchratani Dal (5-Lentil Blend)", DishCategory.NORTH_INDIAN, "Nutritious blend of five lentils with ghee tadka", 180, 11),
                        dish("s2_d2", "Mix Veg Curry", DishCategory.NORTH_INDIAN, "Seasonal mixed vegetables in homestyle curry", 150, 4),
                        dish("s2_d3", "Pepper Rasam & Bisi Belle Bath", DishCategory.SOUTH_INDIAN, "Invigorating black pepper rasam and hot bisi belle bath", 210, 6),
                        dish("s2_d4", "Tawa Rotis, Plain Rice & Fryums", DishCategory.INDIAN_BREAD, "Dinner staple carbs and rotis", 180, 5),
                        dish("s2_d5", "Chilled Fruit Custard", DishCategory.DESSERT, "Vanilla custard cream loaded with fresh apples, pomegranate and grapes", 210, 4, isSweet = true, tags = listOf("Chilled Sweet"))
                    )
                ),
                Day.SUNDAY to buildDay(
                    week = WeekCycle.WEEK_2,
                    day = Day.SUNDAY,
                    bDishes = listOf(
                        dish("su2_b1", "Stuffed Mix Prantha", DishCategory.NORTH_INDIAN, "Mixed spiced vegetable parathas with melted butter", 290, 8, isSpicy = true, acc = listOf("Pickle", "One Sachet Butter")),
                        dish("su2_b2", "Hot Pongal with Vegetable Sambhar", DishCategory.SOUTH_INDIAN, "Creamy rice and moong dal porridge tempered with black pepper, cumin and cashews in ghee", 220, 7, tags = listOf("Top Rated", "South Special")),
                        dish("su2_b3", "Mangalore Bajji", DishCategory.SOUTH_INDIAN, "Puffy fried snack with ginger, coconut and green chilies", 210, 5, acc = listOf("Coriander Coconut Chutney")),
                        dish("su2_b4", "Brown Bread, Masala Tea & Filter Coffee", DishCategory.BEVERAGE, "Sunday morning breakfast", 120, 3)
                    ),
                    lDishes = listOf(
                        dish("su2_l1", "Pindi Chhole with Bhatura", DishCategory.NORTH_INDIAN, "Rich Amritsari dark chickpeas served with hot fluffy bhaturas", 380, 14, isSpicy = true, tags = listOf("Top Rated", "Sunday Special")),
                        dish("su2_l2", "Khatta Meetha Petha (Pumpkin)", DishCategory.NORTH_INDIAN, "Sweet and tangy pumpkin curry with fenugreek and amchur", 140, 2),
                        dish("su2_l3", "Gutti Vankaya (Stuffed Brinjal)", DishCategory.SOUTH_INDIAN, "Baby eggplants stuffed with roasted peanuts, sesame and coconut masala", 200, 5, isSpicy = true),
                        dish("su2_l4", "Garlic Pepper Rasam & Tomato Rice", DishCategory.SOUTH_INDIAN, "Spicy garlic rasam and tempered tomato basmati rice", 190, 5),
                        dish("su2_l5", "Jeera Rice & Plain Curd", DishCategory.STAPLE_CARBS, "Cumin rice with chilled plain curd", 190, 5),
                        dish("su2_l6", "Pickled Onion & Rotis", DishCategory.ACCOMPANIMENT, "Sides and breads", 140, 4)
                    ),
                    sDishes = listOf(
                        dish("su2_s1", "Veg Coleslaw Sandwich", DishCategory.SNACK, "Fresh shredded cabbage, carrots in creamy mayonnaise dressing", 220, 5, acc = listOf("Green Chutney")),
                        dish("su2_s2", "Hot Tea & Mango Tang", DishCategory.BEVERAGE, "Evening beverages", 60, 0)
                    ),
                    dDishes = listOf(
                        dish("su2_d1", "Nutri Chilly (Chilli Soya)", DishCategory.NORTH_INDIAN, "Crispy coated soya chunks tossed with capsicum, onions and tangy chilli sauce", 240, 14, isSpicy = true, tags = listOf("Student Favorite")),
                        dish("su2_d2", "Hari Moong Dal", DishCategory.NORTH_INDIAN, "Whole green moong dal with jeera garlic tempering", 160, 9),
                        dish("su2_d3", "Thakkali Sambhar (Tomato Sambhar)", DishCategory.SOUTH_INDIAN, "Tangy tomato and lentil sambhar", 140, 6),
                        dish("su2_d4", "Veg Pulao & Plain Rice", DishCategory.STAPLE_CARBS, "Fragrant pulao", 200, 4),
                        dish("su2_d5", "Hot Rotis & Fryums", DishCategory.INDIAN_BREAD, "Dinner phulkas and fryums", 150, 4),
                        dish("su2_d6", "Suji Halwa (Semolina Halwa)", DishCategory.DESSERT, "Rich semolina roasted in desi ghee with saffron and cashews", 250, 4, isSweet = true, tags = listOf("Sweet Treat"))
                    )
                )
            )
        )
    }

    private fun dish(
        id: String,
        name: String,
        category: DishCategory,
        description: String,
        calories: Int,
        protein: Int,
        isSpicy: Boolean = false,
        isSweet: Boolean = false,
        acc: List<String> = emptyList(),
        tags: List<String> = emptyList()
    ): DishItem {
        val crowdFav = tags.contains("Top Rated") || tags.contains("Hostel Legend") || tags.contains("Sunday Feast") || tags.contains("Crowd Favorite")
        val ratingInfo = ratingsMap.getOrDefault(id, Pair(if (crowdFav) 4.8f else 4.4f, if (crowdFav) 124 else 36))
        return DishItem(
            id = id,
            name = name,
            category = category,
            subcategory = category.label,
            description = description,
            caloriesKcal = calories,
            proteinGrams = protein,
            isSpicy = isSpicy,
            isSweet = isSweet,
            accompaniments = acc,
            tags = tags,
            rating = ratingInfo.first,
            reviewCount = ratingInfo.second,
            isCrowdFavorite = crowdFav
        )
    }

    private fun buildDay(
        week: WeekCycle,
        day: Day,
        bDishes: List<DishItem>,
        lDishes: List<DishItem>,
        sDishes: List<DishItem>,
        dDishes: List<DishItem>
    ): DayMenu {
        val isSunday = day == Day.SUNDAY
        val meals = mapOf(
            MealType.BREAKFAST to MealMenu(
                mealType = MealType.BREAKFAST,
                timings = if (isSunday) "08:00 AM - 10:00 AM" else "07:30 AM - 09:30 AM",
                highlights = "${bDishes.firstOrNull()?.name ?: "Hot Breakfast"}, ${bDishes.getOrNull(2)?.name ?: "Beverages"}",
                dishes = bDishes
            ),
            MealType.LUNCH to MealMenu(
                mealType = MealType.LUNCH,
                timings = if (isSunday) "12:30 PM - 03:00 PM" else "11:30 AM - 03:00 PM",
                highlights = "${lDishes.firstOrNull()?.name ?: "Special Lunch"}, ${lDishes.getOrNull(2)?.name ?: "Dal & Rice"}",
                dishes = lDishes
            ),
            MealType.SNACKS to MealMenu(
                mealType = MealType.SNACKS,
                timings = "05:00 PM - 06:30 PM",
                highlights = sDishes.firstOrNull()?.name ?: "Evening Tea & Snacks",
                dishes = sDishes
            ),
            MealType.DINNER to MealMenu(
                mealType = MealType.DINNER,
                timings = "07:30 PM - 09:30 PM",
                highlights = "${dDishes.firstOrNull()?.name ?: "Dinner"}, ${dDishes.lastOrNull { it.isSweet }?.name ?: "Dessert"}",
                dishes = dDishes
            )
        )
        return DayMenu(day = day, week = week, meals = meals)
    }

    private fun createDefaultDayMenu(week: WeekCycle, day: Day): DayMenu {
        return buildDay(
            week = week,
            day = day,
            bDishes = listOf(dish("def_b", "Mix Paratha", DishCategory.NORTH_INDIAN, "Hot parathas", 250, 6)),
            lDishes = listOf(dish("def_l", "Dal Tadka & Rice", DishCategory.NORTH_INDIAN, "Yellow dal and rice", 200, 8)),
            sDishes = listOf(dish("def_s", "Chai & Samosa", DishCategory.SNACK, "Tea break", 220, 4)),
            dDishes = listOf(dish("def_d", "Paneer & Roti", DishCategory.NORTH_INDIAN, "Paneer dish and roti", 240, 10))
        )
    }
}
