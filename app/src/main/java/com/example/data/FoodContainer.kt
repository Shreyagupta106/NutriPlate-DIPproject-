package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.filled.TakeoutDining
import androidx.compose.ui.graphics.vector.ImageVector

enum class FoodContainer(
    val id: String,
    val displayName: String,
    val description: String,
    val icon: ImageVector
) {
    ROUND_PLATE("round_plate", "Round Plate", "Standard circular ceramic or glass dinner plate", Icons.Default.Circle),
    STAINLESS_THALI("stainless_thali", "Stainless Steel Thali", "Traditional Indian compartmented metallic thali", Icons.Default.Restaurant),
    LUNCH_BOX("lunch_box", "Lunch Box", "Rectangular plastic/metal meal box with dividers", Icons.Default.LunchDining),
    BENTO_BOX("bento_box", "Bento Box", "Japanese multi-cell bento container", Icons.Default.Inbox),
    SQUARE_TRAY("square_tray", "Square/Rect Tray", "Flat square wooden, ceramic or plastic tray", Icons.Default.CropSquare),
    BANANA_LEAF("banana_leaf", "Banana Leaf", "Organic leaf serving bed for traditional dining", Icons.Default.SpaceDashboard),
    STREET_PLATE("street_plate", "Street Food Plate", "Disposable paper or plastic street food tray", Icons.Default.TakeoutDining);

    companion object {
        fun fromId(id: String): FoodContainer {
            return values().firstOrNull { it.id == id } ?: ROUND_PLATE
        }
    }
}
