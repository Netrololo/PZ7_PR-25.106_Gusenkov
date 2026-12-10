package com.example.imatchapp.presentation.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.imatchapp.domain.usecases.LoginUseCase
import com.example.imatchapp.domain.usecases.RegisterUseCase
import kotlinx.coroutines.launch

/**
 * Описание: ViewModel для управления состоянием экранов авторизации и регистрации.
 * Дата создания: 05-12-2026
 * Автор создания: Гусенков
 */
class AuthViewModel(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    /**
     * Выполняет вход пользователя в систему.
     * @param email Введенная почта.
     * @param password Введенный пароль.
     * @param onSuccess Колбэк при успешной авторизации.
     */
    fun onLoginClick(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            loginUseCase(email, password)
                .onSuccess { onSuccess() }
                .onFailure { error -> errorMessage = error.message ?: "Ошибка входа" }
            isLoading = false
        }
    }

    /**
     * Принудительно скрывает уведомление об ошибке.
     */
    fun clearError() {
        errorMessage = null
    }
}
