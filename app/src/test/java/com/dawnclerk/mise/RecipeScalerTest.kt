package com.dawnclerk.mise

import com.dawnclerk.mise.logic.RecipeScaler
import com.dawnclerk.mise.logic.ScaledIngredient
import com.dawnclerk.mise.model.RecipeCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeScalerTest {

    private val orzo = RecipeCatalog.get("lemon-orzo")!!

    @Test
    fun doublingServingsDoublesEveryQuantity() {
        val scaled = RecipeScaler.scale(orzo, 4)
        assertEquals(360.0, scaled.first { it.item == "orzo" }.quantity, 0.0001)
        assertEquals(1000.0, scaled.first { it.item == "vegetable stock" }.quantity, 0.0001)
        assertEquals(4.0, scaled.first { it.item == "garlic" }.quantity, 0.0001)
    }

    @Test
    fun threeServingsUsesAOnePointFiveFactor() {
        val scaled = RecipeScaler.scale(orzo, 3)
        assertEquals(270.0, scaled.first { it.item == "orzo" }.quantity, 0.0001)
        assertEquals(3.0, scaled.first { it.item == "garlic" }.quantity, 0.0001)
        assertEquals(0.375, scaled.first { it.item == "black pepper" }.quantity, 0.0001)
    }

    @Test
    fun invalidServingsFallBackToOneServing() {
        val scaled = RecipeScaler.scale(orzo, 0)
        assertEquals(90.0, scaled.first { it.item == "orzo" }.quantity, 0.0001)
    }

    @Test
    fun formatsCommonKitchenFractions() {
        assertEquals("1/4", RecipeScaler.formatQuantity(0.25, "tsp"))
        assertEquals("1 1/2", RecipeScaler.formatQuantity(1.5, "tbsp"))
        assertEquals("1/3", RecipeScaler.formatQuantity(0.333333, "tbsp"))
        assertEquals("2/3", RecipeScaler.formatQuantity(0.666667, "tbsp"))
        assertEquals("3/4", RecipeScaler.formatQuantity(0.75, "tsp"))
        assertEquals("1 1/4", RecipeScaler.formatQuantity(1.25, "tbsp"))
        assertEquals("2", RecipeScaler.formatQuantity(2.0, "cloves"))
        assertEquals("1/8", RecipeScaler.formatQuantity(0.125, "tsp"))
    }

    @Test
    fun roundsGramsAndMillilitresToWholeNumbers() {
        assertEquals("38", RecipeScaler.formatQuantity(37.5, "g"))
        assertEquals("180", RecipeScaler.formatQuantity(180.0, "g"))
        assertEquals("1000", RecipeScaler.formatQuantity(1000.0, "ml"))
        assertEquals("167", RecipeScaler.formatQuantity(166.66, "ml"))
    }

    @Test
    fun unusualAmountsFallBackToDecimal() {
        assertEquals("1.2", RecipeScaler.formatQuantity(1.2, "tbsp"))
        assertEquals("0", RecipeScaler.formatQuantity(0.0, "tsp"))
    }

    @Test
    fun ingredientTextIncludesUnitAndNote() {
        assertEquals("2 cloves garlic (minced)", ScaledIngredient(2.0, "cloves", "garlic", "minced").text)
        assertEquals("1 lemon (zest + juice)", ScaledIngredient(1.0, "", "lemon", "zest + juice").text)
        assertEquals("1 1/2 tbsp olive oil", ScaledIngredient(1.5, "tbsp", "olive oil", null).text)
        assertEquals("270 g orzo", ScaledIngredient(270.0, "g", "orzo", null).text)
    }

    @Test
    fun fractionWordsDoNotLeakUnitsIntoTheAmount() {
        val ingredient = ScaledIngredient(1.5, "litre", "vegetable stock", null)
        assertEquals("1 1/2", RecipeScaler.formatQuantity(ingredient.quantity, ingredient.unit))
        assertEquals("1 1/2 litre vegetable stock", ingredient.text)
    }

    @Test
    fun everyRecipeScalesCleanlyForEveryServingCount() {
        RecipeCatalog.recipes.forEach { recipe ->
            for (servings in 1..12) {
                val scaled = RecipeScaler.scale(recipe, servings)
                assertEquals("scaled ingredient count", recipe.ingredients.size, scaled.size)
                scaled.forEach { ingredient ->
                    assertTrue("scaled quantity is positive", ingredient.quantity > 0.0)
                    assertTrue("scaled text is present", ingredient.text.isNotBlank())
                    assertFalse("scaled text has no NaN", ingredient.text.contains("NaN"))
                    assertFalse("scaled text is not zero", ingredient.text.startsWith("0 "))
                }
            }
        }
    }
}
