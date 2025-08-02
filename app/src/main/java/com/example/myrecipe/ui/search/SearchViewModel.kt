package com.example.myrecipe.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myrecipe.data.model.Recipe
import com.example.myrecipe.data.repository.RecipeRepository
import kotlinx.coroutines.launch

class SearchViewModel(private val repository: RecipeRepository) : ViewModel() {

    private val _searchResults = MutableLiveData<List<Recipe>>()
    val searchResults: LiveData<List<Recipe>> = _searchResults
    
    fun searchRecipes(query: String) {
        viewModelScope.launch {
            repository.searchRecipes(query).collect { recipes ->
                _searchResults.value = recipes
            }
        }
    }
    
    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            repository.toggleFavorite(recipe)
        }
    }
}