package com.mehedi.elit.data

import org.json.JSONArray
import org.json.JSONObject

data class AuthorInfo(val name: String, val works: List<String>, val note: String)

/** One major work in the author directory. Year may be "" when unknown. */
data class AuthorWork(val title: String, val year: String)

/**
 * Full author-directory entry (top-level "authors" array in content.json).
 * Schema: {id,name,dates,period,nationality,works:[{title,year}],
 * facts:[str],explanationEn,explanationBn,topicId}. All fields tolerant:
 * the array may be absent entirely until content integration lands.
 */
data class Author(
    val id: String,
    val name: String,
    val dates: String,
    val period: String,
    val nationality: String,
    val works: List<AuthorWork>,
    val facts: List<String>,
    val explanationEn: String,
    val explanationBn: String,
    val topicId: String?
)

/** Optional reference extras; parsed tolerantly, absent = empty. */
data class QuoteItem(
    val text: String,
    val author: String,
    val authorId: String?,
    val work: String
)

data class EpithetItem(
    val epithet: String,
    val person: String,
    val authorId: String?,
    val detail: String
)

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
    val status: String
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
    val source: String,
    /** Directory author this question is about, when linked. Null = unlinked. */
    val authorId: String? = null,
    /** Extra topics this question also practises (overview topics). */
    val topicIds: List<String> = emptyList(),
    /** Govt exams this question is tagged for, e.g. "bcs", "bb-ad". */
    val exams: List<String> = emptyList(),
    /** Frequency tier: "Repeated ★", "Important" or "High-yield". */
    val tier: String = "",
    val explanationBn: String = "",
    /** Topic Guru subtopic (new questions; existing via classification). */
    val subtopic: String = ""
) {
    fun isCorrect(selected: Int): Boolean = selected == answer
}

/** One govt-job exam set in the Govt Job Practice section. */
data class GovtExam(
    val id: String,
    val title: String,
    val shortName: String,
    val pattern: String,
    val focus: List<String>,
    val tip: String
)

/** One BCS preliminary exam (35th-51st) in the BCS Preparation section. */
data class BcsExam(
    val number: Int,
    val title: String,
    val date: String,
    val type: String, // General / Special
    val totalQuestions: Int,
    val minutes: Int,
    val note: String
)

data class BcsReading(val heading: String, val body: String, val bodyBn: String)

/** One BCS subject with detailed reading material. */
data class BcsSubject(
    val id: String,
    val title: String,
    val banglaTitle: String,
    val marks: Int,
    val focus: List<String>,
    val reading: List<BcsReading>
)

data class Flashcard(
    val id: String,
    val front: String,
    val back: String,
    val category: String,
    val page: Int
)

data class TimelineEntry(val year: String, val title: String, val detail: String, val page: Int)

data class FactItem(val text: String, val page: Int, val status: String)

data class PageText(val page: Int, val text: String)

/** One Topic Guru subtopic with real question counts. */
data class SubtopicDef(
    val name: String, val count: Int, val newCount: Int, val existingCount: Int
)

/** One of the 12 Topic Guru subjects. Counts cover existing + new questions. */
data class TopicDef(
    val id: String, val title: String, val titleBn: String,
    val questionCount: Int, val newCount: Int, val existingCount: Int,
    val studyCount: Int, val subtopics: List<SubtopicDef>
)

/** Classification of an existing question into a Topic Guru topic/subtopic. */
data class TopicClass(val topicId: String, val subtopic: String)

/** One study/reading section (vocabulary, constitution, high-yield maps...). */
data class StudySection(
    val id: String, val title: String, val titleBn: String,
    val subject: String, val topicId: String, val group: String,
    val body: String, val bodyBn: String
)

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
    val pages: List<PageText>,
    val authors: List<Author> = emptyList(),
    val quotes: List<QuoteItem> = emptyList(),
    val epithets: List<EpithetItem> = emptyList(),
    val govtExams: List<GovtExam> = emptyList(),
    val bcsExams: List<BcsExam> = emptyList(),
    val bcsSubjects: List<BcsSubject> = emptyList(),
    val bcsMcqs: List<Mcq> = emptyList(),
    val topicMcqs: List<Mcq> = emptyList(),
    val studySections: List<StudySection> = emptyList(),
    val topicDefs: List<TopicDef> = emptyList(),
    val classification: Map<String, TopicClass> = emptyMap()
) {
    /** Every question in the app exactly once (existing + Topic Guru new). */
    val allMcqs: List<Mcq> by lazy { mcqs + bcsMcqs + topicMcqs }

    fun topicDef(id: String): TopicDef? = topicDefs.firstOrNull { it.id == id }

    /**
     * All questions for one Topic Guru subject: new topic questions plus
     * existing questions classified into it (subtopic filled from the
     * classification map). No double counting: each question sits in
     * exactly one topic.
     */
    fun topicPool(topicId: String): List<Mcq> =
        topicMcqs.filter { it.topicId == topicId } +
            (mcqs + bcsMcqs).mapNotNull { q ->
                val c = classification[q.id]
                if (c != null && c.topicId == topicId) q.copy(subtopic = c.subtopic) else null
            }

    fun subtopicPool(topicId: String, subtopic: String): List<Mcq> =
        topicPool(topicId).filter { it.subtopic == subtopic }

    /**
     * Job Solution pool for a job tag (bcs, bank, private-bank, primary,
     * ntrca, grade9-13, grade14-20, other, bb-ad, nsi-ad, petrobangla).
     * Revision pools keep Repeated/High-yield items (plus Supplement GK
     * for BCS revision).
     */
    fun jobPool(job: String, revision: Boolean = false): List<Mcq> {
        val base = when (job) {
            "bcs" -> topicMcqs.filter { "bcs" in it.exams } +
                mcqs.filter { "bcs" in it.exams } +
                bcsMcqs.filter { q -> q.exams.any { it.matches(Regex("bcs\\d+")) } }
            "bank" -> topicMcqs.filter { "bank" in it.exams } +
                mcqs.filter { "bank" in it.exams }
            "other" -> topicMcqs.filter { "other" in it.exams } +
                mcqs.filter { "other-govt" in it.exams }
            "bb-ad", "nsi-ad", "petrobangla" -> mcqs.filter { job in it.exams } +
                topicMcqs.filter { job in it.exams }
            else -> topicMcqs.filter { job in it.exams }
        }.distinctBy { it.id }
        if (!revision) return base
        val rev = base.filter {
            it.tier == "Repeated ★" || it.tier == "High-yield" ||
                (job == "bcs" && "supplement-gk" in it.exams)
        }
        // BCS revision also draws the Supplement GK bank.
        val withSupp = if (job == "bcs")
            (rev + bcsMcqs.filter { "supplement-gk" in it.exams }).distinctBy { it.id }
        else rev
        return withSupp.ifEmpty { base }
    }

    fun topic(id: String): Topic? = topics.firstOrNull { it.id == id }
    fun mcqsForTopic(id: String): List<Mcq> =
        mcqs.filter { it.topicId == id || id in it.topicIds }
    fun govtExam(id: String): GovtExam? = govtExams.firstOrNull { it.id == id }
    fun mcqsForExam(id: String): List<Mcq> = mcqs.filter { id in it.exams }
    fun bcsExam(number: Int): BcsExam? = bcsExams.firstOrNull { it.number == number }
    fun bcsSubject(id: String): BcsSubject? = bcsSubjects.firstOrNull { it.id == id }
    fun bcsQuestionsForExam(number: Int): List<Mcq> =
        bcsMcqs.filter { "bcs$number" in it.exams }
    fun bcsQuestionsForSubject(id: String): List<Mcq> =
        bcsMcqs.filter { it.topicId == id }
    fun pageText(page: Int): PageText? = pages.firstOrNull { it.page == page }
    fun author(id: String): Author? = directoryAuthors().firstOrNull { it.id == id }
    fun mcqsForAuthor(id: String): List<Mcq> = mcqs.filter { it.authorId == id }

    /**
     * The author directory to show. Uses the integrated "authors" array when
     * present; before that integration (or if it is empty) it derives a
     * directory from the per-topic author lists so the Authors tab is never
     * a dead end. Derived entries merge repeat names across topics and keep
     * first-appearance (roughly chronological) order.
     */
    fun directoryAuthors(): List<Author> {
        if (authors.isNotEmpty()) return authors
        val byKey = LinkedHashMap<String, Author>()
        for (topic in topics) {
            for (info in topic.authors) {
                val name = info.name.trim()
                if (name.isEmpty()) continue
                val key = name.lowercase()
                val existing = byKey[key]
                val works = info.works.map { AuthorWork(it, "") }
                byKey[key] = if (existing == null) {
                    Author(
                        id = slugify(name),
                        name = name,
                        dates = "",
                        period = topic.period,
                        nationality = "",
                        works = works,
                        facts = if (info.note.isBlank()) emptyList() else listOf(info.note),
                        explanationEn = "",
                        explanationBn = "",
                        topicId = topic.id
                    )
                } else {
                    existing.copy(
                        works = (existing.works + works).distinctBy { it.title.lowercase() },
                        facts = (existing.facts +
                            (if (info.note.isBlank()) emptyList() else listOf(info.note))).distinct()
                    )
                }
            }
        }
        return byKey.values.toList()
    }

    companion object {
        fun slugify(name: String): String =
            name.lowercase()
                .replace(Regex("[^a-z0-9]+"), "-")
                .trim('-')
                .ifEmpty { "author" }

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
            pages = parsePages(root.optJSONArray("pages")),
            authors = parseAuthors(root.optJSONArray("authors")),
            quotes = parseQuotes(root.optJSONArray("quotes")),
            epithets = parseEpithets(root.optJSONArray("epithets")),
            govtExams = parseGovtExams(root.optJSONArray("govtExams"))
        )
    }

    private fun strings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) out.add(arr.optString(i))
        return out
    }

    /** optString that treats JSON null / "null" / numbers gracefully. */
    private fun clean(o: JSONObject, key: String): String {
        if (!o.has(key) || o.isNull(key)) return ""
        val v = o.opt(key) ?: return ""
        val text = v.toString().trim()
        return if (text == "null") "" else text
    }

    private fun cleanOrNull(o: JSONObject, key: String): String? =
        clean(o, key).ifEmpty { null }

    private fun firstClean(o: JSONObject, vararg keys: String): String {
        for (k in keys) {
            val v = clean(o, k)
            if (v.isNotEmpty()) return v
        }
        return ""
    }

    private fun parseAuthors(arr: JSONArray?): List<Author> {
        if (arr == null) return emptyList()
        val out = ArrayList<Author>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = clean(o, "name")
            if (name.isEmpty()) continue
            val works = ArrayList<AuthorWork>()
            val wArr = o.optJSONArray("works")
            if (wArr != null) {
                for (j in 0 until wArr.length()) {
                    val w = wArr.optJSONObject(j)
                    if (w != null) {
                        val title = firstClean(w, "title", "name")
                        if (title.isNotEmpty()) {
                            // year may arrive as a number (1603) or text ("c. 1603")
                            works.add(AuthorWork(title, clean(w, "year")))
                        }
                    } else {
                        val title = wArr.optString(j).trim()
                        if (title.isNotEmpty() && title != "null") {
                            works.add(AuthorWork(title, ""))
                        }
                    }
                }
            }
            out.add(
                Author(
                    id = clean(o, "id").ifEmpty { Content.slugify(name) },
                    name = name,
                    dates = clean(o, "dates"),
                    period = clean(o, "period"),
                    nationality = clean(o, "nationality"),
                    works = works,
                    facts = strings(o.optJSONArray("facts")).filter { it.isNotBlank() },
                    explanationEn = firstClean(o, "explanationEn", "english", "explanation"),
                    explanationBn = firstClean(o, "explanationBn", "bangla"),
                    topicId = cleanOrNull(o, "topicId")
                )
            )
        }
        return out
    }

    private fun parseQuotes(arr: JSONArray?): List<QuoteItem> {
        if (arr == null) return emptyList()
        val out = ArrayList<QuoteItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val text = firstClean(o, "text", "quote", "quotation")
            if (text.isEmpty()) continue
            out.add(
                QuoteItem(
                    text = text,
                    author = firstClean(o, "author", "authorName", "name", "person"),
                    authorId = cleanOrNull(o, "authorId"),
                    work = firstClean(o, "work", "source", "title")
                )
            )
        }
        return out
    }

    private fun parseEpithets(arr: JSONArray?): List<EpithetItem> {
        if (arr == null) return emptyList()
        val out = ArrayList<EpithetItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val epithet = firstClean(o, "epithet", "title", "text")
            val person = firstClean(o, "person", "author", "authorName", "name")
            if (epithet.isEmpty() && person.isEmpty()) continue
            out.add(
                EpithetItem(
                    epithet = epithet,
                    person = person,
                    authorId = cleanOrNull(o, "authorId"),
                    detail = firstClean(o, "detail", "note", "explanation")
                )
            )
        }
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
                    status = o.optString("status", "Ready to learn")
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
                    source = o.optString("source"),
                    authorId = cleanOrNull(o, "authorId"),
                    topicIds = strings(o.optJSONArray("topicIds")),
                    exams = strings(o.optJSONArray("exams")),
                    tier = clean(o, "tier"),
                    explanationBn = clean(o, "explanationBn"),
                    subtopic = clean(o, "subtopic")
                )
            )
        }
        return out
    }

    private fun parseGovtExams(arr: JSONArray?): List<GovtExam> {
        if (arr == null) return emptyList()
        val out = ArrayList<GovtExam>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = clean(o, "id")
            if (id.isEmpty()) continue
            out.add(
                GovtExam(
                    id = id,
                    title = clean(o, "title"),
                    shortName = clean(o, "shortName"),
                    pattern = clean(o, "pattern"),
                    focus = strings(o.optJSONArray("focus")),
                    tip = clean(o, "tip")
                )
            )
        }
        return out
    }

    /** Parses assets/bcs.json into (exams, subjects, questions). Tolerant. */
    fun parseBcs(json: String): Triple<List<BcsExam>, List<BcsSubject>, List<Mcq>> {
        val root = JSONObject(json)
        val exams = ArrayList<BcsExam>()
        val eArr = root.optJSONArray("exams")
        if (eArr != null) for (i in 0 until eArr.length()) {
            val o = eArr.optJSONObject(i) ?: continue
            exams.add(BcsExam(
                number = o.optInt("number"), title = clean(o, "title"),
                date = clean(o, "date"), type = clean(o, "type"),
                totalQuestions = o.optInt("totalQuestions", 200),
                minutes = o.optInt("minutes", 120), note = clean(o, "note")
            ))
        }
        val subjects = ArrayList<BcsSubject>()
        val sArr = root.optJSONArray("subjects")
        if (sArr != null) for (i in 0 until sArr.length()) {
            val o = sArr.optJSONObject(i) ?: continue
            val reading = ArrayList<BcsReading>()
            val rArr = o.optJSONArray("reading")
            if (rArr != null) for (j in 0 until rArr.length()) {
                val r = rArr.optJSONObject(j) ?: continue
                reading.add(BcsReading(clean(r, "heading"), clean(r, "body"), clean(r, "bodyBn")))
            }
            subjects.add(BcsSubject(
                id = clean(o, "id"), title = clean(o, "title"),
                banglaTitle = clean(o, "banglaTitle"), marks = o.optInt("marks"),
                focus = strings(o.optJSONArray("focus")), reading = reading
            ))
        }
        return Triple(exams, subjects, parseMcqs(root.optJSONArray("questions")))
    }

    /** Parses assets/topic.json into (topicDefs, classification). Tolerant. */
    fun parseTopic(json: String): Pair<List<TopicDef>, Map<String, TopicClass>> {
        val root = JSONObject(json)
        val defs = ArrayList<TopicDef>()
        val dArr = root.optJSONArray("topicDefs")
        if (dArr != null) for (i in 0 until dArr.length()) {
            val o = dArr.optJSONObject(i) ?: continue
            val subs = ArrayList<SubtopicDef>()
            val sArr = o.optJSONArray("subtopics")
            if (sArr != null) for (j in 0 until sArr.length()) {
                val so = sArr.optJSONObject(j) ?: continue
                subs.add(SubtopicDef(clean(so, "name"), so.optInt("count"),
                    so.optInt("newCount"), so.optInt("existingCount")))
            }
            defs.add(TopicDef(
                id = clean(o, "id"), title = clean(o, "title"),
                titleBn = clean(o, "titleBn"),
                questionCount = o.optInt("questionCount"),
                newCount = o.optInt("newCount"),
                existingCount = o.optInt("existingCount"),
                studyCount = o.optInt("studyCount"), subtopics = subs
            ))
        }
        val classification = HashMap<String, TopicClass>()
        val cObj = root.optJSONObject("classification")
        if (cObj != null) {
            val keys = cObj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val arr = cObj.optJSONArray(id) ?: continue
                if (arr.length() >= 2) classification[id] =
                    TopicClass(arr.optString(0), arr.optString(1))
            }
        }
        return defs to classification
    }

    /** Parses a topicqN.json part ({"questions":[...]}). Tolerant. */
    fun parseTopicQuestions(json: String): List<Mcq> =
        parseMcqs(JSONObject(json).optJSONArray("questions"))

    /** Parses a studyN.json part ({"studySections":[...]}). Tolerant. */
    fun parseStudySections(json: String): List<StudySection> {
        val arr = JSONObject(json).optJSONArray("studySections") ?: return emptyList()
        val out = ArrayList<StudySection>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(StudySection(
                id = clean(o, "id"), title = clean(o, "title"),
                titleBn = clean(o, "titleBn"), subject = clean(o, "subject"),
                topicId = clean(o, "topicId"), group = clean(o, "group"),
                body = clean(o, "body"), bodyBn = clean(o, "bodyBn")
            ))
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
                    status = o.optString("status", "Ready to learn")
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
