package com.example.tenwell.data.repository

import com.example.tenwell.data.dao.UserDao
import com.example.tenwell.data.model.User
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    suspend fun getUserById(userId: String) = userDao.getUserById(userId)
    suspend fun getUserByEmail(email: String) = userDao.getUserByEmail(email)
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()
    suspend fun getUserCount(): Int = userDao.getUserCount()
    suspend fun insertUser(user: User) = userDao.insertUser(user)
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    suspend fun updateUsedLimit(userId: String, usedLimit: Double) = userDao.updateUsedLimit(userId, usedLimit)
}
