package com.example.myrecipe.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myrecipe.data.model.Recipe
import com.example.myrecipe.data.repository.RecipeRepository
import kotlinx.coroutines.launch

class RecipeDetailViewModel(private val repository: RecipeRepository) : ViewModel() {

    private val _recipe = MutableLiveData<Recipe?>()
    val recipe: LiveData<Recipe?> = _recipe
    
    private val _favoriteToggled = MutableLiveData<String>()
    val favoriteToggled: LiveData<String> = _favoriteToggled
    
    fun loadRecipe(recipeId: String) {
        viewModelScope.launch {
            val recipe = repository.getRecipeById(recipeId)
            _recipe.value = recipe
        }
    }
    
    fun toggleFavorite() {
        viewModelScope.launch {
            _recipe.value?.let { recipe ->
                repository.toggleFavorite(recipe)
                _recipe.value = recipe.copy(isFavorite = !recipe.isFavorite)
                _favoriteToggled.value = if (recipe.isFavorite) "Removed from favorites" else "Added to favorites"
            }
        }
    }
}