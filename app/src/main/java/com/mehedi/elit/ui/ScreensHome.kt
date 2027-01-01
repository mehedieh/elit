package com.mehedi.elit.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mehedi.elit.data.QuizLogic
import com.mehedi.elit.data.Topic

@OptIn(ExperimentalLayoutApi::class)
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

    val categories = remember(content) {
        listOf("All") + content.topics.map { it.category }.distinct()
    }
    val authorCount = remember(content) { content.directoryAuthors().size }
    var category by remember { mutableStateOf("All") }
    val shownTopics = if (category == "All") content.topics.take(6)
    else content.topics.filter { it.category == category }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(C.LavenderSoft),
                    contentAlignment = Alignment.Center
                ) {
                    LogoMark(Modifier.size(40.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "ELit", color = C.Text, fontFamily = ElitFont,
                        fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "English Literature · BCS Preparation",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp,
                        lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                CircleButton("★") { nav.navigate("bookmarks") }
                Spacer(Modifier.width(12.dp))
                CircleButton("⌕") { nav.navigate("search") }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "My learning", color = C.Text, fontFamily = ElitFont,
                fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 47.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${formatCount(content.topics.size)} topics · " +
                    "${formatCount(authorCount)} authors · " +
                    "${formatCount(content.mcqs.size)} MCQs — all offline.",
                color = C.Secondary, fontFamily = ElitFont, fontSize = 14.sp,
                lineHeight = 21.sp
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .neuSurface(16.dp, C.NeuFacePressed, C.NeuOutline, pressed = true)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { nav.navigate("search") }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⌕", color = C.Tertiary, fontFamily = ElitFont, fontSize = 17.sp, lineHeight = 22.sp, maxLines = 1, textAlign = TextAlign.Center)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Search topics, authors, terms…",
                        color = C.Tertiary, fontFamily = ElitFont, fontSize = 14.sp,
                        lineHeight = 21.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    Modifier
                        .size(52.dp)
                        .neuSurface(999.dp, C.NeuPrimaryFace, C.MattePrimaryEdge)
                        .clip(CircleShape)
                        .clickable { nav.navigate("quizSession/daily/all") },
                    contentAlignment = Alignment.Center
                ) {
                    Text("ϟ", color = Color.White, fontFamily = ElitFont, fontSize = 22.sp, lineHeight = 28.sp, maxLines = 1, textAlign = TextAlign.Center)
                }
            }
        }

        if (!loaded) {
            item { EmptyState("Loading content…", "Preparing topics, questions and flashcards.") }
        } else if (content.topics.isEmpty()) {
            item {
                EmptyState(
                    "Content not found",
                    "The bundled learning content could not be read. Reinstalling the app should restore it."
                )
            }
        }

        if (continueTopic != null) {
            item {
                SectionHeader("Continue learning")
                Spacer(Modifier.height(12.dp))
                Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("topic/${continueTopic.id}") }) {
                    Column {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TagChip(
                                if (attemptedInTopic > 0) "In progress" else "Start here",
                                C.MintChip
                            )
                            TagChip(
                                continueTopic.period, C.Lavender,
                                Modifier.widthIn(max = 200.dp)
                            )
                            Text(
                                "Topic $topicIndex of ${formatCount(content.topics.size)}",
                                color = C.Tertiary, fontFamily = ElitFont, fontSize = 12.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            continueTopic.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            continueTopic.intro, color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 19.sp,
                            maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(16.dp))
                        ThinProgress(
                            if (topicTotal == 0) 0f
                            else attemptedInTopic.toFloat() / topicTotal.toFloat()
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "$attemptedInTopic of $topicTotal questions attempted",
                                color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(12.dp))
                            PillButton("Resume", primary = true) {
                                nav.navigate("topic/${continueTopic.id}")
                            }
                        }
                    }
                }
            }
        }

        item {
            Panel(
                Modifier.fillMaxWidth(),
                onClick = { nav.navigate("stats") },
                background = C.Mint
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    StatCell("$accuracy%", "Accuracy", Modifier.weight(1f))
                    StatCell("${attempts.size}", "Attempted", Modifier.weight(1f))
                    StatCell(if (streak == 1) "1 day" else "$streak days", "Streak", Modifier.weight(1f))
                }
            }
        }

        item {
            SectionHeader("Practice")
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeTile(
                    "◎", C.Lavender, "MCQ Practice",
                    "${formatCount(content.mcqs.size)} previous questions",
                    Modifier.weight(1f)
                ) { nav.navigate("quiz") }
                HomeTile(
                    "▤", C.MintChip, "Flashcards",
                    "${formatCount(content.flashcards.size)} authors & terms",
                    Modifier.weight(1f)
                ) { nav.navigate("flashcards") }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeTile(
                    "ϟ", C.YellowChip, "Quick Revision", "Notes & key facts", Modifier.weight(1f)
                ) { nav.navigate("facts") }
                HomeTile(
                    "∞", C.PinkChip, "Timeline", "450 – present", Modifier.weight(1f)
                ) { nav.navigate("timeline") }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeTile(
                    "A", C.PinkChip, "Authors",
                    "${formatCount(authorCount)} writers, works & facts",
                    Modifier.weight(1f)
                ) { nav.navigate("authors") }
                HomeTile(
                    "★", C.Lavender, "Bookmarks", "Saved topics & authors", Modifier.weight(1f)
                ) { nav.navigate("bookmarks") }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeTile(
                    "▦", C.MintChip, "PDF Library", "Reading pages & your PDFs", Modifier.weight(1f)
                ) { nav.navigate("reader") }
                HomeTile(
                    "☀", C.Lavender, "Daily Practice", "20 questions today", Modifier.weight(1f)
                ) { nav.navigate("quizSession/daily/all") }
            }
        }

        item {
            SectionHeader("Literature topics", action = "See all ›") { nav.navigate("library") }
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    Chip(cat, selected = category == cat) { category = cat }
                }
            }
        }
        itemsIndexed(shownTopics, key = { _, topic -> topic.id }) { i, topic ->
            TopicRow(
                topic = topic,
                index = i,
                total = content.mcqsForTopic(topic.id).size,
                done = attempts.filter { it.topicId == topic.id }
                    .map { it.questionId }.distinct().size
            ) { nav.navigate("topic/${topic.id}") }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun HomeTile(
    glyph: String,
    iconBg: Color,
    title: String,
    subtitle: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Panel(modifier.fillMaxHeight(), onClick = onClick) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconCircle(glyph, iconBg, 46)
            Spacer(Modifier.height(12.dp))
            Text(
                title, color = C.Text, fontFamily = ElitFont,
                fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle, color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp,
                lineHeight = 18.sp, textAlign = TextAlign.Center,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatCell(value: String, label: String, modifier: Modifier) {
    Column(
        modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            value, color = C.Text, fontFamily = ElitFont,
            fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 35.sp,
            textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            label.uppercase(), color = C.GreenDark, fontFamily = ElitFont,
            fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp,
            lineHeight = 15.sp, textAlign = TextAlign.Center,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TopicRow(
    topic: Topic,
    index: Int = 0,
    total: Int = 0,
    done: Int = 0,
    onClick: () -> Unit
) {
    Panel(Modifier.fillMaxWidth(), onClick = onClick) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                IconCircle(topic.title.take(1).uppercase(), pastelFor(index), 46)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        topic.title, color = C.Text, fontFamily = ElitFont,
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${topic.period} · ${formatCount(total)} MCQs",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp,
                        lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                TagChip(
                    topic.category, pastelFor(index + 1),
                    Modifier.widthIn(max = 96.dp).padding(top = 2.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp,
                    lineHeight = 26.sp, maxLines = 1, modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (total > 0) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        ThinProgress((done.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "${formatCount(done)}/${formatCount(total)}", color = C.Secondary,
                        fontFamily = ElitFont, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp, maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Library: All / Authors / Periods / Figures of Speech / Reference tabs.
 * Authors is the full directory (100+ safe: lazy rows with keys, sticky
 * period headers, precomputed count maps, in-tab search over names, dates,
 * periods, nationalities and work titles). Reference also surfaces the
 * optional quotes/epithets arrays when content integration provides them.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(vm: AppViewModel, nav: NavController, initialTab: String = "All") {
    val content by vm.content.collectAsState()
    val attempts by vm.attempts.collectAsState()
    var query by remember { mutableStateOf("") }
    var tab by remember(initialTab) { mutableStateOf(initialTab) }

    val directory = remember(content) { content.directoryAuthors() }
    val tabs = remember(content) {
        val preferred = listOf("All", "Authors", "Periods", "Figures of Speech", "Reference")
        val extra = content.topics.map { it.category }.distinct()
            .filter { it !in preferred && it != "Authors" }
        preferred + extra
    }
    val q = query.trim().lowercase()

    // Precomputed once per content/attempts change — rows stay cheap at scale.
    val mcqCountByTopic = remember(content) {
        content.mcqs.groupingBy { it.topicId }.eachCount()
    }
    val doneByTopic = remember(attempts) {
        attempts.groupBy { it.topicId }
            .mapValues { (_, rows) -> rows.map { it.questionId }.distinct().size }
    }
    val mcqCountByAuthor = remember(content) {
        content.mcqs.mapNotNull { it.authorId }.groupingBy { it }.eachCount()
    }
    val attemptedByAuthor = remember(content, attempts) {
        val authorByQuestion = HashMap<String, String>()
        for (mcq in content.mcqs) {
            val authorId = mcq.authorId
            if (authorId != null) authorByQuestion[mcq.id] = authorId
        }
        attempts.mapNotNull { a -> authorByQuestion[a.questionId]?.let { it to a.questionId } }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, ids) -> ids.distinct().size }
    }

    val filteredAuthors = remember(directory, q) {
        if (q.isEmpty()) directory else directory.filter { authorMatches(it, q) }
    }
    val authorGroups = remember(filteredAuthors) { groupAuthorsByPeriod(filteredAuthors) }

    val filteredTopics = content.topics.filter { t ->
        (tab == "All" || t.category == tab) &&
            (q.isEmpty() || t.title.lowercase().contains(q) ||
                t.period.lowercase().contains(q) ||
                t.authors.any { it.name.lowercase().contains(q) } ||
                t.terms.any { it.lowercase().contains(q) })
    }
    val groupedTopics = filteredTopics.groupBy { it.category }
    val authorHitsInAll = if (tab == "All" && q.isNotEmpty()) filteredAuthors.take(8) else emptyList()
    val shownQuotes = remember(content, q) {
        if (q.isEmpty()) content.quotes else content.quotes.filter {
            it.text.lowercase().contains(q) || it.author.lowercase().contains(q) ||
                it.work.lowercase().contains(q)
        }
    }
    val shownEpithets = remember(content, q) {
        if (q.isEmpty()) content.epithets else content.epithets.filter {
            it.epithet.lowercase().contains(q) || it.person.lowercase().contains(q)
        }
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "library-header") {
            Spacer(Modifier.height(16.dp))
            ScreenHeader(
                "Library",
                "${formatCount(content.topics.size)} topics · " +
                    "${formatCount(directory.size)} authors · " +
                    "${formatCount(content.mcqs.size)} MCQs · offline"
            ) {
                CircleButton("⌕") { nav.navigate("search") }
            }
            Spacer(Modifier.height(16.dp))
            SearchField(
                query, { query = it },
                if (tab == "Authors") "Search authors or their works…"
                else "Search topics, authors, terms…"
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs, key = { it }) { name ->
                    Chip(name, selected = tab == name) { tab = name }
                }
            }
        }

        if (tab == "Authors") {
            item(key = "authors-count") {
                SectionHeader(
                    "Authors",
                    action = if (q.isEmpty()) {
                        "${formatCount(directory.size)} writers"
                    } else {
                        "${formatCount(filteredAuthors.size)} of ${formatCount(directory.size)}"
                    }
                )
            }
            if (directory.isEmpty()) {
                item(key = "authors-empty") {
                    EmptyState(
                        "Author directory is on its way",
                        "Writers, their works and key facts will collect here. " +
                            "Meanwhile every topic lists its authors."
                    )
                }
            } else if (filteredAuthors.isEmpty()) {
                item(key = "authors-nomatch") {
                    EmptyState(
                        "No authors match \"$query\"",
                        "Try a surname, a period like \"Romantic\", or a work title."
                    )
                }
            }
            for ((period, authorsInPeriod) in authorGroups) {
                stickyHeader(key = "period-$period") {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .background(C.Bg)
                            .padding(vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionLabel(period, Modifier.weight(1f))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                formatCount(authorsInPeriod.size),
                                color = C.Tertiary, fontFamily = ElitFont,
                                fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                lineHeight = 18.sp, maxLines = 1
                            )
                        }
                    }
                }
                itemsIndexed(
                    authorsInPeriod,
                    key = { _, author -> "author-${author.id}" }
                ) { i, author ->
                    AuthorRow(
                        author = author,
                        index = i,
                        mcqCount = mcqCountByAuthor[author.id] ?: 0,
                        attemptedCount = attemptedByAuthor[author.id] ?: 0
                    ) { nav.navigate("author/${author.id}") }
                }
            }
        } else {
            if (authorHitsInAll.isNotEmpty()) {
                item(key = "all-author-hits") { SectionHeader("Authors") }
                itemsIndexed(
                    authorHitsInAll,
                    key = { _, author -> "hit-${author.id}" }
                ) { i, author ->
                    AuthorRow(
                        author = author,
                        index = i,
                        mcqCount = mcqCountByAuthor[author.id] ?: 0,
                        attemptedCount = attemptedByAuthor[author.id] ?: 0
                    ) { nav.navigate("author/${author.id}") }
                }
            }
            if (filteredTopics.isEmpty() && authorHitsInAll.isEmpty() &&
                !(tab == "Reference" && (shownQuotes.isNotEmpty() || shownEpithets.isNotEmpty()))
            ) {
                item(key = "topics-empty") {
                    EmptyState(
                        "No topics match",
                        "Try an author name, a period, or a literary term."
                    )
                }
            }
            for ((cat, topics) in groupedTopics) {
                stickyHeader(key = "cat-$cat") {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .background(C.Bg)
                            .padding(vertical = 8.dp)
                    ) {
                        SectionHeader(cat)
                    }
                }
                itemsIndexed(topics, key = { _, topic -> "topic-${topic.id}" }) { i, topic ->
                    TopicRow(
                        topic = topic,
                        index = i,
                        total = mcqCountByTopic[topic.id] ?: 0,
                        done = doneByTopic[topic.id] ?: 0
                    ) { nav.navigate("topic/${topic.id}") }
                }
            }
            if (tab == "Reference" || (tab == "All" && q.isNotEmpty())) {
                if (shownQuotes.isNotEmpty()) {
                    item(key = "quotes-header") {
                        SectionHeader(
                            "Famous quotations",
                            action = formatCount(shownQuotes.size)
                        )
                    }
                    itemsIndexed(
                        shownQuotes.take(if (q.isEmpty()) shownQuotes.size else 10),
                        key = { i, quote -> "quote-$i-${quote.text.hashCode()}" }
                    ) { i, quote ->
                        QuoteRow(quote, i) { authorId -> nav.navigate("author/$authorId") }
                    }
                }
                if (shownEpithets.isNotEmpty()) {
                    item(key = "epithets-header") {
                        SectionHeader(
                            "Titles & epithets",
                            action = formatCount(shownEpithets.size)
                        )
                    }
                    itemsIndexed(
                        shownEpithets.take(if (q.isEmpty()) shownEpithets.size else 10),
                        key = { i, epithet -> "epithet-$i-${epithet.epithet.hashCode()}" }
                    ) { i, epithet ->
                        EpithetRow(epithet, i) { authorId -> nav.navigate("author/$authorId") }
                    }
                }
            }
        }
        item(key = "library-end") { Spacer(Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
            EmptyState("Topic not found", "This topic is not in the bundled learning content.")
        }
        return
    }

    val directory = remember(content) { content.directoryAuthors() }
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleButton("‹") { nav.popBackStack() }
                Spacer(Modifier.width(12.dp))
                TagChip(
                    "Topic $index of ${formatCount(content.topics.size)}", C.Lavender,
                    Modifier.widthIn(max = 200.dp)
                )
                Spacer(Modifier.weight(1f))
                CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                    vm.toggleBookmark("topic", topic.id, topic.title)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                topic.title, color = C.Text, fontFamily = ElitFont,
                fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 44.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                topic.intro, color = C.Secondary, fontFamily = ElitFont,
                fontSize = 14.sp * scale, lineHeight = 21.sp * scale
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TagChip(topic.period, C.Lavender, Modifier.widthIn(max = 220.dp))
                TagChip(topic.category, C.MintChip, Modifier.widthIn(max = 220.dp))
                TagChip("$mcqCount MCQs", C.YellowChip)
            }
        }

        val englishBlock: @Composable () -> Unit = {
            SectionHeader("English explanation")
            Spacer(Modifier.height(12.dp))
            Panel(Modifier.fillMaxWidth()) {
                Text(
                    topic.english, color = C.Text, fontFamily = ElitFont,
                    fontSize = 15.sp * scale, lineHeight = 23.sp * scale
                )
            }
        }
        val banglaBlock: @Composable () -> Unit = {
            SectionHeader("বাংলা ব্যাখ্যা")
            Spacer(Modifier.height(12.dp))
            Panel(Modifier.fillMaxWidth(), background = C.LavenderSoft) {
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
                SectionHeader("Important facts")
                Spacer(Modifier.height(12.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        topic.facts.forEachIndexed { i, fact ->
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

        if (topic.authors.isNotEmpty()) {
            item {
                SectionHeader("Authors & works")
                Spacer(Modifier.height(12.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        topic.authors.forEachIndexed { i, a ->
                            if (i > 0) {
                                Spacer(Modifier.height(12.dp))
                                DividerLine()
                                Spacer(Modifier.height(12.dp))
                            }
                            val directoryAuthor = directory
                                .firstOrNull { it.name.equals(a.name, ignoreCase = true) }
                            Row(
                                modifier = if (directoryAuthor != null) {
                                    Modifier.clickable {
                                        nav.navigate("author/${directoryAuthor.id}")
                                    }
                                } else Modifier
                            ) {
                                IconCircle(a.name.take(1).uppercase(), pastelFor(i), 42)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        a.name, color = C.Text, fontFamily = ElitFont,
                                        fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                        lineHeight = 24.sp,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis
                                    )
                                    if (a.works.isNotEmpty()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            a.works.joinToString(" · "),
                                            color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            maxLines = 2, overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (a.note.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            a.note, color = C.Tertiary, fontFamily = ElitFont,
                                            fontSize = 12.sp, lineHeight = 18.sp,
                                            maxLines = 2, overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (directoryAuthor != null) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "›", color = C.Tertiary,
                                        fontFamily = ElitFont, fontSize = 20.sp,
                                        lineHeight = 26.sp, maxLines = 1,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (topic.examNotes.isNotEmpty()) {
            item {
                SectionHeader("Exam notes")
                Spacer(Modifier.height(12.dp))
                Panel(Modifier.fillMaxWidth(), background = C.YellowChip) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topic.examNotes.forEach { n ->
                            Row {
                                Text(
                                    "•", color = C.Text, fontFamily = ElitFont,
                                    fontSize = 14.sp * scale, lineHeight = 21.sp * scale,
                                    maxLines = 1, textAlign = TextAlign.Center,
                                    modifier = Modifier.width(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    n, color = C.Text, fontFamily = ElitFont,
                                    fontSize = 14.sp * scale, lineHeight = 21.sp * scale,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (topic.confused.isNotEmpty()) {
            item {
                SectionHeader("Commonly confused")
                Spacer(Modifier.height(12.dp))
                Panel(Modifier.fillMaxWidth(), background = C.PinkSoft) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topic.confused.forEach { n ->
                            Row {
                                Text(
                                    "!", color = C.Text, fontFamily = ElitFont,
                                    fontSize = 13.sp * scale, lineHeight = 19.sp * scale,
                                    fontWeight = FontWeight.Bold, maxLines = 1,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    n, color = C.Text, fontFamily = ElitFont,
                                    fontSize = 13.sp * scale, lineHeight = 19.sp * scale,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (topic.terms.isNotEmpty()) {
            item {
                SectionHeader("Key terms")
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    topic.terms.forEachIndexed { i, term ->
                        TagChip(term, pastelFor(i))
                    }
                }
            }
        }

        item {
            Panel(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconCircle("▤", C.MintChip, 46)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Keep reading", color = C.Text, fontFamily = ElitFont,
                            fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Open the reading pages for this topic.",
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp,
                            lineHeight = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    PillButton("Open") { nav.navigate("pageText/${topic.pageStart}") }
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
                        placeholder = "Write your own note for this topic…"
                    )
                    Spacer(Modifier.height(12.dp))
                    PillButton("Save note", Modifier.fillMaxWidth(), primary = true) {
                        vm.saveNote("topic:${topic.id}", topic.title, noteDraft)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
