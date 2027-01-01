package com.mehedi.elit.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mehedi.elit.data.AttemptEntity
import com.mehedi.elit.data.BookmarkEntity
import com.mehedi.elit.data.Content
import com.mehedi.elit.data.FlashStateEntity
import com.mehedi.elit.data.Mcq
import com.mehedi.elit.data.NoteEntity
import com.mehedi.elit.data.PdfDocEntity
import com.mehedi.elit.data.Prefs
import com.mehedi.elit.data.QuizLogic
import com.mehedi.elit.data.SessionEntity
import com.mehedi.elit.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppViewModel(app: Application) : AndroidViewModel(app) {

    val store = Store(app)

    private val _content = MutableStateFlow(Content.EMPTY)
    val content: StateFlow<Content> = _content.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    val prefs: StateFlow<Prefs> =
        store.prefs.stateIn(viewModelScope, SharingStarted.Eagerly, Prefs())

    val bookmarks: StateFlow<List<BookmarkEntity>> =
        store.bookmarks.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val notes: StateFlow<List<NoteEntity>> =
        store.notes.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val attempts: StateFlow<List<AttemptEntity>> =
        store.attempts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val sessions: StateFlow<List<SessionEntity>> =
        store.sessions.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val pdfDocs: StateFlow<List<PdfDocEntity>> =
        store.pdfDocs.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val flashState: StateFlow<List<FlashStateEntity>> =
        store.flashState.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            val c = withContext(Dispatchers.IO) { store.loadContent() }
            _content.value = c
            _loaded.value = true
        }
    }

    fun isBookmarked(type: String, refId: String): Boolean =
        bookmarks.value.any { it.id == "$type:$refId" }

    fun toggleBookmark(type: String, refId: String, title: String) {
        val exists = isBookmarked(type, refId)
        viewModelScope.launch { store.toggleBookmark(type, refId, title, exists) }
    }

    fun noteFor(refId: String): NoteEntity? = notes.value.firstOrNull { it.refId == refId }

    fun saveNote(refId: String, title: String, body: String) {
        viewModelScope.launch { store.saveNote(refId, title, body) }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch { store.deleteNote(id) }
    }

    fun recordQuiz(mode: String, topicId: String, questions: List<Mcq>, selected: Map<String, Int>) {
        viewModelScope.launch { store.recordQuiz(mode, topicId, questions, selected) }
    }

    /** Questions whose most recent attempt was wrong. */
    fun wrongQuestionIds(): Set<String> {
        val latest = HashMap<String, AttemptEntity>()
        for (a in attempts.value) {
            val prev = latest[a.questionId]
            if (prev == null || a.ts >= prev.ts) latest[a.questionId] = a
        }
        return latest.values.filter { !it.correct }.map { it.questionId }.toSet()
    }

    fun questionsFor(mode: String, topicId: String): List<Mcq> {
        val all = content.value.mcqs
        return when (mode) {
            "topic" -> all.filter { it.topicId == topicId || topicId in it.topicIds }.shuffled()
            // Govt Job Practice: second segment carries the exam id.
            // Practice = 20 with instant feedback; timed = 25, answers at end.
            "govt" -> all.filter { topicId in it.exams }.shuffled().take(20)
            "govtExam" -> all.filter { topicId in it.exams }.shuffled().take(25)
            // BCS Preparation: topicId carries exam number or subject id.
            "bcsFull" -> content.value.bcsQuestionsForExam(topicId.toIntOrNull() ?: 0)
            "bcsSubjectTest" -> content.value.bcsQuestionsForSubject(topicId).shuffled().take(30)
            "bcsSimilar" -> content.value.bcsQuestionsForSubject(topicId).shuffled().take(20)
            "bcsMixed" -> content.value.bcsMcqs.shuffled().take(50)
            // Supplement GK set: topicId = subject id or "all".
            "suppPractice" -> content.value.bcsMcqs.filter {
                "supplement-gk" in it.exams && (topicId == "all" || it.topicId == topicId)
            }.shuffled().take(20)
            "suppExam" -> content.value.bcsMcqs.filter {
                "supplement-gk" in it.exams && (topicId == "all" || it.topicId == topicId)
            }.shuffled().take(25)
            "suppAll" -> content.value.bcsMcqs.filter {
                "supplement-gk" in it.exams && (topicId == "all" || it.topicId == topicId)
            }
            // Author practice: route reuses quizSession/author/{authorId},
            // so the second segment carries the author id here.
            "author" -> all.filter { it.authorId == topicId }.shuffled()
            "exam" -> all.shuffled().take(prefs.value.examCount)
            "daily" -> QuizLogic.dailyQuestions(
                all,
                System.currentTimeMillis() / 86_400_000L,
                20
            )
            "revision", "wrong" -> {
                val wrong = wrongQuestionIds()
                content.value.allMcqs.filter { it.id in wrong }.shuffled()
            }
            // Topic Guru: topicId carries the 12-topic subject id.
            "topicAll" -> content.value.topicPool(topicId)
            "topicRandom20" -> content.value.topicPool(topicId).shuffled().take(20)
            // Subtopic: topicId = "<subjectId>__<subtopicIndex>".
            "subtopic" -> {
                val subjectId = topicId.substringBefore("__")
                val idx = topicId.substringAfter("__", "").toIntOrNull() ?: -1
                val sub = content.value.topicDef(subjectId)?.subtopics?.getOrNull(idx)?.name
                if (sub == null) emptyList()
                else content.value.subtopicPool(subjectId, sub).shuffled()
            }
            // Job Solution: topicId = job tag, "-revision" suffix = revision pool.
            "jobPractice20" -> content.value.jobPool(
                topicId.removeSuffix("-revision"), topicId.endsWith("-revision")
            ).shuffled().take(20)
            "jobExam25" -> content.value.jobPool(
                topicId.removeSuffix("-revision"), topicId.endsWith("-revision")
            ).shuffled().take(25)
            // Study practice by subject (topicId = subject id).
            "studyPractice" -> content.value.topicPool(topicId).shuffled().take(20)
            // Weekly model test: same 50 for everyone in the same week.
            "weeklyModel50" -> QuizLogic.dailyQuestions(
                content.value.allMcqs,
                System.currentTimeMillis() / (7L * 86_400_000L),
                50
            )
            // English Literature 10-part plan: topicId = section number or "all".
            "englitDaily" -> QuizLogic.dailyQuestions(
                content.value.topicPool("english-literature"),
                System.currentTimeMillis() / 86_400_000L, 25
            )
            "englitPractice", "englitExam" -> {
                val n = topicId.toIntOrNull()
                val pool = content.value.topicPool("english-literature")
                val sectionPool = if (n == null) pool else pool.filter {
                    it.subtopic.startsWith("EngLit $n ·")
                }
                sectionPool.shuffled().take(if (mode == "englitExam") 25 else 20)
            }
            "favourite" -> {
                val fav = bookmarks.value
                    .filter { it.type == "mcq" }.map { it.refId }.toSet()
                content.value.allMcqs.filter { it.id in fav }.shuffled()
            }
            else -> all.shuffled().take(20) // practice batch
        }
    }

    fun setLanguage(v: String) = viewModelScope.launch { store.setLanguage(v) }
    fun setBanglaFirst(v: Boolean) = viewModelScope.launch { store.setBanglaFirst(v) }
    fun setFontScale(v: Float) = viewModelScope.launch { store.setFontScale(v) }
    fun setLastTopic(v: String) = viewModelScope.launch { store.setLastTopic(v) }
    fun setLastSourcePage(v: Int) = viewModelScope.launch { store.setLastSourcePage(v) }
    fun setExamCount(v: Int) = viewModelScope.launch { store.setExamCount(v) }
    fun setReaderZoom(v: Float) = viewModelScope.launch { store.setReaderZoom(v) }

    fun addPdfDoc(uri: String, name: String, pageCount: Int) {
        viewModelScope.launch { store.addPdfDoc(uri, name, pageCount) }
    }

    fun updatePdfPage(uri: String, page: Int) {
        viewModelScope.launch { store.updatePdfPage(uri, page) }
    }

    fun deletePdfDoc(uri: String) {
        viewModelScope.launch { store.deletePdfDoc(uri) }
    }

    fun setFlashKnown(cardId: String, known: Boolean) {
        viewModelScope.launch { store.setFlashKnown(cardId, known) }
    }

    fun clearProgress() {
        viewModelScope.launch { store.clearProgress() }
    }

    fun backupJson(): String =
        store.backupJson(bookmarks.value, notes.value, attempts.value, sessions.value)

    fun restoreBackup(json: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val msg = store.restoreBackup(json)
            onResult(msg)
        }
    }
}
