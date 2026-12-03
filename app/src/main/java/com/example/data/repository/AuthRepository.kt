package com.example.data.repository

import com.example.data.local.CinemaDao
import com.example.data.local.PasswordHasher
import com.example.data.local.SeedCatalog
import com.example.data.local.SessionPreferences
import com.example.data.model.UserEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class AuthRepository(
    private val dao: CinemaDao,
    private val sessionPreferences: SessionPreferences
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = sessionPreferences.currentUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(null) else dao.observeUserById(userId)
    }

    suspend fun initialize() {
        SeedCatalog.ensureSeeded(dao)
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("يرجى إدخال البريد الإلكتروني وكلمة المرور"))
        }
        SeedCatalog.ensureSeeded(dao)
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("لا يوجد حساب مسجل بهذا البريد الإلكتروني"))
        if (user.passwordHash != PasswordHasher.hash(password)) {
            return Result.failure(IllegalArgumentException("كلمة المرور غير صحيحة"))
        }
        sessionPreferences.setCurrentUserId(user.id)
        return Result.success(user)
    }

    suspend fun registerViewer(displayName: String, email: String, password: String): Result<UserEntity> {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("يرجى إدخال اسم صحيح"))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("البريد الإلكتروني غير صالح"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("كلمة المرور يجب أن تكون 6 أحرف على الأقل"))
        }
        SeedCatalog.ensureSeeded(dao)
        if (dao.getUserByEmail(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("هذا البريد الإلكتروني مسجل مسبقاً"))
        }
        // Public registration ALWAYS creates a non-admin viewer account (isAdmin = false)
        val newUser = UserEntity(
            displayName = cleanName,
            email = cleanEmail,
            passwordHash = PasswordHasher.hash(password),
            isAdmin = false
        )
        val newId = dao.insertUser(newUser)
        val created = newUser.copy(id = newId)
        sessionPreferences.setCurrentUserId(newId)
        return Result.success(created)
    }

    suspend fun logout() {
        sessionPreferences.setCurrentUserId(null)
    }
}
