package com.example.myrecipe.data.repository

import com.example.myrecipe.data.database.UserDao
import com.example.myrecipe.data.model.User

class UserRepository(private val userDao: UserDao) {
    
    suspend fun login(email: String, password: String): User? {
        return userDao.login(email, password)
    }
    
    suspend fun register(user: User): Boolean {
        return try {
            val existingUser = userDao.getUserByEmail(user.email)
            if (existingUser == null) {
                userDao.insertUser(user)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}