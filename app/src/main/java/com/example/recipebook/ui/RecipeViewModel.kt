package com.example.recipebook.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.recipebook.model.Flavor
import com.example.recipebook.model.Recipe
import com.example.recipebook.model.RecipeListItem

class RecipeViewModel : ViewModel() {

    private val recipeListInternal = mutableListOf<Recipe>()

    private val _recipeListLiveData = MutableLiveData<List<RecipeListItem>>()
    val recipeList: LiveData<List<RecipeListItem>> get() = _recipeListLiveData

    init {
        recipeListInternal.addAll(getInitialRecipes())
        updateDisplayList()
    }

    fun addRecipe(recipe: Recipe) {
        recipeListInternal.add(0, recipe)
        updateDisplayList()
    }

    fun deleteRecipe(recipe: Recipe): Int {
        val index = recipeListInternal.indexOfFirst { it.id == recipe.id }
        if (index != -1) {
            recipeListInternal.removeAt(index)
            updateDisplayList()
        }
        return index
    }

    fun restoreRecipe(recipe: Recipe, index: Int) {
        if (index in 0..recipeListInternal.size) {
            recipeListInternal.add(index, recipe)
        } else {
            recipeListInternal.add(recipe)
        }
        updateDisplayList()
    }

    fun getRecipeCount(): Int {
        return recipeListInternal.size
    }

    private fun updateDisplayList() {
        val savoryRecipes = recipeListInternal.filter { it.flavor == Flavor.SAVORY }
        val sweetRecipes = recipeListInternal.filter { it.flavor == Flavor.SWEET }

        val displayList = mutableListOf<RecipeListItem>()

        if (savoryRecipes.isNotEmpty()) {
            displayList.add(RecipeListItem.Header(Flavor.SAVORY))
            displayList.addAll(savoryRecipes.map { RecipeListItem.RecipeItem(it) })
        }

        if (sweetRecipes.isNotEmpty()) {
            displayList.add(RecipeListItem.Header(Flavor.SWEET))
            displayList.addAll(sweetRecipes.map { RecipeListItem.RecipeItem(it) })
        }

        _recipeListLiveData.value = displayList
    }

    private fun getInitialRecipes(): List<Recipe> {
        return listOf(
            Recipe(
                title = "Garlic Butter Pasta",
                description = "Simple 15-minute spaghetti with minced garlic, extra virgin olive oil, fresh parsley, and grated parmesan cheese.",
                flavor = Flavor.SAVORY
            ),
            Recipe(
                title = "Avocado Toast",
                description = "Toasted sourdough topped with mashed avocado, cherry tomatoes, microgreens, and a sprinkle of red pepper flakes.",
                flavor = Flavor.SAVORY
            ),
            Recipe(
                title = "Berry Pancakes",
                description = "Fluffy buttermilk pancakes served with fresh blueberry syrup, whipped cream, and powdered sugar.",
                flavor = Flavor.SWEET
            ),
            Recipe(
                title = "Chocolate Lava Cake",
                description = "Warm chocolate cake with a rich gooey center, served with a scoop of vanilla bean ice cream.",
                flavor = Flavor.SWEET
            )
        )
    }
}
