package com.example.myrecipe.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myrecipe.data.database.AppDatabase
import com.example.myrecipe.data.model.User
import com.example.myrecipe.data.repository.UserRepository
import com.example.myrecipe.databinding.FragmentRegisterBinding
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {
    
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var userRepository: UserRepository
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val database = AppDatabase.getDatabase(requireContext())
        userRepository = UserRepository(database.userDao())
        
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                register(name, email, password)
            } else {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.tvLoginLink.setOnClickListener {
            (activity as AuthActivity).replaceFragment(LoginFragment())
        }
    }
    
    private fun register(name: String, email: String, password: String) {
        lifecycleScope.launch {
            val user = User(email, password, name)
            val success = userRepository.register(user)
            if (success) {
                Toast.makeText(context, "Registration successful", Toast.LENGTH_SHORT).show()
                (activity as AuthActivity).replaceFragment(LoginFragment())
            } else {
                Toast.makeText(context, "User already exists", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
