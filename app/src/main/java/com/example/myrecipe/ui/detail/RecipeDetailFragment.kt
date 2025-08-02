package com.example.myrecipe.ui.detail

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.navArgs
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.myrecipe.R
import com.example.myrecipe.data.database.AppDatabase
import com.example.myrecipe.data.repository.RecipeRepository
import com.example.myrecipe.databinding.FragmentRecipeDetailBinding
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.ui.PlayerView
import androidx.appcompat.app.AppCompatActivity

class RecipeDetailFragment : Fragment() {

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!
    private val args: RecipeDetailFragmentArgs by navArgs()
    private lateinit var detailViewModel: RecipeDetailViewModel
    private var exoPlayer: ExoPlayer? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Enable back button
        (activity as? AppCompatActivity)?.supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        val database = AppDatabase.getDatabase(requireContext())
        val repository = RecipeRepository(database.recipeDao())
        val factory = RecipeDetailViewModelFactory(repository)
        detailViewModel = ViewModelProvider(this, factory)[RecipeDetailViewModel::class.java]
        
        setupObservers()
        detailViewModel.loadRecipe(args.recipeId)
        
        binding.btnToggleFavorite.setOnClickListener {
            detailViewModel.toggleFavorite()
        }
        
        binding.btnShowDetails.setOnClickListener {
            toggleDetailsVisibility()
        }
    }
    
    private fun setupObservers() {
        detailViewModel.recipe.observe(viewLifecycleOwner) { recipe ->
            recipe?.let {
                binding.apply {
                    tvRecipeName.text = it.name
                    tvRecipeCategory.text = it.category
                    tvRecipeArea.text = it.area
                    tvRecipeInstructions.text = it.instructions
                    
                    Glide.with(requireContext())
                        .load(it.imageUrl)
                        .placeholder(R.drawable.ic_home_black_24dp)
                        .into(ivRecipeImage)
                    
                    btnToggleFavorite.setImageResource(
                        if (it.isFavorite) R.drawable.ic_favorite_filled 
                        else R.drawable.ic_favorite_border
                    )
                    
                    // Setup video player if YouTube URL exists
                    it.youtubeUrl?.let { url ->
                        setupVideoPlayer(url)
                        btnPlayVideo.visibility = View.VISIBLE
                        btnPlayVideo.setOnClickListener { 
                            playerView.visibility = View.VISIBLE
                            exoPlayer?.play()
                        }
                    }
                }
            }
        }
        
        detailViewModel.favoriteToggled.observe(viewLifecycleOwner) { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupVideoPlayer(youtubeUrl: String) {
        exoPlayer = ExoPlayer.Builder(requireContext()).build()
        binding.playerView.player = exoPlayer
        
        // Extract video ID from YouTube URL and create a playable URL
        val videoId = extractYouTubeVideoId(youtubeUrl)
        if (videoId != null) {
            // For demo purposes, we'll show a placeholder
            // In a real app, you'd need to handle YouTube URLs properly
            binding.btnPlayVideo.text = "Video Available"
        }
    }
    
    private fun extractYouTubeVideoId(url: String): String? {
        val pattern = "(?<=watch\\?v=|/videos/|embed\\/|youtu.be\\/|\\/v\\/|\\/e\\/|watch\\?v%3D|watch\\?feature=player_embedded&v=|%2Fvideos%2F|embed%\\/|youtu.be%\\/|\\/v%\\/)[^#\\&\\?\\n]*"
        val regex = Regex(pattern)
        return regex.find(url)?.value
    }
    
    private fun toggleDetailsVisibility() {
        binding.apply {
            val isVisible = tvRecipeInstructions.visibility == View.VISIBLE
            tvRecipeInstructions.visibility = if (isVisible) View.GONE else View.VISIBLE
            btnShowDetails.text = if (isVisible) "Show Details" else "Hide Details"
        }
    }
    
    override fun onPause() {
        super.onPause()
        exoPlayer?.pause()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        exoPlayer?.release()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


