package com.example.recipebook.model

sealed interface RecipeListItem {
    val id: String

    data class Header(val flavor: Flavor) : RecipeListItem {
        override val id: String = "header_${flavor.name}"
    }

    data class RecipeItem(val recipe: Recipe) : RecipeListItem {
        override val id: String = recipe.id
    }
}
