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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            ScreenHeader("PDF Library", "Source book text + your imported PDFs", onBack = { nav.popBackStack() })
        }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Text(
                        "Source Book", color = C.Text,
                        fontFamily = ElitFont, fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${content.sourcePdfPages} PDF pages · searchable text bundled",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    ThinProgress(
                        if (content.sourcePdfPages == 0) 0f
                        else prefs.lastSourcePage.toFloat() / content.sourcePdfPages.toFloat()
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Last read: PDF p.${prefs.lastSourcePage}",
                        color = C.Tertiary, fontFamily = ElitFont, fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton("Continue reading", primary = true) {
                            nav.navigate("pageText/${prefs.lastSourcePage}")
                        }
                        PillButton("Search pages") { nav.navigate("search") }
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("Your PDFs", Modifier.weight(1f))
                PillButton("Import PDF") { importer.launch(arrayOf("application/pdf")) }
            }
            if (message != null) {
                Spacer(Modifier.height(8.dp))
                Text(message!!, color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp)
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
        items(pdfDocs) { doc ->
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Text(
                        doc.name, color = C.Text, fontFamily = ElitFont,
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${doc.pageCount} pages · last read page ${doc.lastPage + 1}",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    ThinProgress(
                        if (doc.pageCount == 0) 0f
                        else (doc.lastPage + 1).toFloat() / doc.pageCount.toFloat()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton("Open", primary = true) {
                            nav.navigate("pdfView/${Uri.encode(doc.uriString)}")
                        }
                        PillButton("Remove") { vm.deletePdfDoc(doc.uriString) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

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
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleButton("‹") { nav.popBackStack() }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Source book · PDF p.$page", color = C.Text, fontFamily = ElitFont,
                    fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Printed p.${page - 1} · English text; Bangla in source is legacy-encoded",
                    color = C.Tertiary, fontFamily = ElitFont, fontSize = 11.sp
                )
            }
            CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                vm.toggleBookmark("page", page.toString(), "Source book PDF p.$page")
            }
        }
        Spacer(Modifier.height(12.dp))
        SearchField(query, { query = it }, "Search all source book pages…")
        if (matches.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "${matches.size} pages match — tap to jump:",
                color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
            )
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                matches.chunked(6).take(2).forEach { rowPages ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowPages.forEach { p ->
                            Chip("p.${p.page}", selected = p.page == page) { page = p.page }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ThinProgress(if (maxPage == 0) 0f else page.toFloat() / maxPage.toFloat())
        Spacer(Modifier.height(12.dp))

        Box(Modifier.weight(1f)) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Panel(Modifier.fillMaxWidth()) {
                    Text(
                        pageText?.text?.ifBlank { "No extractable English text on this page." }
                            ?: "No text for this page (cover or image-only page).",
                        color = C.Text, fontFamily = ElitFont,
                        fontSize = 15.sp * prefs.fontScale,
                        lineHeight = 23.sp * prefs.fontScale
                    )
                }
                Spacer(Modifier.height(14.dp))
                SectionLabel("Page note / highlight")
                Spacer(Modifier.height(8.dp))
                NoteField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    placeholder = "Save a note or paste a highlighted passage…"
                )
                Spacer(Modifier.height(10.dp))
                PillButton("Save note") {
                    vm.saveNote("page:$page", "Source book PDF p.$page", noteDraft)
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
                fontFamily = ElitFont, fontSize = 13.sp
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
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleButton("‹") { nav.popBackStack() }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    doc?.name ?: "PDF", color = C.Text, fontFamily = ElitFont,
                    fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1
                )
                Text(
                    "Page ${page + 1} of $pageCount",
                    color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
                )
            }
            CircleButton("−") { zoom = (zoom - 0.25f).coerceAtLeast(0.5f) }
            Spacer(Modifier.width(8.dp))
            CircleButton("+") { zoom = (zoom + 0.25f).coerceAtMost(3f) }
            Spacer(Modifier.width(8.dp))
            CircleButton(if (bookmarked) "★" else "☆", selected = bookmarked) {
                vm.toggleBookmark(
                    "pdfpage", "$uriString:$page",
                    "${doc?.name ?: "PDF"} · page ${page + 1}"
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        ThinProgress(if (pageCount == 0) 0f else (page + 1).toFloat() / pageCount.toFloat())
        Spacer(Modifier.height(12.dp))

        Box(Modifier.weight(1f)) {
            when {
                error != null -> EmptyState("Cannot open PDF", error!!)
                bitmap == null -> EmptyState("Rendering page…", "One moment.")
                else -> {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Image(
                            bitmap = bitmap!!.asImageBitmap(),
                            contentDescription = "PDF page ${page + 1}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.width((360 * zoom).dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        SectionLabel("Page note / highlight")
                        Spacer(Modifier.height(8.dp))
                        NoteField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            placeholder = "Save a note for this page…",
                            modifier = Modifier.width(360.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        PillButton("Save note") {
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
                fontFamily = ElitFont, fontSize = 13.sp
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            ScreenHeader("Search", "Topics, questions, cards & source book pages", onBack = { nav.popBackStack() })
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
        if (topicHits.isNotEmpty()) {
            item { SectionLabel("Topics") }
            items(topicHits) { topic -> TopicRow(vm, topic) { nav.navigate("topic/${topic.id}") } }
        }
        if (mcqHits.isNotEmpty()) {
            item { SectionLabel("Questions") }
            items(mcqHits) { mcq ->
                Panel(
                    Modifier.fillMaxWidth(),
                    onClick = { nav.navigate("quizSession/topic/${mcq.topicId}") }
                ) {
                    Column {
                        Text(
                            mcq.question, color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, lineHeight = 19.sp
                        )
                        Text(
                            "Answer: ${mcq.options[mcq.answer]} · PDF p.${mcq.page}",
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
                        )
                    }
                }
            }
        }
        if (cardHits.isNotEmpty()) {
            item { SectionLabel("Flashcards") }
            items(cardHits) { card ->
                Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("flashcards") }) {
                    Column {
                        Text(
                            card.front, color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            card.back, color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp
                        )
                    }
                }
            }
        }
        if (pageHits.isNotEmpty()) {
            item { SectionLabel("Source book pages") }
            items(pageHits) { p ->
                val idx = p.text.lowercase().indexOf(q)
                val snippet = if (idx >= 0) {
                    val start = (idx - 60).coerceAtLeast(0)
                    val end = (idx + 120).coerceAtMost(p.text.length)
                    "…" + p.text.substring(start, end).replace("\n", " ") + "…"
                } else p.text.take(160)
                Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("pageText/${p.page}") }) {
                    Column {
                        Text(
                            "PDF p.${p.page}", color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            snippet, color = C.Secondary, fontFamily = ElitFont,
                            fontSize = 12.sp, lineHeight = 17.sp
                        )
                    }
                }
            }
        }
        if (q.length >= 2 && topicHits.isEmpty() && mcqHits.isEmpty() &&
            cardHits.isEmpty() && pageHits.isEmpty()
        ) {
            item { EmptyState("No results", "Nothing in the source book matches \"$query\".") }
        }
        item { Spacer(Modifier.height(16.dp)) }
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            ScreenHeader("Bookmarks & Notes", "Saved on this device", onBack = { nav.popBackStack() })
        }
        item { SectionLabel("Bookmarks · ${bookmarks.size}") }
        if (bookmarks.isEmpty()) {
            item {
                EmptyState(
                    "No bookmarks yet",
                    "Tap ☆ on a topic, question, flashcard or page to save it here."
                )
            }
        }
        items(bookmarks) { b ->
            Panel(
                Modifier.fillMaxWidth(),
                onClick = {
                    when (b.type) {
                        "topic" -> nav.navigate("topic/${b.refId}")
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
                    Column(Modifier.weight(1f)) {
                        Text(
                            b.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, lineHeight = 19.sp
                        )
                        Text(
                            b.type.uppercase(), color = C.Tertiary, fontFamily = ElitFont,
                            fontSize = 10.sp, letterSpacing = 1.5.sp
                        )
                    }
                    CircleButton("✕") { vm.toggleBookmark(b.type, b.refId, b.title) }
                }
            }
        }
        item { SectionLabel("Your notes · ${notes.size}") }
        items(notes) { n ->
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            n.title, color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        CircleButton("✕") { vm.deleteNote(n.id) }
                    }
                    Text(
                        n.body, color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 19.sp
                    )
                }
            }
        }
        item {
            SectionLabel("New personal note")
            Spacer(Modifier.height(8.dp))
            NoteField(newNote, { newNote = it }, "Write a note…")
            Spacer(Modifier.height(10.dp))
            PillButton("Save note", primary = true) {
                if (newNote.isNotBlank()) {
                    vm.saveNote(
                        "personal:${System.currentTimeMillis()}",
                        "Personal note", newNote
                    )
                    newNote = ""
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            ScreenHeader("Statistics", "Your progress, stored locally", onBack = { nav.popBackStack() })
        }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Column {
                    Row(Modifier.fillMaxWidth()) {
                        StatCell("${attempts.size}", "Attempted", Modifier.weight(1f))
                        StatCell("$correct", "Correct", Modifier.weight(1f))
                        StatCell("${attempts.size - correct}", "Incorrect", Modifier.weight(1f))
                        StatCell("$accuracy%", "Accuracy", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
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
            item { SectionLabel("Topic-wise performance") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        topicStats.forEach { (topic, total, pct) ->
                            Column {
                                Row {
                                    Text(
                                        topic.title, color = C.Text, fontFamily = ElitFont,
                                        fontSize = 14.sp, modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "$pct% · $total", color = C.Secondary,
                                        fontFamily = ElitFont, fontSize = 12.sp
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                ThinProgress(pct / 100f)
                            }
                        }
                    }
                }
            }
            val weak = topicStats.filter { it.second >= 3 && it.third < 60 }
            if (weak.isNotEmpty()) {
                item { SectionLabel("Weak topics — revise these") }
                items(weak) { (topic, _, pct) ->
                    Panel(
                        Modifier.fillMaxWidth(),
                        onClick = { nav.navigate("quizSession/topic/${topic.id}") }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                topic.title, color = C.Text, fontFamily = ElitFont,
                                fontSize = 15.sp, modifier = Modifier.weight(1f)
                            )
                            Chip("$pct%")
                        }
                    }
                }
            }
        }
        if (sessions.isNotEmpty()) {
            item { SectionLabel("Practice history") }
            items(sessions.take(20)) { s ->
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.mode.replaceFirstChar { it.uppercase() } +
                                    if (s.topicId != "all") {
                                        " · " + (content.topic(s.topicId)?.title ?: s.topicId)
                                    } else "",
                                color = C.Text, fontFamily = ElitFont, fontSize = 14.sp
                            )
                            Text(
                                fmt.format(Date(s.ts)), color = C.Tertiary,
                                fontFamily = ElitFont, fontSize = 12.sp
                            )
                        }
                        Chip("${s.correct}/${s.total}")
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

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
            .background(C.Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(18.dp))
            ScreenHeader("Settings", "ELit — English Literature")
        }
        if (message != null) {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Text(message!!, color = C.Text, fontFamily = ElitFont, fontSize = 14.sp)
                }
            }
        }
        item {
            SectionLabel("Explanation language")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "বাংলা ব্যাখ্যা first", color = C.Text,
                        fontFamily = ElitFont, fontSize = 15.sp
                    )
                    Text(
                        "Show the Bangla explanation above English",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
                    )
                }
                Switch(
                    checked = prefs.banglaFirst,
                    onCheckedChange = { vm.setBanglaFirst(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = C.OnWhite,
                        checkedTrackColor = C.Text,
                        uncheckedThumbColor = C.Secondary,
                        uncheckedTrackColor = C.Panel2,
                        uncheckedBorderColor = C.Border
                    )
                )
            }
        }
        item {
            SectionLabel("Reading font size · ${(prefs.fontScale * 100).toInt()}%")
            Spacer(Modifier.height(4.dp))
            Slider(
                value = prefs.fontScale,
                onValueChange = { vm.setFontScale(it) },
                valueRange = 0.85f..1.35f,
                colors = SliderDefaults.colors(
                    thumbColor = C.Text,
                    activeTrackColor = C.Text,
                    inactiveTrackColor = C.Track
                )
            )
            Text(
                "নমুনা: Romantic যুগে কল্পনা ও প্রকৃতির প্রতি ভালোবাসা সাহিত্যের কেন্দ্রে ছিল।",
                color = C.Secondary, fontFamily = ElitFont,
                fontSize = 15.sp * prefs.fontScale,
                lineHeight = 23.sp * prefs.fontScale
            )
        }
        item {
            SectionLabel("PDF management")
            Spacer(Modifier.height(8.dp))
            Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("reader") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "PDF Library", color = C.Text, fontFamily = ElitFont,
                            fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Source book + ${pdfDocs.size} imported PDF(s)",
                            color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
                        )
                    }
                    Text("›", color = C.Tertiary, fontFamily = ElitFont, fontSize = 20.sp)
                }
            }
        }
        item {
            SectionLabel("Backup")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PillButton("Export backup", Modifier.weight(1f)) {
                    exporter.launch("elit-backup.json")
                }
                PillButton("Import backup", Modifier.weight(1f)) {
                    importer.launch(arrayOf("application/json"))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Bookmarks, notes, attempts and history as JSON. No account, no cloud.",
                color = C.Tertiary, fontFamily = ElitFont, fontSize = 12.sp
            )
        }
        item {
            SectionLabel("Progress")
            Spacer(Modifier.height(8.dp))
            if (!confirmClear) {
                PillButton("Clear practice progress") { confirmClear = true }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillButton("Yes, clear it", primary = true) {
                        vm.clearProgress()
                        confirmClear = false
                        message = "Practice progress cleared."
                    }
                    PillButton("Keep it") { confirmClear = false }
                }
            }
        }
        item {
            SectionLabel("Developer")
            Spacer(Modifier.height(8.dp))
            Panel(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Mehedi", color = C.Text, fontFamily = ElitFont,
                        fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Developer of ELit — English Literature",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillButton("GitHub · mehedieh") {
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
                        PillButton("Repository · elit") {
                            try {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/mehedieh/elit")
                                    )
                                )
                            } catch (e: Exception) {
                                message = "Could not open the browser."
                            }
                        }
                    }
                }
            }
        }
        item {
            SectionLabel("About & verification")
            Spacer(Modifier.height(8.dp))
            Panel(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        content.note, color = C.Secondary, fontFamily = ElitFont,
                        fontSize = 13.sp, lineHeight = 19.sp
                    )
                    Text(
                        "Statuses: Verified from PDF · Internally consistent · Possible OCR error · " +
                            "Conflicting information · Requires external verification · " +
                            "Not enough source information. Nothing is marked externally verified " +
                            "unless it was actually checked.",
                        color = C.Tertiary, fontFamily = ElitFont,
                        fontSize = 12.sp, lineHeight = 17.sp
                    )
                    Text(
                        "${content.topics.size} topics · ${content.mcqs.size} MCQs · " +
                            "${content.flashcards.size} flashcards · ${content.timeline.size} timeline entries · " +
                            "${content.facts.size} facts · ${content.pages.size} searchable pages",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 12.sp
                    )
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
