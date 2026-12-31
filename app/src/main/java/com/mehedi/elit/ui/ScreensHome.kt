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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mehedi.elit.data.QuizLogic
import com.mehedi.elit.data.Topic

@Composable
fun HomeScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val loaded by vm.loaded.collectAsState()

    val correct = attempts.count { it.correct }
    val accuracy = QuizLogic.accuracyPercent(correct, attempts.size)
    val continueTopic = content.topic(prefs.lastTopicId) ?: content.topics.firstOrNull()
    val topicIndex = if (continueTopic == null) 0
    else content.topics.indexOfFirst { it.id == continueTopic.id } + 1
    val attemptedInTopic = if (continueTopic == null) 0
    else attempts.filter { it.topicId == continueTopic.id }.map { it.questionId }.distinct().size
    val topicTotal = if (continueTopic == null) 0 else content.mcqsForTopic(continueTopic.id).size
    val streak = remember(attempts) {
        val days = attempts.map { it.ts / 86_400_000L }.distinct().sortedDescending()
        var s = 0
        var expect = System.currentTimeMillis() / 86_400_000L
        for (d in days) {
            if (d == expect || (s == 0 && d == expect - 1)) {
                s++
                expect = d - 1
            } else break
        }
        s
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    SectionLabel("BCS Preparation")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "ELit", color = C.Text, fontFamily = DisplayFont,
                        fontSize = 44.sp, fontWeight = FontWeight.Bold, lineHeight = 48.sp
                    )
                    Text(
                        "English Literature · BCS Preparation",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 14.sp
                    )
                    Text(
                        "Developer: Mehedi",
                        color = C.Tertiary, fontFamily = ElitFont, fontSize = 12.sp
                    )
                }
                CircleButton("⌕") { nav.navigate("search") }
            }
        }

        if (!loaded) {
            item { EmptyState("Loading content…", "Preparing topics, questions and flashcards.") }
        } else if (content.topics.isEmpty()) {
            item {
                EmptyState(
                    "Content not found",
                    "The bundled source book content could not be read. Reinstalling the app should restore it."
                )
            }
        }

        if (continueTopic != null) {
            item {
                SectionLabel("Continue learning")
                Spacer(Modifier.height(8.dp))
                Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("topic/${continueTopic.id}") }) {
                    Column {
                        Text(
                            continueTopic.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 20.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${continueTopic.period} · Topic $topicIndex of ${content.topics.size}",
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                ThinProgress(
                                    if (topicTotal == 0) 0f
                                    else attemptedInTopic.toFloat() / topicTotal.toFloat()
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "$attemptedInTopic of $topicTotal questions attempted",
                                    color = C.Tertiary, fontFamily = ElitFont, fontSize = 12.sp
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            PillButton("Resume", primary = true) {
                                nav.navigate("topic/${continueTopic.id}")
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionLabel("Practice")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HomeTile(
                    "◎", "MCQ Practice", "${content.mcqs.size} previous questions",
                    Modifier.weight(1f)
                ) { nav.navigate("quiz") }
                HomeTile(
                    "▤", "Flashcards", "${content.flashcards.size} authors & terms",
                    Modifier.weight(1f)
                ) { nav.navigate("flashcards") }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HomeTile(
                    "ϟ", "Quick Revision", "Notes & key facts", Modifier.weight(1f)
                ) { nav.navigate("facts") }
                HomeTile(
                    "∞", "Timeline", "450 – present", Modifier.weight(1f)
                ) { nav.navigate("timeline") }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                HomeTile(
                    "▦", "PDF Library", "Source book & your PDFs", Modifier.weight(1f)
                ) { nav.navigate("reader") }
                HomeTile(
                    "☀", "Daily Practice", "20 questions today", Modifier.weight(1f)
                ) { nav.navigate("quizSession/daily/all") }
            }
        }

        item {
            Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("stats") }) {
                Row(Modifier.fillMaxWidth()) {
                    StatCell("$accuracy%", "Accuracy", Modifier.weight(1f))
                    StatCell("${attempts.size}", "Attempted", Modifier.weight(1f))
                    StatCell(if (streak == 1) "1 day" else "$streak days", "Streak", Modifier.weight(1f))
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("Literature topics", Modifier.weight(1f))
                Text(
                    "See all ›", color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp,
                    modifier = Modifier.clickable { nav.navigate("library") }
                )
            }
        }
        items(content.topics.take(6)) { topic ->
            TopicRow(vm, topic) { nav.navigate("topic/${topic.id}") }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun HomeTile(
    glyph: String,
    title: String,
    subtitle: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Panel(modifier, onClick = onClick) {
        Column {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(C.Circle)
                    .border(1.dp, C.Border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(glyph, color = C.Text, fontFamily = ElitFont, fontSize = 17.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                title, color = C.Text, fontFamily = ElitFont,
                fontSize = 16.sp, fontWeight = FontWeight.SemiBold
            )
            Text(subtitle, color = C.Tertiary, fontFamily = ElitFont, fontSize = 12.sp)
        }
    }
}

@Composable
fun StatCell(value: String, label: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value, color = C.Text, fontFamily = ElitFont,
            fontSize = 24.sp, fontWeight = FontWeight.Bold
        )
        Text(
            label.uppercase(), color = C.Tertiary, fontFamily = ElitFont,
            fontSize = 10.sp, letterSpacing = 1.5.sp
        )
    }
}

@Composable
fun TopicRow(vm: AppViewModel, topic: Topic, onClick: () -> Unit) {
    val content by vm.content.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val total = content.mcqsForTopic(topic.id).size
    val done = attempts.filter { it.topicId == topic.id }
        .map { it.questionId }.distinct().size
    Panel(Modifier.fillMaxWidth(), onClick = onClick) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        topic.title, color = C.Text, fontFamily = ElitFont,
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${topic.period} · PDF pp.${topic.pageStart}–${topic.pageEnd} · $total MCQs",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
                    )
                }
                Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp)
            }
            if (total > 0) {
                Spacer(Modifier.height(10.dp))
                ThinProgress(done.toFloat() / total.toFloat())
            }
        }
    }
}

@Composable
fun LibraryScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val filtered = content.topics.filter { t ->
        q.isEmpty() || t.title.lowercase().contains(q) ||
            t.period.lowercase().contains(q) ||
            t.authors.any { it.name.lowercase().contains(q) } ||
            t.terms.any { it.lowercase().contains(q) }
    }
    val categories = filtered.groupBy { it.category }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(18.dp))
            ScreenHeader(
                "Library",
                "${content.topics.size} topics · ${content.mcqs.size} MCQs · offline"
            ) {
                CircleButton("⌕") { nav.navigate("search") }
            }
            Spacer(Modifier.height(14.dp))
            SearchField(query, { query = it }, "Search topics, authors, terms…")
        }
        if (filtered.isEmpty()) {
            item { EmptyState("No topics match", "Try an author name, a period, or a literary term.") }
        }
        for ((category, topics) in categories) {
            item { SectionLabel(category) }
            items(topics) { topic ->
                TopicRow(vm, topic) { nav.navigate("topic/${topic.id}") }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun TopicScreen(vm: AppViewModel, nav: NavController, topicId: String) {
    val content by vm.content.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val notes by vm.notes.collectAsState()
    val topic = content.topic(topicId)

    LaunchedEffect(topicId) { vm.setLastTopic(topicId) }

    val existingNote = notes.firstOrNull { it.refId == "topic:$topicId" }
    var noteDraft by remember(topicId, existingNote?.updatedAt) {
        mutableStateOf(existingNote?.body ?: "")
    }

    if (topic == null) {
        Column(
            Modifier
                .fillMaxSize()
                .background(C.Bg)
                .padding(20.dp)
        ) {
            ScreenHeader("Topic", null, onBack = { nav.popBackStack() })
            Spacer(Modifier.height(16.dp))
            EmptyState("Topic not found", "This topic is not in the bundled source book content.")
        }
        return
    }

    val bookmarked = bookmarks.any { it.id == "topic:${topic.id}" }
    val scale = prefs.fontScale
    val showEnglish = prefs.language != "bangla"
    val showBangla = prefs.language != "english"
    val mcqCount = content.mcqsForTopic(topic.id).size
    val index = content.topics.indexOfFirst { it.id == topic.id } + 1

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleButton("‹") { nav.popBackStack() }
                Spacer(Modifier.width(12.dp))
                Text(
                    "Topic $index of ${content.topics.size}",
                    color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                    vm.toggleBookmark("topic", topic.id, topic.title)
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                topic.title, color = C.Text, fontFamily = ElitFont,
                fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                topic.intro, color = C.Secondary, fontFamily = ElitFont,
                fontSize = 14.sp * scale, lineHeight = 21.sp * scale
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(topic.period)
                Chip("✓ ${topic.verification} · pp.${topic.pageStart}–${topic.pageEnd}")
            }
        }

        val englishBlock: @Composable () -> Unit = {
            SectionLabel("English explanation")
            Spacer(Modifier.height(8.dp))
            Panel(Modifier.fillMaxWidth()) {
                Text(
                    topic.english, color = C.Text, fontFamily = ElitFont,
                    fontSize = 15.sp * scale, lineHeight = 23.sp * scale
                )
            }
        }
        val banglaBlock: @Composable () -> Unit = {
            SectionLabel("বাংলা ব্যাখ্যা")
            Spacer(Modifier.height(8.dp))
            Panel(Modifier.fillMaxWidth()) {
                Text(
                    topic.bangla, color = C.Text, fontFamily = ElitFont,
                    fontSize = 15.sp * scale, lineHeight = 24.sp * scale
                )
            }
        }
        if (prefs.banglaFirst) {
            if (showBangla) item { banglaBlock() }
            if (showEnglish) item { englishBlock() }
        } else {
            if (showEnglish) item { englishBlock() }
            if (showBangla) item { banglaBlock() }
        }

        if (topic.facts.isNotEmpty()) {
            item {
                SectionLabel("Important facts")
                Spacer(Modifier.height(8.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        topic.facts.forEachIndexed { i, fact ->
                            if (i > 0) {
                                Spacer(Modifier.height(10.dp))
                                DividerLine()
                                Spacer(Modifier.height(10.dp))
                            }
                            Text(
                                fact, color = C.Text, fontFamily = ElitFont,
                                fontSize = 14.sp * scale, lineHeight = 20.sp * scale
                            )
                        }
                    }
                }
            }
        }

        if (topic.authors.isNotEmpty()) {
            item {
                SectionLabel("Authors & works")
                Spacer(Modifier.height(8.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        topic.authors.forEachIndexed { i, a ->
                            if (i > 0) {
                                Spacer(Modifier.height(10.dp))
                                DividerLine()
                                Spacer(Modifier.height(10.dp))
                            }
                            Text(
                                a.name, color = C.Text, fontFamily = ElitFont,
                                fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                            )
                            if (a.works.isNotEmpty()) {
                                Text(
                                    a.works.joinToString(" · "),
                                    color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp
                                )
                            }
                            if (a.note.isNotBlank()) {
                                Text(
                                    a.note, color = C.Tertiary, fontFamily = ElitFont,
                                    fontSize = 12.sp, lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (topic.examNotes.isNotEmpty()) {
            item {
                SectionLabel("Exam notes")
                Spacer(Modifier.height(8.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topic.examNotes.forEach { n ->
                            Text(
                                "•  $n", color = C.Text, fontFamily = ElitFont,
                                fontSize = 14.sp * scale, lineHeight = 20.sp * scale
                            )
                        }
                    }
                }
            }
        }

        if (topic.confused.isNotEmpty()) {
            item {
                SectionLabel("Commonly confused")
                Spacer(Modifier.height(8.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topic.confused.forEach { n ->
                            Text(
                                "!  $n", color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 13.sp * scale, lineHeight = 19.sp * scale
                            )
                        }
                    }
                }
            }
        }

        if (topic.terms.isNotEmpty()) {
            item {
                SectionLabel("Key terms")
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    topic.terms.chunked(3).forEach { rowTerms ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowTerms.forEach { Chip(it) }
                        }
                    }
                }
            }
        }

        item {
            SectionLabel("Source")
            Spacer(Modifier.height(8.dp))
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Text(
                        "Source book PDF pp.${topic.pageStart}–${topic.pageEnd} · ${topic.verification}",
                        color = C.Text, fontFamily = ElitFont, fontSize = 14.sp
                    )
                    Text(
                        "Printed page = PDF page − 1. Book errors are flagged, never silently corrected.",
                        color = C.Tertiary, fontFamily = ElitFont, fontSize = 12.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    PillButton("Read source pages") {
                        nav.navigate("pageText/${topic.pageStart}")
                    }
                }
            }
        }

        item {
            SectionLabel("Your note")
            Spacer(Modifier.height(8.dp))
            NoteField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                placeholder = "Write your own note for this topic…"
            )
            Spacer(Modifier.height(10.dp))
            PillButton("Save note") {
                vm.saveNote("topic:${topic.id}", topic.title, noteDraft)
            }
        }

        item {
            PillButton(
                "Practice this topic · $mcqCount MCQs",
                Modifier.fillMaxWidth(),
                primary = true
            ) { nav.navigate("quizSession/topic/${topic.id}") }
            Spacer(Modifier.height(18.dp))
        }
    }
}
