package com.example.myrecipe.data.api

import com.example.myrecipe.data.model.RecipeResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RecipeApiService {
    @GET("search.php")
    suspend fun searchRecipes(@Query("s") query: String): RecipeResponse
    
    @GET("lookup.php")
    suspend fun getRecipeById(@Query("i") id: String): RecipeResponse
    
    @GET("random.php")
    suspend fun getRandomRecipe(): RecipeResponse
}