package com.example.imatchapp.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VideoChat
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imatchapp.ui.theme.BrandPink
import com.example.imatchapp.ui.theme.BrandPinkLight
import com.example.imatchapp.ui.theme.TextDark
import com.example.imatchapp.ui.theme.TextGray
import kotlinx.coroutines.delay

/**
 * Краткое описание: Стартовый экран загрузки (SplashScreen) в фирменном стиле макета.
 *
 * Дата создания: 12-11-2026
 * Автор создания: Гусенков
 */
@Composable
fun SplashScreen(
    isFirstLaunch: Boolean,
    isLoggedIn: Boolean,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToLanding: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1500L)
        when {
            isFirstLaunch -> onNavigateToOnboarding()
            isLoggedIn -> onNavigateToLanding()
            else -> onNavigateToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandPink),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = "Логотип",
                tint = Color.White,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "GAAMETIIME",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 2.sp
            )
        }
    }
}

/**
 * Краткое описание: Приветственные экраны онбординга (3 страницы) с индикатором прогресса по макету.
 *
 * Дата создания: 12-11-2026
 * Автор создания: Гусенков
 */
@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })

    val titles = listOf(
        "Get Paid! Playing\nVideo Game",
        "Schedule Games\nWith Friends",
        "Text, Audio and\nVideo Chat"
    )
    val descriptions = listOf(
        "Earn points and real cash when you win a battle with no delay in cashing out.",
        "Easily create an upcoming event and get ready for battle with real combat feel.",
        "You have not life experience as an individual. Find this is the reason gamers prefer this product for free!"
    )
    val icons = listOf(
        Icons.Default.SportsEsports,
        Icons.Default.Groups,
        Icons.Default.VideoChat
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(CircleShape)
                        .background(BrandPinkLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icons[page],
                        contentDescription = null,
                        tint = BrandPink,
                        modifier = Modifier.size(110.dp)
                    )
                }
                Spacer(modifier = Modifier.height(36.dp))
                Text(
                    text = titles[page],
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPink,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = descriptions[page],
                    fontSize = 14.sp,
                    color = TextGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        if (pagerState.currentPage < 2) {
            TextButton(onClick = onFinishOnboarding) {
                Text("Skip", color = BrandPink, fontWeight = FontWeight.SemiBold)
            }
        } else {
            Button(
                onClick = onFinishOnboarding,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPink),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Let's Combat!", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Индикатор страниц (3 точки) как на макете
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .size(if (isSelected) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) BrandPink else BrandPinkLight)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}
