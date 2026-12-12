package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOutGoogleAccount
import com.example.data.MealEntry
import com.example.data.MealType
import com.example.data.NutritionRepository
import com.example.ui.components.MealLogBottomSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.DailyPlateTheme
import com.example.ui.viewmodel.DietPlanViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class DailyPlateTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", R.string.nav_today, Icons.Filled.Restaurant, Icons.Outlined.Restaurant),
    PLANS("plans", R.string.nav_plans, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    GOALS("goals", R.string.nav_goals, Icons.Filled.TrackChanges, Icons.Outlined.TrackChanges)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DailyPlateTheme {
                DailyPlateRoot()
            }
        }
    }
}

@Composable
fun DailyPlateRoot(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { })
    } else {
        key(user.uid) {
            AuthenticatedDailyPlateShell(user = user)
        }
    }
}

@Composable
private fun AuthenticatedDailyPlateShell(user: FirebaseUser) {
    val currentUserId = user.uid
    val initialDisplayName = user.displayName?.takeIf { it.isNotBlank() } ?: "DailyPlate Member"

    val viewModel: DietPlanViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                DietPlanViewModel(
                    repository = NutritionRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(DailyPlateTab.TODAY) }
    var showMealSheet by remember { mutableStateOf(false) }
    var mealSheetInitialSlot by remember { mutableStateOf(MealType.BREAKFAST) }
    var editingMeal by remember { mutableStateOf<MealEntry?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearFeedback()
        }
    }

    if (selectedTab != DailyPlateTab.TODAY) {
        BackHandler {
            selectedTab = DailyPlateTab.TODAY
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    DailyPlateTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        val label = stringResource(tab.labelRes)
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { selectedTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = label
                                )
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag("nav_rail_${tab.route}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.statusBars,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            DailyPlateTab.entries.forEach { tab ->
                                val isSelected = selectedTab == tab
                                val label = stringResource(tab.labelRes)
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { selectedTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (selectedTab == DailyPlateTab.TODAY) {
                        ExtendedFloatingActionButton(
                            onClick = {
                                editingMeal = null
                                mealSheetInitialSlot = MealType.BREAKFAST
                                showMealSheet = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null
                                )
                            },
                            text = { Text(stringResource(R.string.log_meal)) },
                            modifier = Modifier.testTag("log_meal_fab")
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (selectedTab) {
                        DailyPlateTab.TODAY -> TodayScreen(
                            uiState = uiState,
                            onSelectDate = viewModel::selectDate,
                            onStepDate = viewModel::stepDate,
                            onJumpToToday = viewModel::jumpToToday,
                            onAddMealForSlot = { slot ->
                                editingMeal = null
                                mealSheetInitialSlot = slot
                                showMealSheet = true
                            },
                            onEditMeal = { meal ->
                                editingMeal = meal
                                mealSheetInitialSlot = meal.mealTypeEnum
                                showMealSheet = true
                            },
                            onToggleMealEaten = viewModel::toggleMealEaten,
                            onDeleteMeal = viewModel::deleteMeal,
                            onAdjustWater = viewModel::adjustWater,
                            onOpenPlansTab = { selectedTab = DailyPlateTab.PLANS }
                        )

                        DailyPlateTab.PLANS -> PlansScreen(
                            uiState = uiState,
                            onApplyPlan = { template, markEaten, replaceExisting, syncGoals ->
                                viewModel.applyDietPlan(
                                    template = template,
                                    markAsEaten = markEaten,
                                    replaceExistingForDay = replaceExisting,
                                    syncGoalsToPlan = syncGoals
                                )
                                selectedTab = DailyPlateTab.TODAY
                            },
                            onLogCustomFood = { food ->
                                viewModel.logCustomFood(food)
                                selectedTab = DailyPlateTab.TODAY
                            },
                            onDeleteCustomFood = viewModel::deleteCustomFood,
                            onOpenNewMealSheet = {
                                editingMeal = null
                                mealSheetInitialSlot = MealType.LUNCH
                                showMealSheet = true
                            }
                        )

                        DailyPlateTab.GOALS -> GoalsScreen(
                            uiState = uiState,
                            userEmail = user.email,
                            onSelectDateFromChart = { dateKey ->
                                viewModel.selectDate(dateKey)
                                selectedTab = DailyPlateTab.TODAY
                            },
                            onSaveGoals = viewModel::saveNutritionGoals,
                            onSignOut = {
                                signOutGoogleAccount(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    if (showMealSheet) {
        MealLogBottomSheet(
            initialMealType = mealSheetInitialSlot,
            editingMeal = editingMeal,
            customFoods = uiState.customFoods,
            onDismiss = {
                showMealSheet = false
                editingMeal = null
            },
            onQuickAddFood = { item, slot, multiplier, markEaten ->
                viewModel.logQuickFood(
                    item = item,
                    mealTypeOverride = slot,
                    servingMultiplier = multiplier,
                    markEaten = markEaten
                )
            },
            onLogCustomFood = { food, slot, markEaten ->
                viewModel.logCustomFood(
                    food = food,
                    mealTypeOverride = slot,
                    markEaten = markEaten
                )
            },
            onSaveCustomEntry = { mealId, mealType, name, servingSize, calories, proteinG, carbsG, fatG, eaten, notes, saveFavorite ->
                if (mealId == null) {
                    viewModel.addMeal(
                        mealType = mealType,
                        name = name,
                        servingSize = servingSize,
                        calories = calories,
                        proteinG = proteinG,
                        carbsG = carbsG,
                        fatG = fatG,
                        eaten = eaten,
                        notes = notes,
                        alsoSaveAsFavorite = saveFavorite
                    )
                } else {
                    viewModel.updateMeal(
                        mealId = mealId,
                        mealType = mealType,
                        name = name,
                        servingSize = servingSize,
                        calories = calories,
                        proteinG = proteinG,
                        carbsG = carbsG,
                        fatG = fatG,
                        eaten = eaten,
                        notes = notes
                    )
                }
            },
            onDeleteMeal = viewModel::deleteMeal
        )
    }
}
