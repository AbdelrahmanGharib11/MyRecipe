package com.example.myrecipe.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myrecipe.data.database.AppDatabase
import com.example.myrecipe.data.repository.UserRepository
import com.example.myrecipe.databinding.FragmentLoginBinding
import com.example.myrecipe.utils.SharedPrefsManager
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {
    
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var userRepository: UserRepository
    private lateinit var sharedPrefsManager: SharedPrefsManager
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val database = AppDatabase.getDatabase(requireContext())
        userRepository = UserRepository(database.userDao())
        sharedPrefsManager = SharedPrefsManager(requireContext())
        
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (email.isNotEmpty() && password.isNotEmpty()) {
                login(email, password)
            } else {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.tvRegisterLink.setOnClickListener {
            (activity as AuthActivity).replaceFragment(RegisterFragment())
        }
    }
    
    private fun login(email: String, password: String) {
        lifecycleScope.launch {
            val user = userRepository.login(email, password)
            if (user != null) {
                sharedPrefsManager.isLoggedIn = true
                sharedPrefsManager.userEmail = email
                (activity as AuthActivity).navigateToMain()
            } else {
                Toast.makeText(context, "Invalid credentials", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

