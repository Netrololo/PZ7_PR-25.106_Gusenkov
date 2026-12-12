package com.example.imatchapp.presentation.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.imatchapp.ui.theme.BrandPink
import com.example.imatchapp.ui.theme.BrandPinkDark
import com.example.imatchapp.ui.theme.BrandPinkLight
import com.example.imatchapp.ui.theme.TextGray
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Краткое описание: Главный экран (Landing Screen) с карточками разделов, боковым меню и нижней панелью.
 * Дата создания: 12-11-2026
 * Автор создания: Гусенков
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingScreen(
    userEmail: String,
    onOpenScheduleGame: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color.White) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable {
                            scope.launch { drawerState.close() }
                            onOpenProfile()
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(BrandPinkLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = BrandPink)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Player Profile", fontWeight = FontWeight.Bold, color = BrandPink)
                            Text(userEmail.ifEmpty { "gamer@imatch.ru" }, fontSize = 12.sp, color = TextGray)
                        }
                    }
                    IconButton(onClick = { scope.launch { drawerState.close() } }) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть меню", tint = BrandPink)
                    }
                }
                HorizontalDivider()

                val menuItems = listOf(
                    "My Profile" to Icons.Default.Person,
                    "Schedule" to Icons.Default.Event,
                    "Statistics" to Icons.Default.BarChart,
                    "Discover Combat" to Icons.Default.Explore,
                    "Chat" to Icons.Default.Chat,
                    "Change Language" to Icons.Default.Language,
                    "Change App Skin" to Icons.Default.Palette
                )

                menuItems.forEach { (label, icon) ->
                    NavigationDrawerItem(
                        icon = { Icon(icon, contentDescription = null, tint = BrandPink) },
                        label = { Text(label) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            when (label) {
                                "My Profile" -> onOpenProfile()
                                "Schedule" -> onOpenScheduleGame()
                                "Statistics" -> onOpenStatistics()
                                "Discover Combat" -> onOpenDiscover()
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                HorizontalDivider()
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = BrandPink) },
                    label = { Text("Logout", color = BrandPink, fontWeight = FontWeight.Bold) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onLogout()
                    }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = Color.White,
            topBar = {
                TopAppBar(
                    title = { Text("GAAMETIIME", fontWeight = FontWeight.Bold, color = BrandPink) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Меню", tint = BrandPink)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            bottomBar = {
                BottomAppBar(containerColor = BrandPink) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.Home, contentDescription = "Главная", tint = Color.White)
                        }
                        FloatingActionButton(
                            onClick = onOpenScheduleGame,
                            containerColor = Color.White,
                            contentColor = BrandPink,
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Schedule Game")
                        }
                        IconButton(onClick = onOpenStatistics) {
                            Icon(Icons.Default.BarChart, contentDescription = "Статистика", tint = Color.White)
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LandingCard(
                    title = "Schedule",
                    subtitle = "Easily create an upcoming event and get ready for battle",
                    icon = Icons.Default.Event,
                    onClick = onOpenScheduleGame
                )
                LandingCard(
                    title = "Statistics",
                    subtitle = "Check out your combat stats and earnings",
                    icon = Icons.Default.BarChart,
                    onClick = onOpenStatistics
                )
                LandingCard(
                    title = "Discover Combats",
                    subtitle = "Find out what's happening in the gaming world",
                    icon = Icons.Default.Explore,
                    onClick = onOpenDiscover
                )
                LandingCard(
                    title = "Most Popular Players",
                    subtitle = "View player profiles and customize your avatar",
                    icon = Icons.Default.Person,
                    onClick = onOpenProfile
                )
            }
        }
    }
}
@Composable
private fun LandingCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrandPink)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                Text(subtitle, fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
        }
    }
}

/**
 * Краткое описание: Экран планирования игры (Schedule Game) с выбором категории и галочкой уведомления.
 * Дата создания: 12-11-2026
 * Автор создания: Гусенков
 */
@Composable
fun ScheduleGameScreen(
    onPublishClick: (title: String, category: String, date: String, time: String, notify: Boolean) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    var gameName by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Image") }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedDate by rememberSaveable { mutableStateOf("Select Date") }
    var selectedTime by rememberSaveable { mutableStateOf("Select Time") }
    var notifyBeforeGame by rememberSaveable { mutableStateOf(true) }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            selectedDate = String.format("%02d.%02d.%04d", day, month + 1, year)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            selectedTime = String.format("%02d:%02d", hour, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Schedule Game",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = BrandPink
        )

        OutlinedTextField(
            value = gameName,
            onValueChange = { gameName = it },
            label = { Text("Game Name") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Category (Image / Circle)") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { datePickerDialog.show() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(selectedDate, color = BrandPink)
            }

            OutlinedButton(
                onClick = { timePickerDialog.show() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(selectedTime, color = BrandPink)
            }
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            shape = RoundedCornerShape(12.dp),
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { notifyBeforeGame = !notifyBeforeGame },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = notifyBeforeGame,
                onCheckedChange = { notifyBeforeGame = it },
                colors = CheckboxDefaults.colors(checkedColor = BrandPink)
            )
            Text("Напомнить за 1 час до начала игры", fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                onPublishClick(
                    gameName.ifEmpty { "Match" },
                    category.ifEmpty { "Image" },
                    selectedDate,
                    selectedTime,
                    notifyBeforeGame
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = BrandPink),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Publish", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
/**
 * Краткое описание: Экран успешного создания игры (Published Successful) на градиентном розовом фоне.
 * Дата создания: 12-11-2026
 * Автор создания: Гусенков
 */
@Composable
fun SuccessScreen(
    onBackToLanding: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BrandPink, BrandPinkDark)
                )
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Успех",
                tint = Color.White,
                modifier = Modifier.size(54.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Published\nSuccessful",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Your game has been successfully scheduled and saved on server.",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(36.dp))
        Button(
            onClick = onBackToLanding,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .width(200.dp)
                .height(48.dp)
        ) {
            Text("Continue", color = BrandPink, fontWeight = FontWeight.Bold)
        }
    }
}
