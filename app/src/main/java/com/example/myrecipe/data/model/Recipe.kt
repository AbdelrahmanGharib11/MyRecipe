package com.example.myrecipe.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey
    @SerializedName("idMeal")
    val id: String,
    
    @SerializedName("strMeal")
    val name: String,
    
    @SerializedName("strMealThumb")
    val imageUrl: String,
    
    @SerializedName("strInstructions")
    val instructions: String? = null,
    
    @SerializedName("strCategory")
    val category: String? = null,
    
    @SerializedName("strArea")
    val area: String? = null,
    
    @SerializedName("strYoutube")
    val youtubeUrl: String? = null,
    
    var isFavorite: Boolean = false
)