package com.mehedi.elit.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.mehedi.elit.data.QuizLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun queryDisplayName(context: android.content.Context, uri: Uri): String {
    var name = "Imported PDF"
    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                cursor.getString(idx)?.let { name = it }
            }
        }
    } catch (e: Exception) {
        // keep default name
    }
    return name
}

private fun pdfPageCount(context: android.content.Context, uri: Uri): Int {
    var pfd: ParcelFileDescriptor? = null
    return try {
        pfd = context.contentResolver.openFileDescriptor(uri, "r")
        if (pfd == null) 0 else PdfRenderer(pfd).use { it.pageCount }
    } catch (e: Throwable) {
        0
    } finally {
        try {
            pfd?.close()
        } catch (e: Exception) {
            // ignore
        }
    }
}

@Composable
fun ReaderScreen(vm: AppViewModel, nav: NavController) {
    val context = LocalContext.current
    val content by vm.content.collectAsState()
    val pdfDocs by vm.pdfDocs.collectAsState()
    val prefs by vm.prefs.collectAsState()
    var message by remember { mutableStateOf<String?>(null) }

    val importer = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // Some providers do not grant persistable permission; still usable now.
            }
            val name = queryDisplayName(context, uri)
            val count = pdfPageCount(context, uri)
            if (count > 0) {
                vm.addPdfDoc(uri.toString(), name, count)
                message = "Imported \"$name\" · $count pages"
            } else {
                message = "That file could not be opened as a PDF."
            }
        }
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
            ScreenHeader("PDF Library", "Reading pages & your imported PDFs", onBack = { nav.popBackStack() })
        }
        item {
            Panel(Modifier.fillMaxWidth(), background = C.LavenderSoft) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconCircle("▤", C.Panel2, 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "ELit reading pages", color = C.Text,
                                fontFamily = ElitFont, fontSize = 18.sp, lineHeight = 27.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${content.pages.size} pages · searchable text included",
                                color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 13.sp, lineHeight = 19.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        TagChip("Offline", C.MintChip)
                    }
                    Spacer(Modifier.height(12.dp))
                    ThinProgress(
                        if (content.sourcePdfPages == 0) 0f
                        else prefs.lastSourcePage.toFloat() / content.sourcePdfPages.toFloat()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Last read: page ${prefs.lastSourcePage}",
                        color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 12.sp, lineHeight = 18.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton("Continue reading", Modifier.weight(1f), primary = true) {
                            nav.navigate("pageText/${prefs.lastSourcePage}")
                        }
                        PillButton("Search pages", Modifier.weight(1f)) { nav.navigate("search") }
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Your PDFs", Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                PillButton("Import PDF", accent = true) {
                    importer.launch(arrayOf("application/pdf"))
                }
            }
            if (message != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    message!!, color = C.Secondary, fontFamily = ElitFont,
                    fontSize = 13.sp, lineHeight = 19.sp
                )
            }
        }
        if (pdfDocs.isEmpty()) {
            item {
                EmptyState(
                    "No imported PDFs yet",
                    "Import any PDF from your device to read it here with page navigation, zoom, bookmarks and notes. Files stay on your phone."
                )
            }
        }
        itemsIndexed(pdfDocs) { i, doc ->
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconCircle("▦", pastelFor(i), 46)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                doc.name, color = C.Text, fontFamily = ElitFont,
                                fontSize = 16.sp, lineHeight = 24.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${doc.pageCount} pages · last read page ${doc.lastPage + 1}",
                                color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 13.sp, lineHeight = 19.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    ThinProgress(
                        if (doc.pageCount == 0) 0f
                        else (doc.lastPage + 1).toFloat() / doc.pageCount.toFloat()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton("Open", Modifier.weight(1f), primary = true) {
                            nav.navigate("pdfView/${Uri.encode(doc.uriString)}")
                        }
                        PillButton("Remove", Modifier.weight(1f)) { vm.deletePdfDoc(doc.uriString) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PageTextScreen(vm: AppViewModel, nav: NavController, startPage: Int) {
    val content by vm.content.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val notes by vm.notes.collectAsState()
    val prefs by vm.prefs.collectAsState()
    var page by remember(startPage) { mutableIntStateOf(startPage) }
    var query by remember { mutableStateOf("") }
    val pageText = content.pageText(page)
    val minPage = content.pages.firstOrNull()?.page ?: 2
    val maxPage = content.pages.lastOrNull()?.page ?: 249
    val bookmarked = bookmarks.any { it.id == "page:$page" }
    val existingNote = notes.firstOrNull { it.refId == "page:$page" }
    var noteDraft by remember(page, existingNote?.updatedAt) {
        mutableStateOf(existingNote?.body ?: "")
    }

    LaunchedEffect(page) { vm.setLastSourcePage(page) }

    val matches = remember(query, content) {
        val q = query.trim().lowercase()
        if (q.length < 3) emptyList()
        else content.pages.filter { it.text.lowercase().contains(q) }.take(30)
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
            Column(Modifier.weight(1f)) {
                Text(
                    "Reading · page $page", color = C.Text, fontFamily = ElitFont,
                    fontSize = 19.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    "ELit reading pages",
                    color = C.Secondary, fontFamily = ElitFont,
                    fontSize = 12.sp, lineHeight = 18.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                vm.toggleBookmark("page", page.toString(), "Reading page $page")
            }
        }
        Spacer(Modifier.height(14.dp))
        SearchField(query, { query = it }, "Search all reading pages…")
        if (matches.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                "${matches.size} pages match — tap to jump:",
                color = C.Secondary, fontFamily = ElitFont,
                fontSize = 12.sp, lineHeight = 18.sp
            )
            Spacer(Modifier.height(8.dp))
            // FlowRow wraps instead of the old fixed 6-per-row chunk overflowing.
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                matches.take(12).forEach { p ->
                    Chip("p.${p.page}", selected = p.page == page) { page = p.page }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        ThinProgress(if (maxPage == 0) 0f else page.toFloat() / maxPage.toFloat())
        Spacer(Modifier.height(14.dp))

        Box(Modifier.weight(1f)) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Panel(Modifier.fillMaxWidth()) {
                    Text(
                        pageText?.text?.ifBlank { "No readable text on this page." }
                            ?: "No text for this page (cover or image-only page).",
                        color = C.Text, fontFamily = ElitFont,
                        fontSize = 15.sp * prefs.fontScale,
                        lineHeight = 23.sp * prefs.fontScale
                    )
                }
                Spacer(Modifier.height(16.dp))
                SectionHeader("Page note / highlight")
                Spacer(Modifier.height(10.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        NoteField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            placeholder = "Save a note or paste a highlighted passage…"
                        )
                        Spacer(Modifier.height(12.dp))
                        PillButton("Save note", Modifier.fillMaxWidth(), primary = true) {
                            vm.saveNote("page:$page", "Reading page $page", noteDraft)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }

        Row(
            Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillButton("‹ Prev", Modifier.weight(1f)) {
                if (page > minPage) page--
            }
            Text(
                "$page / $maxPage", color = C.Secondary,
                fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 19.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1, softWrap = false, textAlign = TextAlign.Center
            )
            PillButton("Next ›", Modifier.weight(1f), primary = true) {
                if (page < maxPage) page++
            }
        }
    }
}

@Composable
fun PdfViewScreen(vm: AppViewModel, nav: NavController, uriString: String) {
    val context = LocalContext.current
    val pdfDocs by vm.pdfDocs.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val notes by vm.notes.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val doc = pdfDocs.firstOrNull { it.uriString == uriString }
    var page by remember(uriString) { mutableIntStateOf(doc?.lastPage ?: 0) }
    var pageCount by remember(uriString) { mutableIntStateOf(doc?.pageCount ?: 0) }
    var bitmap by remember(uriString) { mutableStateOf<Bitmap?>(null) }
    var error by remember(uriString) { mutableStateOf<String?>(null) }
    var zoom by remember { mutableStateOf(prefs.readerZoom) }
    val refId = "pdfpage:$uriString:$page"
    val bookmarked = bookmarks.any { it.id == "pdfpage:$uriString:$page" }
    val existingNote = notes.firstOrNull { it.refId == refId }
    var noteDraft by remember(refId, existingNote?.updatedAt) {
        mutableStateOf(existingNote?.body ?: "")
    }

    DisposableEffect(uriString) {
        onDispose { vm.setReaderZoom(zoom) }
    }

    LaunchedEffect(uriString, page) {
        vm.updatePdfPage(uriString, page)
        val result = withContext(Dispatchers.IO) {
            var pfd: ParcelFileDescriptor? = null
            try {
                pfd = context.contentResolver.openFileDescriptor(Uri.parse(uriString), "r")
                if (pfd == null) {
                    null to "Could not open this PDF. It may have been moved or deleted."
                } else {
                    PdfRenderer(pfd).use { renderer ->
                        pageCount = renderer.pageCount
                        val safePage = page.coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
                        renderer.openPage(safePage).use { p ->
                            val scale = 2
                            val bmp = Bitmap.createBitmap(
                                p.width * scale, p.height * scale,
                                Bitmap.Config.ARGB_8888
                            )
                            bmp.eraseColor(android.graphics.Color.WHITE)
                            p.render(
                                bmp, null, null,
                                PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                            )
                            bmp to null
                        }
                    }
                }
            } catch (e: Throwable) {
                null to "Could not render this page. The file may be corrupted or password-protected."
            } finally {
                try {
                    pfd?.close()
                } catch (e: Exception) {
                    // ignore
                }
            }
        }
        bitmap = result.first
        error = result.second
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
            Column(Modifier.weight(1f)) {
                // Three 44dp buttons squeeze this column: allow 2 lines + ellipsis
                // instead of hard-clipping a long file name on one line.
                Text(
                    doc?.name ?: "PDF", color = C.Text, fontFamily = ElitFont,
                    fontSize = 17.sp, lineHeight = 25.sp, fontWeight = FontWeight.Bold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Page ${page + 1} of $pageCount",
                    color = C.Secondary, fontFamily = ElitFont,
                    fontSize = 12.sp, lineHeight = 18.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            CircleButton("−") { zoom = (zoom - 0.25f).coerceAtLeast(0.5f) }
            Spacer(Modifier.width(6.dp))
            CircleButton("+") { zoom = (zoom + 0.25f).coerceAtMost(3f) }
            Spacer(Modifier.width(6.dp))
            CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                vm.toggleBookmark(
                    "pdfpage", "$uriString:$page",
                    "${doc?.name ?: "PDF"} · page ${page + 1}"
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        ThinProgress(if (pageCount == 0) 0f else (page + 1).toFloat() / pageCount.toFloat())
        Spacer(Modifier.height(14.dp))

        Box(Modifier.weight(1f)) {
            when {
                error != null -> EmptyState("Cannot open PDF", error!!)
                bitmap == null -> EmptyState("Rendering page…", "One moment.")
                else -> {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Only the page image scrolls sideways; the note section
                        // stays aligned to the screen width below it.
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = bitmap!!.asImageBitmap(),
                                contentDescription = "PDF page ${page + 1}",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .width((360 * zoom).dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .border(1.dp, C.Border, RoundedCornerShape(16.dp))
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        SectionHeader("Page note / highlight")
                        Spacer(Modifier.height(10.dp))
                        NoteField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            placeholder = "Save a note for this page…",
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        PillButton("Save note", Modifier.fillMaxWidth(), primary = true) {
                            vm.saveNote(
                                refId,
                                "${doc?.name ?: "PDF"} · page ${page + 1}",
                                noteDraft
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
        }

        Row(
            Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillButton("‹ Prev", Modifier.weight(1f)) { if (page > 0) page-- }
            Text(
                "${page + 1} / $pageCount", color = C.Secondary,
                fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 19.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1, softWrap = false, textAlign = TextAlign.Center
            )
            PillButton("Next ›", Modifier.weight(1f), primary = true) {
                if (page < pageCount - 1) page++
            }
        }
    }
}

@Composable
fun SearchScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    val directory = remember(content) { content.directoryAuthors() }
    val authorHits = if (q.length < 2) emptyList() else directory.filter {
        authorMatches(it, q)
    }.take(12)
    val quoteHits = if (q.length < 2) emptyList() else content.quotes.filter {
        it.text.lowercase().contains(q) || it.author.lowercase().contains(q) ||
            it.work.lowercase().contains(q)
    }.take(8)
    val epithetHits = if (q.length < 2) emptyList() else content.epithets.filter {
        it.epithet.lowercase().contains(q) || it.person.lowercase().contains(q)
    }.take(8)
    val topicHits = if (q.length < 2) emptyList() else content.topics.filter {
        it.title.lowercase().contains(q) || it.english.lowercase().contains(q) ||
            it.authors.any { a -> a.name.lowercase().contains(q) }
    }.take(10)
    val mcqHits = if (q.length < 2) emptyList() else content.mcqs.filter {
        it.question.lowercase().contains(q)
    }.take(15)
    val cardHits = if (q.length < 2) emptyList() else content.flashcards.filter {
        it.front.lowercase().contains(q) || it.back.lowercase().contains(q)
    }.take(10)
    val pageHits = if (q.length < 3) emptyList() else content.pages.filter {
        it.text.lowercase().contains(q)
    }.take(15)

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
                "Search",
                "Authors, works, topics, questions & pages",
                onBack = { nav.popBackStack() }
            )
            Spacer(Modifier.height(14.dp))
            SearchField(query, { query = it }, "Author, work, period, term…")
        }
        if (q.length < 2) {
            item {
                EmptyState(
                    "Search everything offline",
                    "Try \"Wordsworth\", \"Romantic\", \"blank verse\" or a book title."
                )
            }
        }
        if (authorHits.isNotEmpty()) {
            item { SectionHeader("Authors") }
            itemsIndexed(authorHits, key = { _, a -> "search-author-${a.id}" }) { i, author ->
                AuthorRow(
                    author = author,
                    index = i,
                    mcqCount = content.mcqsForAuthor(author.id).size,
                    attemptedCount = 0
                ) { nav.navigate("author/${author.id}") }
            }
        }
        if (topicHits.isNotEmpty()) {
            item { SectionHeader("Topics") }
            itemsIndexed(topicHits, key = { _, t -> "search-topic-${t.id}" }) { i, topic ->
                TopicRow(
                    topic = topic,
                    index = i,
                    total = content.mcqsForTopic(topic.id).size
                ) { nav.navigate("topic/${topic.id}") }
            }
        }
        if (quoteHits.isNotEmpty()) {
            item { SectionHeader("Famous quotations") }
            itemsIndexed(quoteHits) { i, quote ->
                QuoteRow(quote, i) { authorId -> nav.navigate("author/$authorId") }
            }
        }
        if (epithetHits.isNotEmpty()) {
            item { SectionHeader("Titles & epithets") }
            itemsIndexed(epithetHits) { i, epithet ->
                EpithetRow(epithet, i) { authorId -> nav.navigate("author/$authorId") }
            }
        }
        if (mcqHits.isNotEmpty()) {
            item { SectionHeader("Questions") }
            items(mcqHits) { mcq ->
                Panel(
                    Modifier.fillMaxWidth(),
                    onClick = { nav.navigate("quizSession/topic/${mcq.topicId}") }
                ) {
                    Column {
                        Text(
                            mcq.question, color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        // Cap the chip so a long answer ellipsizes inside the card
                        // instead of running past the panel edge.
                        TagChip(
                            "Answer: ${mcq.options[mcq.answer]}", C.MintChip,
                            Modifier.widthIn(max = 280.dp)
                        )
                    }
                }
            }
        }
        if (cardHits.isNotEmpty()) {
            item { SectionHeader("Flashcards") }
            items(cardHits) { card ->
                Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("flashcards") }) {
                    Column {
                        Text(
                            card.front, color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            card.back, color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 13.sp, lineHeight = 19.sp
                        )
                    }
                }
            }
        }
        if (pageHits.isNotEmpty()) {
            item { SectionHeader("Reading pages") }
            items(pageHits) { p ->
                val idx = p.text.lowercase().indexOf(q)
                val snippet = if (idx >= 0) {
                    val start = (idx - 60).coerceAtLeast(0)
                    val end = (idx + 120).coerceAtMost(p.text.length)
                    "…" + p.text.substring(start, end).replace("\n", " ") + "…"
                } else p.text.take(160)
                Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("pageText/${p.page}") }) {
                    Column {
                        TagChip("Page ${p.page}", C.Lavender)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            snippet, color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 12.sp, lineHeight = 18.sp
                        )
                    }
                }
            }
        }
        if (q.length >= 2 && authorHits.isEmpty() && topicHits.isEmpty() &&
            mcqHits.isEmpty() && cardHits.isEmpty() && pageHits.isEmpty() &&
            quoteHits.isEmpty() && epithetHits.isEmpty()
        ) {
            item { EmptyState("No results", "Nothing matches \"$query\" yet. Try another spelling.") }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
fun BookmarksScreen(vm: AppViewModel, nav: NavController) {
    val bookmarks by vm.bookmarks.collectAsState()
    val notes by vm.notes.collectAsState()
    var newNote by remember { mutableStateOf("") }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader("Bookmarks & Notes", "Saved on this device", onBack = { nav.popBackStack() })
        }
        item { SectionHeader("Bookmarks · ${bookmarks.size}") }
        if (bookmarks.isEmpty()) {
            item {
                EmptyState(
                    "No bookmarks yet",
                    "Tap ☆ on a topic, question, flashcard or page to save it here."
                )
            }
        }
        itemsIndexed(bookmarks) { i, b ->
            Panel(
                Modifier.fillMaxWidth(),
                onClick = {
                    when (b.type) {
                        "topic" -> nav.navigate("topic/${b.refId}")
                        "author" -> nav.navigate("author/${b.refId}")
                        "page" -> nav.navigate("pageText/${b.refId}")
                        "flashcard" -> nav.navigate("flashcards")
                        "mcq" -> nav.navigate("quiz")
                        "pdfpage" -> {
                            val uri = b.refId.substringBeforeLast(":")
                            nav.navigate("pdfView/${Uri.encode(uri)}")
                        }
                    }
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconCircle("★", pastelFor(i), 44)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            b.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        TagChip(b.type.uppercase(), pastelFor(i + 1))
                    }
                    Spacer(Modifier.width(8.dp))
                    CircleButton("✕") { vm.toggleBookmark(b.type, b.refId, b.title) }
                }
            }
        }
        item { SectionHeader("Your notes · ${notes.size}") }
        items(notes) { n ->
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            n.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        CircleButton("✕") { vm.deleteNote(n.id) }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        n.body, color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 19.sp
                    )
                }
            }
        }
        item {
            SectionHeader("New personal note")
            Spacer(Modifier.height(10.dp))
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    NoteField(newNote, { newNote = it }, "Write a note…")
                    Spacer(Modifier.height(12.dp))
                    PillButton("Save note", Modifier.fillMaxWidth(), primary = true) {
                        if (newNote.isNotBlank()) {
                            vm.saveNote(
                                "personal:${System.currentTimeMillis()}",
                                "Personal note", newNote
                            )
                            newNote = ""
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
fun StatsScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val correct = attempts.count { it.correct }
    val accuracy = QuizLogic.accuracyPercent(correct, attempts.size)
    val fmt = remember { SimpleDateFormat("d MMM, h:mm a", Locale.getDefault()) }
    val topicStats = remember(attempts, content) {
        content.topics.mapNotNull { topic ->
            val rows = attempts.filter { it.topicId == topic.id }
            if (rows.isEmpty()) null
            else Triple(
                topic,
                rows.size,
                QuizLogic.accuracyPercent(rows.count { it.correct }, rows.size)
            )
        }.sortedBy { it.third }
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
            ScreenHeader("Statistics", "Your progress, stored locally", onBack = { nav.popBackStack() })
        }
        item {
            Panel(Modifier.fillMaxWidth(), background = C.Mint) {
                Column {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        StatsCell("${attempts.size}", "Attempted", Modifier.weight(1f))
                        StatsCell("$correct", "Correct", Modifier.weight(1f))
                        StatsCell("${attempts.size - correct}", "Incorrect", Modifier.weight(1f))
                        StatsCell("$accuracy%", "Accuracy", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    ThinProgress(accuracy / 100f)
                }
            }
        }
        if (attempts.isEmpty()) {
            item {
                EmptyState(
                    "No practice yet",
                    "Finish a practice set and your accuracy, weak topics and history will appear here."
                )
            }
            item {
                PillButton("Start practice", Modifier.fillMaxWidth(), primary = true) {
                    nav.navigate("quizSession/practice/all")
                }
            }
        }
        if (topicStats.isNotEmpty()) {
            item { SectionHeader("Topic-wise performance") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        topicStats.forEach { (topic, total, pct) ->
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        topic.title, color = C.Text, fontFamily = ElitFont,
                                        fontSize = 14.sp, lineHeight = 21.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    TagChip(
                                        "$pct% · $total",
                                        if (pct < 60) C.PinkChip else C.MintChip
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                ThinProgress(pct / 100f)
                            }
                        }
                    }
                }
            }
            val weak = topicStats.filter { it.second >= 3 && it.third < 60 }
            if (weak.isNotEmpty()) {
                item { SectionHeader("Weak topics — revise these") }
                items(weak) { (topic, _, pct) ->
                    Panel(
                        Modifier.fillMaxWidth(),
                        onClick = { nav.navigate("quizSession/topic/${topic.id}") }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconCircle("⟳", C.PinkChip, 44)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                topic.title, color = C.Text, fontFamily = ElitFont,
                                fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            TagChip("$pct%", C.PinkChip)
                        }
                    }
                }
            }
        }
        if (sessions.isNotEmpty()) {
            item { SectionHeader("Practice history") }
            itemsIndexed(sessions.take(20)) { i, s ->
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconCircle("◎", pastelFor(i), 44)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.mode.replaceFirstChar { it.uppercase() } +
                                    if (s.topicId != "all") {
                                        " · " + (content.topic(s.topicId)?.title ?: s.topicId)
                                    } else "",
                                color = C.Text, fontFamily = ElitFont, fontSize = 14.sp,
                                lineHeight = 21.sp, fontWeight = FontWeight.SemiBold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                fmt.format(Date(s.ts)), color = C.Tertiary,
                                fontFamily = ElitFont, fontSize = 12.sp, lineHeight = 18.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        TagChip("${s.correct}/${s.total}", C.Lavender)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(10.dp)) }
    }
}

/**
 * Local stat cell: the shared StatCell's letter-spaced uppercase label
 * ("INCORRECT") overflows its quarter-width cell at large font scales and
 * collides with neighbours, so cap label scaling and ellipsize both lines.
 */
@Composable
private fun StatsCell(value: String, label: String, modifier: Modifier) {
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    Column(
        modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            value, color = C.Text, fontFamily = ElitFont,
            fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            label.uppercase(), color = C.GreenDark, fontFamily = ElitFont,
            fontSize = (10f / fontScale).sp, lineHeight = (15f / fontScale).sp,
            fontWeight = FontWeight.Bold, letterSpacing = (0.8f / fontScale).sp,
            maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SettingRow(
    glyph: String,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    var m = Modifier.fillMaxWidth()
    if (onClick != null) m = m.clickable { onClick() }
    Row(m.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        IconCircle(glyph, iconBg, 44)
        Spacer(Modifier.width(12.dp))
        // Weighted text column: the trailing Switch/chevron is measured at its
        // intrinsic size first, so it is never squeezed; long Bangla+English
        // title/subtitle wrap inside the remaining width instead of overlapping it.
        Column(Modifier.weight(1f)) {
            Text(
                title, color = C.Text, fontFamily = ElitFont,
                fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Text(
                subtitle, color = C.Secondary, fontFamily = ElitFont,
                fontSize = 12.sp, lineHeight = 18.sp,
                maxLines = 3, overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        } else if (onClick != null) {
            Spacer(Modifier.width(12.dp))
            Text(
                "›", color = C.Tertiary, fontFamily = ElitFont,
                fontSize = 20.sp, lineHeight = 29.sp,
                maxLines = 1, softWrap = false
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: AppViewModel, nav: NavController) {
    val context = LocalContext.current
    val content by vm.content.collectAsState()
    val prefs by vm.prefs.collectAsState()
    val pdfDocs by vm.pdfDocs.collectAsState()
    var message by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    val exporter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(vm.backupJson().toByteArray(Charsets.UTF_8))
                }
                message = "Backup exported."
            } catch (e: Exception) {
                message = "Export failed."
            }
        }
    }
    val importer = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()?.use { it.readText() } ?: ""
                vm.restoreBackup(json) { msg -> message = msg }
            } catch (e: Exception) {
                message = "Could not read that file."
            }
        }
    }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(C.Bg),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Pastel purple profile header with an overlapping white card.
        item {
            Box(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                        .background(C.PurpleDeep)
                )
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Settings", color = Color.White, fontFamily = ElitFont,
                                fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Make ELit yours",
                                color = Color.White.copy(alpha = 0.85f),
                                fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 19.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        CircleButton("★", onClick = { nav.navigate("bookmarks") })
                        Spacer(Modifier.width(10.dp))
                        CircleButton("⌕") { nav.navigate("search") }
                    }
                    Spacer(Modifier.height(34.dp))
                    Panel(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(C.LavenderSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LogoMark(Modifier.size(46.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "ELit", color = C.Text, fontFamily = ElitFont,
                                        fontSize = 21.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "English Literature · BCS Preparation",
                                        color = C.Secondary, fontFamily = ElitFont,
                                        fontSize = 12.sp, lineHeight = 18.sp,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    TagChip("Developer: Mehedi", C.Lavender)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            // FlowRow: the two fixed 3-chip rows overflowed the card
                            // on narrow screens / large font scales.
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TagChip("${formatCount(content.topics.size)} topics", C.MintChip)
                                TagChip(
                                    "${formatCount(content.directoryAuthors().size)} authors",
                                    C.Lavender
                                )
                                TagChip("${formatCount(content.mcqs.size)} MCQs", C.YellowChip)
                                TagChip(
                                    "${formatCount(content.flashcards.size)} flashcards",
                                    C.PinkChip
                                )
                                if (content.quotes.isNotEmpty()) {
                                    TagChip("${formatCount(content.quotes.size)} quotations", C.MintChip)
                                }
                                if (content.epithets.isNotEmpty()) {
                                    TagChip("${formatCount(content.epithets.size)} epithets", C.YellowChip)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (message != null) {
            item {
                Panel(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    background = C.MintSoft
                ) {
                    Text(
                        message!!, color = C.Text, fontFamily = ElitFont,
                        fontSize = 14.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionHeader("Learning")
                Spacer(Modifier.height(10.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        SettingRow(
                            "অ", C.Lavender,
                            "Explanation language",
                            "Choose how topic explanations are shown"
                        )
                        Spacer(Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Chip("English + বাংলা", selected = prefs.language == "bilingual") {
                                vm.setLanguage("bilingual")
                            }
                            Chip("English", selected = prefs.language == "english") {
                                vm.setLanguage("english")
                            }
                            Chip("বাংলা", selected = prefs.language == "bangla") {
                                vm.setLanguage("bangla")
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        DividerLine()
                        Spacer(Modifier.height(16.dp))
                        SettingRow(
                            "⇅", C.MintChip,
                            "বাংলা ব্যাখ্যা first",
                            "Show the Bangla explanation above English"
                        ) {
                            Switch(
                                checked = prefs.banglaFirst,
                                onCheckedChange = { vm.setBanglaFirst(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = C.Purple,
                                    checkedBorderColor = C.Purple,
                                    checkedIconColor = C.Purple,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = C.Track,
                                    uncheckedBorderColor = C.Border,
                                    uncheckedIconColor = C.Secondary,
                                    disabledCheckedThumbColor = Color.White,
                                    disabledCheckedTrackColor = C.Lavender,
                                    disabledCheckedBorderColor = C.Lavender,
                                    disabledUncheckedThumbColor = Color.White,
                                    disabledUncheckedTrackColor = C.Panel2,
                                    disabledUncheckedBorderColor = C.Border
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionHeader("Reading")
                Spacer(Modifier.height(10.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        SettingRow(
                            "A", C.YellowChip,
                            "Reading font size",
                            "${(prefs.fontScale * 100).toInt()}% of standard"
                        )
                        Spacer(Modifier.height(8.dp))
                        Slider(
                            value = prefs.fontScale,
                            onValueChange = { vm.setFontScale(it) },
                            valueRange = 0.85f..1.35f,
                            colors = SliderDefaults.colors(
                                thumbColor = C.Ink,
                                activeTrackColor = C.Purple,
                                inactiveTrackColor = C.Lavender,
                                activeTickColor = Color.White,
                                inactiveTickColor = C.Purple,
                                disabledThumbColor = C.Tertiary,
                                disabledActiveTrackColor = C.Lavender,
                                disabledInactiveTrackColor = C.Track
                            )
                        )
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(C.LavenderSoft)
                                .padding(14.dp)
                        ) {
                            Text(
                                "নমুনা: Romantic যুগে কল্পনা ও প্রকৃতির প্রতি ভালোবাসা সাহিত্যের কেন্দ্রে ছিল।",
                                color = C.Text, fontFamily = ElitFont,
                                fontSize = 15.sp * prefs.fontScale,
                                lineHeight = 23.sp * prefs.fontScale
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionHeader("Library & progress")
                Spacer(Modifier.height(10.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        SettingRow(
                            "▦", C.MintChip,
                            "PDF Library",
                            "Reading pages + ${pdfDocs.size} imported PDF(s)"
                        , onClick = { nav.navigate("reader") })
                        Spacer(Modifier.height(16.dp))
                        DividerLine()
                        Spacer(Modifier.height(16.dp))
                        SettingRow(
                            "★", C.PinkChip,
                            "Bookmarks & notes",
                            "Everything you saved"
                        , onClick = { nav.navigate("bookmarks") })
                        Spacer(Modifier.height(16.dp))
                        DividerLine()
                        Spacer(Modifier.height(16.dp))
                        SettingRow(
                            "◔", C.Lavender,
                            "Statistics",
                            "Accuracy, weak topics and history"
                        , onClick = { nav.navigate("stats") })
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionHeader("Backup")
                Spacer(Modifier.height(10.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        SettingRow(
                            "⇪", C.YellowChip,
                            "Your data stays yours",
                            "Bookmarks, notes, attempts and history as JSON. No account, no cloud."
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PillButton("Export backup", Modifier.weight(1f), primary = true) {
                                exporter.launch("elit-backup.json")
                            }
                            PillButton("Import backup", Modifier.weight(1f)) {
                                importer.launch(arrayOf("application/json"))
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionHeader("Progress")
                Spacer(Modifier.height(10.dp))
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        SettingRow(
                            "⟳", C.PinkChip,
                            "Clear practice progress",
                            "Attempts and history on this device"
                        )
                        Spacer(Modifier.height(12.dp))
                        if (!confirmClear) {
                            PillButton("Clear practice progress", Modifier.fillMaxWidth()) {
                                confirmClear = true
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PillButton("Yes, clear it", Modifier.weight(1f), primary = true) {
                                    vm.clearProgress()
                                    confirmClear = false
                                    message = "Practice progress cleared."
                                }
                                PillButton("Keep it", Modifier.weight(1f)) { confirmClear = false }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Made by Mehedi · github.com/mehedieh",
                color = C.Tertiary, fontFamily = ElitFont,
                fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        try {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/mehedieh")
                                )
                            )
                        } catch (e: Exception) {
                            message = "Could not open the browser."
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}
