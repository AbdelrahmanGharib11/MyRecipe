package com.example.myrecipe.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.Fragment
import com.example.myrecipe.MainActivity
import com.example.myrecipe.R
import com.example.myrecipe.databinding.ActivityAuthBinding
import com.example.myrecipe.utils.SharedPrefsManager

class AuthActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityAuthBinding
    private lateinit var sharedPrefsManager: SharedPrefsManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        sharedPrefsManager = SharedPrefsManager(this)
        
        // Check if user is already logged in
        if (sharedPrefsManager.isLoggedIn) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Show splash fragment initially
        replaceFragment(SplashFragment())
    }
    
    fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.auth_container, fragment)
            .commit()
    }
    
    fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}