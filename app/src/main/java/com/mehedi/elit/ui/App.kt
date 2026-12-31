package com.mehedi.elit.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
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

private enum class TabIcon { Home, Library, Quiz, Revision, Settings }

private data class Tab(val route: String, val icon: TabIcon, val label: String)

private val TABS = listOf(
    Tab("home", TabIcon.Home, "Home"),
    Tab("library", TabIcon.Library, "Library"),
    Tab("quiz", TabIcon.Quiz, "Quiz"),
    Tab("revision", TabIcon.Revision, "Revision"),
    Tab("settings", TabIcon.Settings, "Settings")
)

@Composable
fun ElitApp(vm: AppViewModel = viewModel()) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"
    // The author directory is the Library Authors tab, so it keeps the tab bar.
    val showTabs = TABS.any { it.route == currentRoute } || currentRoute == "authors"
    val navRoute = if (currentRoute == "authors") "library" else currentRoute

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
                composable("authors") { LibraryScreen(vm, nav, initialTab = "Authors") }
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
                    "author/{authorId}",
                    arguments = listOf(navArgument("authorId") { type = NavType.StringType })
                ) { entry ->
                    AuthorScreen(vm, nav, entry.arguments?.getString("authorId") ?: "")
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
            PremiumBottomNav(
                currentRoute = navRoute,
                onSelect = { tab ->
                    nav.navigate(tab.route) {
                        popUpTo("home") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

/**
 * Premium floating navigation: an ivory bar lifted off the canvas by a soft,
 * tinted, layered shadow, with a hairline border and a whisper of top light.
 * A lavender pill glides between tabs on a spring; icons are custom
 * thin-stroke drawings (no glyphs), labels stay visible but quiet.
 */
@Composable
private fun PremiumBottomNav(currentRoute: String, onSelect: (Tab) -> Unit) {
    val selectedIndex = TABS.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "navIndicator"
    )
    val barShape = RoundedCornerShape(36.dp)

    Box(
        Modifier
            .fillMaxWidth()
            .background(C.Bg)
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = 8.dp, bottom = 16.dp)
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(74.dp)
                // Layered, tinted shadow: wide ambient + tighter contact shadow.
                .shadow(
                    elevation = 22.dp, shape = barShape,
                    ambientColor = Color(0xFF6E639E).copy(alpha = 0.20f),
                    spotColor = Color(0xFF6E639E).copy(alpha = 0.16f)
                )
                .shadow(
                    elevation = 6.dp, shape = barShape,
                    ambientColor = Color(0xFF3A3650).copy(alpha = 0.10f),
                    spotColor = Color(0xFF3A3650).copy(alpha = 0.08f)
                )
                .clip(barShape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFFFFF), Color(0xFFFBFAFD))
                    )
                )
                .border(1.dp, Color(0xFFECE9F6), barShape)
                .padding(7.dp)
        ) {
            val cellWidth = maxWidth / TABS.size

            // Gliding selected pill.
            Box(
                Modifier
                    .offset(x = cellWidth * animatedIndex)
                    .width(cellWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(C.LavenderSoft, Color(0xFFE7E1FC))
                        )
                    )
                    .border(1.dp, Color(0xFFDDD4FA), RoundedCornerShape(19.dp))
            )

            Row(Modifier.fillMaxSize()) {
                TABS.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val iconColor by animateColorAsState(
                        targetValue = if (selected) Color(0xFF6C5BD8) else Color(0xFFA3A3AC),
                        label = "navIconColor"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) C.Ink else Color(0xFFA3A3AC),
                        label = "navLabelColor"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.08f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "navIconScale"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics {
                                contentDescription = tab.label
                                role = Role.Tab
                                this.selected = selected
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { if (!selected) onSelect(tab) }
                            .padding(top = 10.dp, bottom = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NavIcon(
                            icon = tab.icon,
                            color = iconColor,
                            modifier = Modifier
                                .size(25.dp)
                                .scale(iconScale)
                        )
                        Text(
                            tab.label,
                            color = labelColor,
                            fontFamily = ElitFont,
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 0.2.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Clean thin-stroke tab icons, one consistent weight, rounded caps and joins. */
@Composable
private fun NavIcon(icon: TabIcon, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.minDimension
        val stroke = Stroke(
            width = w * 0.078f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        fun pt(x: Float, y: Float) = Offset(w * x, w * y)
        when (icon) {
            TabIcon.Home -> {
                val p = Path().apply {
                    moveTo(w * 0.16f, w * 0.47f)
                    lineTo(w * 0.50f, w * 0.18f)
                    lineTo(w * 0.84f, w * 0.47f)
                    moveTo(w * 0.26f, w * 0.40f)
                    lineTo(w * 0.26f, w * 0.82f)
                    lineTo(w * 0.74f, w * 0.82f)
                    lineTo(w * 0.74f, w * 0.40f)
                }
                drawPath(p, color, style = stroke)
                // Door
                val door = Path().apply {
                    moveTo(w * 0.43f, w * 0.82f)
                    lineTo(w * 0.43f, w * 0.62f)
                    quadraticBezierTo(w * 0.50f, w * 0.55f, w * 0.57f, w * 0.62f)
                    lineTo(w * 0.57f, w * 0.82f)
                }
                drawPath(door, color, style = stroke)
            }
            TabIcon.Library -> {
                // Open book, echoing the ELit logo.
                val left = Path().apply {
                    moveTo(w * 0.50f, w * 0.30f)
                    quadraticBezierTo(w * 0.34f, w * 0.19f, w * 0.16f, w * 0.24f)
                    lineTo(w * 0.16f, w * 0.78f)
                    quadraticBezierTo(w * 0.34f, w * 0.73f, w * 0.50f, w * 0.83f)
                    close()
                }
                val right = Path().apply {
                    moveTo(w * 0.50f, w * 0.30f)
                    quadraticBezierTo(w * 0.66f, w * 0.19f, w * 0.84f, w * 0.24f)
                    lineTo(w * 0.84f, w * 0.78f)
                    quadraticBezierTo(w * 0.66f, w * 0.73f, w * 0.50f, w * 0.83f)
                    close()
                }
                drawPath(left, color, style = stroke)
                drawPath(right, color, style = stroke)
            }
            TabIcon.Quiz -> {
                // Rounded card with a check.
                drawRoundRect(
                    color = color,
                    topLeft = pt(0.18f, 0.16f),
                    size = Size(w * 0.64f, w * 0.68f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                    style = stroke
                )
                val check = Path().apply {
                    moveTo(w * 0.36f, w * 0.52f)
                    lineTo(w * 0.47f, w * 0.63f)
                    lineTo(w * 0.66f, w * 0.38f)
                }
                drawPath(check, color, style = stroke)
            }
            TabIcon.Revision -> {
                // Circular return arrow.
                drawArc(
                    color = color,
                    startAngle = 40f,
                    sweepAngle = 300f,
                    useCenter = false,
                    topLeft = pt(0.20f, 0.20f),
                    size = Size(w * 0.60f, w * 0.60f),
                    style = stroke
                )
                val head = Path().apply {
                    moveTo(w * 0.80f, w * 0.20f)
                    lineTo(w * 0.80f, w * 0.40f)
                    lineTo(w * 0.60f, w * 0.40f)
                }
                drawPath(head, color, style = stroke)
            }
            TabIcon.Settings -> {
                // Refined sliders.
                val rows = listOf(0.32f to 0.64f, 0.52f to 0.36f, 0.72f to 0.58f)
                rows.forEach { (y, knobX) ->
                    drawLine(color, pt(0.18f, y), pt(0.82f, y), strokeWidth = w * 0.078f, cap = StrokeCap.Round)
                    drawCircle(
                        color = color,
                        radius = w * 0.085f,
                        center = pt(knobX, y),
                        style = Stroke(width = w * 0.078f)
                    )
                }
            }
        }
    }
}
