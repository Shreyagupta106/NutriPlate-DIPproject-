package com.example.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.cos
import kotlin.math.sin

data class SampleMealPreset(
    val id: String,
    val title: String,
    val description: String,
    val container: FoodContainer,
    val previewColor: Int
) {
    fun generateBitmap(): Bitmap {
        val w = 400
        val h = 400
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint().apply {
            color = Color.parseColor("#F1F5F9")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val platePaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val cx = w / 2f
        val cy = h / 2f

        when (id) {
            "preset_thali" -> {
                // Stainless Steel Thali with Bowls (Katori)
                platePaint.color = Color.parseColor("#CBD5E1")
                canvas.drawCircle(cx, cy, 170f, platePaint)
                platePaint.color = Color.parseColor("#94A3B8")
                canvas.drawCircle(cx, cy, 160f, platePaint)

                // Katori 1: Green Spinach Curry (Veg)
                drawKatori(canvas, cx - 60f, cy - 60f, 45f, Color.parseColor("#15803D"))
                // Katori 2: Yellow Dal (Protein)
                drawKatori(canvas, cx + 60f, cy - 60f, 45f, Color.parseColor("#D97706"))
                // Katori 3: Paneer Curry (Protein)
                drawKatori(canvas, cx + 70f, cy + 30f, 45f, Color.parseColor("#B45309"))
                // Center: White Rice (Carbs)
                drawKatori(canvas, cx - 20f, cy + 50f, 55f, Color.parseColor("#F8FAFC"))
                // Side: Roti & Salad (Carbs & Veg)
                drawSlice(canvas, cx, cy, 150f, 180f, 240f, Color.parseColor("#10B981"))
            }
            "preset_salad" -> {
                // Round Green Salad Bowl (High Veg)
                platePaint.color = Color.parseColor("#FFFFFF")
                canvas.drawCircle(cx, cy, 175f, platePaint)

                // Large Green Veggie Bed
                drawSlice(canvas, cx, cy, 160f, 0f, 210f, Color.parseColor("#10B981"))
                // Red Tomatoes / Fruits
                drawSlice(canvas, cx, cy, 160f, 210f, 270f, Color.parseColor("#E11D48"))
                // Sprouts & Beans (Protein)
                drawSlice(canvas, cx, cy, 160f, 270f, 330f, Color.parseColor("#D97706"))
                // Croutons (Carbs)
                drawSlice(canvas, cx, cy, 160f, 330f, 360f, Color.parseColor("#F59E0B"))
            }
            "preset_rice_curry" -> {
                // Square Tray Meal
                platePaint.color = Color.parseColor("#E2E8F0")
                canvas.drawRoundRect(cx - 160f, cy - 160f, cx + 160f, cy + 160f, 24f, 24f, platePaint)

                // High Carb Rice Region (60% area)
                drawRectRegion(canvas, cx - 140f, cy - 140f, cx + 40f, cy + 140f, Color.parseColor("#F8FAFC"))
                // Curry Region (Protein)
                drawRectRegion(canvas, cx + 50f, cy - 140f, cx + 140f, cy, Color.parseColor("#C2410C"))
                // Veggie Side
                drawRectRegion(canvas, cx + 50f, cy + 10f, cx + 140f, cy + 140f, Color.parseColor("#047857"))
            }
            "preset_bento" -> {
                // Bento Box
                platePaint.color = Color.parseColor("#334155")
                canvas.drawRoundRect(cx - 170f, cy - 130f, cx + 170f, cy + 130f, 16f, 16f, platePaint)

                // Grid 1: Veggies
                drawRectRegion(canvas, cx - 150f, cy - 110f, cx - 10f, cy - 10f, Color.parseColor("#10B981"))
                // Grid 2: Rice (Carbs)
                drawRectRegion(canvas, cx + 10f, cy - 110f, cx + 150f, cy - 10f, Color.parseColor("#F8FAFC"))
                // Grid 3: Protein Tofu
                drawRectRegion(canvas, cx - 150f, cy + 10f, cx - 10f, cy + 110f, Color.parseColor("#E11D48"))
                // Grid 4: Fruit Slices
                drawRectRegion(canvas, cx + 10f, cy + 10f, cx + 150f, cy + 110f, Color.parseColor("#A855F7"))
            }
            else -> {
                // Default Balanced Plate
                platePaint.color = Color.WHITE
                canvas.drawCircle(cx, cy, 170f, platePaint)

                drawSlice(canvas, cx, cy, 155f, 0f, 160f, Color.parseColor("#10B981"))   // Veggies 44%
                drawSlice(canvas, cx, cy, 155f, 160f, 250f, Color.parseColor("#F59E0B")) // Carbs 25%
                drawSlice(canvas, cx, cy, 155f, 250f, 330f, Color.parseColor("#E11D48")) // Protein 22%
                drawSlice(canvas, cx, cy, 155f, 330f, 360f, Color.parseColor("#A855F7")) // Fruits 9%
            }
        }

        return bitmap
    }

    private fun drawKatori(canvas: Canvas, x: Float, y: Float, radius: Float, color: Int) {
        val paint = Paint().apply {
            this.color = Color.parseColor("#94A3B8")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawCircle(x, y, radius + 4f, paint)
        paint.color = color
        canvas.drawCircle(x, y, radius, paint)
    }

    private fun drawSlice(canvas: Canvas, cx: Float, cy: Float, radius: Float, startDeg: Float, endDeg: Float, color: Int) {
        val paint = Paint().apply {
            this.color = color
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius, startDeg, endDeg - startDeg, true, paint)
    }

    private fun drawRectRegion(canvas: Canvas, left: Float, top: Float, right: Float, bottom: Float, color: Int) {
        val paint = Paint().apply {
            this.color = color
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRoundRect(left, top, right, bottom, 12f, 12f, paint)
    }

    companion object {
        val PRESETS = listOf(
            SampleMealPreset(
                id = "preset_balanced",
                title = "Balanced Thali Plate",
                description = "45% Veggies, 25% Carbs, 22% Protein, 8% Fruit",
                container = FoodContainer.ROUND_PLATE,
                previewColor = Color.parseColor("#10B981")
            ),
            SampleMealPreset(
                id = "preset_thali",
                title = "Indian Metallic Thali",
                description = "Multi-compartment stainless steel thali with dal, paneer & sabzi",
                container = FoodContainer.STAINLESS_THALI,
                previewColor = Color.parseColor("#0284C7")
            ),
            SampleMealPreset(
                id = "preset_salad",
                title = "Fresh Veggie Salad Bowl",
                description = "High vegetable portion with leafy greens, sprouts & seeds",
                container = FoodContainer.ROUND_PLATE,
                previewColor = Color.parseColor("#059669")
            ),
            SampleMealPreset(
                id = "preset_rice_curry",
                title = "High-Carb Rice Tray",
                description = "60% White Rice, 25% Curry, 15% Veggies",
                container = FoodContainer.SQUARE_TRAY,
                previewColor = Color.parseColor("#F59E0B")
            ),
            SampleMealPreset(
                id = "preset_bento",
                title = "4-Compartment Bento Box",
                description = "Equal compartments with rice, veggies, protein & fruits",
                container = FoodContainer.BENTO_BOX,
                previewColor = Color.parseColor("#A855F7")
            )
        )
    }
}
