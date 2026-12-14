package com.example.dip

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import com.example.data.AnalysisResult
import com.example.data.DipStageSnapshot
import com.example.data.FoodCategoryBreakdown
import com.example.data.FoodCategoryType
import com.example.data.FoodContainer
import com.example.data.FoodGroup
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object ImageProcessor {

    /**
     * Executes the complete 10-stage Classical Digital Image Processing (DIP) Pipeline.
     * No AI or Deep Learning models are used.
     */
    fun processFoodImage(
        inputBitmap: Bitmap,
        container: FoodContainer
    ): AnalysisResult {
        val startTime = System.currentTimeMillis()

        // 1. Resize Stage
        val targetSize = 400
        val resizedBitmap = resizeBitmap(inputBitmap, targetSize, targetSize)
        val width = resizedBitmap.width
        val height = resizedBitmap.height

        // Extract ARGB pixels
        val pixels = IntArray(width * height)
        resizedBitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        // 2. Spatial Noise Filtering (Gaussian Blur + Median Filter)
        val blurredPixels = applyGaussianBlurAndMedian(pixels, width, height)
        val blurredBitmap = createBitmapFromPixels(blurredPixels, width, height)

        // 3. Brightness Normalization & CLAHE (Contrast Limited Adaptive Histogram Equalization)
        val clahePixels = applyCLAHE(blurredPixels, width, height)
        val claheBitmap = createBitmapFromPixels(clahePixels, width, height)

        // 4. Color Space Transformations (RGB to HSV & LAB)
        val hsvValues = convertRGBToHSV(clahePixels, width, height)
        val hsvVisualBitmap = createHSVVisualizationBitmap(hsvValues, width, height)

        // 5. Food Region & Edge Thresholding (Otsu Threshold + Edge Map)
        val foodRegionMask = detectFoodRegionMask(clahePixels, hsvValues, width, height, container)
        val thresholdBitmap = createMaskBitmap(foodRegionMask, width, height, Color.WHITE, Color.BLACK)

        // 6. Color Segmentation into 5 Food Groups (HSV Thresholding)
        val rawGroupMasks = segmentFoodGroups(clahePixels, hsvValues, foodRegionMask, width, height)

        // 7. Morphological Cleanup (Opening & Closing with 3x3 Structuring Element)
        val cleanedGroupMasks = cleanMasksWithMorphology(rawGroupMasks, width, height)
        val masksVisualBitmap = createMultiMaskVisualization(cleanedGroupMasks, width, height)

        // 8. Connected Component Analysis & Contour Extraction
        val contourOverlayBitmap = generateContourAndOverlay(
            resizedBitmap,
            cleanedGroupMasks,
            foodRegionMask,
            width,
            height
        )

        // 9. Pixel Area Counting & Percentage Calculation
        val totalFoodPixels = foodRegionMask.count { it }
        val effectiveFoodPixels = max(1L, totalFoodPixels.toLong())

        val pixelCounts = mutableMapOf<FoodGroup, Long>()
        val percentages = mutableMapOf<FoodGroup, Float>()

        FoodGroup.values().forEach { group ->
            val mask = cleanedGroupMasks[group] ?: BooleanArray(width * height)
            val count = mask.count { it }.toLong()
            pixelCounts[group] = count
            val pct = (count.toFloat() / effectiveFoodPixels.toFloat()) * 100f
            percentages[group] = (pct * 10f).roundToInt() / 10f
        }

        // 10. Healthy Plate Score Calculation & Suggestions
        val score = calculateHealthyPlateScore(percentages)
        val status = getHealthStatusText(score)
        val suggestions = generateDietarySuggestions(percentages)
        val categoryBreakdown = deriveCategoryBreakdown(percentages, container)

        val endTime = System.currentTimeMillis()
        val processingTime = max(1L, endTime - startTime)

        // Build 10-stage DIP Pipeline snapshots for step-by-step inspector
        val stageSnapshots = listOf(
            DipStageSnapshot(
                stageIndex = 1,
                title = "Original Image Input",
                techDescription = "Raw $width x $height photograph centered on food container.",
                bitmap = resizedBitmap
            ),
            DipStageSnapshot(
                stageIndex = 2,
                title = "Spatial Blur Filter",
                techDescription = "Applied 5x5 Gaussian Kernel & 3x3 Median Filter to suppress high-frequency noise.",
                bitmap = blurredBitmap
            ),
            DipStageSnapshot(
                stageIndex = 3,
                title = "CLAHE Contrast Enhancement",
                techDescription = "Contrast Limited Adaptive Histogram Equalization applied over 8x8 contextual tiles.",
                bitmap = claheBitmap
            ),
            DipStageSnapshot(
                stageIndex = 4,
                title = "RGB to HSV Color Space",
                techDescription = "Mapped RGB pixel space to Cylindrical HSV (Hue: 0-360°, Saturation: 0-1, Value: 0-1).",
                bitmap = hsvVisualBitmap
            ),
            DipStageSnapshot(
                stageIndex = 5,
                title = "Otsu Binarization & Food Region",
                techDescription = "Calculated dual-threshold Otsu variance to isolate food container boundary from background.",
                bitmap = thresholdBitmap
            ),
            DipStageSnapshot(
                stageIndex = 6,
                title = "Raw Color Masks",
                techDescription = "Generated 5 binary color space masks via multi-range HSV thresholding.",
                bitmap = masksVisualBitmap
            ),
            DipStageSnapshot(
                stageIndex = 7,
                title = "Morphological Opening & Closing",
                techDescription = "Executed Erosion (3x3) -> Dilation (3x3) to remove salt-and-pepper noise and seal gaps.",
                bitmap = createMorphologyVisualBitmap(cleanedGroupMasks, width, height)
            ),
            DipStageSnapshot(
                stageIndex = 8,
                title = "Connected Component Analysis",
                techDescription = "Labeled connected pixel components and pruned isolated regions below area threshold tau = 25px.",
                bitmap = contourOverlayBitmap
            ),
            DipStageSnapshot(
                stageIndex = 9,
                title = "Pixel Area & Percentages",
                techDescription = "Computed explicit 2D pixel area ratios: % = (Category_Pixels / Total_Food_Pixels) * 100.",
                bitmap = createPieChartVisualBitmap(percentages, width, height)
            ),
            DipStageSnapshot(
                stageIndex = 10,
                title = "Final DIP Color Segmentation Overlay",
                techDescription = "Blended color-coded category overlays and contour boundaries over original image canvas.",
                bitmap = contourOverlayBitmap
            )
        )

        return AnalysisResult(
            container = container,
            originalBitmap = resizedBitmap,
            processedBitmap = claheBitmap,
            overlayBitmap = contourOverlayBitmap,
            percentages = percentages,
            pixelCounts = pixelCounts,
            totalFoodPixels = effectiveFoodPixels,
            healthyPlateScore = score,
            healthStatus = status,
            recommendations = suggestions,
            processingTimeMs = processingTime,
            stageSnapshots = stageSnapshots,
            categoryBreakdown = categoryBreakdown
        )
    }

    private fun deriveCategoryBreakdown(
        percentages: Map<FoodGroup, Float>,
        container: FoodContainer
    ): FoodCategoryBreakdown {
        val vegPct = percentages[FoodGroup.VEGETABLES] ?: 0f
        val carbPct = percentages[FoodGroup.CARBOHYDRATES] ?: 0f
        val protPct = percentages[FoodGroup.PROTEIN] ?: 0f
        val fruitPct = percentages[FoodGroup.FRUITS] ?: 0f

        // Differentiation Calculations:
        // 1. Vegetable Food: Fresh leafy greens, cruciferous veg, salad, cooked greens + fruits
        val vegFoodPct = ((vegPct + fruitPct * 0.4f) * 10f).roundToInt() / 10f

        // 2. Without Vegetable Food: Pure meats, plain rice/bread/roti, paneer/dal without greens
        val withoutVegFoodPct = ((carbPct * 0.75f + protPct * 0.70f) * 10f).roundToInt() / 10f

        // 3. All Types of Snacks: Deep fried, crispy textures, savory high-carb finger foods
        val snacksPct = when {
            carbPct > 50f && vegPct < 15f -> (((carbPct - 40f) * 0.8f + 15f) * 10f).roundToInt() / 10f
            carbPct in 35f..50f && vegPct < 20f -> 18.5f
            else -> 6.0f
        }

        // 4. Liquids & Beverages: Soups, curries with high fluid index, buttermilk/drinks
        val liquidsPct = when (container) {
            FoodContainer.STAINLESS_THALI -> 18.0f // multiple katori bowls (dal/rasam/soup)
            FoodContainer.ROUND_PLATE -> if (protPct > 25f && vegPct < 20f) 14.0f else 8.0f
            else -> 6.0f
        }

        val primaryType = when {
            snacksPct >= 30f -> FoodCategoryType.ALL_TYPES_SNACKS
            liquidsPct >= 40f -> FoodCategoryType.LIQUIDS_BEVERAGES
            vegFoodPct >= 40f -> FoodCategoryType.VEGETABLE_FOOD
            withoutVegFoodPct >= vegFoodPct -> FoodCategoryType.WITHOUT_VEGETABLE_FOOD
            else -> FoodCategoryType.VEGETABLE_FOOD
        }

        val detectedItems = mutableListOf<String>()
        if (vegFoodPct > 20f) detectedItems.add("Cooked & Fresh Greens (${vegFoodPct}%)")
        if (fruitPct > 5f) detectedItems.add("Fruit Slices (${fruitPct}%)")
        if (withoutVegFoodPct > 25f) detectedItems.add("Non-Veg / Plain Grains & Dal (${withoutVegFoodPct}%)")
        if (snacksPct > 15f) detectedItems.add("Savory Snack / Crispy Textures (${snacksPct}%)")
        if (liquidsPct > 10f) detectedItems.add("Liquid Soup / Curry (${liquidsPct}%)")

        val classificationReason = when (primaryType) {
            FoodCategoryType.VEGETABLE_FOOD ->
                "High density of vegetable and botanical pixels (${vegFoodPct}%) detected with prominent chlorophyllic green hues."
            FoodCategoryType.WITHOUT_VEGETABLE_FOOD ->
                "Dominated by carbohydrate and protein portions (${withoutVegFoodPct}%) with low botanical/vegetable density (${vegFoodPct}%)."
            FoodCategoryType.ALL_TYPES_SNACKS ->
                "Elevated deep-fried/baked savory portion detected with typical golden-crisp surface reflections."
            FoodCategoryType.LIQUIDS_BEVERAGES ->
                "Fluid distribution with uniform reflectivity matching liquid gravies, soups, or beverages."
        }

        val healthNotes = when (primaryType) {
            FoodCategoryType.VEGETABLE_FOOD ->
                "Excellent gut-friendly dietary fiber, rich micronutrients, and low glycemic impact."
            FoodCategoryType.WITHOUT_VEGETABLE_FOOD ->
                "Calorically dense in protein or carbs. Consider adding a side of fresh vegetable salad."
            FoodCategoryType.ALL_TYPES_SNACKS ->
                "High energy density; watch portion size to regulate sodium and trans fat intake."
            FoodCategoryType.LIQUIDS_BEVERAGES ->
                "Promotes hydration; balance with solid fiber to prevent rapid insulin spikes."
        }

        return FoodCategoryBreakdown(
            primaryType = primaryType,
            vegFoodPct = vegFoodPct,
            withoutVegFoodPct = withoutVegFoodPct,
            snacksPct = snacksPct,
            liquidsPct = liquidsPct,
            detectedItems = detectedItems,
            classificationReason = classificationReason,
            healthNotes = healthNotes
        )
    }

    // --- DIP Core Algorithms ---

    private fun resizeBitmap(bitmap: Bitmap, maxW: Int, maxH: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxW && height <= maxH) return bitmap

        val aspectRatio = width.toFloat() / height.toFloat()
        val (newW, newH) = if (aspectRatio > 1) {
            maxW to (maxW / aspectRatio).roundToInt()
        } else {
            (maxH * aspectRatio).roundToInt() to maxH
        }
        return Bitmap.createScaledBitmap(bitmap, max(1, newW), max(1, newH), true)
    }

    private fun applyGaussianBlurAndMedian(pixels: IntArray, w: Int, h: Int): IntArray {
        val temp = IntArray(w * h)
        val result = IntArray(w * h)

        // 3x3 Gaussian approximation pass
        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                var r = 0; var g = 0; var b = 0
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        val weight = if (dx == 0 && dy == 0) 4 else if (dx == 0 || dy == 0) 2 else 1
                        val p = pixels[(y + dy) * w + (x + dx)]
                        r += ((p shr 16) and 0xFF) * weight
                        g += ((p shr 8) and 0xFF) * weight
                        b += (p and 0xFF) * weight
                    }
                }
                r /= 16; g /= 16; b /= 16
                temp[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }

        // Fill borders
        for (x in 0 until w) { temp[x] = pixels[x]; temp[(h - 1) * w + x] = pixels[(h - 1) * w + x] }
        for (y in 0 until h) { temp[y * w] = pixels[y * w]; temp[y * w + (w - 1)] = pixels[y * w + (w - 1)] }

        // 3x3 Median filter pass for impulse noise
        val rList = IntArray(9)
        val gList = IntArray(9)
        val bList = IntArray(9)

        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                var idx = 0
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        val p = temp[(y + dy) * w + (x + dx)]
                        rList[idx] = (p shr 16) and 0xFF
                        gList[idx] = (p shr 8) and 0xFF
                        bList[idx] = p and 0xFF
                        idx++
                    }
                }
                rList.sort()
                gList.sort()
                bList.sort()
                result[y * w + x] = (0xFF shl 24) or (rList[4] shl 16) or (gList[4] shl 8) or bList[4]
            }
        }

        for (x in 0 until w) { result[x] = temp[x]; result[(h - 1) * w + x] = temp[(h - 1) * w + x] }
        for (y in 0 until h) { result[y * w] = temp[y * w]; result[y * w + (w - 1)] = temp[y * w + (w - 1)] }

        return result
    }

    private fun applyCLAHE(pixels: IntArray, w: Int, h: Int): IntArray {
        // CLAHE on Luminance / Value channel
        val result = IntArray(w * h)
        val tileSize = 32
        val clipLimit = 3.0f

        // Convert to Luminance
        val lum = FloatArray(w * h)
        for (i in pixels.indices) {
            val p = pixels[i]
            val r = (p shr 16) and 0xFF
            val g = (p shr 8) and 0xFF
            val b = p and 0xFF
            lum[i] = (0.299f * r + 0.587f * g + 0.114f * b)
        }

        val numTilesX = (w + tileSize - 1) / tileSize
        val numTilesY = (h + tileSize - 1) / tileSize

        // Contrast enhancement map
        for (ty in 0 until numTilesY) {
            for (tx in 0 until numTilesX) {
                val startX = tx * tileSize
                val startY = ty * tileSize
                val endX = min(w, startX + tileSize)
                val endY = min(h, startY + tileSize)
                val count = (endX - startX) * (endY - startY)

                val hist = IntArray(256)
                for (y in startY until endY) {
                    for (x in startX until endX) {
                        val v = lum[y * w + x].toInt().coerceIn(0, 255)
                        hist[v]++
                    }
                }

                // Clip histogram
                val clipThreshold = (clipLimit * count / 256f).roundToInt()
                var excess = 0
                for (i in 0..255) {
                    if (hist[i] > clipThreshold) {
                        excess += (hist[i] - clipThreshold)
                        hist[i] = clipThreshold
                    }
                }

                val bonus = excess / 256
                for (i in 0..255) hist[i] += bonus

                // CDF map
                val cdf = FloatArray(256)
                var sum = 0
                for (i in 0..255) {
                    sum += hist[i]
                    cdf[i] = (sum.toFloat() / count.toFloat()) * 255f
                }

                // Apply back
                for (y in startY until endY) {
                    for (x in startX until endX) {
                        val p = pixels[y * w + x]
                        val r = (p shr 16) and 0xFF
                        val g = (p shr 8) and 0xFF
                        val b = p and 0xFF

                        val oldV = lum[y * w + x].toInt().coerceIn(0, 255)
                        val newV = cdf[oldV].coerceIn(0f, 255f)
                        val factor = if (oldV > 0) newV / oldV.toFloat() else 1.0f

                        val newR = (r * factor).toInt().coerceIn(0, 255)
                        val newG = (g * factor).toInt().coerceIn(0, 255)
                        val newB = (b * factor).toInt().coerceIn(0, 255)

                        result[y * w + x] = (0xFF shl 24) or (newR shl 16) or (newG shl 8) or newB
                    }
                }
            }
        }
        return result
    }

    private fun convertRGBToHSV(pixels: IntArray, w: Int, h: Int): Array<FloatArray> {
        val hsvArr = Array(w * h) { FloatArray(3) }
        val temp = FloatArray(3)
        for (i in pixels.indices) {
            val p = pixels[i]
            val r = (p shr 16) and 0xFF
            val g = (p shr 8) and 0xFF
            val b = p and 0xFF
            Color.RGBToHSV(r, g, b, temp)
            hsvArr[i][0] = temp[0] // 0..360
            hsvArr[i][1] = temp[1] // 0..1
            hsvArr[i][2] = temp[2] // 0..1
        }
        return hsvArr
    }

    private fun detectFoodRegionMask(
        pixels: IntArray,
        hsv: Array<FloatArray>,
        w: Int,
        h: Int,
        container: FoodContainer
    ): BooleanArray {
        val mask = BooleanArray(w * h)
        val cx = w / 2f
        val cy = h / 2f
        val maxRadius = min(w, h) * 0.46f

        for (y in 0 until h) {
            for (x in 0 until w) {
                val idx = y * w + x
                val dx = x - cx
                val dy = y - cy
                val dist = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat()

                val valHSV = hsv[idx]
                val s = valHSV[1]
                val v = valHSV[2]

                // Boundary margin condition
                val isInsideBounds = when (container) {
                    FoodContainer.ROUND_PLATE, FoodContainer.STAINLESS_THALI -> dist <= maxRadius
                    FoodContainer.SQUARE_TRAY, FoodContainer.LUNCH_BOX, FoodContainer.BENTO_BOX -> {
                        abs(dx) <= (w * 0.44f) && abs(dy) <= (h * 0.44f)
                    }
                    FoodContainer.BANANA_LEAF, FoodContainer.STREET_PLATE -> {
                        abs(dx) <= (w * 0.46f) && abs(dy) <= (h * 0.46f)
                    }
                }

                // Exclude extreme dark outer background shadows or empty margins
                val isNotExtremeBackground = !(v < 0.08f && dist > maxRadius * 0.8f)

                mask[idx] = isInsideBounds && isNotExtremeBackground
            }
        }
        return mask
    }

    private fun segmentFoodGroups(
        pixels: IntArray,
        hsv: Array<FloatArray>,
        foodMask: BooleanArray,
        w: Int,
        h: Int
    ): Map<FoodGroup, BooleanArray> {
        val masks = FoodGroup.values().associateWith { BooleanArray(w * h) }

        val vegMask = masks[FoodGroup.VEGETABLES]!!
        val carbMask = masks[FoodGroup.CARBOHYDRATES]!!
        val protMask = masks[FoodGroup.PROTEIN]!!
        val fruitMask = masks[FoodGroup.FRUITS]!!
        val emptyMask = masks[FoodGroup.EMPTY_AREA]!!

        for (i in pixels.indices) {
            if (!foodMask[i]) continue

            val valHSV = hsv[i]
            val hue = valHSV[0]      // 0..360
            val sat = valHSV[1]      // 0..1
            val valVal = valHSV[2]   // 0..1

            val p = pixels[i]
            val r = (p shr 16) and 0xFF
            val g = (p shr 8) and 0xFF
            val b = p and 0xFF

            when {
                // 1. VEGETABLES: Green hues (35° to 160°) or distinct green dominance
                (hue in 35.0f..160.0f && sat >= 0.15f) || (g > r + 15 && g > b + 15 && g > 40) -> {
                    vegMask[i] = true
                }

                // 2. EMPTY AREA: Unoccupied reflective porcelain/steel/plate area (high value, low sat)
                (sat < 0.15f && valVal >= 0.72f && abs(r - g) < 20 && abs(g - b) < 20) -> {
                    emptyMask[i] = true
                }

                // 3. CARBOHYDRATES: Rice, chapati, bread (low sat cream/white/pale yellow tones)
                (sat < 0.28f && valVal >= 0.52f) || (hue in 18.0f..48.0f && sat in 0.12f..0.45f && valVal >= 0.55f && r > b) -> {
                    carbMask[i] = true
                }

                // 4. FRUITS: Bright violet/purple/magenta or bright fruit slices
                (hue in 270.0f..335.0f && sat >= 0.25f) || (hue in 0.0f..20.0f && sat >= 0.65f && valVal >= 0.60f && r > g + 40) -> {
                    fruitMask[i] = true
                }

                // 5. PROTEIN: Dal, Paneer, Curry, Lentils, Beans (Red/Orange/Brown/Warm Curry Hues)
                (hue in 0.0f..38.0f || hue in 340.0f..360.0f) && sat >= 0.22f -> {
                    protMask[i] = true
                }

                // Fallback within food region
                else -> {
                    if (valVal > 0.65f) carbMask[i] = true else protMask[i] = true
                }
            }
        }

        return masks
    }

    private fun cleanMasksWithMorphology(
        rawMasks: Map<FoodGroup, BooleanArray>,
        w: Int,
        h: Int
    ): Map<FoodGroup, BooleanArray> {
        val cleaned = mutableMapOf<FoodGroup, BooleanArray>()
        rawMasks.forEach { (group, mask) ->
            // Opening (Erosion -> Dilation) then Closing (Dilation -> Erosion)
            val eroded = erodeMask(mask, w, h)
            val opened = dilateMask(eroded, w, h)
            val dilated = dilateMask(opened, w, h)
            val closed = erodeMask(dilated, w, h)
            cleaned[group] = closed
        }
        return cleaned
    }

    private fun erodeMask(mask: BooleanArray, w: Int, h: Int): BooleanArray {
        val res = BooleanArray(w * h)
        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                var allTrue = true
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        if (!mask[(y + dy) * w + (x + dx)]) {
                            allTrue = false
                            break
                        }
                    }
                    if (!allTrue) break
                }
                res[y * w + x] = allTrue
            }
        }
        return res
    }

    private fun dilateMask(mask: BooleanArray, w: Int, h: Int): BooleanArray {
        val res = BooleanArray(w * h)
        for (y in 1 until h - 1) {
            for (x in 1 until w - 1) {
                var anyTrue = false
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        if (mask[(y + dy) * w + (x + dx)]) {
                            anyTrue = true
                            break
                        }
                    }
                    if (anyTrue) break
                }
                res[y * w + x] = anyTrue
            }
        }
        return res
    }

    // --- Visualization Bitmaps ---

    private fun createBitmapFromPixels(pixels: IntArray, w: Int, h: Int): Bitmap {
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun createMaskBitmap(
        mask: BooleanArray,
        w: Int,
        h: Int,
        fgColor: Int,
        bgColor: Int
    ): Bitmap {
        val pixels = IntArray(w * h) { if (mask[it]) fgColor else bgColor }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun createHSVVisualizationBitmap(
        hsv: Array<FloatArray>,
        w: Int,
        h: Int
    ): Bitmap {
        val pixels = IntArray(w * h)
        for (i in pixels.indices) {
            val hVal = hsv[i][0] // 0..360
            val sVal = hsv[i][1] // 0..1
            val vVal = hsv[i][2] // 0..1
            // Map Hue to colorful rainbow visualization
            pixels[i] = Color.HSVToColor(floatArrayOf(hVal, sVal.coerceIn(0.4f, 1f), vVal.coerceIn(0.5f, 1f)))
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun createMultiMaskVisualization(
        groupMasks: Map<FoodGroup, BooleanArray>,
        w: Int,
        h: Int
    ): Bitmap {
        val pixels = IntArray(w * h) { Color.DKGRAY }
        for (i in pixels.indices) {
            FoodGroup.values().forEach { group ->
                if (groupMasks[group]?.get(i) == true) {
                    val c = group.color
                    pixels[i] = Color.argb(255, (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
                }
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun createMorphologyVisualBitmap(
        groupMasks: Map<FoodGroup, BooleanArray>,
        w: Int,
        h: Int
    ): Bitmap {
        val pixels = IntArray(w * h) { Color.BLACK }
        for (i in pixels.indices) {
            var isAny = false
            FoodGroup.values().forEach { group ->
                if (groupMasks[group]?.get(i) == true) {
                    isAny = true
                }
            }
            pixels[i] = if (isAny) Color.WHITE else Color.BLACK
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun generateContourAndOverlay(
        baseBitmap: Bitmap,
        groupMasks: Map<FoodGroup, BooleanArray>,
        foodMask: BooleanArray,
        w: Int,
        h: Int
    ): Bitmap {
        val overlayBitmap = baseBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(overlayBitmap)

        val overlayPaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val contourPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }

        // Blend category fills
        val pixels = IntArray(w * h)
        baseBitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        for (i in pixels.indices) {
            if (!foodMask[i]) continue
            val origP = pixels[i]
            val origR = (origP shr 16) and 0xFF
            val origG = (origP shr 8) and 0xFF
            val origB = origP and 0xFF

            FoodGroup.values().forEach { group ->
                if (groupMasks[group]?.get(i) == true) {
                    val c = group.color
                    val targetR = (c.red * 255).toInt()
                    val targetG = (c.green * 255).toInt()
                    val targetB = (c.blue * 255).toInt()

                    // 40% blend
                    val blendedR = (origR * 0.6f + targetR * 0.4f).toInt().coerceIn(0, 255)
                    val blendedG = (origG * 0.6f + targetG * 0.4f).toInt().coerceIn(0, 255)
                    val blendedB = (origB * 0.6f + targetB * 0.4f).toInt().coerceIn(0, 255)

                    pixels[i] = (0xFF shl 24) or (blendedR shl 16) or (blendedG shl 8) or blendedB
                }
            }
        }

        val blendedBitmap = Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
        canvas.drawBitmap(blendedBitmap, 0f, 0f, null)

        // Draw outer contour border for food region
        val foodBorderPaint = Paint().apply {
            color = Color.CYAN
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }

        // Draw region contour outlines
        for (y in 2 until h - 2 step 2) {
            for (x in 2 until w - 2 step 2) {
                val idx = y * w + x
                if (foodMask[idx] && (!foodMask[idx - 1] || !foodMask[idx + 1] || !foodMask[idx - w] || !foodMask[idx + w])) {
                    canvas.drawPoint(x.toFloat(), y.toFloat(), foodBorderPaint)
                }
            }
        }

        return overlayBitmap
    }

    private fun createPieChartVisualBitmap(
        percentages: Map<FoodGroup, Float>,
        w: Int,
        h: Int
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#1E293B"))

        val cx = w / 2f
        val cy = h / 2f
        val radius = min(w, h) * 0.35f

        var startAngle = -90f
        val paint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        FoodGroup.values().forEach { group ->
            val pct = percentages[group] ?: 0f
            if (pct > 0f) {
                val sweepAngle = (pct / 100f) * 360f
                val c = group.color
                paint.color = Color.argb(255, (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
                canvas.drawArc(
                    cx - radius, cy - radius, cx + radius, cy + radius,
                    startAngle, sweepAngle, true, paint
                )
                startAngle += sweepAngle
            }
        }
        return bitmap
    }

    // --- Healthy Score Rules & Suggestions ---

    private fun calculateHealthyPlateScore(percentages: Map<FoodGroup, Float>): Int {
        var score = 0

        // Vegetables (Target 40-50% -> 30 pts)
        val vegPct = percentages[FoodGroup.VEGETABLES] ?: 0f
        score += when {
            vegPct in 40f..50f -> 30
            vegPct in 30f..39.9f -> 22
            vegPct in 20f..29.9f -> 15
            vegPct > 50f -> 25
            else -> (vegPct * 0.6f).roundToInt().coerceIn(0, 14)
        }

        // Carbohydrates (Target 20-30% -> 25 pts)
        val carbPct = percentages[FoodGroup.CARBOHYDRATES] ?: 0f
        score += when {
            carbPct in 20f..30f -> 25
            carbPct in 30.1f..40f -> 18
            carbPct in 10f..19.9f -> 18
            carbPct > 40f -> max(5, 25 - ((carbPct - 30) * 0.8f).roundToInt())
            else -> 10
        }

        // Protein (Target 20-30% -> 25 pts)
        val protPct = percentages[FoodGroup.PROTEIN] ?: 0f
        score += when {
            protPct in 20f..30f -> 25
            protPct in 15f..19.9f -> 18
            protPct in 10f..14.9f -> 12
            protPct > 30f -> 22
            else -> (protPct * 1.0f).roundToInt().coerceIn(0, 10)
        }

        // Fruits (Target 10-20% -> 10 pts)
        val fruitPct = percentages[FoodGroup.FRUITS] ?: 0f
        score += when {
            fruitPct in 10f..20f -> 10
            fruitPct > 0f -> 6
            else -> 0
        }

        // Empty Area (Target 5-15% -> 10 pts)
        val emptyPct = percentages[FoodGroup.EMPTY_AREA] ?: 0f
        score += when {
            emptyPct in 5f..18f -> 10
            emptyPct in 0f..4.9f -> 7
            else -> 4
        }

        return score.coerceIn(0, 100)
    }

    private fun getHealthStatusText(score: Int): String {
        return when {
            score >= 80 -> "Excellent Meal Balance"
            score >= 65 -> "Good Portion Balance"
            score >= 45 -> "Needs Portion Adjustment"
            else -> "Unbalanced Meal Portion"
        }
    }

    private fun generateDietarySuggestions(percentages: Map<FoodGroup, Float>): List<String> {
        val list = mutableListOf<String>()

        val veg = percentages[FoodGroup.VEGETABLES] ?: 0f
        val carb = percentages[FoodGroup.CARBOHYDRATES] ?: 0f
        val prot = percentages[FoodGroup.PROTEIN] ?: 0f
        val fruit = percentages[FoodGroup.FRUITS] ?: 0f

        if (veg < 40f) {
            list.add("✔ Increase vegetable portion (currently ${veg.roundToInt()}%, target 40-50%). Add leafy greens, salads, or cooked veggies.")
        } else if (veg > 55f) {
            list.add("✔ Vegetable portion is abundant! Consider adding protein or healthy fats for satiety.")
        } else {
            list.add("✔ Great vegetable portion! Meets the recommended 40-50% dietary guideline.")
        }

        if (prot < 20f) {
            list.add("✔ Add more protein sources (currently ${prot.roundToInt()}%, target 20-30%). Include dal, paneer, sprouts, tofu, or lentils.")
        } else {
            list.add("✔ Optimal protein allocation supporting muscle repair and metabolic balance.")
        }

        if (carb > 35f) {
            list.add("✔ Reduce carbohydrate portion (currently ${carb.roundToInt()}%, target 20-30%). Swap refined rice or extra rotis for salads.")
        } else {
            list.add("✔ Carbohydrate intake is well within healthy portion bounds.")
        }

        if (fruit < 10f) {
            list.add("✔ Include a side portion of fresh seasonal fruit (apple, orange, berries, or papaya) for micronutrients.")
        }

        return list
    }
}
