package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ColorCarbs
import com.example.ui.theme.ColorEmpty
import com.example.ui.theme.ColorFruits
import com.example.ui.theme.ColorProtein
import com.example.ui.theme.ColorVegetables

enum class FoodGroup(
    val id: String,
    val displayName: String,
    val examples: String,
    val targetRangeMin: Int,
    val targetRangeMax: Int,
    val color: Color,
    val scoreWeight: Int
) {
    VEGETABLES(
        id = "vegetables",
        displayName = "Vegetables",
        examples = "Greens, Salads, Cooked Veggies, Spinach, Broccoli, Carrots",
        targetRangeMin = 40,
        targetRangeMax = 50,
        color = ColorVegetables,
        scoreWeight = 30
    ),
    CARBOHYDRATES(
        id = "carbohydrates",
        displayName = "Carbohydrates",
        examples = "Rice, Chapati, Bread, Roti, Naan, Quinoa, Noodles",
        targetRangeMin = 20,
        targetRangeMax = 30,
        color = ColorCarbs,
        scoreWeight = 25
    ),
    PROTEIN(
        id = "protein",
        displayName = "Protein",
        examples = "Dal, Paneer, Tofu, Beans, Lentils, Eggs, Sprouts, Fish/Chicken",
        targetRangeMin = 20,
        targetRangeMax = 30,
        color = ColorProtein,
        scoreWeight = 25
    ),
    FRUITS(
        id = "fruits",
        displayName = "Fruits",
        examples = "Apples, Berries, Oranges, Bananas, Papaya, Mango slices",
        targetRangeMin = 10,
        targetRangeMax = 20,
        color = ColorFruits,
        scoreWeight = 10
    ),
    EMPTY_AREA(
        id = "empty_area",
        displayName = "Empty Area",
        examples = "Unoccupied plate space, plate rim, divider gaps",
        targetRangeMin = 5,
        targetRangeMax = 15,
        color = ColorEmpty,
        scoreWeight = 10
    );

    companion object {
        fun fromId(id: String): FoodGroup {
            return values().firstOrNull { it.id == id } ?: VEGETABLES
        }
    }
}
