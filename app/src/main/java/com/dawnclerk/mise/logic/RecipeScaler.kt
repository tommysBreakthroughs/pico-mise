package com.dawnclerk.mise.logic

import com.dawnclerk.mise.model.Ingredient
import com.dawnclerk.mise.model.Recipe
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

data class ScaledIngredient(
    val quantity: Double,
    val unit: String,
    val item: String,
    val note: String?,
) {
    val amount: String
        get() = RecipeScaler.formatQuantity(quantity, unit) +
            if (unit.isNotBlank()) " $unit" else ""

    val text: String
        get() = buildString {
            append(amount)
            append(' ')
            append(item)
            if (!note.isNullOrBlank()) append(" (").append(note).append(')')
        }
}

object RecipeScaler {

    private val FRACTIONS: List<Pair<Double, String>> = listOf(
        0.0 to "",
        0.125 to "1/8",
        0.25 to "1/4",
        1.0 / 3.0 to "1/3",
        0.375 to "3/8",
        0.5 to "1/2",
        0.625 to "5/8",
        2.0 / 3.0 to "2/3",
        0.75 to "3/4",
        0.875 to "7/8",
    )

    /**
     * Returns ingredients scaled from the recipe's base servings to [servings].
     * Invalid serving counts fall back to at least one serving.
     */
    fun scale(recipe: Recipe, servings: Int): List<ScaledIngredient> {
        val target = servings.coerceAtLeast(1)
        val factor = target.toDouble() / recipe.baseServings.toDouble()
        return recipe.ingredients.map { ingredient ->
            ScaledIngredient(
                quantity = ingredient.quantity * factor,
                unit = ingredient.unit,
                item = ingredient.item,
                note = ingredient.note,
            )
        }
    }

    /**
     * Formats a quantity for a cook. Grams and millilitres are rounded to the
     * nearest whole number; spoons, cups and counts use the nearest common
     * kitchen fraction.
     */
    fun formatQuantity(quantity: Double, unit: String = ""): String {
        if (quantity <= 0.0) return "0"

        if (unit.equals("g", ignoreCase = true) || unit.equals("ml", ignoreCase = true)) {
            return quantity.roundToInt().toString()
        }

        val whole = floor(quantity + 1e-9).toInt()
        val fraction = quantity - whole

        if (abs(fraction - 1.0) <= 0.015) return (whole + 1).toString()

        val nearest = FRACTIONS.minByOrNull { abs(it.first - fraction) }!!
        if (abs(nearest.first - fraction) <= 0.015) {
            val fractionText = nearest.second
            return when {
                fractionText.isEmpty() -> whole.toString()
                whole == 0 -> fractionText
                else -> "$whole $fractionText"
            }
        }

        val rounded = quantity.roundToInt()
        if (abs(quantity - rounded) < 0.005) return rounded.toString()
        return String.format(Locale.US, "%.1f", quantity).trimEnd('0').trimEnd('.')
    }
}
