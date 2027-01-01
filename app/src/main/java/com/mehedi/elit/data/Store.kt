package com.mehedi.elit.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "elit_prefs")

data class Prefs(
    val language: String = "bilingual", // bilingual | english | bangla
    val banglaFirst: Boolean = false,
    val fontScale: Float = 1.0f,
    val lastTopicId: String = "",
    val lastSourcePage: Int = 2,
    val examCount: Int = 20,
    val readerZoom: Float = 1.0f
)

class Store(private val context: Context) {

    private val dao = ElitDatabase.get(context).dao()

    val bookmarks: Flow<List<BookmarkEntity>> = dao.bookmarks()
    val notes: Flow<List<NoteEntity>> = dao.notes()
    val attempts: Flow<List<AttemptEntity>> = dao.attempts()
    val sessions: Flow<List<SessionEntity>> = dao.sessions()
    val pdfDocs: Flow<List<PdfDocEntity>> = dao.pdfDocs()
    val flashState: Flow<List<FlashStateEntity>> = dao.flashState()

    fun loadContent(): Content {
        return try {
            val json = context.assets.open("content.json").bufferedReader().use { it.readText() }
            var result = ContentParser.parse(json)
            // BCS parts (tolerant: a missing part keeps what loaded).
            try {
                val bcsJson = context.assets.open("bcs.json").bufferedReader().use { it.readText() }
                val (exams, subjects, firstQuestions) = ContentParser.parseBcs(bcsJson)
                val questions = ArrayList(firstQuestions)
                for (part in listOf("bcs2.json", "bcs3.json", "bcs4.json")) {
                    try {
                        val partJson = context.assets.open(part).bufferedReader().use { it.readText() }
                        questions.addAll(ContentParser.parseBcs(partJson).third)
                    } catch (e: Exception) { /* keep loaded parts */ }
                }
                result = result.copy(bcsExams = exams, bcsSubjects = subjects, bcsMcqs = questions)
            } catch (e: Exception) { /* literature content still usable */ }
            // Topic Guru parts: topic.json + topicq1..N + study1..N, each
            // tolerant so one missing part never blocks the rest.
            try {
                val topicJson = context.assets.open("topic.json").bufferedReader().use { it.readText() }
                val (defs, classification) = ContentParser.parseTopic(topicJson)
                result = result.copy(topicDefs = defs, classification = classification)
            } catch (e: Exception) { /* no topic defs */ }
            val topicQuestions = ArrayList<Mcq>()
            for (i in 1..12) {
                try {
                    val part = context.assets.open("topicq$i.json").bufferedReader().use { it.readText() }
                    topicQuestions.addAll(ContentParser.parseTopicQuestions(part))
                } catch (e: Exception) { break }
            }
            if (topicQuestions.isNotEmpty()) result = result.copy(topicMcqs = topicQuestions)
            val study = ArrayList<StudySection>()
            for (i in 1..12) {
                try {
                    val part = context.assets.open("study$i.json").bufferedReader().use { it.readText() }
                    study.addAll(ContentParser.parseStudySections(part))
                } catch (e: Exception) { break }
            }
            if (study.isNotEmpty()) result = result.copy(studySections = study)
            result
        } catch (e: Exception) {
            Content.EMPTY
        }
    }

    // ---- preferences (DataStore) ----

    val prefs: Flow<Prefs> = context.dataStore.data.map { p ->
        Prefs(
            language = p[KEY_LANGUAGE] ?: "bilingual",
            banglaFirst = p[KEY_BANGLA_FIRST] ?: false,
            fontScale = p[KEY_FONT_SCALE] ?: 1.0f,
            lastTopicId = p[KEY_LAST_TOPIC] ?: "",
            lastSourcePage = p[KEY_LAST_PAGE] ?: 2,
            examCount = p[KEY_EXAM_COUNT] ?: 20,
            readerZoom = p[KEY_READER_ZOOM] ?: 1.0f
        )
    }

    suspend fun setLanguage(v: String) = context.dataStore.edit { it[KEY_LANGUAGE] = v }
    suspend fun setBanglaFirst(v: Boolean) = context.dataStore.edit { it[KEY_BANGLA_FIRST] = v }
    suspend fun setFontScale(v: Float) = context.dataStore.edit { it[KEY_FONT_SCALE] = v }
    suspend fun setLastTopic(v: String) = context.dataStore.edit { it[KEY_LAST_TOPIC] = v }
    suspend fun setLastSourcePage(v: Int) = context.dataStore.edit { it[KEY_LAST_PAGE] = v }
    suspend fun setExamCount(v: Int) = context.dataStore.edit { it[KEY_EXAM_COUNT] = v }
    suspend fun setReaderZoom(v: Float) = context.dataStore.edit { it[KEY_READER_ZOOM] = v }

    // ---- user data ----

    suspend fun toggleBookmark(type: String, refId: String, title: String, exists: Boolean) {
        val id = "$type:$refId"
        if (exists) dao.deleteBookmark(id)
        else dao.insertBookmark(
            BookmarkEntity(id, type, refId, title, System.currentTimeMillis())
        )
    }

    suspend fun saveNote(refId: String, title: String, body: String) {
        if (body.isBlank()) dao.deleteNote(refId)
        else dao.insertNote(NoteEntity(refId, refId, title, body, System.currentTimeMillis()))
    }

    suspend fun deleteNote(id: String) = dao.deleteNote(id)

    suspend fun recordQuiz(mode: String, topicId: String, questions: List<Mcq>, selected: Map<String, Int>) {
        val now = System.currentTimeMillis()
        val rows = questions.mapNotNull { q ->
            val sel = selected[q.id] ?: return@mapNotNull null
            AttemptEntity(
                questionId = q.id,
                topicId = q.topicId,
                selected = sel,
                correct = sel == q.answer,
                mode = mode,
                ts = now
            )
        }
        if (rows.isNotEmpty()) dao.insertAttempts(rows)
        dao.insertSession(
            SessionEntity(
                mode = mode,
                topicId = topicId,
                total = questions.size,
                correct = QuizLogic.score(questions, selected),
                ts = now
            )
        )
    }

    suspend fun addPdfDoc(uri: String, name: String, pageCount: Int) {
        dao.insertPdfDoc(PdfDocEntity(uri, name, pageCount, 0, System.currentTimeMillis()))
    }

    suspend fun updatePdfPage(uri: String, page: Int) = dao.updatePdfPage(uri, page)
    suspend fun deletePdfDoc(uri: String) = dao.deletePdfDoc(uri)

    suspend fun setFlashKnown(cardId: String, known: Boolean) {
        dao.insertFlashState(FlashStateEntity(cardId, known, System.currentTimeMillis()))
    }

    suspend fun clearProgress() {
        dao.clearAttempts()
        dao.clearSessions()
    }

    // ---- backup export / import (JSON) ----

    fun backupJson(
        bookmarks: List<BookmarkEntity>,
        notes: List<NoteEntity>,
        attempts: List<AttemptEntity>,
        sessions: List<SessionEntity>
    ): String {
        val root = JSONObject()
        root.put("app", "ELit")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        val bArr = JSONArray()
        for (b in bookmarks) {
            bArr.put(
                JSONObject()
                    .put("id", b.id).put("type", b.type).put("refId", b.refId)
                    .put("title", b.title).put("createdAt", b.createdAt)
            )
        }
        root.put("bookmarks", bArr)
        val nArr = JSONArray()
        for (n in notes) {
            nArr.put(
                JSONObject()
                    .put("id", n.id).put("refId", n.refId).put("title", n.title)
                    .put("body", n.body).put("updatedAt", n.updatedAt)
            )
        }
        root.put("notes", nArr)
        val aArr = JSONArray()
        for (a in attempts) {
            aArr.put(
                JSONObject()
                    .put("questionId", a.questionId).put("topicId", a.topicId)
                    .put("selected", a.selected).put("correct", a.correct)
                    .put("mode", a.mode).put("ts", a.ts)
            )
        }
        root.put("attempts", aArr)
        val sArr = JSONArray()
        for (s in sessions) {
            sArr.put(
                JSONObject()
                    .put("mode", s.mode).put("topicId", s.topicId)
                    .put("total", s.total).put("correct", s.correct).put("ts", s.ts)
            )
        }
        root.put("sessions", sArr)
        return root.toString(2)
    }

    /** Returns a human-readable result message. */
    suspend fun restoreBackup(json: String): String {
        return try {
            val root = JSONObject(json)
            if (root.optString("app") != "ELit") return "Not an ELit backup file."
            var count = 0
            val bArr = root.optJSONArray("bookmarks")
            if (bArr != null) for (i in 0 until bArr.length()) {
                val o = bArr.optJSONObject(i) ?: continue
                dao.insertBookmark(
                    BookmarkEntity(
                        o.optString("id"), o.optString("type"), o.optString("refId"),
                        o.optString("title"), o.optLong("createdAt")
                    )
                )
                count++
            }
            val nArr = root.optJSONArray("notes")
            if (nArr != null) for (i in 0 until nArr.length()) {
                val o = nArr.optJSONObject(i) ?: continue
                dao.insertNote(
                    NoteEntity(
                        o.optString("id"), o.optString("refId"), o.optString("title"),
                        o.optString("body"), o.optLong("updatedAt")
                    )
                )
                count++
            }
            val aArr = root.optJSONArray("attempts")
            val rows = ArrayList<AttemptEntity>()
            if (aArr != null) for (i in 0 until aArr.length()) {
                val o = aArr.optJSONObject(i) ?: continue
                rows.add(
                    AttemptEntity(
                        questionId = o.optString("questionId"),
                        topicId = o.optString("topicId"),
                        selected = o.optInt("selected"),
                        correct = o.optBoolean("correct"),
                        mode = o.optString("mode"),
                        ts = o.optLong("ts")
                    )
                )
            }
            if (rows.isNotEmpty()) dao.insertAttempts(rows)
            count += rows.size
            val sArr = root.optJSONArray("sessions")
            if (sArr != null) for (i in 0 until sArr.length()) {
                val o = sArr.optJSONObject(i) ?: continue
                dao.insertSession(
                    SessionEntity(
                        mode = o.optString("mode"), topicId = o.optString("topicId"),
                        total = o.optInt("total"), correct = o.optInt("correct"),
                        ts = o.optLong("ts")
                    )
                )
                count++
            }
            "Restored $count records."
        } catch (e: Exception) {
            "Could not read that backup file."
        }
    }

    companion object {
        private val KEY_LANGUAGE = stringPreferencesKey("language")
        private val KEY_BANGLA_FIRST = booleanPreferencesKey("bangla_first")
        private val KEY_FONT_SCALE = floatPreferencesKey("font_scale")
        private val KEY_LAST_TOPIC = stringPreferencesKey("last_topic")
        private val KEY_LAST_PAGE = intPreferencesKey("last_source_page")
        private val KEY_EXAM_COUNT = intPreferencesKey("exam_count")
        private val KEY_READER_ZOOM = floatPreferencesKey("reader_zoom")
    }
}
