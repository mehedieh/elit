package com.mehedi.elit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private data class Tab(val route: String, val glyph: String, val label: String)

private val TABS = listOf(
    Tab("home", "⌂", "Home"),
    Tab("library", "▤", "Library"),
    Tab("quiz", "◎", "Quiz"),
    Tab("revision", "⟳", "Revision"),
    Tab("settings", "≡", "Settings")
)

@Composable
fun ElitApp(vm: AppViewModel = viewModel()) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"
    val showTabs = TABS.any { it.route == currentRoute }

    Column(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .statusBarsPadding()
    ) {
        Box(Modifier.weight(1f)) {
            NavHost(navController = nav, startDestination = "home") {
                composable("home") { HomeScreen(vm, nav) }
                composable("library") { LibraryScreen(vm, nav) }
                composable("quiz") { QuizHubScreen(vm, nav) }
                composable("revision") { RevisionScreen(vm, nav) }
                composable("settings") { SettingsScreen(vm, nav) }
                composable(
                    "topic/{topicId}",
                    arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                ) { entry ->
                    TopicScreen(vm, nav, entry.arguments?.getString("topicId") ?: "")
                }
                composable(
                    "quizSession/{mode}/{topicId}",
                    arguments = listOf(
                        navArgument("mode") { type = NavType.StringType },
                        navArgument("topicId") { type = NavType.StringType }
                    )
                ) { entry ->
                    QuizSessionScreen(
                        vm, nav,
                        entry.arguments?.getString("mode") ?: "practice",
                        entry.arguments?.getString("topicId") ?: "all"
                    )
                }
                composable("flashcards") { FlashcardsScreen(vm, nav) }
                composable("timeline") { TimelineScreen(vm, nav) }
                composable("facts") { FactsScreen(vm, nav) }
                composable("reader") { ReaderScreen(vm, nav) }
                composable(
                    "pageText/{page}",
                    arguments = listOf(navArgument("page") { type = NavType.IntType })
                ) { entry ->
                    PageTextScreen(vm, nav, entry.arguments?.getInt("page") ?: 2)
                }
                composable(
                    "pdfView/{uri}",
                    arguments = listOf(navArgument("uri") { type = NavType.StringType })
                ) { entry ->
                    PdfViewScreen(vm, nav, entry.arguments?.getString("uri") ?: "")
                }
                composable("search") { SearchScreen(vm, nav) }
                composable("bookmarks") { BookmarksScreen(vm, nav) }
                composable("stats") { StatsScreen(vm, nav) }
            }
        }
        if (showTabs) {
            Column(Modifier.background(C.Bg)) {
                DividerLine()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = 8.dp)
                ) {
                    TABS.forEach { tab ->
                        val selected = currentRoute == tab.route
                        Column(
                            Modifier
                                .weight(1f)
                                .clickable {
                                    if (!selected) {
                                        nav.navigate(tab.route) {
                                            popUpTo("home") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                tab.glyph,
                                color = if (selected) C.Text else C.Tertiary,
                                fontFamily = ElitFont, fontSize = 19.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                tab.label,
                                color = if (selected) C.Text else C.Tertiary,
                                fontFamily = ElitFont, fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
