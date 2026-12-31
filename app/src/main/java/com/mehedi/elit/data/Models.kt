package com.mehedi.elit.data

import org.json.JSONArray
import org.json.JSONObject

data class AuthorInfo(val name: String, val works: List<String>, val note: String)

data class Topic(
    val id: String,
    val title: String,
    val period: String,
    val category: String,
    val intro: String,
    val english: String,
    val bangla: String,
    val facts: List<String>,
    val authors: List<AuthorInfo>,
    val examNotes: List<String>,
    val confused: List<String>,
    val terms: List<String>,
    val pageStart: Int,
    val pageEnd: Int,
    val verification: String
)

data class Mcq(
    val id: String,
    val topicId: String,
    val question: String,
    val options: List<String>,
    val answer: Int,
    val explanation: String,
    val page: Int,
    val difficulty: String,
    val source: String
) {
    fun isCorrect(selected: Int): Boolean = selected == answer
}

data class Flashcard(
    val id: String,
    val front: String,
    val back: String,
    val category: String,
    val page: Int
)

data class TimelineEntry(val year: String, val title: String, val detail: String, val page: Int)

data class FactItem(val text: String, val page: Int, val verification: String)

data class PageText(val page: Int, val text: String)

data class Content(
    val title: String,
    val author: String,
    val source: String,
    val sourcePdfPages: Int,
    val note: String,
    val topics: List<Topic>,
    val mcqs: List<Mcq>,
    val flashcards: List<Flashcard>,
    val timeline: List<TimelineEntry>,
    val facts: List<FactItem>,
    val pages: List<PageText>
) {
    fun topic(id: String): Topic? = topics.firstOrNull { it.id == id }
    fun mcqsForTopic(id: String): List<Mcq> = mcqs.filter { it.topicId == id }
    fun pageText(page: Int): PageText? = pages.firstOrNull { it.page == page }

    companion object {
        val EMPTY = Content(
            title = "ELit — English Literature",
            author = "",
            source = "",
            sourcePdfPages = 0,
            note = "",
            topics = emptyList(),
            mcqs = emptyList(),
            flashcards = emptyList(),
            timeline = emptyList(),
            facts = emptyList(),
            pages = emptyList()
        )
    }
}

/** Parses the bundled assets/content.json. Tolerant of missing fields. */
object ContentParser {

    fun parse(json: String): Content {
        val root = JSONObject(json)
        val meta = root.optJSONObject("meta") ?: JSONObject()
        return Content(
            title = meta.optString("title", "ELit — English Literature"),
            author = meta.optString("author"),
            source = meta.optString("source"),
            sourcePdfPages = meta.optInt("sourcePdfPages", 250),
            note = meta.optString("note"),
            topics = parseTopics(root.optJSONArray("topics")),
            mcqs = parseMcqs(root.optJSONArray("mcqs")),
            flashcards = parseFlashcards(root.optJSONArray("flashcards")),
            timeline = parseTimeline(root.optJSONArray("timeline")),
            facts = parseFacts(root.optJSONArray("facts")),
            pages = parsePages(root.optJSONArray("pages"))
        )
    }

    private fun strings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) out.add(arr.optString(i))
        return out
    }

    private fun parseTopics(arr: JSONArray?): List<Topic> {
        if (arr == null) return emptyList()
        val out = ArrayList<Topic>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val authors = ArrayList<AuthorInfo>()
            val aArr = o.optJSONArray("authors")
            if (aArr != null) {
                for (j in 0 until aArr.length()) {
                    val a = aArr.optJSONObject(j) ?: continue
                    authors.add(
                        AuthorInfo(
                            name = a.optString("name"),
                            works = strings(a.optJSONArray("works")),
                            note = a.optString("note")
                        )
                    )
                }
            }
            out.add(
                Topic(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    period = o.optString("period"),
                    category = o.optString("category"),
                    intro = o.optString("intro"),
                    english = o.optString("english"),
                    bangla = o.optString("bangla"),
                    facts = strings(o.optJSONArray("facts")),
                    authors = authors,
                    examNotes = strings(o.optJSONArray("examNotes")),
                    confused = strings(o.optJSONArray("confused")),
                    terms = strings(o.optJSONArray("terms")),
                    pageStart = o.optInt("pageStart"),
                    pageEnd = o.optInt("pageEnd"),
                    verification = o.optString("verification", "Verified from PDF")
                )
            )
        }
        return out
    }

    private fun parseMcqs(arr: JSONArray?): List<Mcq> {
        if (arr == null) return emptyList()
        val out = ArrayList<Mcq>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val options = strings(o.optJSONArray("options"))
            if (options.size != 4) continue
            val answer = o.optInt("answer", -1)
            if (answer !in 0..3) continue
            out.add(
                Mcq(
                    id = o.optString("id"),
                    topicId = o.optString("topicId"),
                    question = o.optString("question"),
                    options = options,
                    answer = answer,
                    explanation = o.optString("explanation"),
                    page = o.optInt("page"),
                    difficulty = o.optString("difficulty", "Medium"),
                    source = o.optString("source")
                )
            )
        }
        return out
    }

    private fun parseFlashcards(arr: JSONArray?): List<Flashcard> {
        if (arr == null) return emptyList()
        val out = ArrayList<Flashcard>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                Flashcard(
                    id = o.optString("id"),
                    front = o.optString("front"),
                    back = o.optString("back"),
                    category = o.optString("category"),
                    page = o.optInt("page")
                )
            )
        }
        return out
    }

    private fun parseTimeline(arr: JSONArray?): List<TimelineEntry> {
        if (arr == null) return emptyList()
        val out = ArrayList<TimelineEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                TimelineEntry(
                    year = o.optString("year"),
                    title = o.optString("title"),
                    detail = o.optString("detail"),
                    page = o.optInt("page")
                )
            )
        }
        return out
    }

    private fun parseFacts(arr: JSONArray?): List<FactItem> {
        if (arr == null) return emptyList()
        val out = ArrayList<FactItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                FactItem(
                    text = o.optString("text"),
                    page = o.optInt("page"),
                    verification = o.optString("verification", "Verified from PDF")
                )
            )
        }
        return out
    }

    private fun parsePages(arr: JSONArray?): List<PageText> {
        if (arr == null) return emptyList()
        val out = ArrayList<PageText>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(PageText(page = o.optInt("page"), text = o.optString("text")))
        }
        return out
    }
}

/** Pure quiz helpers, unit-tested. */
object QuizLogic {

    fun score(questions: List<Mcq>, selected: Map<String, Int>): Int =
        questions.count { q -> selected[q.id] == q.answer }

    fun accuracyPercent(correct: Int, total: Int): Int =
        if (total <= 0) 0 else (correct * 100) / total

    fun wrongQuestions(questions: List<Mcq>, selected: Map<String, Int>): List<Mcq> =
        questions.filter { q -> selected[q.id] != q.answer }

    /** Deterministic daily set: same questions for everyone on the same day. */
    fun dailyQuestions(all: List<Mcq>, epochDay: Long, count: Int): List<Mcq> {
        if (all.isEmpty()) return emptyList()
        val shuffled = all.shuffled(kotlin.random.Random(epochDay))
        return shuffled.take(count.coerceAtMost(shuffled.size))
    }
}
