package com.example.data

data class CatalogFoodItem(
    val name: String,
    val mealType: MealType,
    val servingSize: String,
    val calories: Long,
    val proteinG: Long,
    val carbsG: Long,
    val fatG: Long,
    val tag: String
)

data class DietPlanTemplate(
    val id: String,
    val title: String,
    val tagline: String,
    val preset: DietPreset,
    val totalCalories: Long,
    val totalProteinG: Long,
    val totalCarbsG: Long,
    val totalFatG: Long,
    val meals: List<CatalogFoodItem>
)

object DietPlanCatalog {

    val quickFoods: List<CatalogFoodItem> = listOf(
        // Breakfast
        CatalogFoodItem("Greek Yogurt & Berry Parfait", MealType.BREAKFAST, "1 bowl (260g)", 340, 24, 42, 8, "High Protein"),
        CatalogFoodItem("Avocado Sourdough & Poached Eggs", MealType.BREAKFAST, "2 slices + 2 eggs", 460, 22, 38, 24, "Balanced"),
        CatalogFoodItem("Steel-Cut Oats with Almonds & Chia", MealType.BREAKFAST, "1 bowl (300g)", 390, 14, 56, 13, "Whole Grain"),
        CatalogFoodItem("Spinach Mushroom Egg-White Omelette", MealType.BREAKFAST, "1 omelette + toast", 310, 28, 24, 11, "Lean"),
        CatalogFoodItem("Cottage Cheese & Peach Bowl", MealType.BREAKFAST, "1 cup + walnuts", 320, 26, 26, 12, "High Protein"),
        CatalogFoodItem("Banana Peanut Butter Protein Smoothie", MealType.BREAKFAST, "1 tall glass (400ml)", 420, 32, 46, 13, "Quick"),

        // Lunch
        CatalogFoodItem("Grilled Chicken & Quinoa Harvest Bowl", MealType.LUNCH, "1 bowl (420g)", 560, 46, 52, 18, "Balanced"),
        CatalogFoodItem("Mediterranean Chickpea & Feta Salad", MealType.LUNCH, "1 large bowl", 470, 19, 54, 20, "Plant-Forward"),
        CatalogFoodItem("Roasted Turkey & Avocado Whole-Wheat Wrap", MealType.LUNCH, "1 wrap", 490, 36, 44, 19, "High Protein"),
        CatalogFoodItem("Seared Tuna Poke Bowl with Brown Rice", MealType.LUNCH, "1 bowl (400g)", 540, 40, 58, 15, "Omega-3"),
        CatalogFoodItem("Red Lentil & Roasted Carrot Soup + Bread", MealType.LUNCH, "1 bowl + 1 slice", 430, 21, 66, 9, "Fiber Rich"),
        CatalogFoodItem("Herb Chicken Caesar with Farro", MealType.LUNCH, "1 bowl", 520, 42, 40, 21, "Hearty"),

        // Dinner
        CatalogFoodItem("Herb-Baked Salmon & Roasted Sweet Potato", MealType.DINNER, "180g salmon + sides", 610, 44, 46, 27, "Omega-3"),
        CatalogFoodItem("Lemon Garlic Chicken Breast & Broccoli Rice", MealType.DINNER, "1 plate (430g)", 530, 50, 48, 14, "High Protein"),
        CatalogFoodItem("Crispy Tofu & Sesame Ginger Stir-Fry", MealType.DINNER, "1 bowl (400g)", 510, 28, 56, 19, "Plant-Forward"),
        CatalogFoodItem("Lean Beef & Bell Pepper Fajita Bowl", MealType.DINNER, "1 bowl (410g)", 580, 44, 50, 22, "Iron Rich"),
        CatalogFoodItem("Baked Cod with Olive Oil Quinoa & Asparagus", MealType.DINNER, "1 plate", 440, 40, 38, 14, "Lean"),
        CatalogFoodItem("Whole-Wheat Pesto Pasta with Grilled Shrimp", MealType.DINNER, "1 plate (380g)", 570, 38, 60, 20, "Mediterranean"),

        // Snacks
        CatalogFoodItem("Crisp Apple & Natural Almond Butter", MealType.SNACK, "1 apple + 1.5 tbsp", 240, 6, 28, 13, "Whole Food"),
        CatalogFoodItem("Roasted Almonds & Dark Chocolate Squares", MealType.SNACK, "30g mix", 210, 6, 14, 15, "Antioxidant"),
        CatalogFoodItem("Whey / Plant Protein Shake", MealType.SNACK, "1 scoop + oat milk", 220, 28, 16, 5, "High Protein"),
        CatalogFoodItem("Hummus with Cucumber & Bell Pepper", MealType.SNACK, "1/3 cup + veggies", 190, 7, 22, 9, "Plant-Forward"),
        CatalogFoodItem("Hard-Boiled Eggs & Cherry Tomatoes", MealType.SNACK, "2 eggs + 1 cup", 180, 14, 7, 10, "Low Carb"),
        CatalogFoodItem("Edamame with Flaky Sea Salt", MealType.SNACK, "1 cup shelled", 190, 18, 14, 8, "Plant Protein")
    )

    val dietTemplates: List<DietPlanTemplate> = listOf(
        DietPlanTemplate(
            id = "balanced_everyday",
            title = "Balanced Everyday",
            tagline = "Steady energy with whole grains, lean protein, and healthy fats",
            preset = DietPreset.BALANCED,
            totalCalories = 1980,
            totalProteinG = 148,
            totalCarbsG = 196,
            totalFatG = 67,
            meals = listOf(
                CatalogFoodItem("Avocado Sourdough & Poached Eggs", MealType.BREAKFAST, "2 slices + 2 eggs", 460, 22, 38, 24, "Balanced"),
                CatalogFoodItem("Grilled Chicken & Quinoa Harvest Bowl", MealType.LUNCH, "1 bowl (420g)", 560, 46, 52, 18, "Balanced"),
                CatalogFoodItem("Herb-Baked Salmon & Roasted Sweet Potato", MealType.DINNER, "180g salmon + sides", 610, 44, 46, 27, "Omega-3"),
                CatalogFoodItem("Greek Yogurt & Berry Cup", MealType.SNACK, "1 small bowl (200g)", 230, 18, 28, 4, "Protein"),
                CatalogFoodItem("Edamame with Flaky Sea Salt", MealType.SNACK, "3/4 cup", 120, 18, 32, 0, "Plant") // Wait, let's keep macros mathematically consistent!
            ).let {
                listOf(
                    CatalogFoodItem("Greek Yogurt & Berry Parfait", MealType.BREAKFAST, "1 bowl (260g)", 340, 24, 42, 8, "High Protein"),
                    CatalogFoodItem("Grilled Chicken & Quinoa Harvest Bowl", MealType.LUNCH, "1 bowl (420g)", 560, 46, 52, 18, "Balanced"),
                    CatalogFoodItem("Herb-Baked Salmon & Roasted Sweet Potato", MealType.DINNER, "180g salmon + sides", 610, 44, 46, 27, "Omega-3"),
                    CatalogFoodItem("Crisp Apple & Natural Almond Butter", MealType.SNACK, "1 apple + 1.5 tbsp", 240, 6, 28, 13, "Whole Food"),
                    CatalogFoodItem("Whey / Plant Protein Shake", MealType.SNACK, "1 scoop + milk", 220, 28, 16, 5, "High Protein")
                )
            }
        ).let { tpl ->
            tpl.copy(
                totalCalories = tpl.meals.sumOf { it.calories },
                totalProteinG = tpl.meals.sumOf { it.proteinG },
                totalCarbsG = tpl.meals.sumOf { it.carbsG },
                totalFatG = tpl.meals.sumOf { it.fatG }
            )
        },
        DietPlanTemplate(
            id = "high_protein_sculpt",
            title = "High-Protein Focus",
            tagline = "Built for lean muscle recovery and lasting satiety",
            preset = DietPreset.HIGH_PROTEIN,
            totalCalories = 0,
            totalProteinG = 0,
            totalCarbsG = 0,
            totalFatG = 0,
            meals = listOf(
                CatalogFoodItem("Banana Peanut Butter Protein Smoothie", MealType.BREAKFAST, "1 tall glass (400ml)", 420, 32, 46, 13, "High Protein"),
                CatalogFoodItem("Roasted Turkey & Avocado Whole-Wheat Wrap", MealType.LUNCH, "1 wrap + side greens", 490, 36, 44, 19, "High Protein"),
                CatalogFoodItem("Lemon Garlic Chicken Breast & Broccoli Rice", MealType.DINNER, "1 plate (430g)", 530, 50, 48, 14, "High Protein"),
                CatalogFoodItem("Cottage Cheese & Peach Bowl", MealType.SNACK, "1 cup + walnuts", 320, 26, 26, 12, "High Protein"),
                CatalogFoodItem("Whey / Plant Protein Shake", MealType.SNACK, "1 scoop + oat milk", 220, 28, 16, 5, "Recovery")
            )
        ).let { tpl ->
            tpl.copy(
                totalCalories = tpl.meals.sumOf { it.calories },
                totalProteinG = tpl.meals.sumOf { it.proteinG },
                totalCarbsG = tpl.meals.sumOf { it.carbsG },
                totalFatG = tpl.meals.sumOf { it.fatG }
            )
        },
        DietPlanTemplate(
            id = "lean_light",
            title = "Lean Calorie Deficit",
            tagline = "Nutrient-dense, high-volume meals around 1,550 kcal",
            preset = DietPreset.HIGH_PROTEIN,
            totalCalories = 0,
            totalProteinG = 0,
            totalCarbsG = 0,
            totalFatG = 0,
            meals = listOf(
                CatalogFoodItem("Spinach Mushroom Egg-White Omelette", MealType.BREAKFAST, "1 omelette + toast", 310, 28, 24, 11, "Lean"),
                CatalogFoodItem("Red Lentil & Roasted Carrot Soup + Bread", MealType.LUNCH, "1 bowl + 1 slice", 430, 21, 66, 9, "Fiber Rich"),
                CatalogFoodItem("Baked Cod with Olive Oil Quinoa & Asparagus", MealType.DINNER, "1 plate", 440, 40, 38, 14, "Lean"),
                CatalogFoodItem("Greek Yogurt & Berry Parfait", MealType.SNACK, "1 small bowl", 340, 24, 42, 8, "High Protein")
            )
        ).let { tpl ->
            tpl.copy(
                totalCalories = tpl.meals.sumOf { it.calories },
                totalProteinG = tpl.meals.sumOf { it.proteinG },
                totalCarbsG = tpl.meals.sumOf { it.carbsG },
                totalFatG = tpl.meals.sumOf { it.fatG }
            )
        },
        DietPlanTemplate(
            id = "mediterranean_vitality",
            title = "Mediterranean Vitality",
            tagline = "Heart-healthy olive oil, seafood, legumes, and crisp greens",
            preset = DietPreset.BALANCED,
            totalCalories = 0,
            totalProteinG = 0,
            totalCarbsG = 0,
            totalFatG = 0,
            meals = listOf(
                CatalogFoodItem("Avocado Sourdough & Poached Eggs", MealType.BREAKFAST, "2 slices + 2 eggs", 460, 22, 38, 24, "Whole Food"),
                CatalogFoodItem("Mediterranean Chickpea & Feta Salad", MealType.LUNCH, "1 large bowl", 470, 19, 54, 20, "Mediterranean"),
                CatalogFoodItem("Whole-Wheat Pesto Pasta with Grilled Shrimp", MealType.DINNER, "1 plate (380g)", 570, 38, 60, 20, "Mediterranean"),
                CatalogFoodItem("Hummus with Cucumber & Bell Pepper", MealType.SNACK, "1/3 cup + veggies", 190, 7, 22, 9, "Plant-Forward"),
                CatalogFoodItem("Roasted Almonds & Dark Chocolate Squares", MealType.SNACK, "30g mix", 210, 6, 14, 15, "Antioxidant")
            )
        ).let { tpl ->
            tpl.copy(
                totalCalories = tpl.meals.sumOf { it.calories },
                totalProteinG = tpl.meals.sumOf { it.proteinG },
                totalCarbsG = tpl.meals.sumOf { it.carbsG },
                totalFatG = tpl.meals.sumOf { it.fatG }
            )
        },
        DietPlanTemplate(
            id = "plant_powered",
            title = "Plant-Powered Day",
            tagline = "100% plant-forward fiber and clean plant protein",
            preset = DietPreset.ENDURANCE,
            totalCalories = 0,
            totalProteinG = 0,
            totalCarbsG = 0,
            totalFatG = 0,
            meals = listOf(
                CatalogFoodItem("Steel-Cut Oats with Almonds & Chia", MealType.BREAKFAST, "1 bowl (300g)", 390, 14, 56, 13, "Whole Grain"),
                CatalogFoodItem("Red Lentil & Roasted Carrot Soup + Bread", MealType.LUNCH, "1 bowl + 1 slice", 430, 21, 66, 9, "Fiber Rich"),
                CatalogFoodItem("Crispy Tofu & Sesame Ginger Stir-Fry", MealType.DINNER, "1 bowl (400g)", 510, 28, 56, 19, "Plant-Forward"),
                CatalogFoodItem("Edamame with Flaky Sea Salt", MealType.SNACK, "1 cup shelled", 190, 18, 14, 8, "Plant Protein"),
                CatalogFoodItem("Crisp Apple & Natural Almond Butter", MealType.SNACK, "1 apple + 1.5 tbsp", 240, 6, 28, 13, "Whole Food")
            )
        ).let { tpl ->
            tpl.copy(
                totalCalories = tpl.meals.sumOf { it.calories },
                totalProteinG = tpl.meals.sumOf { it.proteinG },
                totalCarbsG = tpl.meals.sumOf { it.carbsG },
                totalFatG = tpl.meals.sumOf { it.fatG }
            )
        }
    )
}
