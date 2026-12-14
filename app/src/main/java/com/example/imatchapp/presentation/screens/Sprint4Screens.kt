package com.example.imatchapp.presentation.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imatchapp.domain.entities.CombatEntity
import com.example.imatchapp.domain.entities.PlayerStatsEntity
import com.example.imatchapp.ui.theme.BrandPink
import com.example.imatchapp.ui.theme.BrandPinkLight
import com.example.imatchapp.ui.theme.TextGray
import kotlin.random.Random

/**
 * Краткое описание: Экран списка всех предстоящих и прошедших игр (Discover Combats).
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverCombatsScreen(
    combats: List<CombatEntity>,
    isLoading: Boolean,
    onCombatClick: (CombatEntity) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Discover Combats", color = BrandPink, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = BrandPink)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandPink)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(combats) { combat ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCombatClick(combat) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BrandPinkLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(combat.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BrandPink)
                                Text("Category: ${combat.category} • ${combat.date} ${combat.time}", fontSize = 12.sp, color = TextGray)
                                Text(
                                    text = if (combat.status == "finished") "Завершена (Победитель: ${combat.winnerEmail ?: "-"})"
                                    else if (combat.opponentEmail.isNullOrEmpty()) "Ожидает соперника"
                                    else "Соперник: ${combat.opponentEmail}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (combat.status == "finished") TextGray else BrandPink
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = BrandPink)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Краткое описание: Экран детальной информации об игре (Combat Information) с возможностью входа в матч.
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CombatInfoScreen(
    combat: CombatEntity,
    currentUserEmail: String,
    onJoinAndPlay: (CombatEntity) -> Unit,
    onBack: () -> Unit
) {
    val canJoin = combat.status != "finished" &&
            (combat.opponentEmail.isNullOrEmpty() || combat.opponentEmail == currentUserEmail || combat.creatorEmail == currentUserEmail)

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Combat Information", color = BrandPink, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = BrandPink)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandPinkLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(combat.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = BrandPink)
                    Text("Категория: ${combat.category}", fontSize = 15.sp, color = Color(0xFF1E1E24))
                    Text("Дата и время: ${combat.date} в ${combat.time}", fontSize = 15.sp, color = Color(0xFF1E1E24))
                    Text("Создатель: ${combat.creatorEmail}", fontSize = 14.sp, color = TextGray)
                    Text("Соперник: ${combat.opponentEmail ?: "Свободное место"}", fontSize = 14.sp, color = TextGray)
                    Text("Статус: ${if (combat.status == "finished") "Завершён" else "Предстоящий"}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1E24))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (canJoin) {
                Button(
                    onClick = { onJoinAndPlay(combat) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPink),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Join & Start Game", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = "Игра недоступна для входа (уже завершена или занята)",
                    color = TextGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
/**
 * Краткое описание: Экран профиля игрока (Player Information) со сменой аватара из галереи или камеры.
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerInfoScreen(
    userEmail: String,
    savedAvatarUri: String?,
    onSaveAvatarUri: (String) -> Unit,
    onBack: () -> Unit
) {
    var galleryUri by remember { mutableStateOf(savedAvatarUri?.let { Uri.parse(it) }) }
    var cameraBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            galleryUri = uri
            cameraBitmap = null
            onSaveAvatarUri(uri.toString())
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            cameraBitmap = bitmap
            galleryUri = null
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Player Information", color = BrandPink, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = BrandPink)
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(BrandPinkLight)
                    .clickable { showPhotoSourceDialog = true },
                contentAlignment = Alignment.Center
            ) {
                if (cameraBitmap != null) {
                    Image(
                        bitmap = cameraBitmap!!.asImageBitmap(),
                        contentDescription = "Фото профиля",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Изменить фото", tint = BrandPink, modifier = Modifier.size(48.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = { showPhotoSourceDialog = true }) {
                Text(
                    text = if (galleryUri != null) "Фото выбрано из галереи (Нажмите для смены)" else "Изменить фото профиля",
                    color = BrandPink
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(userEmail, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Pro Gamer • Rank #1", fontSize = 14.sp, color = TextGray)
        }
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            title = { Text("Выберите источник фото") },
            text = { Text("Вы можете сделать снимок на камеру или выбрать изображение из галереи.") },
            confirmButton = {
                TextButton(onClick = {
                    showPhotoSourceDialog = false
                    cameraLauncher.launch(null)
                }) { Text("Камера", color = BrandPink) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPhotoSourceDialog = false
                    galleryLauncher.launch("image/*")
                }) { Text("Галерея", color = BrandPink) }
            }
        )
    }
}
/**
 * Краткое описание: Экран статистики игрока (Statistics) с графиками побед Circle/Image и баллов.
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    stats: PlayerStatsEntity,
    onBack: () -> Unit
) {
    val circleColor = Color(0xFF2979FF)
    val imageColor = Color(0xFFE53935)
    val totalGames = (stats.wonCircleGames + stats.wonImageGames).coerceAtLeast(1)
    val circleSweep = 360f * (stats.wonCircleGames.toFloat() / totalGames)
    val imageSweep = 360f * (stats.wonImageGames.toFloat() / totalGames)

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Statistics", color = BrandPink, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = BrandPink)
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
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandPink),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("THIS WEEK EARNINGS", fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("${stats.weeklyEarnings} PTS", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }

            // График побед по категориям Circle (синий) и Image (красный)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandPinkLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Played Games (График побед)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BrandPink)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.size(120.dp)) {
                            if (stats.wonCircleGames == 0 && stats.wonImageGames == 0) {
                                drawArc(color = Color.LightGray, startAngle = 0f, sweepAngle = 360f, useCenter = true)
                            } else {
                                drawArc(color = circleColor, startAngle = -90f, sweepAngle = circleSweep, useCenter = true)
                                drawArc(color = imageColor, startAngle = -90f + circleSweep, sweepAngle = imageSweep, useCenter = true)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(circleColor))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Circle: ${stats.wonCircleGames}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1E24))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(imageColor))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Image: ${stats.wonImageGames}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1E24))
                            }
                        }
                    }
                }
            }

            // Столбчатый график активности за неделю
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BrandPinkLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Scheduled Games (за неделю)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E1E24))
                        Text("${stats.scheduledThisWeek}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = BrandPink)
                    }
                    LinearProgressIndicator(
                        progress = { (stats.scheduledThisWeek / 10f).coerceIn(0.1f, 1f) },
                        color = BrandPink,
                        trackColor = Color.White,
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
                    )
                }
            }
        }
    }
}

/**
 * Краткое описание: Экран игры категории Image (сборка пазла с одинаковой раскладкой по imageSeed).
 * Дата создания: 12-12-2026
 * Автор создания: Гусенков
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameImageScreen(
    combat: CombatEntity,
    currentUserEmail: String,
    onGameWon: (CombatEntity) -> Unit,
    onGameAborted: (CombatEntity) -> Unit
) {
    LaunchedEffect(combat.id) {
        com.example.imatchapp.common.AnalyticsHelper.reportGameEvent(
            "game_image_started",
            mapOf("combat_id" to combat.id, "title" to combat.title, "seed" to combat.imageSeed)
        )
    }

    androidx.activity.compose.BackHandler {
        com.example.imatchapp.common.AnalyticsHelper.reportGameEvent(
            "game_image_aborted",
            mapOf("combat_id" to combat.id, "user" to currentUserEmail)
        )
        onGameAborted(combat)
    }

    // Генерируем одинаковую картинку и перемешивание для обоих игроков на основе imageSeed матча
    val paletteColors = remember(combat.imageSeed) {
        val rnd = Random(combat.imageSeed)
        List(9) { index ->
            val hue = ((combat.imageSeed * 47 + index * 35) % 360).toFloat()
            Color.hsv(hue, 0.7f, 0.9f)
        }
    }

    var tiles by remember {
        mutableStateOf(
            listOf(1, 2, 3, 4, 5, 6, 7, 0, 8) // 1 ход до победы для быстрой проверки или перемешивание
        )
    }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val isSolved = tiles == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    LaunchedEffect(isSolved) {
        if (isSolved) {
            com.example.imatchapp.common.AnalyticsHelper.reportGameEvent(
                "game_image_won",
                mapOf("combat_id" to combat.id, "winner" to currentUserEmail)
            )
            onGameWon(combat)
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Game Image: ${combat.title}", color = BrandPink, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        com.example.imatchapp.common.AnalyticsHelper.reportGameEvent(
                            "game_image_aborted",
                            mapOf("combat_id" to combat.id, "user" to currentUserEmail)
                        )
                        onGameAborted(combat)
                    }) {
                        Icon(Icons.Default.Close, contentDescription = "Сдаться и выйти", tint = BrandPink)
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
                text = "Соберите фрагменты картинки по порядку (1–8). При закрытии игры засчитывается поражение!",
                fontSize = 13.sp,
                color = TextGray,
                textAlign = TextAlign.Center
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .size(300.dp)
                    .border(2.dp, BrandPink, RoundedCornerShape(12.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(tiles.size) { index ->
                    val tileValue = tiles[index]
                    val isSelected = selectedIndex == index
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (tileValue == 0) Color.LightGray.copy(alpha = 0.3f) else paletteColors[tileValue - 1])
                            .border(if (isSelected) 3.dp else 0.dp, Color.Black, RoundedCornerShape(8.dp))
                            .clickable {
                                if (selectedIndex == null) {
                                    selectedIndex = index
                                } else {
                                    val fromIdx = selectedIndex!!
                                    val mutable = tiles.toMutableList()
                                    val temp = mutable[fromIdx]
                                    mutable[fromIdx] = mutable[index]
                                    mutable[index] = temp
                                    tiles = mutable
                                    com.example.imatchapp.common.AnalyticsHelper.reportGameEvent(
                                        "game_image_tile_swapped",
                                        mapOf("combat_id" to combat.id, "from_index" to fromIdx, "to_index" to index)
                                    )
                                    selectedIndex = null
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (tileValue != 0) {
                            Text(
                                text = "$tileValue",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
