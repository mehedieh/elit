package com.mehedi.elit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mehedi.elit.data.Mcq
import com.mehedi.elit.data.QuizLogic
import kotlinx.coroutines.delay

@Composable
fun QuizHubScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val wrongCount = remember(attempts) { vm.wrongQuestionIds().size }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(14.dp))
            ScreenHeader("MCQ Practice", "${formatCount(content.mcqs.size)} previous questions · instant explanations")
        }
        item {
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("quizSession/practice/all") },
                background = C.Mint
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconCircle("◎", Color.White, 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Practice", color = C.Text, fontFamily = ElitFont,
                                fontSize = 19.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                "20 questions · instant feedback & explanation",
                                color = Color(0xFF4C6B57), fontFamily = ElitFont, fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    PillButton("Start practice", primary = true) {
                        nav.navigate("quizSession/practice/all")
                    }
                }
            }
        }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconCircle("◷", C.YellowChip, 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Examination", color = C.Text, fontFamily = ElitFont,
                                fontSize = 18.sp, fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Random questions · timer · no answers until the end",
                                color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 20, 30, 50).forEach { n ->
                            Chip("$n", selected = prefs.examCount == n) {
                                vm.setExamCount(n)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    PillButton("Start exam · ${prefs.examCount} questions", accent = true) {
                        nav.navigate("quizSession/exam/all")
                    }
                }
            }
        }
        item {
            ModePanel("☀", C.Lavender, "Daily practice", "A fresh set of 20 every day") {
                nav.navigate("quizSession/daily/all")
            }
        }
        item {
            ModePanel(
                "⟳", C.PinkChip, "Revision — wrong answers",
                if (wrongCount == 0) "Nothing wrong yet. Keep it that way."
                else "$wrongCount questions to retry"
            ) { nav.navigate("quizSession/revision/all") }
        }
        item { SectionHeader("Topic-wise practice") }
        itemsIndexed(content.topics) { i, topic ->
            val count = content.mcqsForTopic(topic.id).size
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("quizSession/topic/${topic.id}") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconCircle(topic.title.take(1).uppercase(), pastelFor(i), 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            topic.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 19.sp
                        )
                        Text(
                            topic.period,
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
                        )
                    }
                    TagChip("$count MCQs", pastelFor(i + 1))
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun ModePanel(
    glyph: String,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Panel(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconCircle(glyph, iconBg, 48)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title, color = C.Text, fontFamily = ElitFont,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold
                )
                Text(subtitle, color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp)
            }
            Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 22.sp)
        }
    }
}

@Composable
fun QuizSessionScreen(vm: AppViewModel, nav: NavController, mode: String, topicId: String) {
    val content by vm.content.collectAsState()
    val loaded by vm.loaded.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()

    var round by remember(mode, topicId) { mutableIntStateOf(0) }
    var retrySet by remember(mode, topicId) { mutableStateOf<List<Mcq>?>(null) }
    val questions = remember(mode, topicId, round, loaded) {
        if (!loaded) emptyList()
        else retrySet ?: vm.questionsFor(mode, topicId)
    }
    var index by remember(mode, topicId, round) { mutableIntStateOf(0) }
    val selected = remember(mode, topicId, round) { mutableStateMapOf<String, Int>() }
    var finished by remember(mode, topicId, round) { mutableStateOf(false) }
    var recorded by remember(mode, topicId, round) { mutableStateOf(false) }
    val isExam = mode == "exam"
    var secondsLeft by remember(mode, topicId, round) {
        mutableIntStateOf(if (isExam) questions.size * 45 else 0)
    }

    LaunchedEffect(isExam, finished, questions.size) {
        if (isExam && !finished && questions.isNotEmpty()) {
            if (secondsLeft == 0) secondsLeft = questions.size * 45
            while (secondsLeft > 0 && !finished) {
                delay(1000)
                secondsLeft--
            }
            if (secondsLeft <= 0) finished = true
        }
    }

    LaunchedEffect(finished) {
        if (finished && !recorded && questions.isNotEmpty()) {
            recorded = true
            vm.recordQuiz(mode, topicId, questions, selected.toMap())
        }
    }

    val title = when (mode) {
        "exam" -> "Examination"
        "daily" -> "Daily practice"
        "revision" -> "Revision"
        "topic" -> content.topic(topicId)?.title ?: "Topic practice"
        "author" -> content.author(topicId)?.name ?: "Author practice"
        else -> "Practice"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleButton("‹") { nav.popBackStack() }
            Spacer(Modifier.width(12.dp))
            Text(
                title, color = C.Text, fontFamily = ElitFont,
                fontSize = 19.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (isExam && !finished && questions.isNotEmpty()) {
                TagChip("◷ %d:%02d".format(secondsLeft / 60, secondsLeft % 60), C.YellowChip)
            }
        }
        Spacer(Modifier.height(16.dp))

        if (!loaded) {
            EmptyState("Loading questions…", "One moment.")
            return@Column
        }
        if (questions.isEmpty()) {
            EmptyState(
                when (mode) {
                    "revision" -> "No wrong answers to revise"
                    "author" -> "No linked MCQs yet"
                    else -> "No questions here"
                },
                when (mode) {
                    "revision" ->
                        "Answer some questions first — anything you get wrong will collect here for retry."
                    "author" ->
                        "No questions are linked to this author yet. Topic practice covers this period."
                    else -> "This set has no questions in the bundled content."
                }
            )
            Spacer(Modifier.height(14.dp))
            PillButton("Back to MCQ Practice", primary = true) { nav.popBackStack() }
            return@Column
        }

        if (finished) {
            val score = QuizLogic.score(questions, selected.toMap())
            val pct = QuizLogic.accuracyPercent(score, questions.size)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Panel(Modifier.fillMaxWidth(), background = C.Mint) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            TagChip("Your result", Color.White)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "$score / ${questions.size}", color = C.Text,
                                fontFamily = ElitFont, fontSize = 42.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "$pct% correct", color = Color(0xFF4C6B57),
                                fontFamily = ElitFont, fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(14.dp))
                            ThinProgress(if (questions.isEmpty()) 0f else score.toFloat() / questions.size)
                        }
                    }
                }
                val wrong = QuizLogic.wrongQuestions(questions, selected.toMap())
                if (wrong.isNotEmpty()) {
                    item {
                        PillButton(
                            "Retry ${wrong.size} wrong questions",
                            Modifier.fillMaxWidth(), primary = true
                        ) {
                            retrySet = wrong.shuffled()
                            round++
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PillButton("New set", Modifier.weight(1f)) {
                            retrySet = null
                            round++
                        }
                        PillButton("Statistics", Modifier.weight(1f)) { nav.navigate("stats") }
                    }
                }
                item { SectionHeader("Answer analysis") }
                itemsIndexed(questions) { i, q ->
                    val sel = selected[q.id]
                    val ok = sel == q.answer
                    Panel(Modifier.fillMaxWidth()) {
                        Column {
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    "${i + 1}. ${q.question}", color = C.Text,
                                    fontFamily = ElitFont, fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold, lineHeight = 20.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(10.dp))
                                TagChip(
                                    if (ok) "✓ Correct" else "✕ Wrong",
                                    if (ok) C.MintChip else C.PinkChip
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (ok) "Correct — ${q.options[q.answer]}"
                                else "You chose ${sel?.let { q.options[it] } ?: "nothing"} · Correct: ${q.options[q.answer]}",
                                color = if (ok) C.GreenDark else C.RedSoft,
                                fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                q.explanation, color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.sp, lineHeight = 17.sp
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
            return@Column
        }

        val q = questions[index.coerceIn(0, questions.lastIndex)]
        val sel = selected[q.id]
        val revealed = !isExam && sel != null
        val bookmarked = bookmarks.any { it.id == "mcq:${q.id}" }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Question ${index + 1} of ${questions.size}",
                color = C.Secondary, fontFamily = ElitFont,
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            TagChip(q.difficulty, C.Lavender)
        }
        Spacer(Modifier.height(8.dp))
        ThinProgress((index + 1).toFloat() / questions.size.toFloat())
        Spacer(Modifier.height(16.dp))

        LazyColumn(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            q.question, color = C.Text, fontFamily = ElitFont,
                            fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 27.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(10.dp))
                        CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                            vm.toggleBookmark("mcq", q.id, q.question)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
            itemsIndexed(q.options) { optIndex, option ->
                val isSel = sel == optIndex
                val isCorrect = optIndex == q.answer
                val letter = listOf("A", "B", "C", "D")[optIndex]
                val bg = when {
                    revealed && isCorrect -> C.MintChip
                    revealed && isSel -> C.PinkChip
                    isExam && isSel -> C.LavenderSoft
                    else -> C.Panel
                }
                val borderColor = when {
                    revealed && isCorrect -> C.Green
                    revealed && isSel -> Color(0xFFF2A9BC)
                    isExam && isSel -> C.Purple
                    else -> C.Border
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(bg)
                        .border(
                            if (isExam && isSel) 2.dp else 1.dp,
                            borderColor,
                            RoundedCornerShape(22.dp)
                        )
                        .clickable(enabled = !revealed) { selected[q.id] = optIndex }
                        .padding(15.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        revealed && isCorrect -> C.Green
                                        revealed && isSel -> Color.White
                                        isExam && isSel -> C.Purple
                                        else -> C.Panel2
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                letter,
                                color = if ((revealed && isCorrect) || (isExam && isSel)) {
                                    Color.White
                                } else C.Secondary,
                                fontFamily = ElitFont, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            option,
                            color = C.Text,
                            fontFamily = ElitFont, fontSize = 15.sp, lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (revealed && isCorrect) {
                            Text(
                                "✓ Correct", color = C.GreenDark, fontFamily = ElitFont,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold
                            )
                        } else if (revealed && isSel && !isCorrect) {
                            Text(
                                "✕", color = C.RedSoft, fontFamily = ElitFont,
                                fontSize = 16.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            if (revealed) {
                item {
                    Panel(Modifier.fillMaxWidth(), background = C.LavenderSoft) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconCircle("✦", Color.White, 34)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "Explanation", color = C.Text, fontFamily = ElitFont,
                                    fontSize = 15.sp, fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                q.explanation, color = C.Text, fontFamily = ElitFont,
                                fontSize = 14.sp, lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }

        Row(
            Modifier.padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PillButton("Previous", Modifier.weight(1f)) {
                if (index > 0) index--
            }
            if (index < questions.lastIndex) {
                PillButton("Next", Modifier.weight(2f), primary = true) { index++ }
            } else {
                PillButton("Finish", Modifier.weight(2f), primary = true) { finished = true }
            }
        }
    }
}

@Composable
fun FlashcardsScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val flashState by vm.flashState.collectAsState()
    val categories = remember(content) {
        listOf("All") + content.flashcards.map { it.category }.distinct()
    }
    var category by remember { mutableStateOf("All") }
    var shuffleSeed by remember { mutableIntStateOf(0) }
    val cards = remember(content, category, shuffleSeed) {
        val base = if (category == "All") content.flashcards
        else content.flashcards.filter { it.category == category }
        if (shuffleSeed == 0) base else base.shuffled(kotlin.random.Random(shuffleSeed.toLong()))
    }
    var index by remember(category, shuffleSeed) { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    val known = flashState.filter { it.known }.map { it.cardId }.toSet()

    Column(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        ScreenHeader(
            "Flashcards",
            "${formatCount(content.flashcards.size)} cards · ${known.size} known",
            onBack = { nav.popBackStack() }
        ) {
            CircleButton("⟳") { shuffleSeed++; flipped = false }
        }
        Spacer(Modifier.height(14.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                Chip(cat, selected = category == cat) {
                    category = cat
                    flipped = false
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        if (cards.isEmpty()) {
            EmptyState("No flashcards", "No cards in this category yet.")
            return@Column
        }
        val card = cards[index.coerceIn(0, cards.lastIndex)]
        val bookmarked = bookmarks.any { it.id == "flashcard:${card.id}" }

        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 300.dp)
                .shadow(4.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(if (flipped) C.MintSoft else C.Panel)
                .border(1.dp, C.Border, RoundedCornerShape(28.dp))
                .clickable { flipped = !flipped }
                .graphicsLayer { rotationY = if (flipped) 180f else 0f }
                .padding(22.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TagChip(card.category, if (flipped) C.MintChip else C.Lavender)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${index + 1} / ${cards.size}", color = C.Tertiary,
                        fontFamily = ElitFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(40.dp))
                Text(
                    if (flipped) card.back else card.front,
                    color = C.Text, fontFamily = ElitFont,
                    fontSize = if (flipped) 19.sp else 25.sp,
                    fontWeight = FontWeight.Bold, lineHeight = 31.sp,
                    modifier = Modifier.graphicsLayer {
                        if (flipped) rotationY = 180f
                    }
                )
                Spacer(Modifier.height(28.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TagChip(
                        if (flipped) "Answer" else "Tap to flip",
                        if (flipped) C.MintChip else C.YellowChip
                    )
                    Spacer(Modifier.weight(1f))
                    CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                        vm.toggleBookmark("flashcard", card.id, card.front)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        ThinProgress((index + 1).toFloat() / cards.size.toFloat())
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("Still learning", Modifier.weight(1f)) {
                vm.setFlashKnown(card.id, false)
                flipped = false
                if (index < cards.lastIndex) index++
            }
            PillButton("I know this", Modifier.weight(1f), primary = true) {
                vm.setFlashKnown(card.id, true)
                flipped = false
                if (index < cards.lastIndex) index++
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButton("Previous", Modifier.weight(1f)) {
                flipped = false
                if (index > 0) index--
            }
            PillButton("Next", Modifier.weight(1f)) {
                flipped = false
                if (index < cards.lastIndex) index++
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
fun RevisionScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val wrongCount = remember(attempts) { vm.wrongQuestionIds().size }

    // Topic accuracy for weak-topic bars.
    val topicStats = remember(attempts, content) {
        content.topics.mapNotNull { topic ->
            val rows = attempts.filter { it.topicId == topic.id }
            if (rows.size < 3) null
            else topic to QuizLogic.accuracyPercent(rows.count { it.correct }, rows.size)
        }.sortedBy { it.second }
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Revision", color = C.Text, fontFamily = ElitFont,
                        fontSize = 30.sp, fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Flashcards, notes & weak topics",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp
                    )
                }
                Chip("☀ Today") { nav.navigate("quizSession/daily/all") }
            }
        }
        item {
            ModePanel(
                "⟳", C.PinkChip, "Retry wrong answers",
                if (wrongCount == 0) "Nothing wrong yet" else "$wrongCount questions waiting"
            ) { nav.navigate("quizSession/revision/all") }
        }
        item {
            ModePanel("▤", C.MintChip, "Flashcards", "${formatCount(content.flashcards.size)} cards · tap to flip") {
                nav.navigate("flashcards")
            }
        }
        item {
            ModePanel(
                "ϟ", C.YellowChip, "Quick revision & important facts",
                "${content.facts.size} high-value facts"
            ) { nav.navigate("facts") }
        }
        item {
            ModePanel(
                "∞", C.Lavender, "Timeline",
                "Literary periods, authors & works in order"
            ) { nav.navigate("timeline") }
        }
        item {
            ModePanel("★", C.PinkChip, "Bookmarks & your notes", "Everything you saved") {
                nav.navigate("bookmarks")
            }
        }

        if (topicStats.isNotEmpty()) {
            item { SectionHeader("Weak topics") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        topicStats.take(5).forEach { (topic, pct) ->
                            Column(
                                Modifier.clickable {
                                    nav.navigate("quizSession/topic/${topic.id}")
                                }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        topic.title, color = C.Text, fontFamily = ElitFont,
                                        fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TagChip(
                                        "$pct%",
                                        if (pct < 60) C.PinkChip else C.MintChip
                                    )
                                }
                                Spacer(Modifier.height(7.dp))
                                ThinProgress(pct / 100f)
                            }
                        }
                    }
                }
            }
        }

        item { SectionHeader("Quick revision") }
        itemsIndexed(content.topics.take(8)) { i, topic ->
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("topic/${topic.id}") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconCircle(topic.title.take(1).uppercase(), pastelFor(i), 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${topic.title} — key points", color = C.Text,
                            fontFamily = ElitFont, fontSize = 15.sp,
                            fontWeight = FontWeight.Bold, lineHeight = 19.sp
                        )
                        Text(
                            topic.examNotes.firstOrNull() ?: topic.period,
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp)
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
fun TimelineScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "Timeline",
                "Literary periods, authors & works in order",
                onBack = { nav.popBackStack() }
            )
            Spacer(Modifier.height(18.dp))
        }
        itemsIndexed(content.timeline) { i, entry ->
            Row(Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(pastelFor(i))
                            .border(2.dp, C.Panel, CircleShape)
                    )
                    Box(
                        Modifier
                            .width(2.dp)
                            .height(86.dp)
                            .background(C.Border)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Panel(
                    Modifier
                        .weight(1f)
                        .padding(bottom = 14.dp),
                    onClick = { nav.navigate("pageText/${entry.page}") }
                ) {
                    Column {
                        TagChip(entry.year, pastelFor(i))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            entry.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp
                        )
                        Text(
                            entry.detail, color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 18.sp
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
fun FactsScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val facts = content.facts.filter { q.isEmpty() || it.text.lowercase().contains(q) }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "Quick Revision",
                "Important facts & exam notes",
                onBack = { nav.popBackStack() }
            )
            Spacer(Modifier.height(14.dp))
            SearchField(query, { query = it }, "Search facts…")
        }
        item { SectionHeader("Important facts · ${facts.size}") }
        itemsIndexed(facts) { i, fact ->
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("pageText/${fact.page}") }
            ) {
                Row {
                    IconCircle("ϟ", pastelFor(i), 40)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        fact.text, color = C.Text, fontFamily = ElitFont,
                        fontSize = 14.sp, lineHeight = 20.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        item { SectionHeader("Exam notes by topic") }
        itemsIndexed(content.topics) { i, topic ->
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("topic/${topic.id}") }
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconCircle(topic.title.take(1).uppercase(), pastelFor(i), 40)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            topic.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 15.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TagChip(topic.period, pastelFor(i + 1))
                    }
                    Spacer(Modifier.height(8.dp))
                    topic.examNotes.forEach { n ->
                        Text(
                            "•  $n", color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 18.sp
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}
