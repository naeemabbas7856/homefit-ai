package com.example.ui.screens

import androidx.lifecycle.viewModelScope
import com.example.data.local.entities.MealEntity
import com.example.data.local.entities.PakistaniFoodEntity
import com.example.data.local.entities.UserEntity
import com.example.data.local.entities.WaterIntakeEntity
import com.example.data.local.initial.DefaultPakistaniFoods
import com.example.domain.repository.HomeFitRepository
import com.example.ui.base.BaseViewModel
import com.example.ui.base.UiEffect
import com.example.ui.base.UiEvent
import com.example.ui.base.UiState
import com.example.utils.DateTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class DietUiState(
    val userProfile: UserEntity? = null,
    val foods: List<PakistaniFoodEntity> = emptyList(),
    val meals: List<MealEntity> = emptyList(),
    val waterIntake: WaterIntakeEntity? = null,
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedFood: PakistaniFoodEntity? = null,
    val selectedMealType: String = "Breakfast",
    val portionsInput: String = "1.0",
    val activeTab: String = "Dashboard", // "Dashboard", "Planner", "Search", "History", "Favorites"
    val isLoading: Boolean = true,
    val selectedDate: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
) : UiState {

    // Dynamic Filtered Foods
    val filteredFoods: List<PakistaniFoodEntity>
        get() = foods.filter { food ->
            val matchesSearch = searchQuery.isEmpty() || food.name.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == null || food.category.equals(selectedCategory, ignoreCase = true)
            matchesSearch && matchesCategory
        }

    val favoriteFoods: List<PakistaniFoodEntity>
        get() = foods.filter { it.isFavorite }

    // Targets computed dynamically based on Mifflin-St Jeor
    val calorieTarget: Double
        get() {
            val user = userProfile ?: return 2000.0
            val bmr = if (user.gender.equals("female", ignoreCase = true)) {
                10.0 * user.weightKg + 6.25 * user.heightCm - 5.0 * user.age - 161.0
            } else {
                10.0 * user.weightKg + 6.25 * user.heightCm - 5.0 * user.age + 5.0
            }
            val tdee = bmr * 1.375 // assume light activity
            return if (user.primaryGoal.contains("loss", ignoreCase = true) || user.primaryGoal.contains("cut", ignoreCase = true)) {
                (tdee - 500.0).coerceAtLeast(1400.0)
            } else if (user.primaryGoal.contains("gain", ignoreCase = true) || user.primaryGoal.contains("bulk", ignoreCase = true)) {
                tdee + 300.0
            } else {
                tdee
            }
        }

    val proteinTargetGrams: Double
        get() {
            val user = userProfile ?: return 130.0
            // 1.8g per kg of bodyweight
            return (user.weightKg * 1.8).coerceIn(60.0, 220.0)
        }

    val carbTargetGrams: Double
        get() = (calorieTarget * 0.45) / 4.0 // 45% of calories from carbs

    val fatTargetGrams: Double
        get() = (calorieTarget * 0.25) / 9.0 // 25% of calories from fat

    val waterTargetGlasses: Int
        get() = 10 // Standard target: 10 glasses (2.5L)

    // Logged Consumption Summary
    val loggedCalories: Double
        get() = meals.sumOf { it.totalCalories }

    val loggedProteinGrams: Double
        get() = meals.sumOf { it.totalProteinGrams }

    val loggedCarbsGrams: Double
        get() = meals.sumOf { it.totalCarbsGrams }

    val loggedFatGrams: Double
        get() = meals.sumOf { it.totalFatGrams }

    val loggedFiberGrams: Double
        get() = meals.sumOf { it.totalFiberGrams }

    val remainingCalories: Double
        get() = (calorieTarget - loggedCalories).coerceAtLeast(0.0)

    val progressCalories: Float
        get() = if (calorieTarget > 0) (loggedCalories / calorieTarget).toFloat().coerceIn(0f, 1f) else 0f

    val progressProtein: Float
        get() = if (proteinTargetGrams > 0) (loggedProteinGrams / proteinTargetGrams).toFloat().coerceIn(0f, 1f) else 0f

    val progressCarbs: Float
        get() = if (carbTargetGrams > 0) (loggedCarbsGrams / carbTargetGrams).toFloat().coerceIn(0f, 1f) else 0f

    val progressFat: Float
        get() = if (fatTargetGrams > 0) (loggedFatGrams / fatTargetGrams).toFloat().coerceIn(0f, 1f) else 0f

    val progressWater: Float
        get() = if (waterTargetGlasses > 0) ((waterIntake?.glassesCount ?: 0).toFloat() / waterTargetGlasses.toFloat()).coerceIn(0f, 1f) else 0f

    val weightLossRecommendations: String
        get() {
            val goal = userProfile?.primaryGoal ?: "Weight Loss"
            val weight = userProfile?.weightKg ?: 85.0
            return if (goal.contains("loss", ignoreCase = true) || goal.contains("cut", ignoreCase = true)) {
                "Based on your current weight of ${weight} kg and weight-loss goal, your daily energy limit is restricted to ${calorieTarget.toInt()} kcal. Focus heavily on lean proteins like skinless Chicken Breast, boiled egg whites, and whole wheat flatbreads (Ghar ki Chapati). Minimize high-calorie traditional fried items such as Halwa Puri, crispy Pakoras, or oily Parathas."
            } else {
                "To maintain your current fitness profile and support muscle recovery, meet your protein target of ${proteinTargetGrams.toInt()}g daily. Incorporate high-quality local protein sources such as grilled Rahu Fish, Seekh Kebabs, and home-cooked Daal. Keep hydrated by meeting your daily target of $waterTargetGlasses glasses."
            }
        }

    val categories: List<String>
        get() = listOf(
            "Breakfast", "Lunch", "Dinner", "Snacks", "Fruits", "Vegetables",
            "Dairy", "Meat", "Chicken", "Fish", "Eggs", "Rice", "Roti", "Chapati", "Daal",
            "Beans", "Dry Fruits", "Fast Food", "Healthy Pakistani Meals"
        )
}

sealed class DietUiEvent : UiEvent {
    object InitData : DietUiEvent()
    data class SearchFood(val query: String) : DietUiEvent()
    data class SelectCategory(val category: String?) : DietUiEvent()
    data class OpenFoodDetails(val food: PakistaniFoodEntity?) : DietUiEvent()
    data class SelectMealType(val mealType: String) : DietUiEvent()
    data class UpdatePortionsInput(val portions: String) : DietUiEvent()
    data class LogMeal(val food: PakistaniFoodEntity, val mealType: String, val portions: Double) : DietUiEvent()
    data class DeleteMeal(val mealId: Int) : DietUiEvent()
    data class ToggleFavorite(val foodId: Int) : DietUiEvent()
    data class UpdateWaterIntake(val delta: Int) : DietUiEvent()
    data class ChangeTab(val tabName: String) : DietUiEvent()
    data class ChangeDate(val dateStr: String) : DietUiEvent()
    data class AddCustomFood(
        val name: String,
        val portion: String,
        val calories: Double,
        val protein: Double,
        val carbs: Double,
        val fat: Double,
        val category: String
    ) : DietUiEvent()
}

sealed class DietUiEffect : UiEffect {
    data class ShowToast(val message: String) : DietUiEffect()
}

@HiltViewModel
class DietViewModel @Inject constructor(
    private val repository: HomeFitRepository
) : BaseViewModel<DietUiState, DietUiEvent, DietUiEffect>(DietUiState()) {

    init {
        handleEvent(DietUiEvent.InitData)
    }

    override fun handleEvent(event: DietUiEvent) {
        when (event) {
            is DietUiEvent.InitData -> {
                seedAndLoadDatabase()
            }
            is DietUiEvent.SearchFood -> {
                updateState { copy(searchQuery = event.query) }
            }
            is DietUiEvent.SelectCategory -> {
                updateState { copy(selectedCategory = event.category) }
            }
            is DietUiEvent.OpenFoodDetails -> {
                updateState { copy(selectedFood = event.food, portionsInput = "1.0") }
            }
            is DietUiEvent.SelectMealType -> {
                updateState { copy(selectedMealType = event.mealType) }
            }
            is DietUiEvent.UpdatePortionsInput -> {
                updateState { copy(portionsInput = event.portions) }
            }
            is DietUiEvent.LogMeal -> {
                logMealToDb(event.food, event.mealType, event.portions)
            }
            is DietUiEvent.DeleteMeal -> {
                deleteMealFromDb(event.mealId)
            }
            is DietUiEvent.ToggleFavorite -> {
                toggleFoodFavorite(event.foodId)
            }
            is DietUiEvent.UpdateWaterIntake -> {
                updateWaterInDb(event.delta)
            }
            is DietUiEvent.ChangeTab -> {
                updateState { copy(activeTab = event.tabName) }
            }
            is DietUiEvent.ChangeDate -> {
                updateState { copy(selectedDate = event.dateStr) }
                loadMealsAndWaterForDate(event.dateStr)
            }
            is DietUiEvent.AddCustomFood -> {
                saveCustomFood(
                    event.name,
                    event.portion,
                    event.calories,
                    event.protein,
                    event.carbs,
                    event.fat,
                    event.category
                )
            }
        }
    }

    private fun seedAndLoadDatabase() {
        // 1. Reactive User Profile Loading
        viewModelScope.launch {
            repository.getUserProfile().collectLatest { user ->
                if (user == null) {
                    // Pre-populate default Naeem user profile to prevent schema empty states
                    val defaultUser = UserEntity(
                        id = 1,
                        name = "Naeem",
                        gender = "Male",
                        age = 28,
                        heightCm = 175.0,
                        weightKg = 85.0,
                        primaryGoal = "Weight Loss",
                        workoutDurationMinutes = 45,
                        level = 4,
                        xp = 320,
                        currentStreak = 5,
                        highestStreak = 12
                    )
                    repository.saveUserProfile(defaultUser)
                    updateState { copy(userProfile = defaultUser) }
                } else {
                    updateState { copy(userProfile = user) }
                }
            }
        }

        // 2. Seeding Traditional Pakistani foods if empty
        viewModelScope.launch {
            repository.getAllFoods().collectLatest { foodsList ->
                if (foodsList.isEmpty()) {
                    repository.populateFoods(DefaultPakistaniFoods.list)
                } else {
                    updateState {
                        copy(
                            foods = foodsList,
                            isLoading = false
                        )
                    }
                }
            }
        }

        // 3. Load Meals and Water for current date
        loadMealsAndWaterForDate(currentState.selectedDate)
    }

    private fun loadMealsAndWaterForDate(dateStr: String) {
        viewModelScope.launch {
            repository.getMealsForDate(dateStr).collectLatest { loggedMeals ->
                updateState { copy(meals = loggedMeals) }
            }
        }

        viewModelScope.launch {
            repository.getWaterIntakeForDate(dateStr).collectLatest { water ->
                updateState { copy(waterIntake = water) }
            }
        }
    }

    private fun logMealToDb(food: PakistaniFoodEntity, mealType: String, portions: Double) {
        viewModelScope.launch {
            val meal = MealEntity(
                date = currentState.selectedDate,
                mealType = mealType,
                foodName = food.name,
                servings = portions,
                totalCalories = food.calories * portions,
                totalProteinGrams = food.proteinGrams * portions,
                totalCarbsGrams = food.carbsGrams * portions,
                totalFatGrams = food.fatGrams * portions,
                totalFiberGrams = food.fiberGrams * portions
            )
            repository.logMeal(meal)
            sendEffect(DietUiEffect.ShowToast("Logged ${portions}x ${food.name} to $mealType!"))
            updateState { copy(selectedFood = null, portionsInput = "1.0") }
        }
    }

    private fun deleteMealFromDb(mealId: Int) {
        viewModelScope.launch {
            repository.deleteMeal(mealId)
            sendEffect(DietUiEffect.ShowToast("Meal deleted from history."))
        }
    }

    private fun toggleFoodFavorite(foodId: Int) {
        viewModelScope.launch {
            val food = currentState.foods.find { it.id == foodId } ?: return@launch
            val nextFav = !food.isFavorite
            repository.updateFoodFavoriteStatus(foodId, nextFav)
            val msg = if (nextFav) "Added to Favorites ❤️" else "Removed from Favorites"
            sendEffect(DietUiEffect.ShowToast(msg))
        }
    }

    private fun updateWaterInDb(delta: Int) {
        viewModelScope.launch {
            val currentWater = currentState.waterIntake
            val nextGlasses = ((currentWater?.glassesCount ?: 0) + delta).coerceAtLeast(0)
            val updatedWater = WaterIntakeEntity(
                id = currentWater?.id ?: 0,
                date = currentState.selectedDate,
                glassesCount = nextGlasses
            )
            repository.logWaterIntake(updatedWater)
            sendEffect(DietUiEffect.ShowToast("Water updated to $nextGlasses glasses 💧"))
        }
    }

    private fun saveCustomFood(
        name: String,
        portion: String,
        calories: Double,
        protein: Double,
        carbs: Double,
        fat: Double,
        category: String
    ) {
        viewModelScope.launch {
            val customFood = PakistaniFoodEntity(
                name = name,
                portionDescription = portion,
                calories = calories,
                proteinGrams = protein,
                carbsGrams = carbs,
                fatGrams = fat,
                category = category,
                isCustom = true,
                healthyScore = 70
            )
            repository.saveFood(customFood)
            sendEffect(DietUiEffect.ShowToast("$name added to custom Pakistani food catalog!"))
        }
    }
}
