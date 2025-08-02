package com.example.myrecipe.data.repository

import com.example.myrecipe.data.api.ApiClient
import com.example.myrecipe.data.database.RecipeDao
import com.example.myrecipe.data.model.Recipe
import kotlinx.coroutines.flow.Flow

class RecipeRepository(private val recipeDao: RecipeDao) {
    
    fun getAllRecipes(): Flow<List<Recipe>> = recipeDao.getAllRecipes()
    
    fun getFavoriteRecipes(): Flow<List<Recipe>> = recipeDao.getFavoriteRecipes()
    
    fun searchRecipes(query: String): Flow<List<Recipe>> = recipeDao.searchRecipes(query)
    
    suspend fun getRecipeById(id: String): Recipe? = recipeDao.getRecipeById(id)
    
    suspend fun toggleFavorite(recipe: Recipe) {
        val updatedRecipe = recipe.copy(isFavorite = !recipe.isFavorite)
        recipeDao.updateRecipe(updatedRecipe)
    }
    
    suspend fun fetchRecipesFromApi(query: String = "") {
        try {
            val queries = listOf("chicken", "beef", "pasta", "fish", "vegetarian", "dessert", "soup", "salad")
            val randomQuery = if (query.isEmpty()) queries.random() else query
            
            val response = ApiClient.recipeService.searchRecipes(randomQuery)
            response.meals?.let { recipes ->
                recipeDao.insertRecipes(recipes)
            }
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun fetchRandomRecipes() {
        try {
            repeat(10) { // Fetch 10 random recipes
                val response = ApiClient.recipeService.getRandomRecipe()
                response.meals?.let { recipes ->
                    recipeDao.insertRecipes(recipes)
                }
            }
        } catch (e: Exception) {
            // Handle error
        }
    }
}

