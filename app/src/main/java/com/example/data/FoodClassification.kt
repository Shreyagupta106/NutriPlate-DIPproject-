package com.example.data

import androidx.compose.ui.graphics.Color

enum class FoodCategoryType(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val iconEmoji: String,
    val description: String,
    val healthAdvice: String,
    val color: Color
) {
    VEGETABLE_FOOD(
        id = "vegetable_food",
        displayName = "Vegetable Food",
        shortLabel = "Veggie Food",
        iconEmoji = "🥦",
        description = "Dishes featuring plant-based greens, salads, sabzi, steamed broccoli, spinach, carrots, and fibrous vegetables.",
        healthAdvice = "Abundant in dietary fiber, vitamins, and minerals. Aim for 40-50% of your total plate volume.",
        color = Color(0xFF10B981) // Emerald Green
    ),
    WITHOUT_VEGETABLE_FOOD(
        id = "without_vegetable_food",
        displayName = "Without Vegetable Food",
        shortLabel = "No-Veg / Meat & Grains",
        iconEmoji = "🍗",
        description = "Dishes lacking vegetables: grilled chicken, fish, mutton, plain eggs, plain paneer, steamed white/brown rice, and plain breads.",
        healthAdvice = "Dense in proteins or carbohydrates. Ensure you pair with leafy vegetables to maintain healthy digestion and insulin balance.",
        color = Color(0xFFF59E0B) // Amber Gold
    ),
    ALL_TYPES_SNACKS(
        id = "all_types_snacks",
        displayName = "All Types of Snacks",
        shortLabel = "Snacks & Finger Food",
        iconEmoji = "🍟",
        description = "Crispy, fried, or baked savory snacks: samosas, pakoras, french fries, potato chips, nachos, cookies, biscuits, namkeen, and chaat.",
        healthAdvice = "Often elevated in saturated/trans fats, sodium, and refined carbs. Consume mindfully as an occasional treat.",
        color = Color(0xFFEF4444) // Coral Red
    ),
    LIQUIDS_BEVERAGES(
        id = "liquids_beverages",
        displayName = "Liquids & Beverages",
        shortLabel = "Liquids & Drinks",
        iconEmoji = "🥤",
        description = "Nutritious and hydrating fluids: soups, bone broths, fresh fruit juices, smoothies, masala chai, coffee, buttermilk/chaas, and shakes.",
        healthAdvice = "Aids in digestive hydration. Watch out for added refined sugars in commercial juices and sodas.",
        color = Color(0xFF06B6D4) // Cyan Ocean
    );

    companion object {
        fun fromId(id: String): FoodCategoryType {
            return values().firstOrNull { it.id == id } ?: VEGETABLE_FOOD
        }
    }
}

data class GoogleSearchSource(
    val title: String,
    val url: String,
    val snippet: String = ""
)

data class FoodCategoryBreakdown(
    val primaryType: FoodCategoryType,
    val vegFoodPct: Float,
    val withoutVegFoodPct: Float,
    val snacksPct: Float,
    val liquidsPct: Float,
    val detectedItems: List<String>,
    val classificationReason: String,
    val healthNotes: String,
    val googleSearchQueries: List<String> = emptyList(),
    val googleSearchSources: List<GoogleSearchSource> = emptyList(),
    val isGoogleSearchGrounded: Boolean = false
) {
    val isSnackHeavy: Boolean get() = snacksPct >= 20f
    val isLiquidDominated: Boolean get() = liquidsPct >= 50f
    val hasVegetables: Boolean get() = vegFoodPct >= 25f
}
