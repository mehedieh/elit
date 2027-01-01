package com.mehedi.elit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

private fun ordinal(n: Int): String = when {
    n % 100 in 11..13 -> "${n}th"
    n % 10 == 1 -> "${n}st"
    n % 10 == 2 -> "${n}nd"
    n % 10 == 3 -> "${n}rd"
    else -> "${n}th"
}

/** BCS Preparation dashboard: progress, subject strengths, entry points. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BcsHomeScreen(vm: AppViewModel, nav: NavController, kind: String = "exam") {
    val content by vm.content.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val wrongCount = remember(attempts) { vm.wrongQuestionIds().size }
    val bcsAttempts = remember(attempts, content) {
        val ids = content.bcsMcqs.map { it.id }.toSet()
        attempts.filter { it.questionId in ids }
    }
    val accuracy = if (bcsAttempts.isEmpty()) 0
        else bcsAttempts.count { it.correct } * 100 / bcsAttempts.size

    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                CircleButton("‹") { nav.popBackStack() }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        when (kind) {
                            "practice" -> "BCS Practice"
                            "reading" -> "BCS Reading"
                            else -> "BCS Exams"
                        }, color = C.Text, fontFamily = ElitFont,
                        fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${ordinal(content.bcsExams.minOfOrNull { it.number } ?: 35)}–" +
                            "${ordinal(content.bcsExams.maxOfOrNull { it.number } ?: 51)} BCS · " +
                            "${formatCount(content.bcsMcqs.size)} previous questions · all subjects",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }
        item {
            Panel(Modifier.fillMaxWidth(), background = C.LavenderSoft) {
                Column {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TagChip("${content.bcsExams.size} BCS exams", C.Panel2)
                        TagChip("200 MCQ · 2 hours", C.YellowChip)
                        TagChip("−0.50 per wrong", C.PinkChip)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        when (kind) {
                            "practice" -> "Practise similar-type previous questions by subject, with instant detailed explanations."
                            "reading" -> "Read every subject in detail — most tested areas first. No questions in this section."
                            else -> "Sit full previous-paper exams with real timing and negative marking."
                        },
                        color = C.Text, fontFamily = ElitFont, fontSize = 14.sp,
                        lineHeight = 22.sp
                    )
                    if (kind == "exam") {
                        Spacer(Modifier.height(16.dp))
                        PillButton("Mixed model test · 50 questions", Modifier.fillMaxWidth(), primary = true) {
                            nav.navigate("quizSession/bcsMixed/all")
                        }
                    }
                }
            }
        }
        item { SectionHeader("Your progress") }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TagChip("${bcsAttempts.size} BCS answers", C.MintChip)
                        TagChip("$accuracy% accuracy", C.Lavender)
                        TagChip("$wrongCount to revise", C.PinkChip)
                    }
                    Spacer(Modifier.height(12.dp))
                    ThinProgress(accuracy / 100f)
                    if (wrongCount > 0 && kind == "practice") {
                        Spacer(Modifier.height(16.dp))
                        PillButton("Revise wrong answers", Modifier.fillMaxWidth(), primary = true) {
                            nav.navigate("quizSession/revision/all")
                        }
                    }
                }
            }
        }
        item {
            val suppCount = content.bcsMcqs.count { "supplement-gk" in it.exams }
            if (suppCount > 0) {
                Panel(
                    Modifier.fillMaxWidth(), background = C.PinkSoft,
                    onClick = { nav.navigate("supplementGk/$kind") }
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        IconCircle("G", C.PinkChip, 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Supplement GK", color = C.Text, fontFamily = ElitFont,
                                fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${formatCount(suppCount)} verified GK questions · " +
                                    "international, Bangladesh, geography, ethics",
                                color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.sp, lineHeight = 18.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        TagChip("Open", C.PinkChip, Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
        if (kind == "exam") {
        item { SectionHeader("Previous BCS exams") }
        itemsIndexed(content.bcsExams.sortedByDescending { it.number }) { i, exam ->
            val count = content.bcsQuestionsForExam(exam.number).size
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("bcsExam/${exam.number}") }
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    IconCircle("${exam.number}", pastelFor(i), 48)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${ordinal(exam.number)} BCS" +
                                if (exam.type == "Special") " (Special)" else "",
                            color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${exam.date} · ${exam.minutes} minutes",
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TagChip("$count questions", pastelFor(i + 1), Modifier.padding(top = 2.dp))
                }
            }
        }
        }
        item { SectionHeader(when (kind) {
            "practice" -> "Subjects — similar-type practice"
            "reading" -> "Subjects — read in detail"
            else -> "Subjects — timed subject tests"
        }) }
        itemsIndexed(content.bcsSubjects) { i, subject ->
            val count = content.bcsQuestionsForSubject(subject.id).size
            val subAttempts = bcsAttempts.filter { a ->
                content.bcsMcqs.firstOrNull { it.id == a.questionId }?.topicId == subject.id
            }
            val subAcc = if (subAttempts.isEmpty()) null
                else subAttempts.count { it.correct } * 100 / subAttempts.size
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("bcsSubject/${subject.id}/$kind") }
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    IconCircle(subject.title.take(1), pastelFor(i + 2), 48)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            subject.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${subject.banglaTitle} · ${subject.marks} marks" +
                                (subAcc?.let { " · $it% so far" } ?: ""),
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TagChip("$count MCQs", pastelFor(i + 3), Modifier.padding(top = 2.dp))
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

/** One BCS exam: details, subject breakdown, full exam + reading entries. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BcsExamScreen(vm: AppViewModel, nav: NavController, number: Int) {
    val content by vm.content.collectAsState()
    val exam = content.bcsExam(number)
    val questions = content.bcsQuestionsForExam(number)

    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                CircleButton("‹") { nav.popBackStack() }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "${ordinal(number)} BCS Preliminary" +
                            if (exam?.type == "Special") " (Special)" else "",
                        color = C.Text, fontFamily = ElitFont,
                        fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        exam?.date ?: "", color = C.Secondary,
                        fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp
                    )
                }
            }
        }
        item {
            Panel(Modifier.fillMaxWidth(), background = C.Mint) {
                Column {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TagChip("${questions.size} questions in app", C.Panel2)
                        TagChip("${exam?.minutes ?: 120} minutes", C.YellowChip)
                        TagChip("−0.50 per wrong", C.PinkChip)
                    }
                    if (!exam?.note.isNullOrEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            exam!!.note, color = C.Text, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 20.sp
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Instructions", color = C.Text, fontFamily = ElitFont,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Answer in any order with Previous / Next. −0.50 marks for each wrong answer, " +
                            "no penalty for skipping. Submit at the top when you finish; answers and " +
                            "explanations appear in the result.",
                        color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Total Questions: ${questions.size} · Total Time: ${exam?.minutes ?: 120} min",
                        color = C.Text, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(16.dp))
                    PillButton("Start Quiz · Sit full exam", Modifier.fillMaxWidth(), primary = true) {
                        nav.navigate("quizSession/bcsFull/$number")
                    }
                }
            }
        }
        item { SectionHeader("Subject breakdown") }
        itemsIndexed(content.bcsSubjects) { i, subject ->
            val count = questions.count { it.topicId == subject.id }
            Panel(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.Top) {
                    IconCircle(subject.title.take(1), pastelFor(i), 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            subject.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${subject.marks} marks in prelim",
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    TagChip("$count in this BCS", pastelFor(i + 1), Modifier.padding(top = 2.dp))
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

/** Subject reading in detail + similar-type practice + subject test. */
@Composable
fun BcsSubjectScreen(vm: AppViewModel, nav: NavController, subjectId: String, kind: String = "reading") {
    val content by vm.content.collectAsState()
    val subject = content.bcsSubject(subjectId)
    val count = content.bcsQuestionsForSubject(subjectId).size

    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                CircleButton("‹") { nav.popBackStack() }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        subject?.title ?: "Subject", color = C.Text, fontFamily = ElitFont,
                        fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${subject?.banglaTitle ?: ""} · ${subject?.marks ?: 0} marks · $count previous questions",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp
                    )
                }
            }
        }
        if (kind == "reading" && subject != null && subject.focus.isNotEmpty()) {
            item {
                Panel(Modifier.fillMaxWidth(), background = C.YellowChip) {
                    Column {
                        Text(
                            "Most tested areas", color = C.Text, fontFamily = ElitFont,
                            fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        subject.focus.forEach { f ->
                            Row(
                                Modifier.padding(bottom = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    "•", color = C.Text, fontFamily = ElitFont,
                                    fontSize = 13.sp, lineHeight = 20.sp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    f, color = C.Text, fontFamily = ElitFont,
                                    fontSize = 13.sp, lineHeight = 20.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
        if (kind == "reading") {
        item { SectionHeader("Read in detail") }
        itemsIndexed(subject?.reading ?: emptyList()) { _, section ->
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Text(
                        section.heading, color = C.Text, fontFamily = ElitFont,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        section.body, color = C.Text, fontFamily = ElitFont,
                        fontSize = 14.sp, lineHeight = 22.sp
                    )
                    if (section.bodyBn.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            section.bodyBn, color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 20.sp
                        )
                    }
                }
            }
        }
        }
        if (kind != "reading") {
        item {
            Panel(Modifier.fillMaxWidth(), background = C.LavenderSoft) {
                Column {
                    Text(
                        if (kind == "exam") "Timed subject test" else "Similar-type practice",
                        color = C.Text, fontFamily = ElitFont,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (kind == "exam") "30 timed questions. Answers and detailed explanations appear after you submit."
                        else "Previous BCS questions of this subject, with instant detailed explanations.",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    if (kind == "practice") {
                        PillButton("Similar-type practice · 20", Modifier.fillMaxWidth(), primary = true) {
                            nav.navigate("quizSession/bcsSimilar/$subjectId")
                        }
                    }
                    if (kind == "exam") {
                        PillButton("Subject test · 30 timed", Modifier.fillMaxWidth(), accent = true) {
                            nav.navigate("quizSession/bcsSubjectTest/$subjectId")
                        }
                    }
                }
            }
        }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

/** Supplement GK set: every question from the supplement, by subject. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupplementGkScreen(vm: AppViewModel, nav: NavController, kind: String = "practice") {
    val content by vm.content.collectAsState()
    val supp = remember(content) { content.bcsMcqs.filter { "supplement-gk" in it.exams } }
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                CircleButton("‹") { nav.popBackStack() }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        when (kind) {
                            "exam" -> "Supplement GK Exam"
                            "reading" -> "GK Reading"
                            else -> "Supplement GK Practice"
                        }, color = C.Text, fontFamily = ElitFont,
                        fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${formatCount(supp.size)} questions · answers verified · " +
                            "detailed explanations in English and বাংলা",
                        color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 20.sp
                    )
                }
            }
        }
        item {
            Panel(Modifier.fillMaxWidth(), background = C.LavenderSoft) {
                Column {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TagChip("International", C.Panel2)
                        TagChip("Bangladesh", C.MintChip)
                        TagChip("Geography", C.YellowChip)
                        TagChip("Ethics & Governance", C.PinkChip)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        when (kind) {
                            "exam" -> "Timed GK sets only. Answers and detailed explanations appear after you submit."
                            "reading" -> "Read Bangladesh, International, Geography and Ethics in detail. No questions in this section."
                            else -> "Practise with instant detailed explanations, or browse every question in order."
                        },
                        color = C.Text, fontFamily = ElitFont,
                        fontSize = 14.sp, lineHeight = 22.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    if (kind == "practice") {
                        PillButton("Practice · 20 questions", Modifier.fillMaxWidth(), primary = true) {
                            nav.navigate("quizSession/suppPractice/all")
                        }
                        Spacer(Modifier.height(12.dp))
                        PillButton("Browse all ${formatCount(supp.size)} in order", Modifier.fillMaxWidth()) {
                            nav.navigate("quizSession/suppAll/all")
                        }
                    }
                    if (kind == "exam") {
                        PillButton("Timed exam · 25 questions", Modifier.fillMaxWidth(), accent = true) {
                            nav.navigate("quizSession/suppExam/all")
                        }
                    }
                }
            }
        }
        item { SectionHeader("By subject") }
        itemsIndexed(content.bcsSubjects) { i, subject ->
            val count = supp.count { it.topicId == subject.id }
            if (count > 0) {
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.Top) {
                            IconCircle(subject.title.take(1), pastelFor(i + 1), 48)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    subject.title, color = C.Text, fontFamily = ElitFont,
                                    fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    subject.banglaTitle, color = C.Secondary,
                                    fontFamily = ElitFont, fontSize = 12.sp, lineHeight = 18.sp
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            TagChip("$count MCQs", pastelFor(i + 2), Modifier.padding(top = 2.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        if (kind == "reading") {
                            PillButton("Read in detail", Modifier.fillMaxWidth(), primary = true) {
                                nav.navigate("bcsSubject/${subject.id}/reading")
                            }
                        } else if (kind == "exam") {
                            PillButton("Timed 25", Modifier.fillMaxWidth(), accent = true) {
                                nav.navigate("quizSession/suppExam/${subject.id}")
                            }
                        } else {
                            PillButton("Practice 20", Modifier.fillMaxWidth(), primary = true) {
                                nav.navigate("quizSession/suppPractice/${subject.id}")
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
