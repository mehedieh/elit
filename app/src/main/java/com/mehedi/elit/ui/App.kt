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
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
                composable("bcsJob") { BcsJobScreen(vm, nav) }
                composable(
                    "section/{kind}",
                    arguments = listOf(navArgument("kind") { type = NavType.StringType })
                ) { entry ->
                    SectionScreen(vm, nav, entry.arguments?.getString("kind") ?: "practice")
                }
                composable(
                    "govtExams/{kind}",
                    arguments = listOf(navArgument("kind") { type = NavType.StringType })
                ) { entry ->
                    GovtExamsScreen(vm, nav, entry.arguments?.getString("kind") ?: "practice")
                }
                composable(
                    "bcs/{kind}",
                    arguments = listOf(navArgument("kind") { type = NavType.StringType })
                ) { entry ->
                    BcsHomeScreen(vm, nav, entry.arguments?.getString("kind") ?: "exam")
                }
                composable(
                    "supplementGk/{kind}",
                    arguments = listOf(navArgument("kind") { type = NavType.StringType })
                ) { entry ->
                    SupplementGkScreen(vm, nav, entry.arguments?.getString("kind") ?: "practice")
                }
                composable(
                    "bcsExam/{number}",
                    arguments = listOf(navArgument("number") { type = NavType.IntType })
                ) { entry ->
                    BcsExamScreen(vm, nav, entry.arguments?.getInt("number") ?: 35)
                }
                composable(
                    "bcsSubject/{subjectId}/{kind}",
                    arguments = listOf(
                        navArgument("subjectId") { type = NavType.StringType },
                        navArgument("kind") { type = NavType.StringType }
                    )
                ) { entry ->
                    BcsSubjectScreen(
                        vm, nav,
                        entry.arguments?.getString("subjectId") ?: "",
                        entry.arguments?.getString("kind") ?: "reading"
                    )
                }
                composable(
                    "govtExam/{examId}/{kind}",
                    arguments = listOf(
                        navArgument("examId") { type = NavType.StringType },
                        navArgument("kind") { type = NavType.StringType }
                    )
                ) { entry ->
                    GovtExamDetailScreen(
                        vm, nav,
                        entry.arguments?.getString("examId") ?: "",
                        entry.arguments?.getString("kind") ?: "practice"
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
                composable("topicGuru") { TopicGuruScreen(vm, nav) }
                composable("englit") { EngLitScreen(vm, nav) }
                composable(
                    "englitSection/{number}",
                    arguments = listOf(navArgument("number") { type = NavType.IntType })
                ) { entry ->
                    EngLitSectionScreen(vm, nav, entry.arguments?.getInt("number") ?: 1)
                }
                composable(
                    "subtopics/{topicId}",
                    arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                ) { entry ->
                    SubtopicsScreen(vm, nav, entry.arguments?.getString("topicId") ?: "")
                }
                composable("jobSolution") { JobSolutionScreen(vm, nav) }
                composable("examGrid") { ExamGridScreen(vm, nav) }
                composable("routine") { RoutineScreen(vm, nav) }
                composable("studySections") { StudySectionsScreen(vm, nav) }
                composable(
                    "studyDetail/{sectionId}",
                    arguments = listOf(navArgument("sectionId") { type = NavType.StringType })
                ) { entry ->
                    StudyDetailScreen(vm, nav, entry.arguments?.getString("sectionId") ?: "")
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
 * Premium floating navigation dock: white neumorphic bar, deep-green
 * solid selected pill that glides between tabs, filled premium icons
 * with an amber accent dot when selected, refined stroke icons and
 * muted labels otherwise. Every tab target is the full cell
 * (>= 48dp tall, full fifth of the bar wide); labels are single-line
 * with font-scale capping so they never clip or overlap.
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
    val barShape = RoundedCornerShape(20.dp)

    Box(
        Modifier
            .fillMaxWidth()
            .background(C.Bg)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 10.dp, bottom = 14.dp)
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(80.dp)
                .neuSurface(20.dp, C.NeuFace, C.NeuOutline)
                .clip(barShape)
                .padding(6.dp)
        ) {
            val cellWidth = maxWidth / TABS.size

            // Gliding deep-green selected pill.
            Box(
                Modifier
                    .offset(x = cellWidth * animatedIndex)
                    .width(cellWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .neuSurface(14.dp, C.PurpleDeep, C.MattePrimaryEdge)
                    .clip(RoundedCornerShape(14.dp))
            )

            Row(Modifier.fillMaxSize()) {
                TABS.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val iconColor by animateColorAsState(
                        targetValue = if (selected) Color.White else C.Secondary,
                        label = "navIconColor"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) Color.White else C.Secondary,
                        label = "navLabelColor"
                    )
                    val contentScale by animateFloatAsState(
                        targetValue = when {
                            pressed -> 0.93f
                            selected -> 1.04f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "navContentScale"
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
                                interactionSource = interaction,
                                indication = null
                            ) { if (!selected) onSelect(tab) }
                            .padding(start = 2.dp, end = 2.dp, top = 9.dp, bottom = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier.scale(contentScale),
                            contentAlignment = Alignment.Center
                        ) {
                            NavIcon(
                                icon = tab.icon,
                                color = iconColor,
                                filled = selected,
                                modifier = Modifier.size(27.dp)
                            )
                        }
                        // Cap font scaling: at a large system font scale
                        // "Revision"/"Settings" would overflow their fifth
                        // of the bar. Ellipsis is the last-resort guard;
                        // the label stays centred on one line.
                        val labelScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
                        Text(
                            tab.label,
                            color = labelColor,
                            fontFamily = ElitFont,
                            fontSize = (11f / labelScale).sp,
                            lineHeight = (14f / labelScale).sp,
                            letterSpacing = (0.3f / labelScale).sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(contentScale)
                                .padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Premium tab icons, one consistent geometry and stroke weight.
 * Unselected: refined rounded stroke in muted ink. Selected: solid
 * filled silhouette in white on the deep-green pill, fine detail
 * knocked out in deep green, plus a small amber accent dot.
 */
@Composable
private fun NavIcon(
    icon: TabIcon,
    color: Color,
    filled: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.minDimension
        val stroke = Stroke(
            width = w * 0.085f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val detail = C.PurpleDeep
        fun pt(x: Float, y: Float) = Offset(w * x, w * y)
        when (icon) {
            TabIcon.Home -> {
                if (filled) {
                    val body = Path().apply {
                        moveTo(w * 0.50f, w * 0.10f)
                        lineTo(w * 0.88f, w * 0.42f)
                        lineTo(w * 0.80f, w * 0.42f)
                        lineTo(w * 0.80f, w * 0.86f)
                        quadraticBezierTo(w * 0.80f, w * 0.90f, w * 0.76f, w * 0.90f)
                        lineTo(w * 0.24f, w * 0.90f)
                        quadraticBezierTo(w * 0.20f, w * 0.90f, w * 0.20f, w * 0.86f)
                        lineTo(w * 0.20f, w * 0.42f)
                        lineTo(w * 0.12f, w * 0.42f)
                        close()
                    }
                    drawPath(body, color)
                    // Arched door knocked out of the silhouette.
                    val door = Path().apply {
                        moveTo(w * 0.42f, w * 0.90f)
                        lineTo(w * 0.42f, w * 0.66f)
                        quadraticBezierTo(w * 0.50f, w * 0.57f, w * 0.58f, w * 0.66f)
                        lineTo(w * 0.58f, w * 0.90f)
                        close()
                    }
                    drawPath(door, detail)
                } else {
                    val p = Path().apply {
                        moveTo(w * 0.14f, w * 0.46f)
                        lineTo(w * 0.50f, w * 0.16f)
                        lineTo(w * 0.86f, w * 0.46f)
                        moveTo(w * 0.24f, w * 0.39f)
                        lineTo(w * 0.24f, w * 0.84f)
                        lineTo(w * 0.76f, w * 0.84f)
                        lineTo(w * 0.76f, w * 0.39f)
                    }
                    drawPath(p, color, style = stroke)
                    val door = Path().apply {
                        moveTo(w * 0.42f, w * 0.84f)
                        lineTo(w * 0.42f, w * 0.64f)
                        quadraticBezierTo(w * 0.50f, w * 0.56f, w * 0.58f, w * 0.64f)
                        lineTo(w * 0.58f, w * 0.84f)
                    }
                    drawPath(door, color, style = stroke)
                }
            }
            TabIcon.Library -> {
                // Open book: two clear pages + spine, echoing the ELit logo.
                val left = Path().apply {
                    moveTo(w * 0.50f, w * 0.24f)
                    lineTo(w * 0.18f, w * 0.17f)
                    lineTo(w * 0.18f, w * 0.78f)
                    lineTo(w * 0.50f, w * 0.85f)
                    close()
                }
                val right = Path().apply {
                    moveTo(w * 0.50f, w * 0.24f)
                    lineTo(w * 0.82f, w * 0.17f)
                    lineTo(w * 0.82f, w * 0.78f)
                    lineTo(w * 0.50f, w * 0.85f)
                    close()
                }
                if (filled) {
                    drawPath(left, color)
                    drawPath(right, color)
                    drawLine(detail, pt(0.50f, 0.26f), pt(0.50f, 0.83f),
                        strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                    drawLine(detail, pt(0.27f, 0.36f), pt(0.41f, 0.39f),
                        strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                    drawLine(detail, pt(0.27f, 0.52f), pt(0.41f, 0.55f),
                        strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                    drawLine(detail, pt(0.59f, 0.39f), pt(0.73f, 0.36f),
                        strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                    drawLine(detail, pt(0.59f, 0.55f), pt(0.73f, 0.52f),
                        strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                } else {
                    drawPath(left, color, style = stroke)
                    drawPath(right, color, style = stroke)
                    drawLine(color, pt(0.50f, 0.24f), pt(0.50f, 0.85f),
                        strokeWidth = w * 0.07f, cap = StrokeCap.Round)
                }
            }
            TabIcon.Quiz -> {
                // Rounded answer card with a bold check.
                if (filled) {
                    drawRoundRect(
                        color = color,
                        topLeft = pt(0.15f, 0.13f),
                        size = Size(w * 0.70f, w * 0.74f),
                        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                    )
                    val check = Path().apply {
                        moveTo(w * 0.34f, w * 0.52f)
                        lineTo(w * 0.46f, w * 0.65f)
                        lineTo(w * 0.68f, w * 0.36f)
                    }
                    drawPath(check, detail, style = Stroke(
                        width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round
                    ))
                } else {
                    drawRoundRect(
                        color = color,
                        topLeft = pt(0.17f, 0.15f),
                        size = Size(w * 0.66f, w * 0.70f),
                        cornerRadius = CornerRadius(w * 0.17f, w * 0.17f),
                        style = stroke
                    )
                    val check = Path().apply {
                        moveTo(w * 0.35f, w * 0.52f)
                        lineTo(w * 0.46f, w * 0.63f)
                        lineTo(w * 0.66f, w * 0.37f)
                    }
                    drawPath(check, color, style = stroke)
                }
            }
            TabIcon.Revision -> {
                // Circular return arrow with a solid arrowhead.
                val arcStroke = Stroke(
                    width = w * if (filled) 0.115f else 0.085f,
                    cap = StrokeCap.Round, join = StrokeJoin.Round
                )
                drawArc(
                    color = color,
                    startAngle = 35f,
                    sweepAngle = 305f,
                    useCenter = false,
                    topLeft = pt(0.19f, 0.19f),
                    size = Size(w * 0.62f, w * 0.62f),
                    style = arcStroke
                )
                if (filled) {
                    val head = Path().apply {
                        moveTo(w * 0.86f, w * 0.12f)
                        lineTo(w * 0.86f, w * 0.42f)
                        lineTo(w * 0.58f, w * 0.42f)
                        close()
                    }
                    drawPath(head, color)
                } else {
                    val head = Path().apply {
                        moveTo(w * 0.81f, w * 0.16f)
                        lineTo(w * 0.81f, w * 0.40f)
                        lineTo(w * 0.57f, w * 0.40f)
                    }
                    drawPath(head, color, style = stroke)
                }
            }
            TabIcon.Settings -> {
                // Refined sliders with solid knobs.
                val rows = listOf(0.30f to 0.65f, 0.50f to 0.35f, 0.70f to 0.58f)
                rows.forEach { (y, knobX) ->
                    drawLine(color, pt(0.16f, y), pt(0.84f, y),
                        strokeWidth = w * if (filled) 0.10f else 0.085f,
                        cap = StrokeCap.Round)
                    if (filled) {
                        drawCircle(color = color, radius = w * 0.115f, center = pt(knobX, y))
                        drawCircle(color = detail, radius = w * 0.045f, center = pt(knobX, y))
                    } else {
                        drawCircle(
                            color = C.NeuFace, radius = w * 0.10f, center = pt(knobX, y)
                        )
                        drawCircle(
                            color = color, radius = w * 0.10f, center = pt(knobX, y),
                            style = Stroke(width = w * 0.085f)
                        )
                        drawCircle(color = color, radius = w * 0.032f, center = pt(knobX, y))
                    }
                }
            }
        }
        // Amber accent dot on the selected (filled) icon.
        if (filled) {
            drawCircle(color = C.Amber, radius = w * 0.075f, center = pt(0.88f, 0.10f))
            drawCircle(
                color = detail, radius = w * 0.075f, center = pt(0.88f, 0.10f),
                style = Stroke(width = w * 0.035f)
            )
        }
    }
}
