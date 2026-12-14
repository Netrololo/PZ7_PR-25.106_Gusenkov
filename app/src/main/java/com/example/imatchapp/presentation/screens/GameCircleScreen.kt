package com.example.imatchapp.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imatchapp.domain.entities.CombatEntity
import com.example.imatchapp.ui.theme.BrandPink
import com.example.imatchapp.ui.theme.BrandPinkLight
import com.example.imatchapp.ui.theme.TextGray
import kotlin.random.Random

/**
 * Краткое описание: Экран игры категории Circle (сборка кругов от большего диаметра к меньшему).
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameCircleScreen(
    combat: CombatEntity,
    onGameWon: (CombatEntity) -> Unit,
    onGameAborted: (CombatEntity) -> Unit
) {
    // Перехват системной кнопки/жеста Назад — засчитывается поражение
    BackHandler {
        onGameAborted(combat)
    }

    // Одинаковая случайная раскладка размеров кругов для обоих игроков по imageSeed матча
    val initialCircles = remember(combat.imageSeed) {
        listOf(140, 115, 90, 65, 42).shuffled(Random(combat.imageSeed))
    }

    var availableCircles by remember { mutableStateOf(initialCircles) }
    var assembledCircles by remember { mutableStateOf<List<Int>>(emptyList()) }
    var mistakeMessage by remember { mutableStateOf<String?>(null) }

    val isCompleted = availableCircles.isEmpty() && assembledCircles.size == 5

    LaunchedEffect(isCompleted) {
        if (isCompleted) {
            onGameWon(combat)
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Game Circle: ${combat.title}", color = BrandPink, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { onGameAborted(combat) }) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть и сдаться", tint = BrandPink)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Нажимайте на круги строго в порядке от БОЛЬШЕГО к МЕНЬШЕМУ!",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1E1E24),
                textAlign = TextAlign.Center
            )

            // Зона собранной пирамиды концентрических кругов
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BrandPinkLight),
                contentAlignment = Alignment.Center
            ) {
                if (assembledCircles.isEmpty()) {
                    Text("Выберите самый большой круг", fontSize = 12.sp, color = TextGray, textAlign = TextAlign.Center)
                } else {
                    assembledCircles.forEachIndexed { index, diameter ->
                        val alpha = 0.4f + (index * 0.14f)
                        Box(
                            modifier = Modifier
                                .size(diameter.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF2979FF).copy(alpha = alpha.coerceAtMost(1f)))
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }
                }
            }

            if (mistakeMessage != null) {
                Text(mistakeMessage!!, color = Color(0xFFE53935), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            // Доступные круги для выбора
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                availableCircles.forEach { diameter ->
                    Box(
                        modifier = Modifier
                            .size((diameter / 2).dp)
                            .clip(CircleShape)
                            .background(BrandPink)
                            .clickable {
                                val expectedMax = availableCircles.maxOrNull() ?: diameter
                                if (diameter == expectedMax) {
                                    mistakeMessage = null
                                    assembledCircles = assembledCircles + diameter
                                    availableCircles = availableCircles - diameter
                                } else {
                                    mistakeMessage = "Ошибка! Сначала выберите круг большего размера."
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$diameter", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
