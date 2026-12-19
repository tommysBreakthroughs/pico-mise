package com.dawnclerk.mise.model

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    ADVANCED("Advanced"),
}

data class Ingredient(
    val quantity: Double,
    val unit: String,
    val item: String,
    val note: String? = null,
)

data class RecipeStep(
    val instruction: String,
    val timerSeconds: Int? = null,
) {
    val hasTimer: Boolean get() = timerSeconds != null
}

data class Recipe(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val minutes: Int,
    val baseServings: Int,
    val difficulty: Difficulty,
    val tags: List<String>,
    val ingredients: List<Ingredient>,
    val steps: List<RecipeStep>,
    val tip: String,
)
