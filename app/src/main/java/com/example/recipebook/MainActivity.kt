package com.example.recipebook

import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.recipebook.databinding.ActivityMainBinding
import com.example.recipebook.model.Flavor
import com.example.recipebook.model.Recipe
import com.example.recipebook.model.RecipeListItem
import com.example.recipebook.ui.RecipeAdapter
import com.example.recipebook.ui.RecipeViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var adapter: RecipeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupButtons()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = RecipeAdapter { recipe ->
            showRecipeDialog(recipe)
        }

        binding.mainRecipesList.layoutManager = LinearLayoutManager(this)
        binding.mainRecipesList.adapter = adapter

        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun getSwipeDirs(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                if (viewHolder is RecipeAdapter.HeaderViewHolder) {
                    return 0
                }
                return super.getSwipeDirs(recyclerView, viewHolder)
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val item = adapter.currentList.getOrNull(position)
                    if (item is RecipeListItem.RecipeItem) {
                        val recipe = item.recipe
                        val originalIndex = viewModel.deleteRecipe(recipe)

                        Snackbar.make(
                            binding.root,
                            "\"${recipe.title}\" deleted",
                            Snackbar.LENGTH_LONG
                        ).setAction("Undo") {
                            viewModel.restoreRecipe(recipe, originalIndex)
                        }.show()
                    }
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                if (dX != 0f && viewHolder is RecipeAdapter.RecipeViewHolder) {
                    val background = ColorDrawable(ContextCompat.getColor(recyclerView.context, R.color.swipe_delete_bg))
                    val trashIcon = ContextCompat.getDrawable(recyclerView.context, R.drawable.ic_trash)

                    if (trashIcon != null) {
                        val iconMargin = (itemView.height - trashIcon.intrinsicHeight) / 2
                        val iconTop = itemView.top + iconMargin
                        val iconBottom = iconTop + trashIcon.intrinsicHeight

                        if (dX > 0) { // Swiping right
                            background.setBounds(itemView.left, itemView.top, itemView.left + dX.toInt(), itemView.bottom)
                            val iconLeft = itemView.left + iconMargin
                            val iconRight = iconLeft + trashIcon.intrinsicWidth
                            trashIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                        } else { // Swiping left
                            background.setBounds(itemView.right + dX.toInt(), itemView.top, itemView.right, itemView.bottom)
                            val iconRight = itemView.right - iconMargin
                            val iconLeft = iconRight - trashIcon.intrinsicWidth
                            trashIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                        }

                        background.draw(c)
                        trashIcon.draw(c)
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }

        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.mainRecipesList)
    }

    private fun setupButtons() {
        binding.mainAddSavoryButton.setOnClickListener {
            addRecipe(Flavor.SAVORY)
        }

        binding.mainAddSweetButton.setOnClickListener {
            addRecipe(Flavor.SWEET)
        }
    }

    private fun addRecipe(flavor: Flavor) {
        val titleText = binding.mainRecipeTitle.text?.toString()?.trim().orEmpty()
        val descText = binding.mainRecipeDescription.text?.toString()?.trim().orEmpty()

        if (titleText.isEmpty()) {
            binding.titleInputLayout.error = "Title required"
            return
        } else {
            binding.titleInputLayout.error = null
        }

        val recipe = Recipe(
            title = titleText,
            description = descText.ifEmpty { "No description provided." },
            flavor = flavor
        )

        viewModel.addRecipe(recipe)

        binding.mainRecipeTitle.text?.clear()
        binding.mainRecipeDescription.text?.clear()
        binding.mainRecipeTitle.clearFocus()
        binding.mainRecipeDescription.clearFocus()

        hideKeyboard()
    }

    private fun hideKeyboard() {
        val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        currentFocus?.let { view ->
            inputMethodManager?.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    private fun showRecipeDialog(recipe: Recipe) {
        val flavorEmoji = if (recipe.flavor == Flavor.SAVORY) "🥘" else "🍰"
        MaterialAlertDialogBuilder(this)
            .setTitle("$flavorEmoji ${recipe.title}")
            .setMessage(recipe.description)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.recipeList.observe(this) { list ->
            adapter.submitList(list)

            val recipeCount = viewModel.getRecipeCount()
            binding.toolbarSubtitle.text = when (recipeCount) {
                0 -> "0 recipes saved"
                1 -> "1 recipe saved"
                else -> "$recipeCount recipes saved"
            }

            if (list.isEmpty()) {
                binding.emptyStateView.visibility = View.VISIBLE
                binding.mainRecipesList.visibility = View.GONE
            } else {
                binding.emptyStateView.visibility = View.GONE
                binding.mainRecipesList.visibility = View.VISIBLE
            }
        }
    }
}
