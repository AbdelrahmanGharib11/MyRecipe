package com.example.myrecipe.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.myrecipe.data.model.Recipe
import com.example.myrecipe.data.repository.RecipeRepository
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: RecipeRepository) : ViewModel() {

    val recipes: LiveData<List<Recipe>> = repository.getAllRecipes().asLiveData()
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    fun fetchRecipes() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.fetchRecipesFromApi() // Uses random query
                repository.fetchRandomRecipes() // Adds random recipes
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            repository.toggleFavorite(recipe)
        }
    }
}



