package com.mehedi.elit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

/** Bangla digits for numbered topic cards (১. ২. ৩. …). */
private fun bnNum(n: Int): String =
    n.toString().map { c -> if (c.isDigit()) "০১২৩৪৫৬৭৮৯"[c - '0'] else c }.joinToString("")

private fun compactCount(n: Int): String =
    if (n >= 1000) "%.1fK".format(n / 1000.0) else "$n"

/** Premium action button: standard 50dp height, 12dp radius, centred
 *  13sp bold label, optional premium icon, real pressed state.
 *  Variants: primary = solid green, amber = amber tint, plain = white. */
enum class TopicBtnStyle { Primary, Amber, Plain }

@Composable
private fun TopicButton(
    text: String,
    style: TopicBtnStyle = TopicBtnStyle.Plain,
    icon: PIcon? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val face = when {
        style == TopicBtnStyle.Primary && pressed -> C.NeuPrimaryPressed
        style == TopicBtnStyle.Primary -> C.NeuPrimaryFace
        style == TopicBtnStyle.Amber && pressed -> Color(0xFFFBE0AC)
        style == TopicBtnStyle.Amber -> C.YellowChip
        pressed -> C.NeuFacePressed
        else -> C.NeuFace
    }
    val fg = if (style == TopicBtnStyle.Primary) Color.White else C.Text
    val edge = if (style == TopicBtnStyle.Primary) C.MattePrimaryEdge else C.NeuOutline
    Box(
        modifier
            .heightIn(min = 50.dp)
            .neuSurface(12.dp, face, edge, pressed = pressed)
            .clip(RoundedCornerShape(12.dp))
            .clickable(interactionSource = interaction, indication = null) { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                PremiumIcon(icon, fg, 16.dp)
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text, color = fg, fontFamily = ElitFont,
                fontSize = 13.sp, fontWeight = FontWeight.Bold, lineHeight = 17.sp,
                textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Circular read-progress ring with read/total in the centre. */
@Composable
private fun ReadRing(read: Int, total: Int) {
    val f = if (total == 0) 0f else (read.toFloat() / total).coerceIn(0f, 1f)
    Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 9.dp.toPx()
            val inset = stroke / 2f
            drawArc(
                color = C.Track, startAngle = -90f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (f > 0f) drawArc(
                color = C.Purple, startAngle = -90f, sweepAngle = 360f * f, useCenter = false,
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            "${compactCount(read)}/${compactCount(total)}", color = C.Text, fontFamily = ElitFont,
            fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 15.sp,
            textAlign = TextAlign.Center, maxLines = 1
        )
    }
}

/**
 * Topic Guru (টপিক গুরু): the 12 BCS/job subjects as numbered cards with
 * real subtopic/question counts, read progress from distinct attempted
 * questions, favourite heart and All Questions / All Subtopics /
 * Random Quiz actions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicGuruScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val pools = remember(content) {
        content.topicDefs.associate { it.id to content.topicPool(it.id) }
    }
    val attemptedIds = remember(attempts) { attempts.map { it.questionId }.toSet() }
    val favouriteIds = remember(bookmarks) {
        bookmarks.filter { it.type == "mcq" }.map { it.refId }.toSet()
    }
    val totalQ = content.topicDefs.sumOf { it.questionCount }
    val totalSub = content.topicDefs.sumOf { it.subtopics.size }

    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "টপিক গুরু · Topic Guru",
                "সব প্রশ্ন টপিক অনুযায়ী সাজানো",
                onBack = { nav.popBackStack() }
            )
            Spacer(Modifier.height(14.dp))
            Panel(Modifier.fillMaxWidth(), background = C.PurpleDeep) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PremiumIconBadge(PIcon.Target, C.Amber, C.Ink, 48.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "মোট প্রশ্ন: ${formatCount(totalQ)}টি",
                            color = Color.White, fontFamily = ElitFont,
                            fontSize = 16.5f.sp, fontWeight = FontWeight.Bold, lineHeight = 23.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "$totalSub subtopics · টপিক যুক্ত করা সম্পূর্ণ",
                            color = Color.White.copy(alpha = 0.85f), fontFamily = ElitFont,
                            fontSize = 12.5f.sp, lineHeight = 18.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        if (content.topicDefs.isEmpty()) {
            item { EmptyState("Topic Guru is loading", "One moment — subjects will appear here.") }
        }
        itemsIndexed(content.topicDefs) { i, def ->
            val pool = pools[def.id].orEmpty()
            val poolIds = remember(pool) { pool.map { it.id }.toSet() }
            val read = attemptedIds.count { it in poolIds }
            val pct = if (pool.isEmpty()) 0.0 else read * 100.0 / pool.size
            val favCount = favouriteIds.count { it in poolIds }
            val hearted = bookmarks.any { it.id == "topicGuru:${def.id}" }
            val mainTitle = if (def.id.startsWith("bangla")) def.titleBn else def.title
            val subTitle = if (def.id.startsWith("bangla")) def.title else def.titleBn
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${bnNum(i + 1)}. $mainTitle", color = C.Text, fontFamily = ElitFont,
                                fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                subTitle, color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.sp, lineHeight = 18.sp, maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            Modifier.clip(RoundedCornerShape(50)).clickable {
                                vm.toggleBookmark("topicGuru", def.id, def.title)
                            }.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PremiumIcon(
                                PIcon.Heart,
                                if (hearted) C.RedSoft else C.Tertiary,
                                21.dp, filled = hearted
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "$favCount", color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ReadRing(read, pool.size)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "%.2f%%".format(pct), color = C.PurpleDeep, fontFamily = ElitFont,
                                fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 23.sp,
                                maxLines = 1
                            )
                            Text(
                                "প্রশ্ন পড়া হয়েছে", color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.5f.sp, lineHeight = 18.sp, maxLines = 2
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "Subtopics  ${def.subtopics.size}", color = C.Text,
                                fontFamily = ElitFont, fontSize = 14.5f.sp,
                                fontWeight = FontWeight.Bold, lineHeight = 21.sp, maxLines = 1
                            )
                            Text(
                                "Questions  ${formatCount(def.questionCount)}", color = C.Secondary,
                                fontFamily = ElitFont, fontSize = 13.5f.sp, lineHeight = 20.sp, maxLines = 1
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    // Fitted 2+1 layout: labels never squeeze/clip.
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TopicButton("All Questions", TopicBtnStyle.Primary, PIcon.Layers, Modifier.weight(1f)) {
                            nav.navigate("quizSession/topicAll/${def.id}")
                        }
                        TopicButton("All Subtopics", TopicBtnStyle.Amber, PIcon.Book, Modifier.weight(1f)) {
                            nav.navigate("subtopics/${def.id}")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    TopicButton("Random Quiz · 20", TopicBtnStyle.Plain, PIcon.Shuffle, Modifier.fillMaxWidth()) {
                        nav.navigate("quizSession/topicRandom20/${def.id}")
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

/** All subtopics of one Topic Guru subject, with real counts. */
@Composable
fun SubtopicsScreen(vm: AppViewModel, nav: NavController, topicId: String) {
    val content by vm.content.collectAsState()
    val def = content.topicDef(topicId)
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                def?.title ?: "Subtopics",
                def?.let { "${it.titleBn} · ${it.subtopics.size} subtopics · ${formatCount(it.questionCount)} questions" },
                onBack = { nav.popBackStack() }
            )
        }
        if (def == null) {
            item { EmptyState("Subject not found", "Go back to Topic Guru and pick a subject.") }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopicButton("All Questions", TopicBtnStyle.Primary, PIcon.Layers, Modifier.weight(1f)) {
                        nav.navigate("quizSession/topicAll/${def.id}")
                    }
                    TopicButton("Random Quiz · 20", TopicBtnStyle.Plain, null, Modifier.weight(1f)) {
                        nav.navigate("quizSession/topicRandom20/${def.id}")
                    }
                }
            }
            itemsIndexed(def.subtopics) { i, sub ->
                Panel(Modifier.fillMaxWidth(), onClick = {
                    nav.navigate("quizSession/subtopic/${def.id}__$i")
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconCircle("${i + 1}", pastelFor(i), 44)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                sub.name, color = C.Text, fontFamily = ElitFont,
                                fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${formatCount(sub.count)} questions · ${sub.newCount} new · ${sub.existingCount} from BCS/literature bank",
                                color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.sp, lineHeight = 18.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        TagChip("${sub.count}", pastelFor(i + 1))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

private data class JobCategory(val tag: String, val titleBn: String, val titleEn: String)

private val JOB_CATEGORIES = listOf(
    JobCategory("bcs", "বিসিএস জব সল্যুশন [৩৫তম–৫১তম বিসিএস]", "BCS Job Solution · 35th–51st papers in ELit"),
    JobCategory("bcs-revision", "বিসিএস জব সল্যুশন – রিভিশন", "BCS revision · repeated, high-yield & Supplement GK"),
    JobCategory("bank", "ব্যাংক জব সল্যুশন", "Bank Job Solution"),
    JobCategory("bank-revision", "ব্যাংক জব সল্যুশন – রিভিশন", "Bank revision · repeated & high-yield"),
    JobCategory("private-bank", "প্রাইভেট ব্যাংক জব সল্যুশন", "Private Bank Job Solution"),
    JobCategory("primary", "প্রাইমারি জব সল্যুশন", "Primary Job Solution"),
    JobCategory("ntrca", "NTRCA জব সল্যুশন", "NTRCA Job Solution"),
    JobCategory("grade9-13", "জব সল্যুশন [৯ম–১৩তম গ্রেড]", "Job Solution · 9th–13th grade"),
    JobCategory("grade14-20", "জব সল্যুশন [১৪তম–২০তম গ্রেড]", "Job Solution · 14th–20th grade"),
    JobCategory("other-revision", "অন্যান্য জব সল্যুশন রিভিশন", "Other Job Solution · revision")
)

private val JOB_EXTRA = listOf(
    JobCategory("bb-ad", "বাংলাদেশ ব্যাংক AD", "Bangladesh Bank AD set"),
    JobCategory("nsi-ad", "NSI AD", "NSI Assistant Director set"),
    JobCategory("petrobangla", "পেট্রোবাংলা", "Petrobangla set")
)

/**
 * Job Solution (জব সল্যুশন): reference structure, premium execution —
 * centred pill list, one stats row, amber Performance Report button,
 * Archive / Result / Routine / Favorite premium icon actions.
 */
@Composable
fun JobSolutionScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val counts = remember(content) {
        (JOB_CATEGORIES + JOB_EXTRA).associate { cat ->
            cat.tag to content.jobPool(
                cat.tag.removeSuffix("-revision"), cat.tag.endsWith("-revision")
            ).size
        }
    }
    val passed = sessions.count { it.total > 0 && it.correct * 2 >= it.total }
    val correct = attempts.count { it.correct }

    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "জব সল্যুশন · Job Solution",
                "আগের পরীক্ষার ধরনের প্রশ্ন · practice 20 or timed exam 25",
                onBack = { nav.popBackStack() }
            )
            Spacer(Modifier.height(4.dp))
        }
        itemsIndexed(JOB_CATEGORIES) { i, cat ->
            JobPanel(cat, counts[cat.tag] ?: 0, i, nav)
        }
        item { SectionHeader("Also in ELit") }
        itemsIndexed(JOB_EXTRA) { i, cat ->
            JobPanel(cat, counts[cat.tag] ?: 0, i + 3, nav)
        }
        item {
            Spacer(Modifier.height(6.dp))
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        JobStat("${sessions.size}", "Exam\nAttended", Modifier.weight(1f))
                        JobStat("$passed", "Exam\nPassed", Modifier.weight(1f))
                        JobStat("${attempts.size}", "Question\nFaced", Modifier.weight(1f))
                        JobStat("$correct", "Answers\nCorrect", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(16.dp))
                    // Amber performance button like the reference, premium size.
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .neuSurface(12.dp, if (pressed) Color(0xFFD97E06) else Color(0xFFE8930C),
                                Color(0xFFB96A04), pressed = pressed)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(interactionSource = interaction, indication = null) {
                                nav.navigate("stats")
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PremiumIcon(PIcon.Chart, Color.White, 24.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "See Performance Report", color = Color.White,
                                fontFamily = ElitFont, fontSize = 16.sp,
                                fontWeight = FontWeight.Bold, lineHeight = 22.sp,
                                textAlign = TextAlign.Center, maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    JobRowAction(PIcon.Archive, "Archive", Modifier.weight(1f)) { nav.navigate("bookmarks") }
                    JobRowAction(PIcon.Badge, "Result", Modifier.weight(1f)) { nav.navigate("stats") }
                    JobRowAction(PIcon.Calendar, "Routine", Modifier.weight(1f)) { nav.navigate("routine") }
                    JobRowAction(PIcon.Heart, "Favorite", Modifier.weight(1f)) { nav.navigate("quizSession/favourite/all") }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun JobStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value, color = C.Text, fontFamily = ElitFont, fontSize = 22.sp,
            fontWeight = FontWeight.Bold, lineHeight = 28.sp,
            textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            label, color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp,
            fontWeight = FontWeight.Medium, lineHeight = 17.sp,
            textAlign = TextAlign.Center, maxLines = 2
        )
    }
}

private val JOB_ICONS = listOf(
    PIcon.Bank, PIcon.Refresh, PIcon.Money, PIcon.Refresh, PIcon.Building,
    PIcon.Book, PIcon.Pen, PIcon.Briefcase, PIcon.Doc, PIcon.Layers
)

@Composable
private fun JobPanel(cat: JobCategory, count: Int, index: Int, nav: NavController) {
    Panel(Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PremiumIconBadge(
                    JOB_ICONS[index % JOB_ICONS.size], pastelFor(index), C.PurpleDeep, 48.dp
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        cat.titleBn, color = C.Text, fontFamily = ElitFont,
                        fontSize = 16.5f.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${cat.titleEn} · ${formatCount(count)} questions",
                        color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 12.5f.sp, lineHeight = 18.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                PremiumIcon(PIcon.Chevron, C.Tertiary, 20.dp)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TopicButton("Practice · 20", TopicBtnStyle.Primary, PIcon.Pen, Modifier.weight(1f)) {
                    nav.navigate("quizSession/jobPractice20/${cat.tag}")
                }
                TopicButton("Exam · 25 timed", TopicBtnStyle.Amber, PIcon.Clock, Modifier.weight(1f)) {
                    nav.navigate("quizSession/jobExam25/${cat.tag}")
                }
            }
        }
    }
}

@Composable
private fun JobRowAction(icon: PIcon, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).clickable { onClick() }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PremiumIconBadge(icon, C.Lavender, C.PurpleDeep, 56.dp)
        Spacer(Modifier.height(7.dp))
        Text(
            label, color = C.Text, fontFamily = ElitFont, fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, lineHeight = 16.sp,
            textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

/** Daily + weekly revision routine linking real practice sets. */
@Composable
fun RoutineScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    val week = listOf(
        "শনিবার · Saturday" to "bangla-literature",
        "রবিবার · Sunday" to "english-language",
        "সোমবার · Monday" to "bangladesh-affairs",
        "মঙ্গলবার · Tuesday" to "mathematical-reasoning",
        "বুধবার · Wednesday" to "international-affairs",
        "বৃহস্পতিবার · Thursday" to "general-science",
        "শুক্রবার · Friday" to "computer-ict"
    )
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "রুটিন · Routine",
                "প্রতিদিনের পড়া আর সাপ্তাহিক রিভিশন পরিকল্পনা",
                onBack = { nav.popBackStack() }
            )
        }
        item { SectionHeader("Every day") }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Daily plan", color = C.Text, fontFamily = ElitFont,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                    )
                    Text(
                        "20 daily questions, then retry yesterday's wrong answers, " +
                            "then read one study section before sleep.",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TopicButton("Daily · 20", TopicBtnStyle.Primary, null, Modifier.weight(1f)) {
                            nav.navigate("quizSession/daily/all")
                        }
                        TopicButton("Wrong retry", TopicBtnStyle.Plain, null, Modifier.weight(1f)) {
                            nav.navigate("quizSession/wrong/all")
                        }
                        TopicButton("Study", TopicBtnStyle.Plain, null, Modifier.weight(1f)) {
                            nav.navigate("studySections")
                        }
                    }
                }
            }
        }
        item { SectionHeader("Weekly revision") }
        item {
            Panel(Modifier.fillMaxWidth(), background = C.MintSoft) {
                Column {
                    Text(
                        "ফ্রি সাপ্তাহিক মডেল টেস্ট · 50 questions", color = C.Text,
                        fontFamily = ElitFont, fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 24.sp
                    )
                    Text(
                        "One timed model test every week from the full question bank, " +
                            "then a favourite-questions revision round.",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TopicButton("Weekly model · 50", TopicBtnStyle.Primary, null, Modifier.weight(1f)) {
                            nav.navigate("quizSession/weeklyModel50/all")
                        }
                        TopicButton("Favourite", TopicBtnStyle.Plain, null, Modifier.weight(1f)) {
                            nav.navigate("quizSession/favourite/all")
                        }
                    }
                }
            }
        }
        item { SectionHeader("Subject of the day · random 20") }
        itemsIndexed(week) { i, (day, subjectId) ->
            val def = content.topicDef(subjectId)
            Panel(Modifier.fillMaxWidth(), onClick = {
                nav.navigate("quizSession/topicRandom20/$subjectId")
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconCircle("${i + 1}", pastelFor(i), 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            day, color = C.Text, fontFamily = ElitFont, fontSize = 15.sp,
                            fontWeight = FontWeight.Bold, lineHeight = 22.sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            def?.let { "${it.title} · ${it.titleBn}" } ?: subjectId,
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp,
                            lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 22.sp, lineHeight = 26.sp)
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

private data class ExamTile(
    val icon: PIcon, val titleBn: String, val sub: String,
    val route: String, val dot: Boolean = false
)

/**
 * Exam Section grid (পরীক্ষা বিভাগ): reference 2-column tile structure,
 * premium execution — deep-green banner, equal-height white tiles,
 * premium vector icon in tinted holder, standard text sizes, red dot
 * accent on featured tiles. Every tile opens real ELit content.
 */
@Composable
fun ExamGridScreen(vm: AppViewModel, nav: NavController) {
    val tiles = listOf(
        ExamTile(PIcon.Bank, "বিসিএস প্রস্তুতি", "BCS 35th–51st papers + GK", "bcsJob", dot = true),
        ExamTile(PIcon.Book, "সাবজেক্ট কেয়ার", "Topic Guru · 12 subjects", "topicGuru", dot = true),
        ExamTile(PIcon.Briefcase, "জব সল্যুশন", "Job Solution categories", "jobSolution"),
        ExamTile(PIcon.Money, "ব্যাংক নিয়োগ প্রস্তুতি", "Bank timed exam · 25", "quizSession/jobExam25/bank", dot = true),
        ExamTile(PIcon.Doc, "৯ম–২০তম গ্রেডের প্রস্তুতি", "Grade 9–13 practice · 20", "quizSession/jobPractice20/grade9-13"),
        ExamTile(PIcon.Building, "IBA ফ্যাকাল্টিভিত্তিক প্রস্তুতি", "Math & analytical practice", "quizSession/topicRandom20/mathematical-reasoning", dot = true),
        ExamTile(PIcon.Shield, "বিসিএস [প্রশাসন ও পুলিশ]", "BCS papers + GK preparation", "bcsJob"),
        ExamTile(PIcon.Star, "প্রাইমারি শিক্ষক প্রস্তুতি", "Primary practice · 20", "quizSession/jobPractice20/primary"),
        ExamTile(PIcon.Heart, "ফেভারিট ও ভুল প্রশ্ন", "Favourite & wrong revision", "quizSession/favourite/all")
    )
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "পরীক্ষা বিভাগ",
                "প্রতিটি টাইলে আসল প্রশ্ন ও পড়ার সেকশন",
                onBack = { nav.popBackStack() }
            )
            Spacer(Modifier.height(14.dp))
            Panel(Modifier.fillMaxWidth(), background = C.PurpleDeep) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    PremiumIcon(PIcon.Target, C.Amber, 26.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Exam Section", color = Color.White, fontFamily = ElitFont,
                        fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp,
                        textAlign = TextAlign.Center, maxLines = 1
                    )
                }
            }
        }
        itemsIndexed(tiles.chunked(2)) { rowIndex, row ->
            Row(
                Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEachIndexed { i, tile ->
                    val idx = rowIndex * 2 + i
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        Panel(
                            Modifier.fillMaxSize().heightIn(min = 118.dp),
                            onClick = { nav.navigate(tile.route) }
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                PremiumIconBadge(tile.icon, pastelFor(idx), C.PurpleDeep, 44.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        tile.titleBn, color = C.Text, fontFamily = ElitFont,
                                        fontSize = 15.sp, fontWeight = FontWeight.Bold,
                                        lineHeight = 21.sp,
                                        maxLines = 3, overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        tile.sub, color = C.Secondary, fontFamily = ElitFont,
                                        fontSize = 11.5f.sp, lineHeight = 16.sp,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (tile.dot) {
                            Box(
                                Modifier.align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 10.dp)
                                    .size(9.dp)
                                    .background(C.RedSoft, RoundedCornerShape(50))
                            )
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

/** Study sections grouped: vocabulary, constitution, high-yield, job analysis… */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudySectionsScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    var group by remember { mutableStateOf("All") }
    val groups = remember(content) {
        listOf("All") + content.studySections.map { it.group }.distinct()
    }
    val shown = content.studySections.filter { group == "All" || it.group == group }
    val grouped = shown.groupBy { it.group }

    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "Study Sections · পড়ার সেকশন",
                "${content.studySections.size} reading sections · vocabulary, constitution, high-yield maps & job analysis",
                onBack = { nav.popBackStack() }
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(groups) { g ->
                    Chip(g, selected = group == g) { group = g }
                }
            }
        }
        if (shown.isEmpty()) {
            item { EmptyState("No study sections here", "Pick another group above.") }
        }
        grouped.forEach { (g, sections) ->
            item { SectionHeader("$g · ${sections.size}") }
            itemsIndexed(sections) { i, s ->
                Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("studyDetail/${s.id}") }) {
                    Row(verticalAlignment = Alignment.Top) {
                        IconCircle(s.title.take(1).uppercase(), pastelFor(i), 44)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.title, color = C.Text, fontFamily = ElitFont,
                                fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            if (s.titleBn.isNotEmpty()) Text(
                                s.titleBn, color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.sp, lineHeight = 18.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TagChip(s.subject, pastelFor(i + 1))
                                TagChip(s.group, C.YellowChip)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 22.sp, lineHeight = 26.sp)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

/** One study section in detail, with subject practice at the end. */
@Composable
fun StudyDetailScreen(vm: AppViewModel, nav: NavController, sectionId: String) {
    val content by vm.content.collectAsState()
    val section = content.studySections.firstOrNull { it.id == sectionId }
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                section?.title ?: "Study section",
                section?.titleBn?.ifEmpty { null },
                onBack = { nav.popBackStack() }
            )
        }
        if (section == null) {
            item { EmptyState("Section not found", "Go back to Study Sections and pick another one.") }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagChip(section.subject, C.MintChip)
                    TagChip(section.group, C.YellowChip)
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        section.body.split("\n").filter { it.isNotBlank() }.forEach { para ->
                            Text(
                                para.trim(), color = C.Text, fontFamily = ElitFont,
                                fontSize = 14.sp, lineHeight = 23.sp
                            )
                        }
                    }
                }
            }
            if (section.bodyBn.isNotBlank()) {
                item { SectionHeader("বাংলায়") }
                item {
                    Panel(Modifier.fillMaxWidth(), background = C.MintSoft) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            section.bodyBn.split("\n").filter { it.isNotBlank() }.forEach { para ->
                                Text(
                                    para.trim(), color = C.Text, fontFamily = ElitFont,
                                    fontSize = 14.sp, lineHeight = 23.sp
                                )
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopicButton("Practice this subject · 20", TopicBtnStyle.Primary, null, Modifier.weight(1f)) {
                        nav.navigate("quizSession/studyPractice/${section.topicId}")
                    }
                    TopicButton("All subtopics", TopicBtnStyle.Plain, null, Modifier.weight(1f)) {
                        nav.navigate("subtopics/${section.topicId}")
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}
