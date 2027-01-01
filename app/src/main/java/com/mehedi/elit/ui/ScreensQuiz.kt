package com.mehedi.elit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mehedi.elit.data.Mcq
import com.mehedi.elit.data.QuizLogic
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizHubScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            ScreenHeader("MCQ", "BCS & job preparation · exam, practice or reading")
        }
        item {
            SectionPanel("B", C.MintChip, "BCS Section",
                "BCS and govt job preparation · BCS 35th–51st, BB AD, NSI AD, Petrobangla and Supplement GK",
                listOf("${formatCount(content.bcsMcqs.size)} BCS + GK questions", "${content.govtExams.size} job exam sets", "Reading · Practice · Exam")) {
                nav.navigate("bcsJob")
            }
        }
        item {
            SectionPanel("ট", C.MintChip, "Topic Guru · টপিক গুরু",
                "12 subjects · subtopics, all questions and random quiz with read progress",
                listOf("${formatCount(content.topicDefs.sumOf { it.questionCount })} questions",
                    "${content.topicDefs.sumOf { it.subtopics.size }} subtopics",
                    "${formatCount(content.topicMcqs.size)} new")) {
                nav.navigate("topicGuru")
            }
        }
        item {
            SectionPanel("E", C.MintChip, "English Literature · ইংরেজি সাহিত্য",
                "10-part BCS plan · periods, Shakespeare, Romantic five, terms, titles, previous questions",
                listOf("10 study sections", "Daily 25", "Author cards")) {
                nav.navigate("englit")
            }
        }
        item {
            SectionPanel("জ", C.YellowChip, "Job Solution · জব সল্যুশন",
                "BCS, bank, private bank, primary, NTRCA and grade-wise previous-question practice",
                listOf("Practice 20", "Exam 25 timed", "Revision sets")) {
                nav.navigate("jobSolution")
            }
        }
        item {
            SectionPanel("প", C.Lavender, "Exam Grid · পরীক্ষা বিভাগ",
                "Weekly model test, BCS, bank, teacher, grade and special preparation tiles",
                listOf("Weekly model 50", "BCS 35th–51st", "Bank · NTRCA · Primary")) {
                nav.navigate("examGrid")
            }
        }
        item {
            SectionPanel("▤", C.PinkChip, "Study Sections · পড়ার সেকশন",
                "Vocabulary, constitution, topic counts, high-yield and last-minute reading",
                listOf("${content.studySections.size} sections", "English + বাংলা", "Practice by subject")) {
                nav.navigate("studySections")
            }
        }
        item {
            SectionPanel("◷", C.YellowChip, "Exam Section",
                "Timed exams only · answers and explanations after you submit",
                listOf("BCS full exams", "Govt timed sets", "Supplement timed")) {
                nav.navigate("section/exam")
            }
        }
        item {
            SectionPanel("◎", C.MintChip, "Practice Section",
                "Practice only · instant answer and detailed explanation after each question",
                listOf("${formatCount(content.mcqs.size)} literature MCQs", "BCS similar-type", "Supplement GK")) {
                nav.navigate("section/practice")
            }
        }
        item {
            SectionPanel("▤", C.Lavender, "Reading Section",
                "Reading only · topics, authors and subjects explained in detail",
                listOf("${content.topics.size} literature topics", "${content.authors.size} authors", "${content.bcsSubjects.size} BCS subjects")) {
                nav.navigate("section/reading")
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SectionPanel(
    glyph: String, iconBg: Color, title: String, subtitle: String,
    tags: List<String>, onClick: () -> Unit
) {
    Panel(Modifier.fillMaxWidth(), onClick = onClick) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                IconCircle(glyph, iconBg, 52)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = C.Text, fontFamily = ElitFont,
                        fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 20.sp)
                }
                Spacer(Modifier.width(8.dp))
                Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 22.sp,
                    lineHeight = 26.sp, modifier = Modifier.align(Alignment.CenterVertically))
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tags.forEachIndexed { i, t -> TagChip(t, pastelFor(i + 1)) }
            }
            Spacer(Modifier.height(16.dp))
            PillButton("Open $title", Modifier.fillMaxWidth(), primary = true) { onClick() }
        }
    }
}

/**
 * Dedicated BCS Section: BCS + govt job preparation from the resources already
 * in the app. Reading, practice and exam stay in separate groups inside it.
 */
@Composable
fun BcsJobScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "BCS Section",
                "BCS and job preparation · reading, practice and exam kept separate",
                onBack = { nav.popBackStack() }
            )
        }
        item {
            Panel(Modifier.fillMaxWidth(), background = C.MintSoft) {
                Column {
                    Text("BCS 35th–51st · BB AD · NSI AD · Petrobangla",
                        color = C.Text, fontFamily = ElitFont,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                    Text(
                        "${formatCount(content.bcsMcqs.size)} BCS + Supplement GK questions with " +
                            "detailed explanations, ${content.bcsExams.size} BCS papers and " +
                            "${content.govtExams.size} govt job exam sets.",
                        color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 20.sp
                    )
                }
            }
        }
        item { SectionHeader("Reading") }
        item {
            ModePanel("▤", C.Lavender, "BCS subjects in detail",
                "Bangla, English, GK, geography and every subject explained") {
                nav.navigate("bcs/reading")
            }
        }
        item {
            ModePanel("★", C.YellowChip, "Job exam patterns & focus areas",
                "BCS, BB AD, NSI AD, Petrobangla — pattern and what to read") {
                nav.navigate("govtExams/reading")
            }
        }
        item {
            ModePanel("G", C.PinkChip, "Supplement GK reading",
                "General knowledge topics in detail") {
                nav.navigate("supplementGk/reading")
            }
        }
        item { SectionHeader("Practice") }
        item {
            ModePanel("◎", C.MintChip, "BCS similar-type practice",
                "Instant answer and detailed explanation after each question") {
                nav.navigate("bcs/practice")
            }
        }
        item {
            ModePanel("★", C.YellowChip, "Govt job practice",
                "BCS, BB AD, NSI AD, Petrobangla and bank sets") {
                nav.navigate("govtExams/practice")
            }
        }
        item {
            ModePanel("G", C.PinkChip, "Supplement GK practice",
                "Practice and browse all GK questions") {
                nav.navigate("supplementGk/practice")
            }
        }
        item { SectionHeader("Exam") }
        item {
            ModePanel("◷", C.YellowChip, "BCS full exams",
                "35th–51st papers · timed · −0.50 negative marking") {
                nav.navigate("bcs/exam")
            }
        }
        item {
            ModePanel("★", C.Lavender, "Govt job timed exams",
                "Timed sets · answers and explanations after you submit") {
                nav.navigate("govtExams/exam")
            }
        }
        item {
            ModePanel("G", C.MintChip, "Supplement GK timed exam",
                "Timed GK exam with detailed result") {
                nav.navigate("supplementGk/exam")
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

/** One separated section: exam, practice or reading. Nothing from the other two. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SectionScreen(vm: AppViewModel, nav: NavController, kind: String) {
    val content by vm.content.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val wrongCount = remember(attempts) { vm.wrongQuestionIds().size }
    val title = when (kind) {
        "exam" -> "Exam Section"
        "reading" -> "Reading Section"
        else -> "Practice Section"
    }
    val subtitle = when (kind) {
        "exam" -> "Timed exams only · result and explanations at the end"
        "reading" -> "Read in detail · no questions in this section"
        else -> "Instant feedback · detailed explanation after each question"
    }
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(title, subtitle, onBack = { nav.popBackStack() })
        }
        if (kind == "exam") {
            item { SectionHeader("English Literature Exam") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        Text("Literature examination", color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                        Text("Random questions · timer · no answers until the end",
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp)
                        Spacer(Modifier.height(16.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 20, 30, 50).forEach { n ->
                                Chip("$n", selected = prefs.examCount == n) { vm.setExamCount(n) }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        PillButton("Start exam · ${prefs.examCount} questions",
                            Modifier.fillMaxWidth(), accent = true) {
                            nav.navigate("quizSession/exam/all")
                        }
                    }
                }
            }
            item { SectionHeader("Govt Job Exams") }
            item {
                ModePanel("★", C.Lavender, "Govt Job timed exams",
                    "BCS · BB AD · NSI AD · Petrobangla · Bank — timed 25") {
                    nav.navigate("govtExams/exam")
                }
            }
            item { SectionHeader("BCS Exams") }
            item {
                ModePanel("B", C.MintChip, "BCS full exams",
                    "35th–51st previous papers · mixed model test · subject tests") {
                    nav.navigate("bcs/exam")
                }
            }
            item {
                ModePanel("G", C.PinkChip, "Supplement GK timed exam",
                    "Timed 25 · by subject or mixed") {
                    nav.navigate("supplementGk/exam")
                }
            }
        } else if (kind == "reading") {
            item { SectionHeader("English Literature Reading") }
            item {
                ModePanel("▤", C.Lavender, "Literature topics",
                    "${content.topics.size} topics · English and বাংলা explanation") {
                    nav.navigate("library")
                }
            }
            item {
                ModePanel("✎", C.MintChip, "Authors & works",
                    "${content.authors.size} authors · works, facts and explanations") {
                    nav.navigate("authors")
                }
            }
            item { SectionHeader("Govt Job Reading") }
            item {
                ModePanel("★", C.YellowChip, "Exam patterns & focus areas",
                    "BCS · BB AD · NSI AD · Petrobangla · Bank — read before you practise") {
                    nav.navigate("govtExams/reading")
                }
            }
            item { SectionHeader("BCS Reading") }
            item {
                ModePanel("B", C.MintChip, "BCS subjects in detail",
                    "All subjects · most tested areas · detailed reading sections") {
                    nav.navigate("bcs/reading")
                }
            }
            item {
                ModePanel("G", C.PinkChip, "GK reading",
                    "Bangladesh · International · Geography · Ethics & Governance") {
                    nav.navigate("supplementGk/reading")
                }
            }
            item { SectionHeader("Literature topics") }
            itemsIndexed(content.topics) { i, topic ->
                Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("topic/${topic.id}") }) {
                    Row(verticalAlignment = Alignment.Top) {
                        IconCircle(topic.title.take(1).uppercase(), pastelFor(i), 44)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(topic.title, color = C.Text, fontFamily = ElitFont,
                                fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(topic.period, color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.sp, lineHeight = 18.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 22.sp,
                            lineHeight = 26.sp, modifier = Modifier.align(Alignment.CenterVertically))
                    }
                }
            }
        } else {
            item { SectionHeader("English Literature Practice") }
            item {
                ModePanel("◎", C.MintChip, "Practice",
                    "20 questions · instant feedback & detailed explanation") {
                    nav.navigate("quizSession/practice/all")
                }
            }
            item {
                ModePanel("☀", C.Lavender, "Daily practice", "A fresh set of 20 every day") {
                    nav.navigate("quizSession/daily/all")
                }
            }
            item {
                ModePanel("⟳", C.PinkChip, "Revision — wrong answers",
                    if (wrongCount == 0) "Nothing wrong yet. Keep it that way."
                    else "$wrongCount questions to retry") {
                    nav.navigate("quizSession/revision/all")
                }
            }
            item { SectionHeader("Govt Job Practice") }
            item {
                ModePanel("★", C.YellowChip, "Govt Job practice",
                    "BCS · BB AD · NSI AD · Petrobangla · Bank — most repeated & important") {
                    nav.navigate("govtExams/practice")
                }
            }
            item { SectionHeader("BCS Practice") }
            item {
                ModePanel("B", C.MintChip, "BCS similar-type practice",
                    "Previous questions by subject · instant detailed explanations") {
                    nav.navigate("bcs/practice")
                }
            }
            item {
                ModePanel("G", C.PinkChip, "Supplement GK practice",
                    "Practice 20 · browse all in order · by subject") {
                    nav.navigate("supplementGk/practice")
                }
            }
            item { SectionHeader("Topic-wise practice") }
            itemsIndexed(content.topics) { i, topic ->
                val count = content.mcqsForTopic(topic.id).size
                Panel(Modifier.fillMaxWidth(),
                    onClick = { nav.navigate("quizSession/topic/${topic.id}") }) {
                    Row(verticalAlignment = Alignment.Top) {
                        IconCircle(topic.title.take(1).uppercase(), pastelFor(i), 44)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(topic.title, color = C.Text, fontFamily = ElitFont,
                                fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(topic.period, color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.sp, lineHeight = 18.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        TagChip("$count MCQs", pastelFor(i + 1), Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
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
        Row(verticalAlignment = Alignment.Top) {
            IconCircle(glyph, iconBg, 48)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title, color = C.Text, fontFamily = ElitFont,
                    fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(subtitle, color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                "›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 22.sp,
                lineHeight = 26.sp, modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}

/** Display title for a Job Solution tag (with optional -revision suffix). */
fun jobTitle(tag: String): String {
    val revision = tag.endsWith("-revision")
    val base = when (tag.removeSuffix("-revision")) {
        "bcs" -> "BCS Job Solution"
        "bank" -> "Bank Job Solution"
        "private-bank" -> "Private Bank Job Solution"
        "primary" -> "Primary Job Solution"
        "ntrca" -> "NTRCA Job Solution"
        "grade9-13" -> "Job Solution [9th–13th grade]"
        "grade14-20" -> "Job Solution [14th–20th grade]"
        "bb-ad" -> "Bangladesh Bank AD"
        "nsi-ad" -> "NSI AD"
        "petrobangla" -> "Petrobangla"
        else -> "Other Job Solution"
    }
    return if (revision) "$base — Revision" else base
}

@OptIn(ExperimentalLayoutApi::class)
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
    var showAnalysis by remember(mode, topicId, round) { mutableStateOf(false) }
    val startedAt = remember(mode, topicId, round) { System.currentTimeMillis() }
    var recorded by remember(mode, topicId, round) { mutableStateOf(false) }
    val isExam = mode == "exam" || mode == "govtExam" || mode == "bcsFull" ||
        mode == "bcsSubjectTest" || mode == "bcsMixed" || mode == "jobExam25" ||
        mode == "weeklyModel50" || mode == "suppExam" || mode == "englitExam"
    val examSeconds = when (mode) {
        "bcsFull" -> (content.bcsExam(topicId.toIntOrNull() ?: 0)?.minutes ?: 120) * 60
        "bcsMixed" -> 30 * 60
        "bcsSubjectTest" -> 18 * 60
        else -> questions.size * 45
    }
    var secondsLeft by remember(mode, topicId, round) {
        mutableIntStateOf(if (isExam) examSeconds else 0)
    }

    LaunchedEffect(isExam, finished, questions.size) {
        if (isExam && !finished && questions.isNotEmpty()) {
            if (secondsLeft == 0) secondsLeft = examSeconds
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
        "govt" -> (content.govtExam(topicId)?.shortName ?: "Govt") + " practice"
        "govtExam" -> (content.govtExam(topicId)?.shortName ?: "Govt") + " timed exam"
        "bcsFull" -> "$topicId BCS full exam"
        "bcsSubjectTest" -> (content.bcsSubject(topicId)?.title ?: "Subject") + " test"
        "bcsSimilar" -> (content.bcsSubject(topicId)?.title ?: "Subject") + " similar practice"
        "bcsMixed" -> "BCS mixed model test"
        "suppPractice" -> "Supplement GK practice"
        "suppExam" -> "Supplement GK timed exam"
        "suppAll" -> "Supplement GK — all questions"
        "topicAll" -> (content.topicDef(topicId)?.title ?: "Topic") + " — all questions"
        "topicRandom20" -> (content.topicDef(topicId)?.title ?: "Topic") + " random quiz"
        "subtopic" -> {
            val subjectId = topicId.substringBefore("__")
            val idx = topicId.substringAfter("__", "").toIntOrNull() ?: -1
            content.topicDef(subjectId)?.subtopics?.getOrNull(idx)?.name ?: "Subtopic practice"
        }
        "jobPractice20" -> jobTitle(topicId) + " practice"
        "jobExam25" -> jobTitle(topicId) + " timed exam"
        "studyPractice" -> (content.topicDef(topicId)?.title ?: "Subject") + " study practice"
        "weeklyModel50" -> "Weekly model test · 50"
        "englitDaily" -> "English Literature · daily 25"
        "englitPractice" -> "English Literature section $topicId practice"
        "englitExam" -> "English Literature timed exam"
        "favourite" -> "Favourite questions"
        "wrong" -> "Wrong questions"
        else -> "Practice"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Top) {
            CircleButton("‹") { nav.popBackStack() }
            Spacer(Modifier.width(12.dp))
            Text(
                title, color = C.Text, fontFamily = ElitFont,
                fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isExam && !finished && questions.isNotEmpty()) {
                Column(horizontalAlignment = Alignment.End) {
                    Box(
                        Modifier
                            .heightIn(min = 44.dp)
                            .neuSurface(14.dp, C.NeuPrimaryFace, C.MattePrimaryEdge)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { finished = true }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Submit", color = Color.White, fontFamily = ElitFont,
                            fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            lineHeight = 20.sp, maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "◷ %d:%02d".format(secondsLeft / 60, secondsLeft % 60),
                        color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1
                    )
                }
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
                    "revision", "wrong" -> "No wrong answers to revise"
                    "favourite" -> "No favourite questions yet"
                    "author" -> "No linked MCQs yet"
                    else -> "No questions here"
                },
                when (mode) {
                    "revision", "wrong" ->
                        "Answer some questions first — anything you get wrong will collect here for retry."
                    "favourite" ->
                        "Tap the bookmark on any question and it will collect here for practice."
                    "author" ->
                        "No questions are linked to this author yet. Topic practice covers this period."
                    else -> "This set has no questions in the bundled content."
                }
            )
            Spacer(Modifier.height(16.dp))
            PillButton("Back to MCQ Practice", Modifier.fillMaxWidth(), primary = true) { nav.popBackStack() }
            return@Column
        }

        if (finished) {
            val score = QuizLogic.score(questions, selected.toMap())
            val pct = QuizLogic.accuracyPercent(score, questions.size)
            val wrong = QuizLogic.wrongQuestions(questions, selected.toMap())
            val elapsedSec = remember(finished, round) {
                ((System.currentTimeMillis() - startedAt) / 1000).toInt().coerceAtLeast(1)
            }
            val avgSec = if (questions.isEmpty()) 0 else elapsedSec / questions.size
            fun fmtTime(sec: Int) = "%dm %02dsec".format(sec / 60, sec % 60)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Panel(Modifier.fillMaxWidth()) {
                        Column {
                            Text(
                                title, color = C.Text, fontFamily = ElitFont,
                                fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                            )
                            Text(
                                "${questions.size} questions · $pct% correct",
                                color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 13.sp, lineHeight = 20.sp
                            )
                        }
                    }
                }
                item {
                    Panel(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ScoreRing(score, questions.size)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    when {
                                        pct >= 80 -> "Congratulations!"
                                        pct >= 50 -> "Good effort!"
                                        else -> "Keep practising!"
                                    },
                                    color = C.Text, fontFamily = ElitFont,
                                    fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                                )
                                Text(
                                    "You have " +
                                        (if (pct >= 50) "passed" else "scored") +
                                        " this test with $pct%.",
                                    color = C.Secondary, fontFamily = ElitFont,
                                    fontSize = 14.sp, lineHeight = 22.sp
                                )
                                if (mode.startsWith("bcs")) {
                                    val wrongCount = questions.count {
                                        selected[it.id] != null && selected[it.id] != it.answer
                                    }
                                    val net = score - wrongCount * 0.5
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Net marks ${"%.1f".format(net)} after −0.50 × $wrongCount wrong",
                                        color = C.RedSoft, fontFamily = ElitFont,
                                        fontSize = 13.sp, lineHeight = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("$score", "Correct Answers", C.StatGreen, Modifier.weight(1f))
                        StatCard("${wrong.size}", "Wrong Answers", C.StatRed, Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(fmtTime(elapsedSec), "◷ Total Time", C.StatBlue, Modifier.weight(1f))
                        StatCard(fmtTime(avgSec), "◷ Avg. Time / Answer", C.StatOrange, Modifier.weight(1f))
                    }
                }
                item {
                    PillButton(
                        if (showAnalysis) "Hide Answers" else "Check Answers",
                        Modifier.fillMaxWidth(), accent = true
                    ) { showAnalysis = !showAnalysis }
                }
                if (wrong.isNotEmpty()) {
                    item {
                        PillButton(
                            "Retry ${wrong.size} wrong questions",
                            Modifier.fillMaxWidth()
                        ) {
                            retrySet = wrong.shuffled()
                            round++
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PillButton("↻ Try Quiz Again", Modifier.weight(1f), primary = true) {
                            retrySet = null
                            round++
                        }
                        PillButton("Statistics", Modifier.weight(1f)) { nav.navigate("stats") }
                    }
                }
                if (showAnalysis) {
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
                                        fontWeight = FontWeight.Bold, lineHeight = 22.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    TagChip(
                                        if (ok) "✓ Correct" else "✕ Wrong",
                                        if (ok) C.MintChip else C.PinkChip,
                                        Modifier.padding(top = 2.dp)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    if (ok) "Correct — ${q.options[q.answer]}"
                                    else "You chose ${sel?.let { q.options[it] } ?: "nothing"} · Correct: ${q.options[q.answer]}",
                                    color = if (ok) C.GreenDark else C.RedSoft,
                                    fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    q.explanation, color = C.Secondary, fontFamily = ElitFont,
                                    fontSize = 13.sp, lineHeight = 20.sp
                                )
                                if (q.explanationBn.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        q.explanationBn, color = C.Secondary,
                                        fontFamily = ElitFont, fontSize = 13.sp,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
            return@Column
        }

        val q = questions[index.coerceIn(0, questions.lastIndex)]
        val sel = selected[q.id]
        val revealed = !isExam && sel != null
        val bookmarked = bookmarks.any { it.id == "mcq:${q.id}" }

        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "Q.${index + 1}/${questions.size}",
                color = C.Secondary, fontFamily = ElitFont,
                fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 2.dp)
            )
            if (q.tier.isNotEmpty()) {
                TagChip(q.tier, C.YellowChip)
            }
            TagChip(q.difficulty, C.Lavender)
        }
        Spacer(Modifier.height(8.dp))
        ThinProgress((index + 1).toFloat() / questions.size.toFloat())
        Spacer(Modifier.height(16.dp))

        LazyColumn(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            q.question, color = C.Text, fontFamily = ElitFont,
                            fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 29.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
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
                    isSel -> C.Purple
                    else -> C.NeuFace
                }
                val borderColor = when {
                    revealed && isCorrect -> C.Green
                    revealed && isSel -> C.RedSoft
                    isSel -> C.MattePrimaryEdge
                    else -> C.NeuOutline
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .neuSurface(16.dp, bg, borderColor, pressed = isSel)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !revealed) { selected[q.id] = optIndex }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            Modifier
                                .size(32.dp)
                                .neuSurface(
                                    999.dp,
                                    when {
                                        revealed && isCorrect -> C.StatGreen
                                        revealed && isSel -> C.StatRed
                                        isSel -> C.Purple
                                        else -> C.Panel2
                                    },
                                    if (isSel) C.MattePrimaryEdge else C.NeuOutline,
                                    pressed = isSel
                                )
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                letter,
                                color = if (isSel || revealed) Color.White else C.Secondary,
                                fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 17.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(top = 4.dp)
                        ) {
                            Text(
                                option,
                                color = C.Text,
                                fontFamily = ElitFont, fontSize = 15.sp, lineHeight = 22.sp
                            )
                            if (revealed && isCorrect) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "✓ Correct", color = C.GreenDark, fontFamily = ElitFont,
                                    fontSize = 13.sp, lineHeight = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (revealed && isSel && !isCorrect) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "✕", color = C.RedSoft, fontFamily = ElitFont,
                                fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                                modifier = Modifier.padding(top = 4.dp)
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
                                IconCircle("✦", C.Panel2, 34)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Explanation", color = C.Text, fontFamily = ElitFont,
                                    fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                q.explanation, color = C.Text, fontFamily = ElitFont,
                                fontSize = 14.sp, lineHeight = 22.sp
                            )
                            if (q.explanationBn.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    q.explanationBn, color = C.Secondary, fontFamily = ElitFont,
                                    fontSize = 13.sp, lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }

        Row(
            Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PillButton("Previous", Modifier.weight(1f)) {
                if (index > 0) index--
            }
            if (index < questions.lastIndex) {
                PillButton("Next", Modifier.weight(1f), primary = true) { index++ }
            } else {
                PillButton("Finish", Modifier.weight(1f), primary = true) { finished = true }
            }
        }
    }
}

@Composable
fun GovtExamsScreen(vm: AppViewModel, nav: NavController, kind: String = "practice") {
    val content by vm.content.collectAsState()
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                when (kind) {
                    "exam" -> "Govt Job Exams"
                    "reading" -> "Govt Job Reading"
                    else -> "Govt Job Practice"
                },
                when (kind) {
                    "exam" -> "Timed exams only, exam by exam"
                    "reading" -> "Exam patterns, focus areas and tips"
                    else -> "Most repeated & important literature questions, exam by exam"
                },
                onBack = { nav.popBackStack() }
            )
        }
        item {
            Panel(Modifier.fillMaxWidth(), background = C.Mint) {
                Column {
                    Text(
                        "How to use this section", color = C.Text, fontFamily = ElitFont,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        when (kind) {
                            "exam" -> "Pick your exam and sit a timed 25-question set. Answers and detailed explanations appear only after you submit."
                            "reading" -> "Pick your exam to read its pattern, focus areas and tip. No questions in this section."
                            else -> "Pick your exam and practise 20 questions with instant detailed explanations. Questions tagged Repeated ★ come back again and again, so learn those first."
                        },
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp
                    )
                }
            }
        }
        itemsIndexed(content.govtExams) { i, exam ->
            val count = content.mcqsForExam(exam.id).size
            val repeated = content.mcqsForExam(exam.id).count { it.tier.startsWith("Repeated") }
            Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("govtExam/${exam.id}/$kind") }) {
                Row(verticalAlignment = Alignment.Top) {
                    IconCircle(exam.shortName.take(1), pastelFor(i), 48)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            exam.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "$count questions · $repeated Repeated ★",
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 22.sp,
                        lineHeight = 26.sp, modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
fun GovtExamDetailScreen(vm: AppViewModel, nav: NavController, examId: String, kind: String = "practice") {
    val content by vm.content.collectAsState()
    val exam = content.govtExam(examId)
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                exam?.title ?: "Govt Job Practice",
                exam?.let { "${content.mcqsForExam(it.id).size} questions in this set" },
                onBack = { nav.popBackStack() }
            )
        }
        if (exam == null) {
            item { EmptyState("Exam not found", "Go back and choose an exam set.") }
        } else {
            item {
                Panel(Modifier.fillMaxWidth(), background = C.LavenderSoft) {
                    Column {
                        Text(
                            "Exam pattern", color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            exam.pattern, color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 20.sp
                        )
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        Text(
                            "Focus areas", color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        exam.focus.forEach { f ->
                            Row(
                                Modifier.padding(bottom = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    "•", color = C.Secondary, fontFamily = ElitFont,
                                    fontSize = 13.sp, lineHeight = 20.sp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    f, color = C.Secondary, fontFamily = ElitFont,
                                    fontSize = 13.sp, lineHeight = 20.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (exam.tip.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            TagChip("Tip", C.YellowChip)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                exam.tip, color = C.Text, fontFamily = ElitFont,
                                fontSize = 13.sp, lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        Text(
                            "Instructions", color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            when (kind) {
                                "exam" -> "The timed exam hides answers until you submit — use Previous / Next to move, then Submit at the top when you are done."
                                "reading" -> "Read the pattern, focus areas and tip above. Practice and exams live in their own sections."
                                else -> "Practice shows the correct answer and detailed explanation after each question."
                            },
                            color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 20.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            when (kind) { "exam" -> "Total Questions: 25 timed"; "reading" -> "Reading only"; else -> "Total Questions: 20 practice" },
                            color = C.Text, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            if (kind == "practice") {
                item {
                    PillButton("Start Practice · 20 questions", Modifier.fillMaxWidth(), primary = true) {
                        nav.navigate("quizSession/govt/${exam.id}")
                    }
                }
            }
            if (kind == "exam") {
                item {
                    PillButton("Start Quiz · Timed 25 questions", Modifier.fillMaxWidth(), accent = true) {
                        nav.navigate("quizSession/govtExam/${exam.id}")
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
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
        Spacer(Modifier.height(16.dp))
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
                .weight(1f)
                .neuSurface(28.dp, if (flipped) C.MintSoft else C.NeuFace, C.NeuOutline, pressed = flipped)
                .clip(RoundedCornerShape(28.dp))
                .clickable { flipped = !flipped }
                .graphicsLayer { rotationY = if (flipped) 180f else 0f }
                .padding(20.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    TagChip(
                        card.category, if (flipped) C.MintChip else C.Lavender,
                        Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${index + 1} / ${cards.size}", color = C.Tertiary,
                        fontFamily = ElitFont, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Spacer(Modifier.height(40.dp))
                Text(
                    if (flipped) card.back else card.front,
                    color = C.Text, fontFamily = ElitFont,
                    fontSize = if (flipped) 20.sp else 28.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = if (flipped) 29.sp else 36.sp,
                    modifier = Modifier.graphicsLayer {
                        if (flipped) rotationY = 180f
                    }
                )
                Spacer(Modifier.height(28.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TagChip(
                        if (flipped) "Answer" else "Tap to flip",
                        if (flipped) C.MintChip else C.YellowChip,
                        Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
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
        Spacer(Modifier.height(16.dp))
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Revision", color = C.Text, fontFamily = ElitFont,
                        fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp
                    )
                    Text(
                        "Flashcards, notes & weak topics",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp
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
                                Row(verticalAlignment = Alignment.Top) {
                                    Text(
                                        topic.title, color = C.Text, fontFamily = ElitFont,
                                        fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    TagChip(
                                        "$pct%",
                                        if (pct < 60) C.PinkChip else C.MintChip,
                                        Modifier.padding(top = 2.dp)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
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
                Row(verticalAlignment = Alignment.Top) {
                    IconCircle(topic.title.take(1).uppercase(), pastelFor(i), 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${topic.title} — key points", color = C.Text,
                            fontFamily = ElitFont, fontSize = 17.sp,
                            fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            topic.examNotes.firstOrNull() ?: topic.period,
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 22.sp,
                        lineHeight = 26.sp, modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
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
            Spacer(Modifier.height(16.dp))
        }
        itemsIndexed(content.timeline) { i, entry ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Column(
                    Modifier.fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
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
                            .weight(1f)
                            .background(C.Border)
                    )
                }
                Spacer(Modifier.width(12.dp))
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
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            entry.detail, color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 20.sp
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "Quick Revision",
                "Important facts & exam notes",
                onBack = { nav.popBackStack() }
            )
            Spacer(Modifier.height(16.dp))
            SearchField(query, { query = it }, "Search facts…")
        }
        item { SectionHeader("Important facts · ${facts.size}") }
        itemsIndexed(facts) { i, fact ->
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("pageText/${fact.page}") }
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    IconCircle("ϟ", pastelFor(i), 40)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        fact.text, color = C.Text, fontFamily = ElitFont,
                        fontSize = 14.sp, lineHeight = 22.sp,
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
                    Row(verticalAlignment = Alignment.Top) {
                        IconCircle(topic.title.take(1).uppercase(), pastelFor(i), 40)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            topic.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        TagChip(topic.period, pastelFor(i + 1), Modifier.padding(top = 2.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    topic.examNotes.forEach { n ->
                        Row(
                            Modifier.padding(bottom = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                "•", color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 13.sp, lineHeight = 20.sp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                n, color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 13.sp, lineHeight = 20.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}
