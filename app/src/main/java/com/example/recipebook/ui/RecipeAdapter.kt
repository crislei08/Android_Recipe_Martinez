package com.example.recipebook.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.recipebook.R
import com.example.recipebook.databinding.ItemFlavorTitleBinding
import com.example.recipebook.databinding.ItemRecipeBinding
import com.example.recipebook.model.Flavor
import com.example.recipebook.model.Recipe
import com.example.recipebook.model.RecipeListItem

class RecipeAdapter(
    private val onRecipeClick: (Recipe) -> Unit
) : ListAdapter<RecipeListItem, RecyclerView.ViewHolder>(RecipeDiffCallback()) {

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_RECIPE = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is RecipeListItem.Header -> VIEW_TYPE_HEADER
            is RecipeListItem.RecipeItem -> VIEW_TYPE_RECIPE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_HEADER) {
            val binding = ItemFlavorTitleBinding.inflate(inflater, parent, false)
            HeaderViewHolder(binding)
        } else {
            val binding = ItemRecipeBinding.inflate(inflater, parent, false)
            RecipeViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is RecipeListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is RecipeListItem.RecipeItem -> (holder as RecipeViewHolder).bind(item.recipe)
        }
    }

    class HeaderViewHolder(
        private val binding: ItemFlavorTitleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(header: RecipeListItem.Header) {
            val context = binding.root.context
            if (header.flavor == Flavor.SAVORY) {
                binding.flavorTitleText.text = "🥘 SAVORY RECIPES"
                binding.flavorTitleText.setTextColor(ContextCompat.getColor(context, R.color.savory_green))
                binding.flavorChipCard.setCardBackgroundColor(ContextCompat.getColor(context, R.color.savory_green_tint))
            } else {
                binding.flavorTitleText.text = "🍰 SWEET RECIPES"
                binding.flavorTitleText.setTextColor(ContextCompat.getColor(context, R.color.sweet_pink))
                binding.flavorChipCard.setCardBackgroundColor(ContextCompat.getColor(context, R.color.sweet_pink_tint))
            }
        }
    }

    inner class RecipeViewHolder(
        private val binding: ItemRecipeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(recipe: Recipe) {
            val context = binding.root.context
            binding.recipeTitle.text = recipe.title
            binding.recipeDescriptionPreview.text = recipe.description

            val stripeColor = if (recipe.flavor == Flavor.SAVORY) {
                ContextCompat.getColor(context, R.color.savory_green)
            } else {
                ContextCompat.getColor(context, R.color.sweet_pink)
            }
            binding.flavorStripe.setBackgroundColor(stripeColor)

            binding.recipeCard.setOnClickListener {
                onRecipeClick(recipe)
            }
        }
    }

    private class RecipeDiffCallback : DiffUtil.ItemCallback<RecipeListItem>() {
        override fun areItemsTheSame(oldItem: RecipeListItem, newItem: RecipeListItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: RecipeListItem, newItem: RecipeListItem): Boolean {
            return oldItem == newItem
        }
    }
}
