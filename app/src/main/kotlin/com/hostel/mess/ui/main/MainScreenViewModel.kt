package com.hostel.mess.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hostel.mess.data.HostelMessRepository
import com.hostel.mess.data.MessRepository
import com.hostel.mess.data.model.CrowdDensity
import com.hostel.mess.data.model.Day
import com.hostel.mess.data.model.DayMenu
import com.hostel.mess.data.model.DishCategory
import com.hostel.mess.data.model.DishItem
import com.hostel.mess.data.model.MealType
import com.hostel.mess.data.model.SpecialService
import com.hostel.mess.data.model.WeekCycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

enum class MainAppTab(val title: String) {
    TODAY_MENU("Today's Food"),
    SPECIAL_SERVICES("Special Care"),
    CROWD_METER("Crowd Status"),
    MY_FAVORITES("My Favorites")
}

data class MainUiState(
    val selectedWeek: WeekCycle = WeekCycle.WEEK_1,
    val selectedDay: Day = Day.SUNDAY,
    val todayDay: Day = Day.SUNDAY,
    val selectedMealType: MealType = MealType.LUNCH,
    val currentLiveMeal: MealType = MealType.LUNCH,
    val liveStatusText: String = "Lunch service active now (ends at 3:00 PM)",
    val crowdStatus: CrowdDensity = CrowdDensity.MODERATE,
    val activeTab: MainAppTab = MainAppTab.TODAY_MENU,
    val currentDayMenu: DayMenu? = null,
    val filteredDishes: List<DishItem> = emptyList(),
    val selectedCategoryFilter: DishCategory? = null,
    val selectedDishForDetails: DishItem? = null,
    val specialServices: List<SpecialService> = emptyList(),
    val seasonalVegetables: Map<String, List<String>> = emptyMap(),
    val searchQuery: String = "",
    val favoriteDishIds: Set<String> = emptySet(),
    val isLoading: Boolean = false
)

class MainScreenViewModel(
    private val repository: MessRepository = HostelMessRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun createInitialState(): MainUiState {
        val today = LocalDate.now().dayOfWeek
        val dayEnum = when (today) {
            java.time.DayOfWeek.MONDAY -> Day.MONDAY
            java.time.DayOfWeek.TUESDAY -> Day.TUESDAY
            java.time.DayOfWeek.WEDNESDAY -> Day.WEDNESDAY
            java.time.DayOfWeek.THURSDAY -> Day.THURSDAY
            java.time.DayOfWeek.FRIDAY -> Day.FRIDAY
            java.time.DayOfWeek.SATURDAY -> Day.SATURDAY
            java.time.DayOfWeek.SUNDAY -> Day.SUNDAY
        }
        val (activeMeal, statusText) = repository.getCurrentActiveMeal()
        val crowd = repository.getCrowdStatus()

        return MainUiState(
            selectedWeek = WeekCycle.WEEK_1,
            selectedDay = dayEnum,
            todayDay = dayEnum,
            selectedMealType = activeMeal,
            currentLiveMeal = activeMeal,
            liveStatusText = statusText,
            crowdStatus = crowd,
            specialServices = repository.getSpecialServices(),
            seasonalVegetables = repository.getSeasonalVegetableInfo()
        )
    }

    private fun loadData() {
        val state = _uiState.value
        val dayMenu = repository.getDayMenu(state.selectedWeek, state.selectedDay)
        val dishes = computeFilteredDishes(
            dayMenu = dayMenu,
            mealType = state.selectedMealType,
            categoryFilter = state.selectedCategoryFilter,
            query = state.searchQuery,
            isFavoritesOnly = state.activeTab == MainAppTab.MY_FAVORITES
        )

        _uiState.update {
            it.copy(
                currentDayMenu = dayMenu,
                filteredDishes = dishes,
                favoriteDishIds = getFavoritesSet(dayMenu)
            )
        }
    }

    fun selectWeek(week: WeekCycle) {
        _uiState.update { it.copy(selectedWeek = week) }
        loadData()
    }

    fun selectDay(day: Day) {
        _uiState.update { it.copy(selectedDay = day) }
        loadData()
    }

    fun selectMealType(mealType: MealType) {
        _uiState.update { it.copy(selectedMealType = mealType) }
        refreshDishes()
    }

    fun selectCategoryFilter(category: DishCategory?) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
        refreshDishes()
    }

    fun selectTab(tab: MainAppTab) {
        _uiState.update { it.copy(activeTab = tab) }
        refreshDishes()
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        refreshDishes()
    }

    fun openDishDetails(dish: DishItem) {
        _uiState.update { it.copy(selectedDishForDetails = dish) }
    }

    fun closeDishDetails() {
        _uiState.update { it.copy(selectedDishForDetails = null) }
    }

    fun toggleFavorite(dishId: String) {
        repository.toggleFavorite(dishId)
        val dayMenu = _uiState.value.currentDayMenu ?: return
        _uiState.update {
            it.copy(favoriteDishIds = getFavoritesSet(dayMenu))
        }
        refreshDishes()
    }

    fun rateDish(dishId: String, rating: Float) {
        repository.voteDishRating(dishId, rating)
        loadData()
    }

    private fun refreshDishes() {
        val state = _uiState.value
        val dayMenu = state.currentDayMenu ?: return
        val dishes = computeFilteredDishes(
            dayMenu = dayMenu,
            mealType = state.selectedMealType,
            categoryFilter = state.selectedCategoryFilter,
            query = state.searchQuery,
            isFavoritesOnly = state.activeTab == MainAppTab.MY_FAVORITES
        )
        _uiState.update { it.copy(filteredDishes = dishes) }
    }

    private fun computeFilteredDishes(
        dayMenu: DayMenu,
        mealType: MealType,
        categoryFilter: DishCategory?,
        query: String,
        isFavoritesOnly: Boolean
    ): List<DishItem> {
        val mealDishes = dayMenu.meals[mealType]?.dishes ?: emptyList()

        return mealDishes.filter { dish ->
            val matchesCategory = categoryFilter == null || dish.category == categoryFilter
            val matchesQuery = query.isBlank() || dish.name.contains(query, ignoreCase = true) || dish.description.contains(query, ignoreCase = true)
            val matchesFav = !isFavoritesOnly || repository.isFavorite(dish.id)
            matchesCategory && matchesQuery && matchesFav
        }
    }

    private fun getFavoritesSet(dayMenu: DayMenu): Set<String> {
        val allDishes = dayMenu.meals.values.flatMap { it.dishes }
        return allDishes.filter { repository.isFavorite(it.id) }.map { it.id }.toSet()
    }
}
