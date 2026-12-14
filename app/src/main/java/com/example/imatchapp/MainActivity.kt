package com.example.imatchapp

import android.Manifest
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.imatchapp.common.NotificationHelper
import com.example.imatchapp.data.datasource.ApiService
import com.example.imatchapp.data.repository.AppRepositoryImpl
import com.example.imatchapp.domain.entities.CombatEntity
import com.example.imatchapp.domain.entities.GameEntity
import com.example.imatchapp.domain.entities.PlayerStatsEntity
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
import kotlin.random.Random

/**
 * Краткое описание: Главная точка входа в приложение, навигация Спринта-3 и Спринта-4, логирование.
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

        com.example.imatchapp.common.AnalyticsHelper.init(applicationContext)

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

                    var combatsList by remember { mutableStateOf<List<CombatEntity>>(emptyList()) }
                    var isCombatsLoading by remember { mutableStateOf(false) }
                    var selectedCombat by remember { mutableStateOf<CombatEntity?>(null) }
                    var playerStats by remember { mutableStateOf(PlayerStatsEntity(0, 0, 0, 0)) }

                    val permissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { }

                    LaunchedEffect(Unit) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }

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
                                        navController.navigate("onboarding") { popUpTo("splash") { inclusive = true } }
                                    },
                                    onNavigateToLogin = {
                                        navController.navigate("login") { popUpTo("splash") { inclusive = true } }
                                    },
                                    onNavigateToLanding = {
                                        navController.navigate("landing") { popUpTo("splash") { inclusive = true } }
                                    }
                                )
                            }

                            composable("onboarding") {
                                OnboardingScreen(
                                    onFinishOnboarding = {
                                        repository.setFirstLaunchDone()
                                        navController.navigate("register") { popUpTo("onboarding") { inclusive = true } }
                                    }
                                )
                            }

                            composable("register") {
                                RegisterScreen(
                                    onRegisterClick = { name, email, pass ->
                                        scope.launch {
                                            registerUseCase(name, email, pass)
                                                .onSuccess {
                                                    navController.navigate("landing") { popUpTo("register") { inclusive = true } }
                                                }
                                                .onFailure { errorMessage = it.message }
                                        }
                                    },
                                    onNavigateToLogin = { navController.navigate("login") }
                                )
                            }

                            composable("login") {
                                LoginScreen(
                                    onLoginClick = { email, pass ->
                                        authViewModel.onLoginClick(email, pass) {
                                            navController.navigate("landing") { popUpTo("login") { inclusive = true } }
                                        }
                                    },
                                    onNavigateToRegister = { navController.navigate("register") }
                                )
                            }

                            composable("landing") {
                                val currentEmail = repository.getSavedEmail() ?: "gamer@imatch.ru"
                                LandingScreen(
                                    userEmail = currentEmail,
                                    onOpenScheduleGame = { navController.navigate("schedule") },
                                    onOpenDiscover = {
                                        navController.navigate("discover")
                                        scope.launch {
                                            isCombatsLoading = true
                                            repository.getCombats()
                                                .onSuccess { combatsList = it }
                                                .onFailure { errorMessage = it.message }
                                            isCombatsLoading = false
                                        }
                                    },
                                    onOpenStatistics = {
                                        navController.navigate("statistics")
                                        scope.launch {
                                            repository.getPlayerStats(currentEmail)
                                                .onSuccess { playerStats = it }
                                                .onFailure { errorMessage = it.message }
                                        }
                                    },
                                    onOpenProfile = { navController.navigate("profile") },
                                    onLogout = {
                                        repository.clearSession()
                                        navController.navigate("login") { popUpTo("landing") { inclusive = true } }
                                    }
                                )
                            }

                            composable("schedule") {
                                ScheduleGameScreen(
                                    onPublishClick = { title, category, date, time, notify ->
                                        scope.launch {
                                            val seed = Random.nextInt(1, 1000)
                                            scheduleGameUseCase(
                                                GameEntity(
                                                    title = title,
                                                    date = date,
                                                    time = time,
                                                    category = category,
                                                    imageSeed = seed
                                                )
                                            ).onSuccess {
                                                if (notify) {
                                                    NotificationHelper.scheduleGameReminder(applicationContext, title, date, time)
                                                }
                                                navController.navigate("success")
                                            }.onFailure { errorMessage = it.message }
                                        }
                                    }
                                )
                            }

                            composable("success") {
                                SuccessScreen(
                                    onBackToLanding = {
                                        navController.navigate("landing") { popUpTo("landing") { inclusive = true } }
                                    }
                                )
                            }

                            composable("discover") {
                                DiscoverCombatsScreen(
                                    combats = combatsList,
                                    isLoading = isCombatsLoading,
                                    onCombatClick = { combat ->
                                        selectedCombat = combat
                                        navController.navigate("combat_info")
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable("combat_info") {
                                val currentEmail = repository.getSavedEmail() ?: "gamer@imatch.ru"
                                val combat = selectedCombat
                                if (combat != null) {
                                    CombatInfoScreen(
                                        combat = combat,
                                        currentUserEmail = currentEmail,
                                        onJoinAndPlay = { target ->
                                            scope.launch {
                                                if (target.opponentEmail.isNullOrEmpty() && target.creatorEmail != currentEmail) {
                                                    repository.joinCombat(target.id, currentEmail)
                                                }
                                                val route = if (target.category.equals("Circle", ignoreCase = true)) {
                                                    "game_circle"
                                                } else {
                                                    "game_image"
                                                }
                                                navController.navigate(route)
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }

                            composable("profile") {

                            val currentEmail = repository.getSavedEmail() ?: "gamer@imatch.ru"
                            PlayerInfoScreen(
                                userEmail = currentEmail,
                                savedAvatarUri = repository.getAvatarUri(),
                                onSaveAvatarUri = { repository.saveAvatarUri(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("statistics") {
                            StatisticsScreen(
                                stats = playerStats,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("game_image") {
                            val currentEmail = repository.getSavedEmail() ?: "gamer@imatch.ru"
                            val combat = selectedCombat
                            if (combat != null) {
                                GameImageScreen(
                                    combat = combat,
                                    currentUserEmail = currentEmail,
                                    onGameWon = { finishedCombat ->
                                        scope.launch {
                                            repository.finishCombat(finishedCombat.id, currentEmail)
                                            navController.navigate("success") { popUpTo("landing") }
                                        }
                                    },
                                    onGameAborted = { abortedCombat ->
                                        scope.launch {
                                            val opponentWinner = abortedCombat.opponentEmail ?: "opponent"
                                            repository.finishCombat(abortedCombat.id, opponentWinner)
                                            errorMessage = "Вы закрыли игру — засчитано поражение!"
                                            navController.navigate("landing") { popUpTo("landing") { inclusive = true } }
                                        }
                                    }
                                )
                            }
                        }

                            composable("game_circle") {
                                val currentEmail = repository.getSavedEmail() ?: "gamer@imatch.ru"
                                val combat = selectedCombat
                                if (combat != null) {
                                    GameCircleScreen(
                                        combat = combat,
                                        onGameWon = { finishedCombat ->
                                            scope.launch {
                                                repository.finishCombat(finishedCombat.id, currentEmail)
                                                navController.navigate("success") { popUpTo("landing") }
                                            }
                                        },
                                        onGameAborted = { abortedCombat ->
                                            scope.launch {
                                                val opponentWinner = abortedCombat.opponentEmail ?: "opponent"
                                                repository.finishCombat(abortedCombat.id, opponentWinner)
                                                errorMessage = "Вы закрыли игру — засчитано поражение!"
                                                navController.navigate("landing") { popUpTo("landing") { inclusive = true } }
                                            }
                                        }
                                    )
                                }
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
