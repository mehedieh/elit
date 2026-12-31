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
            Spacer(Modifier.height(18.dp))
            ScreenHeader("MCQ Practice", "${content.mcqs.size} previous questions · every answer sourced")
            Spacer(Modifier.height(6.dp))
        }
        item {
            ModePanel(
                "Practice", "20 questions · instant feedback & explanation"
            ) { nav.navigate("quizSession/practice/all") }
        }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Text(
                        "Examination", color = C.Text, fontFamily = ElitFont,
                        fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Random questions · timer · no answers until the end",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 20, 30, 50).forEach { n ->
                            Chip("$n", selected = prefs.examCount == n) { vm.setExamCount(n) }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    PillButton("Start exam · ${prefs.examCount} questions", primary = true) {
                        nav.navigate("quizSession/exam/all")
                    }
                }
            }
        }
        item {
            ModePanel("Daily practice", "A fresh set of 20 every day") {
                nav.navigate("quizSession/daily/all")
            }
        }
        item {
            ModePanel(
                "Revision — wrong answers",
                if (wrongCount == 0) "Nothing wrong yet. Keep it that way."
                else "$wrongCount questions to retry"
            ) { nav.navigate("quizSession/revision/all") }
        }
        item { SectionLabel("Topic-wise practice") }
        items(content.topics) { topic ->
            val count = content.mcqsForTopic(topic.id).size
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("quizSession/topic/${topic.id}") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            topic.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${topic.period} · $count MCQs",
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
                        )
                    }
                    Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ModePanel(title: String, subtitle: String, onClick: () -> Unit) {
    Panel(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    title, color = C.Text, fontFamily = ElitFont,
                    fontSize = 17.sp, fontWeight = FontWeight.SemiBold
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
        else -> "Practice"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleButton("‹") { nav.popBackStack() }
            Spacer(Modifier.width(12.dp))
            Text(
                title, color = C.Text, fontFamily = ElitFont,
                fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            if (isExam && !finished && questions.isNotEmpty()) {
                Chip("%d:%02d".format(secondsLeft / 60, secondsLeft % 60))
            }
        }
        Spacer(Modifier.height(16.dp))

        if (!loaded) {
            EmptyState("Loading questions…", "One moment.")
            return@Column
        }
        if (questions.isEmpty()) {
            EmptyState(
                if (mode == "revision") "No wrong answers to revise" else "No questions here",
                if (mode == "revision")
                    "Answer some questions first — anything you get wrong will collect here for retry."
                else "This set has no questions in the bundled content."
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
                    Panel(Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$score / ${questions.size}", color = C.Text,
                                fontFamily = ElitFont, fontSize = 40.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "$pct% correct", color = C.Secondary,
                                fontFamily = ElitFont, fontSize = 14.sp
                            )
                            Spacer(Modifier.height(10.dp))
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
                item { SectionLabel("Answer analysis") }
                itemsIndexed(questions) { i, q ->
                    val sel = selected[q.id]
                    val ok = sel == q.answer
                    Panel(Modifier.fillMaxWidth()) {
                        Column {
                            Text(
                                "${i + 1}. ${q.question}", color = C.Text,
                                fontFamily = ElitFont, fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold, lineHeight = 20.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (ok) "✓ Correct — ${q.options[q.answer]}"
                                else "✕ You chose ${sel?.let { q.options[it] } ?: "nothing"} · Correct: ${q.options[q.answer]}",
                                color = if (ok) C.Text else C.Secondary,
                                fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 18.sp
                            )
                            Text(
                                q.explanation, color = C.Tertiary, fontFamily = ElitFont,
                                fontSize = 12.sp, lineHeight = 17.sp
                            )
                            Text(
                                "Source: ${q.source}", color = C.Tertiary,
                                fontFamily = ElitFont, fontSize = 11.sp
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
            }
            return@Column
        }

        val q = questions[index.coerceIn(0, questions.lastIndex)]
        val sel = selected[q.id]
        val revealed = !isExam && sel != null
        val bookmarked = bookmarks.any { it.id == "mcq:${q.id}" }

        SectionLabel("Question ${index + 1} of ${questions.size} · ${q.difficulty}")
        Spacer(Modifier.height(8.dp))
        ThinProgress((index + 1).toFloat() / questions.size.toFloat())
        Spacer(Modifier.height(18.dp))

        LazyColumn(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        q.question, color = C.Text, fontFamily = ElitFont,
                        fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(10.dp))
                    CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                        vm.toggleBookmark("mcq", q.id, q.question)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            itemsIndexed(q.options) { optIndex, option ->
                val isSel = sel == optIndex
                val isCorrect = optIndex == q.answer
                val filled = (revealed && isCorrect) || (isExam && isSel)
                val letter = listOf("A", "B", "C", "D")[optIndex]
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (filled) C.Text else C.Panel)
                        .border(
                            1.dp,
                            if (filled) C.Text else C.Border,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = !revealed) { selected[q.id] = optIndex }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (filled) C.OnWhite else C.Panel2)
                                .border(
                                    1.dp,
                                    if (filled) C.OnWhite else C.Border,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                letter,
                                color = if (filled) C.Text else C.Secondary,
                                fontFamily = ElitFont, fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            option,
                            color = if (filled) C.OnWhite else C.Text,
                            fontFamily = ElitFont, fontSize = 15.sp, lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (revealed && isCorrect) {
                            Text(
                                "✓ Correct", color = C.OnWhite, fontFamily = ElitFont,
                                fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                            )
                        } else if (revealed && isSel && !isCorrect) {
                            Text(
                                "✕", color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 16.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            if (revealed) {
                item {
                    Panel(Modifier.fillMaxWidth()) {
                        Column {
                            SectionLabel("Explanation")
                            Spacer(Modifier.height(6.dp))
                            Text(
                                q.explanation, color = C.Text, fontFamily = ElitFont,
                                fontSize = 14.sp, lineHeight = 20.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Source: ${q.source} · PDF p.${q.page}",
                                color = C.Tertiary, fontFamily = ElitFont, fontSize = 12.sp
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
        Spacer(Modifier.height(16.dp))
        ScreenHeader(
            "Flashcards",
            "${content.flashcards.size} cards · ${known.size} known",
            onBack = { nav.popBackStack() }
        ) {
            CircleButton("⟳") { shuffleSeed++; flipped = false }
        }
        Spacer(Modifier.height(14.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories.chunked(3)) { rowCats ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowCats.forEach { cat ->
                        Chip(cat, selected = category == cat) {
                            category = cat
                            flipped = false
                        }
                    }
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
                .heightIn(min = 260.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(C.Panel)
                .border(1.dp, C.Border, RoundedCornerShape(24.dp))
                .clickable { flipped = !flipped }
                .graphicsLayer { rotationY = if (flipped) 180f else 0f }
                .padding(20.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel(
                        "Flashcard · ${card.category}",
                        Modifier.weight(1f)
                    )
                    Text(
                        "${index + 1} / ${cards.size}", color = C.Tertiary,
                        fontFamily = ElitFont, fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(36.dp))
                Text(
                    if (flipped) card.back else card.front,
                    color = C.Text, fontFamily = ElitFont,
                    fontSize = if (flipped) 19.sp else 24.sp,
                    fontWeight = FontWeight.Bold, lineHeight = 30.sp,
                    modifier = Modifier.graphicsLayer {
                        if (flipped) rotationY = 180f
                    }
                )
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Chip(if (flipped) "Answer · PDF p.${card.page}" else "Tap to flip")
                    Spacer(Modifier.weight(1f))
                    CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                        vm.toggleBookmark("flashcard", card.id, card.front)
                    }
                }
            }
        }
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
        Spacer(Modifier.height(18.dp))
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
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.Top) {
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
                Chip("Today") { nav.navigate("quizSession/daily/all") }
            }
        }
        item {
            ModePanel(
                "Retry wrong answers",
                if (wrongCount == 0) "Nothing wrong yet" else "$wrongCount questions waiting"
            ) { nav.navigate("quizSession/revision/all") }
        }
        item {
            ModePanel("Flashcards", "${content.flashcards.size} cards · tap to flip") {
                nav.navigate("flashcards")
            }
        }
        item {
            ModePanel("Quick revision & important facts", "${content.facts.size} high-value facts") {
                nav.navigate("facts")
            }
        }
        item {
            ModePanel("Timeline", "Literary periods, authors & works in order") {
                nav.navigate("timeline")
            }
        }
        item {
            ModePanel("Bookmarks & your notes", "Everything you saved") {
                nav.navigate("bookmarks")
            }
        }

        if (topicStats.isNotEmpty()) {
            item { SectionLabel("Weak topics") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        topicStats.take(5).forEach { (topic, pct) ->
                            Column(
                                Modifier.clickable {
                                    nav.navigate("quizSession/topic/${topic.id}")
                                }
                            ) {
                                Row {
                                    Text(
                                        topic.title, color = C.Text, fontFamily = ElitFont,
                                        fontSize = 14.sp, modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "$pct%", color = C.Secondary,
                                        fontFamily = ElitFont, fontSize = 13.sp
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                ThinProgress(pct / 100f)
                            }
                        }
                    }
                }
            }
        }

        item { SectionLabel("Quick revision") }
        items(content.topics.take(8)) { topic ->
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("topic/${topic.id}") }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${topic.title} — key points", color = C.Text,
                            fontFamily = ElitFont, fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            topic.examNotes.firstOrNull() ?: topic.period,
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
                        )
                    }
                    Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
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
            Spacer(Modifier.height(16.dp))
            ScreenHeader(
                "Timeline",
                "Verified dates from the source book",
                onBack = { nav.popBackStack() }
            )
            Spacer(Modifier.height(16.dp))
        }
        items(content.timeline) { entry ->
            Row(Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(C.Text)
                    )
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(64.dp)
                            .background(C.Border)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(
                    Modifier
                        .weight(1f)
                        .padding(bottom = 18.dp)
                        .clickable { nav.navigate("pageText/${entry.page}") }
                ) {
                    Text(
                        entry.year, color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        entry.title, color = C.Text, fontFamily = ElitFont,
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        entry.detail, color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 18.sp
                    )
                    Text(
                        "PDF p.${entry.page}", color = C.Tertiary,
                        fontFamily = ElitFont, fontSize = 11.sp
                    )
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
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
            Spacer(Modifier.height(16.dp))
            ScreenHeader(
                "Quick Revision",
                "Important facts & exam notes",
                onBack = { nav.popBackStack() }
            )
            Spacer(Modifier.height(14.dp))
            SearchField(query, { query = it }, "Search facts…")
        }
        item { SectionLabel("Important facts · ${facts.size}") }
        items(facts) { fact ->
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("pageText/${fact.page}") }
            ) {
                Column {
                    Text(
                        fact.text, color = C.Text, fontFamily = ElitFont,
                        fontSize = 14.sp, lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("PDF p.${fact.page}")
                        Chip(fact.verification)
                    }
                }
            }
        }
        item { SectionLabel("Exam notes by topic") }
        items(content.topics) { topic ->
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("topic/${topic.id}") }
            ) {
                Column {
                    Text(
                        topic.title, color = C.Text, fontFamily = ElitFont,
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                    )
                    topic.examNotes.forEach { n ->
                        Text(
                            "•  $n", color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 18.sp
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
