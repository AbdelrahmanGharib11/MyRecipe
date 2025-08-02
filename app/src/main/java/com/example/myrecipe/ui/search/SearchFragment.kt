package com.example.myrecipe.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myrecipe.data.database.AppDatabase
import com.example.myrecipe.data.repository.RecipeRepository
import com.example.myrecipe.databinding.FragmentSearchBinding
import com.example.myrecipe.ui.adapters.RecipeAdapter

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private lateinit var searchViewModel: SearchViewModel
    private lateinit var recipeAdapter: RecipeAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val database = AppDatabase.getDatabase(requireContext())
        val repository = RecipeRepository(database.recipeDao())
        val factory = SearchViewModelFactory(repository)
        searchViewModel = ViewModelProvider(this, factory)[SearchViewModel::class.java]
        
        setupRecyclerView()
        setupSearchView()
        observeSearchResults()
    }
    
    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(
            onItemClick = { recipe ->
                val action = SearchFragmentDirections.actionSearchToRecipeDetail(recipe.id)
                findNavController().navigate(action)
            },
            onFavoriteClick = { recipe ->
                searchViewModel.toggleFavorite(recipe)
            }
        )
        
        binding.recyclerViewSearch.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recipeAdapter
        }
    }
    
    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { searchViewModel.searchRecipes(it) }
                return true
            }
            
            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    recipeAdapter.submitList(emptyList())
                } else {
                    searchViewModel.searchRecipes(newText)
                }
                return true
            }
        })
    }
    
    private fun observeSearchResults() {
        searchViewModel.searchResults.observe(viewLifecycleOwner) { recipes ->
            recipeAdapter.submitList(recipes)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}