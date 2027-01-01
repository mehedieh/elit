package com.mehedi.elit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mehedi.elit.data.Author
import com.mehedi.elit.data.EpithetItem
import com.mehedi.elit.data.QuoteItem

/** "William Shakespeare" -> "W", "T. S. Eliot" -> "T". */
fun authorInitial(name: String): String =
    name.trim().firstOrNull { it.isLetter() }?.uppercase() ?: "A"

/** Fast directory search: name, dates, period, nationality and work titles. */
fun authorMatches(author: Author, queryLower: String): Boolean {
    if (queryLower.isEmpty()) return true
    return author.name.lowercase().contains(queryLower) ||
        author.dates.lowercase().contains(queryLower) ||
        author.period.lowercase().contains(queryLower) ||
        author.nationality.lowercase().contains(queryLower) ||
        author.works.any { it.title.lowercase().contains(queryLower) }
}

/**
 * Period groups in first-appearance order (the directory is built roughly
 * chronologically), authors keeping content order inside each period.
 * Blank periods collect under "More authors" at the end.
 */
fun groupAuthorsByPeriod(authors: List<Author>): List<Pair<String, List<Author>>> {
    val groups = LinkedHashMap<String, MutableList<Author>>()
    for (author in authors) {
        val key = author.period.trim().ifEmpty { "More authors" }
        groups.getOrPut(key) { ArrayList() }.add(author)
    }
    val ordered = groups.entries.sortedBy { if (it.key == "More authors") 1 else 0 }
    return ordered.map { it.key to it.value.toList() }
}

/** One directory row: pastel initial avatar, name, dates, works/MCQ counts, progress. */
@Composable
fun AuthorRow(
    author: Author,
    index: Int,
    mcqCount: Int,
    attemptedCount: Int,
    onClick: () -> Unit
) {
    Panel(Modifier.fillMaxWidth(), onClick = onClick) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                IconCircle(authorInitial(author.name), pastelFor(index), 48)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        author.name, color = C.Text, fontFamily = ElitFont,
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    val meta = listOf(
                        author.dates,
                        if (author.works.isEmpty()) ""
                        else "${formatCount(author.works.size)} works",
                        if (mcqCount > 0) "${formatCount(mcqCount)} MCQs" else ""
                    ).filter { it.isNotBlank() }.joinToString(" · ")
                    if (meta.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            meta, color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 12.sp, lineHeight = 18.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (author.period.isNotBlank()) {
                    TagChip(
                        author.period, pastelFor(index + 1),
                        Modifier.widthIn(max = 96.dp).padding(top = 2.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    "›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp,
                    lineHeight = 26.sp, maxLines = 1, modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (mcqCount > 0) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        ThinProgress(
                            (attemptedCount.toFloat() / mcqCount.toFloat()).coerceIn(0f, 1f)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "${formatCount(attemptedCount)}/${formatCount(mcqCount)}",
                        color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp, maxLines = 1
                    )
                }
            }
        }
    }
}

/** Reference extra: a famous quotation. Taps through to the author when linked. */
@Composable
fun QuoteRow(quote: QuoteItem, index: Int, onAuthorClick: ((String) -> Unit)? = null) {
    val clickable = quote.authorId != null && onAuthorClick != null
    Panel(
        Modifier.fillMaxWidth(),
        onClick = if (clickable) ({ onAuthorClick!!(quote.authorId!!) }) else null,
        background = C.LavenderSoft
    ) {
        Column {
            Text(
                "“${quote.text}”", color = C.Text, fontFamily = ElitFont,
                fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (quote.author.isNotBlank()) {
                    TagChip(quote.author, pastelFor(index), Modifier.widthIn(max = 160.dp))
                    Spacer(Modifier.width(8.dp))
                }
                if (quote.work.isNotBlank()) {
                    Text(
                        quote.work, color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 12.sp, lineHeight = 18.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (clickable) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp,
                        lineHeight = 26.sp, maxLines = 1
                    )
                }
            }
        }
    }
}

/** Reference extra: a title/epithet ("Father of English Poetry" -> Chaucer). */
@Composable
fun EpithetRow(epithet: EpithetItem, index: Int, onAuthorClick: ((String) -> Unit)? = null) {
    val clickable = epithet.authorId != null && onAuthorClick != null
    Panel(
        Modifier.fillMaxWidth(),
        onClick = if (clickable) ({ onAuthorClick!!(epithet.authorId!!) }) else null
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconCircle(
                authorInitial(epithet.person.ifEmpty { epithet.epithet }),
                pastelFor(index), 44
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    epithet.epithet, color = C.Text, fontFamily = ElitFont,
                    fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                if (epithet.person.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        epithet.person, color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 19.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                if (epithet.detail.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        epithet.detail, color = C.Tertiary, fontFamily = ElitFont,
                        fontSize = 12.sp, lineHeight = 18.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (clickable) {
                Spacer(Modifier.width(8.dp))
                Text(
                    "›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp,
                    lineHeight = 26.sp, maxLines = 1, modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

/**
 * Author detail (route author/{id}), following the topic-screen pattern:
 * header card, period/nationality chips, friendly EN + Bangla cards,
 * major works with years, key facts, linked-MCQ practice, bookmark, note.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthorScreen(vm: AppViewModel, nav: NavController, authorId: String) {
    val content by vm.content.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val notes by vm.notes.collectAsState()
    val author = remember(content, authorId) { content.author(authorId) }

    if (author == null) {
        Column(
            Modifier
                .fillMaxSize()
                .background(C.Bg)
                .padding(20.dp)
        ) {
            ScreenHeader("Author", null, onBack = { nav.popBackStack() })
            Spacer(Modifier.height(16.dp))
            EmptyState(
                "Author not found",
                "This author is not in the bundled directory yet. " +
                    "Browse the Authors tab in Library for everyone included."
            )
            Spacer(Modifier.height(16.dp))
            PillButton("Open author directory", Modifier.fillMaxWidth(), primary = true) { nav.navigate("authors") }
        }
        return
    }

    val linkedMcqs = remember(content, author.id) { content.mcqsForAuthor(author.id) }
    val attempted = remember(attempts, linkedMcqs) {
        val ids = linkedMcqs.map { it.id }.toHashSet()
        attempts.filter { it.questionId in ids }.map { it.questionId }.distinct().size
    }
    val bookmarked = bookmarks.any { it.id == "author:${author.id}" }
    val scale = prefs.fontScale
    val showEnglish = prefs.language != "bangla"
    val showBangla = prefs.language != "english"
    val relatedTopic = author.topicId?.let { content.topic(it) }
    val directory = remember(content) { content.directoryAuthors() }
    val indexInDirectory = directory.indexOfFirst { it.id == author.id }

    val existingNote = notes.firstOrNull { it.refId == "author:${author.id}" }
    var noteDraft by remember(author.id, existingNote?.updatedAt) {
        mutableStateOf(existingNote?.body ?: "")
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleButton("‹") { nav.popBackStack() }
                Spacer(Modifier.width(12.dp))
                TagChip(
                    if (indexInDirectory >= 0) {
                        "Author ${indexInDirectory + 1} of ${formatCount(directory.size)}"
                    } else "Author",
                    C.Lavender,
                    Modifier.widthIn(max = 200.dp)
                )
                Spacer(Modifier.weight(1f))
                CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                    vm.toggleBookmark("author", author.id, author.name)
                }
            }
            Spacer(Modifier.height(16.dp))
            // Header card
            Panel(Modifier.fillMaxWidth(), background = C.LavenderSoft) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(C.Panel),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            authorInitial(author.name), color = C.Ink,
                            fontFamily = ElitFont, fontSize = 28.sp,
                            fontWeight = FontWeight.Bold, lineHeight = 41.sp,
                            maxLines = 1, textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            author.name, color = C.Text, fontFamily = ElitFont,
                            fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 35.sp,
                            maxLines = 3, overflow = TextOverflow.Ellipsis
                        )
                        if (author.dates.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                author.dates, color = C.Secondary,
                                fontFamily = ElitFont, fontSize = 14.sp, lineHeight = 21.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (author.period.isNotBlank()) {
                    TagChip(author.period, C.Lavender, Modifier.widthIn(max = 220.dp))
                }
                if (author.nationality.isNotBlank()) {
                    TagChip(author.nationality, C.MintChip, Modifier.widthIn(max = 220.dp))
                }
                if (author.works.isNotEmpty()) {
                    TagChip("${formatCount(author.works.size)} major works", C.YellowChip)
                }
                if (linkedMcqs.isNotEmpty()) {
                    TagChip("${formatCount(linkedMcqs.size)} MCQs", C.PinkChip)
                }
            }
            if (linkedMcqs.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Your progress on this author",
                                color = C.Text, fontFamily = ElitFont,
                                fontSize = 14.sp, fontWeight = FontWeight.Bold,
                                lineHeight = 21.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "${formatCount(attempted)}/${formatCount(linkedMcqs.size)}",
                                color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                lineHeight = 18.sp, maxLines = 1
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        ThinProgress(
                            (attempted.toFloat() / linkedMcqs.size.toFloat()).coerceIn(0f, 1f)
                        )
                    }
                }
            }
        }

        val englishBlock: @Composable () -> Unit = {
            SectionHeader("About ${author.name.substringAfterLast(' ')}")
            Spacer(Modifier.height(12.dp))
            Panel(Modifier.fillMaxWidth()) {
                Text(
                    author.explanationEn, color = C.Text, fontFamily = ElitFont,
                    fontSize = 15.sp * scale, lineHeight = 23.sp * scale
                )
            }
        }
        val banglaBlock: @Composable () -> Unit = {
            SectionHeader("বাংলা ব্যাখ্যা")
            Spacer(Modifier.height(12.dp))
            Panel(Modifier.fillMaxWidth(), background = C.LavenderSoft) {
                Text(
                    author.explanationBn, color = C.Text, fontFamily = ElitFont,
                    fontSize = 15.sp * scale, lineHeight = 24.sp * scale
                )
            }
        }
        if (prefs.banglaFirst) {
            if (showBangla && author.explanationBn.isNotBlank()) item { banglaBlock() }
            if (showEnglish && author.explanationEn.isNotBlank()) item { englishBlock() }
        } else {
            if (showEnglish && author.explanationEn.isNotBlank()) item { englishBlock() }
            if (showBangla && author.explanationBn.isNotBlank()) item { banglaBlock() }
        }

        if (author.works.isNotEmpty()) {
            item {
                SectionHeader("Major works")
                Spacer(Modifier.height(12.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        author.works.forEachIndexed { i, work ->
                            if (i > 0) {
                                Spacer(Modifier.height(12.dp))
                                DividerLine()
                                Spacer(Modifier.height(12.dp))
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                IconCircle("▤", pastelFor(i), 40)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    work.title, color = C.Text, fontFamily = ElitFont,
                                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                                    lineHeight = 24.sp,
                                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(top = 8.dp)
                                )
                                if (work.year.isNotBlank()) {
                                    Spacer(Modifier.width(8.dp))
                                    TagChip(
                                        work.year, pastelFor(i + 1),
                                        Modifier.widthIn(max = 110.dp).padding(top = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (author.facts.isNotEmpty()) {
            item {
                SectionHeader("Key facts")
                Spacer(Modifier.height(12.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        author.facts.forEachIndexed { i, fact ->
                            if (i > 0) {
                                Spacer(Modifier.height(12.dp))
                                DividerLine()
                                Spacer(Modifier.height(12.dp))
                            }
                            Row {
                                Box(
                                    Modifier
                                        .padding(top = (6f * scale).dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(C.Green)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    fact, color = C.Text, fontFamily = ElitFont,
                                    fontSize = 14.sp * scale, lineHeight = 21.sp * scale,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (relatedTopic != null) {
            item {
                Panel(
                    Modifier.fillMaxWidth(),
                    onClick = { nav.navigate("topic/${relatedTopic.id}") }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconCircle("◎", C.MintChip, 46)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Read the topic", color = C.Text, fontFamily = ElitFont,
                                fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                lineHeight = 24.sp, maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                relatedTopic.title, color = C.Secondary,
                                fontFamily = ElitFont, fontSize = 12.sp, lineHeight = 18.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp,
                            lineHeight = 26.sp, maxLines = 1
                        )
                    }
                }
            }
        }

        item {
            SectionHeader("Your note")
            Spacer(Modifier.height(12.dp))
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    NoteField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        placeholder = "Write your own note for this author…"
                    )
                    Spacer(Modifier.height(12.dp))
                    PillButton("Save note", Modifier.fillMaxWidth(), primary = true) {
                        vm.saveNote("author:${author.id}", author.name, noteDraft)
                    }
                }
            }
        }

        item {
            if (linkedMcqs.isNotEmpty()) {
                PillButton(
                    "Practice MCQs on this author · ${formatCount(linkedMcqs.size)}",
                    Modifier.fillMaxWidth(),
                    accent = true
                ) { nav.navigate("quizSession/author/${author.id}") }
            } else {
                PillButton(
                    "No linked MCQs for this author yet",
                    Modifier.fillMaxWidth(),
                    enabled = false
                ) { }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Questions linked to ${author.name} will appear here as content grows. " +
                        "Meanwhile, topic practice covers this period.",
                    color = C.Secondary, fontFamily = ElitFont,
                    fontSize = 12.sp, lineHeight = 18.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
