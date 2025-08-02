package com.example.myrecipe.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myrecipe.data.database.AppDatabase
import com.example.myrecipe.data.repository.RecipeRepository
import com.example.myrecipe.databinding.FragmentFavoritesBinding
import com.example.myrecipe.ui.adapters.RecipeAdapter

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private lateinit var favoritesViewModel: FavoritesViewModel
    private lateinit var recipeAdapter: RecipeAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val database = AppDatabase.getDatabase(requireContext())
        val repository = RecipeRepository(database.recipeDao())
        val factory = FavoritesViewModelFactory(repository)
        favoritesViewModel = ViewModelProvider(this, factory)[FavoritesViewModel::class.java]
        
        setupRecyclerView()
        observeFavorites()
    }
    
    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(
            onItemClick = { recipe ->
                val action = FavoritesFragmentDirections.actionFavoritesToRecipeDetail(recipe.id)
                findNavController().navigate(action)
            },
            onFavoriteClick = { recipe ->
                favoritesViewModel.removeFavorite(recipe)
            }
        )
        
        binding.recyclerViewFavorites.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recipeAdapter
        }
    }
    
    private fun observeFavorites() {
        favoritesViewModel.favoriteRecipes.observe(viewLifecycleOwner) { recipes ->
            recipeAdapter.submitList(recipes)
            binding.tvEmptyFavorites.visibility = if (recipes.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}