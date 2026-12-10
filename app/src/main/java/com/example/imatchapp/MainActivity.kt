package com.example.imatchapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.imatchapp.data.datasource.ApiService
import com.example.imatchapp.data.repository.AppRepositoryImpl
import com.example.imatchapp.domain.entities.GameEntity
import com.example.imatchapp.domain.repository.AppRepository
import com.example.imatchapp.domain.usecases.LoginUseCase
import com.example.imatchapp.domain.usecases.RegisterUseCase
import com.example.imatchapp.domain.usecases.ScheduleGameUseCase
import com.example.imatchapp.presentation.components.ErrorBanner
import com.example.imatchapp.presentation.screens.*
import com.example.imatchapp.presentation.viewmodels.AuthViewModel
import com.example.imatchapp.ui.theme.ImatchAppTheme
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Краткое описание: Главная точка входа в приложение, настройка навигации, сессии и логирования.
 *
 * Дата создания: 12-11-2026
 * Автор создания: Гусенков
 */
class MainActivity : ComponentActivity() {
    override fun onStart() {
        super.onStart()
        Log.i("MainActivity", "[MainActivity]: Жизненный цикл — onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.i("MainActivity", "[MainActivity]: Жизненный цикл — onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.i("MainActivity", "[MainActivity]: Жизненный цикл — onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.i("MainActivity", "[MainActivity]: Жизненный цикл — onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i("MainActivity", "[MainActivity]: Жизненный цикл — onDestroy")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i("MainActivity", "[MainActivity]: Жизненный цикл — onCreate")

        val supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNpamNqYXd6ZWZ4bGhuemt5ZXJ0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTY4Nzk2MDksImV4cCI6MjExMjQ1NTYwOX0.DeF6odHoGBJkRQUE1JzM019shX_LC1ydIUoyN-s2gWI"
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("apikey", supabaseKey)
                    .addHeader("Authorization", "Bearer $supabaseKey")
                    .addHeader("Content-Type", "application/json")
                    .build()
                chain.proceed(request)
            }
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://cijcjawzefxlhnzkyert.supabase.co/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)
        val repository: AppRepository = AppRepositoryImpl(apiService, applicationContext)

        val loginUseCase = LoginUseCase(repository)
        val registerUseCase = RegisterUseCase(repository)
        val scheduleGameUseCase = ScheduleGameUseCase(repository)
        val authViewModel = AuthViewModel(loginUseCase, registerUseCase)

        setContent {
            ImatchAppTheme(dynamicColor = false) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    val navController = rememberNavController()
                    val scope = rememberCoroutineScope()
                    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

                    Box(modifier = Modifier.fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = "splash"
                        ) {
                            composable("splash") {
                                SplashScreen(
                                    isFirstLaunch = repository.isFirstLaunch(),
                                    isLoggedIn = repository.getSavedEmail() != null,
                                    onNavigateToOnboarding = {
                                        navController.navigate("onboarding") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    },
                                    onNavigateToLogin = {
                                        navController.navigate("login") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    },
                                    onNavigateToLanding = {
                                        navController.navigate("landing") {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("onboarding") {
                                OnboardingScreen(
                                    onFinishOnboarding = {
                                        Log.i("Onboarding", "[Onboarding]: Кнопка пропуска/завершения нажата")
                                        repository.setFirstLaunchDone()
                                        navController.navigate("register") {
                                            popUpTo("onboarding") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("register") {
                                RegisterScreen(
                                    onRegisterClick = { name, email, pass ->
                                        Log.i("RegisterScreen", "[RegisterScreen]: Нажата кнопка Create Account для $email")
                                        scope.launch {
                                            val result = registerUseCase(name, email, pass)
                                            result.onSuccess {
                                                navController.navigate("landing") {
                                                    popUpTo("register") { inclusive = true }
                                                }
                                            }.onFailure { error ->
                                                errorMessage = error.message
                                            }
                                        }
                                    },
                                    onNavigateToLogin = {
                                        navController.navigate("login")
                                    }
                                )
                            }

                            composable("login") {
                                LoginScreen(
                                    onLoginClick = { email, pass ->
                                        Log.i("LoginScreen", "[LoginScreen]: Нажата кнопка Let's Combat для $email")
                                        authViewModel.onLoginClick(email, pass) {
                                            navController.navigate("landing") {
                                                popUpTo("login") { inclusive = true }
                                            }
                                        }
                                    },
                                    onNavigateToRegister = {
                                        navController.navigate("register")
                                    }
                                )
                            }

                            composable("landing") {
                                LandingScreen(
                                    userEmail = repository.getSavedEmail() ?: "gamer@imatch.ru",
                                    onOpenScheduleGame = {
                                        Log.i("LandingScreen", "[LandingScreen]: Переход на экран Schedule Game")
                                        navController.navigate("schedule")
                                    },
                                    onLogout = {
                                        Log.i("LandingScreen", "[LandingScreen]: Нажата кнопка Logout")
                                        repository.clearSession()
                                        navController.navigate("login") {
                                            popUpTo("landing") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("schedule") {
                                ScheduleGameScreen(
                                    onPublishClick = { title, date, time ->
                                        Log.i("ScheduleGame", "[ScheduleGame]: Нажата кнопка Publish для '$title'")
                                        scope.launch {
                                            val result = scheduleGameUseCase(
                                                GameEntity(
                                                    title = title,
                                                    date = date,
                                                    time = time,
                                                    location = ""
                                                )
                                            )
                                            result.onSuccess {
                                                navController.navigate("success")
                                            }.onFailure { error ->
                                                errorMessage = error.message
                                            }
                                        }
                                    }
                                )
                            }

                            composable("success") {
                                SuccessScreen(
                                    onBackToLanding = {
                                        navController.navigate("landing") {
                                            popUpTo("landing") { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }

                        val activeError = authViewModel.errorMessage ?: errorMessage
                        if (activeError != null) {
                            ErrorBanner(
                                errorText = activeError,
                                onDismiss = {
                                    authViewModel.clearError()
                                    errorMessage = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
