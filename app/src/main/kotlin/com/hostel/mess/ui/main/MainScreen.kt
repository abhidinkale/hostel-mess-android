package com.hostel.mess.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.hostel.mess.data.HostelMessRepository
import com.hostel.mess.data.model.DishCategory
import com.hostel.mess.ui.components.CrowdStatusView
import com.hostel.mess.ui.components.DaySelector
import com.hostel.mess.ui.components.DishCard
import com.hostel.mess.ui.components.DishDetailDialog
import com.hostel.mess.ui.components.LiveMealCard
import com.hostel.mess.ui.components.MealTypeTabs
import com.hostel.mess.ui.components.SpecialServicesView
import com.hostel.mess.ui.theme.ForestGreenDark
import com.hostel.mess.ui.theme.ForestGreenPrimary
import com.hostel.mess.ui.theme.SageGreenAccent
import com.hostel.mess.ui.theme.WarmSandBackground
import com.hostel.mess.ui.theme.WarmSandBorder

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: MainScreenViewModel = viewModel { MainScreenViewModel(HostelMessRepository()) }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MainScreenContent(
        state = state,
        onWeekSelected = viewModel::selectWeek,
        onDaySelected = viewModel::selectDay,
        onMealSelected = viewModel::selectMealType,
        onCategoryFilterSelected = viewModel::selectCategoryFilter,
        onTabSelected = viewModel::selectTab,
        onSearchQueryChanged = viewModel::setSearchQuery,
        onDishClick = viewModel::openDishDetails,
        onDismissDishDetails = viewModel::closeDishDetails,
        onToggleFavorite = viewModel::toggleFavorite,
        onRateDish = viewModel::rateDish,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenContent(
    state: MainUiState,
    onWeekSelected: (com.hostel.mess.data.model.WeekCycle) -> Unit,
    onDaySelected: (com.hostel.mess.data.model.Day) -> Unit,
    onMealSelected: (com.hostel.mess.data.model.MealType) -> Unit,
    onCategoryFilterSelected: (DishCategory?) -> Unit,
    onTabSelected: (MainAppTab) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onDishClick: (com.hostel.mess.data.model.DishItem) -> Unit,
    onDismissDishDetails: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRateDish: (String, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isSearchActive by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WarmSandBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = ForestGreenPrimary,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.RestaurantMenu,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Boys Hostel Mess",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Daily Food Dispatch & Live Menu",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { isSearchActive = !isSearchActive }) {
                        Icon(
                            imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search",
                            tint = ForestGreenPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WarmSandBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = state.activeTab == MainAppTab.TODAY_MENU,
                    onClick = { onTabSelected(MainAppTab.TODAY_MENU) },
                    icon = { Icon(Icons.Default.Restaurant, contentDescription = "Menu") },
                    label = { Text("Menu", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ForestGreenPrimary,
                        selectedTextColor = ForestGreenPrimary,
                        indicatorColor = Color(0xFFD8F3DC)
                    )
                )
                NavigationBarItem(
                    selected = state.activeTab == MainAppTab.CROWD_METER,
                    onClick = { onTabSelected(MainAppTab.CROWD_METER) },
                    icon = { Icon(Icons.Default.Group, contentDescription = "Crowd") },
                    label = { Text("Crowd", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ForestGreenPrimary,
                        selectedTextColor = ForestGreenPrimary,
                        indicatorColor = Color(0xFFD8F3DC)
                    )
                )
                NavigationBarItem(
                    selected = state.activeTab == MainAppTab.SPECIAL_SERVICES,
                    onClick = { onTabSelected(MainAppTab.SPECIAL_SERVICES) },
                    icon = { Icon(Icons.Default.LocalHospital, contentDescription = "Special Care") },
                    label = { Text("Special Care", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ForestGreenPrimary,
                        selectedTextColor = ForestGreenPrimary,
                        indicatorColor = Color(0xFFD8F3DC)
                    )
                )
                NavigationBarItem(
                    selected = state.activeTab == MainAppTab.MY_FAVORITES,
                    onClick = { onTabSelected(MainAppTab.MY_FAVORITES) },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                    label = { Text("Favorites", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ForestGreenPrimary,
                        selectedTextColor = ForestGreenPrimary,
                        indicatorColor = Color(0xFFD8F3DC)
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Search Bar when activated
            AnimatedVisibility(visible = isSearchActive) {
                Column {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChanged,
                        placeholder = { Text("Search dishes, paneer, chhole, halwa...", fontSize = 13.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChanged("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = ForestGreenPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                }
            }

            when (state.activeTab) {
                MainAppTab.TODAY_MENU, MainAppTab.MY_FAVORITES -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Hero Live Meal Dispatch Card (only when on Menu tab and not searching)
                        if (state.activeTab == MainAppTab.TODAY_MENU && state.searchQuery.isEmpty()) {
                            item {
                                val currentMealMenu = state.currentDayMenu?.meals?.get(state.currentLiveMeal)
                                LiveMealCard(
                                    currentMeal = state.currentLiveMeal,
                                    statusText = state.liveStatusText,
                                    crowdStatus = state.crowdStatus,
                                    highlights = currentMealMenu?.highlights ?: "Pindi Chhole, Bhatura, Boondi Raita, Gulab Jamun",
                                    onViewFullMenuClick = { /* Already on menu */ }
                                )
                            }
                        }

                        // Day & Week Selector
                        item {
                            DaySelector(
                                selectedWeek = state.selectedWeek,
                                selectedDay = state.selectedDay,
                                todayDay = state.todayDay,
                                onWeekSelected = onWeekSelected,
                                onDaySelected = onDaySelected
                            )
                        }

                        // Meal Type Tabs (Breakfast, Lunch, Snacks, Dinner)
                        item {
                            MealTypeTabs(
                                selectedMeal = state.selectedMealType,
                                onMealSelected = onMealSelected
                            )
                        }

                        // Category Filter Chips Row (Sweetgreen style)
                        item {
                            val categories = listOf<DishCategory?>(
                                null,
                                DishCategory.NORTH_INDIAN,
                                DishCategory.SOUTH_INDIAN,
                                DishCategory.HEALTHY_FIT,
                                DishCategory.STAPLE_CARBS,
                                DishCategory.INDIAN_BREAD,
                                DishCategory.DESSERT
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categories.forEach { cat ->
                                    val isSelected = state.selectedCategoryFilter == cat
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) ForestGreenPrimary else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) ForestGreenPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onCategoryFilterSelected(cat) }
                                    ) {
                                        Text(
                                            text = cat?.label ?: "All Items",
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Meal Timing & Count header
                        item {
                            val mealMenu = state.currentDayMenu?.meals?.get(state.selectedMealType)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${state.selectedMealType.displayName} Items (${state.filteredDishes.size})",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = mealMenu?.timings ?: "",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Dish List
                        if (state.filteredDishes.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RestaurantMenu,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = if (state.activeTab == MainAppTab.MY_FAVORITES) "No favorite dishes in this meal yet." else "No dishes match your filter.",
                                            fontSize = 13.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(state.filteredDishes, key = { it.id }) { dish ->
                                DishCard(
                                    dish = dish,
                                    isFavorite = state.favoriteDishIds.contains(dish.id),
                                    onToggleFavorite = onToggleFavorite,
                                    onClick = onDishClick
                                )
                            }
                        }
                    }
                }

                MainAppTab.SPECIAL_SERVICES -> {
                    SpecialServicesView(
                        services = state.specialServices,
                        seasonalInfo = state.seasonalVegetables,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                MainAppTab.CROWD_METER -> {
                    CrowdStatusView(
                        crowdDensity = state.crowdStatus,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        }
    }

    // Dish Detail Dialog when tapped
    state.selectedDishForDetails?.let { dish ->
        DishDetailDialog(
            dish = dish,
            isFavorite = state.favoriteDishIds.contains(dish.id),
            onToggleFavorite = onToggleFavorite,
            onRateDish = onRateDish,
            onDismiss = onDismissDishDetails
        )
    }
}
