package com.hostel.mess.ui.main

import com.hostel.mess.data.HostelMessRepository
import com.hostel.mess.data.model.Day
import com.hostel.mess.data.model.MealType
import com.hostel.mess.data.model.WeekCycle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MainScreenViewModelTest {

    @Test
    fun initialState_loadsCurrentDayMenuAndDishes() = runTest {
        val repository = HostelMessRepository()
        val viewModel = MainScreenViewModel(repository)
        val state = viewModel.uiState.first()

        assertNotNull(state.currentDayMenu)
        assertTrue(state.filteredDishes.isNotEmpty())
    }

    @Test
    fun selectDay_updatesDayAndDishes() = runTest {
        val repository = HostelMessRepository()
        val viewModel = MainScreenViewModel(repository)

        viewModel.selectDay(Day.SUNDAY)
        viewModel.selectMealType(MealType.LUNCH)
        val state = viewModel.uiState.first()

        assertEquals(Day.SUNDAY, state.selectedDay)
        assertTrue(state.filteredDishes.any { it.name.contains("Chhole") || it.name.contains("Bhatura") })
    }

    @Test
    fun selectWeek_switchesWeekRotation() = runTest {
        val repository = HostelMessRepository()
        val viewModel = MainScreenViewModel(repository)

        viewModel.selectWeek(WeekCycle.WEEK_2)
        val state = viewModel.uiState.first()

        assertEquals(WeekCycle.WEEK_2, state.selectedWeek)
        assertEquals(WeekCycle.WEEK_2, state.currentDayMenu?.week)
    }

    @Test
    fun toggleFavorite_updatesFavoriteIds() = runTest {
        val repository = HostelMessRepository()
        val viewModel = MainScreenViewModel(repository)

        val dishId = "test_fav_dish"
        assertFalse(viewModel.uiState.first().favoriteDishIds.contains(dishId))

        viewModel.toggleFavorite(dishId)
        assertTrue(repository.isFavorite(dishId))
    }

    @Test
    fun searchQuery_filtersDishesByName() = runTest {
        val repository = HostelMessRepository()
        val viewModel = MainScreenViewModel(repository)

        viewModel.selectDay(Day.SUNDAY)
        viewModel.selectMealType(MealType.LUNCH)
        viewModel.setSearchQuery("Chhole")

        val state = viewModel.uiState.first()
        assertTrue(state.filteredDishes.all { it.name.contains("Chhole", ignoreCase = true) })
    }
}
