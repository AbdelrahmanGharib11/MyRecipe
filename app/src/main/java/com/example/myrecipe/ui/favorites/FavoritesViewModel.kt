package com.example.myrecipe.ui.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.myrecipe.data.model.Recipe
import com.example.myrecipe.data.repository.RecipeRepository
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repository: RecipeRepository) : ViewModel() {

    val favoriteRecipes: LiveData<List<Recipe>> = repository.getFavoriteRecipes().asLiveData()
    
    fun removeFavorite(recipe: Recipe) {
        viewModelScope.launch {
            repository.toggleFavorite(recipe)
        }
    }
}