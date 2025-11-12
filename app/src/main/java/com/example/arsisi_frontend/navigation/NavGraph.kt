package com.example.arsisi_frontend.navigation


import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.arsisi_frontend.data.repository.FakeAgendaRepositoryImpl
import com.example.arsisi_frontend.ui.agenda.AgendaFormScreen
import com.example.arsisi_frontend.ui.agenda.AgendaListScreen
import com.example.arsisi_frontend.ui.agenda.AgendaViewModel
import com.example.arsisi_frontend.ui.agenda.AgendaViewModelFactory
import com.example.arsisi_frontend.ui.theme.ArsiBeige
import com.example.arsisi_frontend.ui.theme.ArsiBrown
import com.example.arsisi_frontend.ui.theme.ArsiGray

// 1. Definisikan Rute
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AgendaList : Screen("agenda")
    object AgendaForm : Screen("agenda_form")
    object Profile : Screen("profile")
}

// 2. Definisikan Bottom Bar Items
data class BottomNavItem(val screen: Screen, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Default.Home),
    BottomNavItem(Screen.AgendaList, "Agenda", Icons.Default.Search),
    BottomNavItem(Screen.Profile, "Profil", Icons.Default.Person)
)

// 3. Main Navigation Host
@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    // Inisialisasi Repository & ViewModel Factory di sini
    // (Nanti ini akan di-provide oleh Hilt/Dagger)
    val agendaRepository = FakeAgendaRepositoryImpl()
    val agendaViewModelFactory = AgendaViewModelFactory(agendaRepository)

    // ViewModel ini akan 'di-scope' ke NavHost,
    // sehingga bisa dipakai bersama oleh ListScreen dan FormScreen
    val agendaViewModel: AgendaViewModel = viewModel(factory = agendaViewModelFactory)

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            // Hanya tampilkan BottomBar di layar utama
            val showBottomBar = bottomNavItems.any { it.screen.route == currentDestination?.route }

            if (showBottomBar) {
                NavigationBar(
                    containerColor = ArsiBeige,
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ArsiBrown,
                                selectedTextColor = ArsiBrown,
                                unselectedIconColor = ArsiGray,
                                unselectedTextColor = ArsiGray,
                                indicatorColor = ArsiBeige // atau warna lain
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.AgendaList.route, // Mulai dari AgendaList
            modifier = Modifier.padding(innerPadding)
        ) {
            // Rute untuk layar Home (placeholder)
            composable(Screen.Home.route) {
                Text("Halaman Home")
            }

            // Rute untuk Layar Daftar Agenda
            composable(Screen.AgendaList.route) {
                AgendaListScreen(
                    navController = navController,
                    viewModel = agendaViewModel
                )
            }

            // Rute untuk Layar Form Agenda
            composable(Screen.AgendaForm.route) {
                AgendaFormScreen(
                    navController = navController,
                    viewModel = agendaViewModel
                )
            }

            // Rute untuk layar Profil (placeholder)
            composable(Screen.Profile.route) {
                Text("Halaman Profil")
            }
        }
    }
}