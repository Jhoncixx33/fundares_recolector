package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppDatabase
import com.example.data.FundaresRepository
import com.example.domain.usecase.CheckAuthStatusUseCase
import com.example.domain.usecase.RecordCollectionUseCase
import com.example.domain.usecase.RegisterCollectorUseCase
import com.example.ui.FundaresViewModel
import com.example.ui.FundaresViewModelFactory
import com.example.ui.Screen
import com.example.ui.Tab
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DetalleRecoleccionScreen
import com.example.ui.screens.EnRutaScreen
import com.example.ui.screens.LogsTabScreen
import com.example.ui.screens.ProfileTabScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getDatabase(applicationContext)
        val repository = FundaresRepository(db.fundaresDao())
        val checkAuthUseCase = CheckAuthStatusUseCase(repository)
        val registerUseCase = RegisterCollectorUseCase(repository)
        val recordUseCase = RecordCollectionUseCase(repository)

        val viewModel: FundaresViewModel by viewModels {
            FundaresViewModelFactory(
                application = application,
                repository = repository,
                checkAuthStatusUseCase = checkAuthUseCase,
                registerCollectorUseCase = registerUseCase,
                recordCollectionUseCase = recordUseCase
            )
        }

        setContent {
            MyApplicationTheme {
                AppScreenContainer(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AppScreenContainer(viewModel: FundaresViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF9F9F9)
    ) {
        when (currentScreen) {
            is Screen.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF9F9F9)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            is Screen.Register -> {
                com.example.ui.screens.RegisterScreen(viewModel = viewModel)
            }

            is Screen.EnRuta -> {
                val routeId = (currentScreen as Screen.EnRuta).routeId
                EnRutaScreen(viewModel = viewModel, routeId = routeId)
            }

            is Screen.DetalleRecoleccion -> {
                val routeId = (currentScreen as Screen.DetalleRecoleccion).routeId
                DetalleRecoleccionScreen(viewModel = viewModel, routeId = routeId)
            }

            is Screen.Dashboard -> {
                Scaffold(
                    bottomBar = {
                        BottomBar(
                            currentTab = currentTab,
                            onTabSelected = { viewModel.selectTab(it) }
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentTab) {
                            Tab.Dashboard -> DashboardScreen(viewModel = viewModel)
                            Tab.Routes -> EnRutaScreen(viewModel = viewModel, routeId = 1)
                            Tab.Logs -> LogsTabScreen(viewModel = viewModel)
                            Tab.Profile -> ProfileTabScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomBar(
    currentTab: Tab,
    onTabSelected: (Tab) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(72.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        NavigationBarItem(
            selected = currentTab == Tab.Dashboard,
            onClick = { onTabSelected(Tab.Dashboard) },
            icon = {
                Icon(
                    imageVector = if (currentTab == Tab.Dashboard) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                    contentDescription = "Dashboard"
                )
            },
            label = { Text("Dashboard", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF002109),
                selectedTextColor = Color(0xFF00450D),
                indicatorColor = Color(0xFFBDEFBE),
                unselectedIconColor = Color(0xFF41493E),
                unselectedTextColor = Color(0xFF41493E)
            )
        )

        NavigationBarItem(
            selected = currentTab == Tab.Routes,
            onClick = { onTabSelected(Tab.Routes) },
            icon = {
                Icon(
                    imageVector = if (currentTab == Tab.Routes) Icons.Filled.Map else Icons.Outlined.Map,
                    contentDescription = "Rutas"
                )
            },
            label = { Text("Routes", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF002109),
                selectedTextColor = Color(0xFF00450D),
                indicatorColor = Color(0xFFBDEFBE),
                unselectedIconColor = Color(0xFF41493E),
                unselectedTextColor = Color(0xFF41493E)
            )
        )

        NavigationBarItem(
            selected = currentTab == Tab.Logs,
            onClick = { onTabSelected(Tab.Logs) },
            icon = {
                Icon(
                    imageVector = if (currentTab == Tab.Logs) Icons.Filled.HistoryEdu else Icons.Outlined.HistoryEdu,
                    contentDescription = "Registros"
                )
            },
            label = { Text("Logs", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF002109),
                selectedTextColor = Color(0xFF00450D),
                indicatorColor = Color(0xFFBDEFBE),
                unselectedIconColor = Color(0xFF41493E),
                unselectedTextColor = Color(0xFF41493E)
            )
        )

        NavigationBarItem(
            selected = currentTab == Tab.Profile,
            onClick = { onTabSelected(Tab.Profile) },
            icon = {
                Icon(
                    imageVector = if (currentTab == Tab.Profile) Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = "Perfil"
                )
            },
            label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF002109),
                selectedTextColor = Color(0xFF00450D),
                indicatorColor = Color(0xFFBDEFBE),
                unselectedIconColor = Color(0xFF41493E),
                unselectedTextColor = Color(0xFF41493E)
            )
        )
    }
}
