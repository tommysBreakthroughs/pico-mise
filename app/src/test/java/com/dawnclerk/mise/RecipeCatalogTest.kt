package com.dawnclerk.mise

import com.dawnclerk.mise.model.RecipeCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeCatalogTest {

    @Test
    fun catalogHasAtLeastEightRecipesWithUniqueIds() {
        assertTrue(RecipeCatalog.recipes.size >= 8)
        val ids = RecipeCatalog.recipes.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals(RecipeCatalog.recipes.size, RecipeCatalog.byId.size)
    }

    @Test
    fun everyRecipeIsCompleteAndCookable() {
        RecipeCatalog.recipes.forEach { recipe ->
            assertTrue("${recipe.id}: title", recipe.title.isNotBlank())
            assertTrue("${recipe.id}: subtitle", recipe.subtitle.isNotBlank())
            assertTrue("${recipe.id}: emoji", recipe.emoji.isNotBlank())
            assertTrue("${recipe.id}: minutes", recipe.minutes > 0)
            assertTrue("${recipe.id}: base servings", recipe.baseServings in 1..8)
            assertTrue("${recipe.id}: tags", recipe.tags.isNotEmpty())
            assertTrue("${recipe.id}: tip", recipe.tip.length > 20)
            assertTrue("${recipe.id}: ingredients", recipe.ingredients.size >= 3)
            assertTrue("${recipe.id}: steps", recipe.steps.size >= 3)

            recipe.ingredients.forEach { ingredient ->
                assertTrue("${recipe.id}: quantity", ingredient.quantity > 0.0)
                assertTrue("${recipe.id}: item", ingredient.item.isNotBlank())
            }

            recipe.steps.forEach { step ->
                assertTrue("${recipe.id}: instruction", step.instruction.length > 15)
                val timer = step.timerSeconds
                assertTrue(
                    "${recipe.id}: timer range",
                    timer == null || timer in 1..(8 * 60 * 60),
                )
            }
        }
    }

    @Test
    fun everyRecipeHasAtLeastOneRealTimer() {
        RecipeCatalog.recipes.forEach { recipe ->
            assertTrue("${recipe.id}: no timed step", recipe.steps.any { it.timerSeconds != null })
        }
    }

    @Test
    fun catalogContainsShortTimersForLiveDemos() {
        val shortTimers = RecipeCatalog.recipes.flatMap { recipe ->
            recipe.steps.mapNotNull { step -> step.timerSeconds }
        }.filter { it <= 60 }
        assertTrue("Expected at least one timer of one minute or less", shortTimers.isNotEmpty())
    }

    @Test
    fun lookupByIdReturnsRecipeOrNull() {
        assertNotNull(RecipeCatalog.get("lemon-orzo"))
        assertEquals("Lemon Orzo with Peas", RecipeCatalog.get("lemon-orzo")!!.title)
        assertEquals(null, RecipeCatalog.get("missing"))
    }
}
