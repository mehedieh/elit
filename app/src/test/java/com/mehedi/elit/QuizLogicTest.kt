package com.mehedi.elit

import com.mehedi.elit.data.ContentParser
import com.mehedi.elit.data.Mcq
import com.mehedi.elit.data.QuizLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizLogicTest {

    private fun q(id: String, answer: Int) = Mcq(
        id = id,
        topicId = "romantic",
        question = "Question $id?",
        options = listOf("a", "b", "c", "d"),
        answer = answer,
        explanation = "Because.",
        page = 103,
        difficulty = "Easy",
        source = "Previous Questions (PDF p.103)"
    )

    @Test
    fun scoreCountsOnlyCorrectSelections() {
        val questions = listOf(q("q1", 0), q("q2", 2), q("q3", 1))
        val selected = mapOf("q1" to 0, "q2" to 1, "q3" to 1)
        assertEquals(2, QuizLogic.score(questions, selected))
    }

    @Test
    fun unansweredQuestionsScoreZero() {
        val questions = listOf(q("q1", 0), q("q2", 2))
        assertEquals(0, QuizLogic.score(questions, emptyMap()))
        assertEquals(2, QuizLogic.wrongQuestions(questions, emptyMap()).size)
    }

    @Test
    fun accuracyPercentHandlesZeroTotal() {
        assertEquals(0, QuizLogic.accuracyPercent(0, 0))
        assertEquals(75, QuizLogic.accuracyPercent(3, 4))
        assertEquals(100, QuizLogic.accuracyPercent(4, 4))
    }

    @Test
    fun dailyQuestionsAreDeterministicPerDay() {
        val all = (1..100).map { q("q$it", it % 4) }
        val first = QuizLogic.dailyQuestions(all, epochDay = 20_000L, count = 20)
        val again = QuizLogic.dailyQuestions(all, epochDay = 20_000L, count = 20)
        val nextDay = QuizLogic.dailyQuestions(all, epochDay = 20_001L, count = 20)
        assertEquals(20, first.size)
        assertEquals(first.map { it.id }, again.map { it.id })
        assertTrue(first.map { it.id } != nextDay.map { it.id })
    }

    @Test
    fun contentParserReadsBundledSchema() {
        val json = """
            {
              "meta": {"title": "ELit", "author": "A", "sourcePdfPages": 250},
              "topics": [{
                "id": "romantic", "title": "Romantic", "period": "1798-1832",
                "category": "Periods", "intro": "i", "english": "e", "bangla": "ব",
                "facts": ["f"], "authors": [{"name": "Wordsworth", "works": ["Prelude"], "note": "n"}],
                "examNotes": [], "confused": [], "terms": ["lyric"],
                "pageStart": 90, "pageEnd": 102, "status": "Ready to learn"
              }],
              "mcqs": [{
                "id": "q1", "topicId": "romantic", "question": "Who?",
                "options": ["a", "b", "c", "d"], "answer": 2,
                "explanation": "x", "page": 103, "difficulty": "Easy", "source": "s"
              }, {
                "id": "bad", "topicId": "romantic", "question": "Broken?",
                "options": ["a", "b"], "answer": 0,
                "explanation": "x", "page": 1, "difficulty": "Easy", "source": "s"
              }],
              "flashcards": [{"id": "f1", "front": "F", "back": "B", "category": "C", "page": 10}],
              "timeline": [{"year": "1798", "title": "T", "detail": "D", "page": 90}],
              "facts": [{"text": "Fact", "page": 190, "status": "Ready to learn"}],
              "pages": [{"page": 2, "text": "hello"}]
            }
        """.trimIndent()
        val content = ContentParser.parse(json)
        assertEquals(1, content.topics.size)
        assertEquals("Wordsworth", content.topics[0].authors[0].name)
        // The malformed MCQ (2 options) is dropped, never shown.
        assertEquals(1, content.mcqs.size)
        assertEquals(2, content.mcqs[0].answer)
        assertEquals(1, content.flashcards.size)
        assertEquals(1, content.timeline.size)
        assertEquals(1, content.facts.size)
        assertEquals("hello", content.pageText(2)?.text)
        // No top-level authors/quotes/epithets yet: tolerant, directory derived.
        assertTrue(content.authors.isEmpty())
        assertTrue(content.quotes.isEmpty())
        assertTrue(content.epithets.isEmpty())
        assertEquals(null, content.mcqs[0].authorId)
        assertEquals(listOf("Wordsworth"), content.directoryAuthors().map { it.name })
        assertEquals("wordsworth", content.directoryAuthors()[0].id)
    }

    @Test
    fun contentParserReadsAuthorDirectoryAndReferenceExtras() {
        val json = """
            {
              "meta": {"title": "ELit"},
              "topics": [],
              "authors": [{
                "id": "william-shakespeare", "name": "William Shakespeare",
                "dates": "1564-1616", "period": "Elizabethan",
                "nationality": "English",
                "works": [{"title": "Hamlet", "year": 1603},
                          {"title": "Macbeth", "year": "c. 1606"}, "Othello"],
                "facts": ["Wrote 37 plays"],
                "explanationEn": "Friendly English.",
                "explanationBn": "বাংলা।",
                "topicId": "shakespeare"
              }, {"name": "John Milton", "topicId": null}],
              "quotes": [{"text": "To be, or not to be", "author": "William Shakespeare",
                          "authorId": "william-shakespeare", "work": "Hamlet"}],
              "epithets": [{"epithet": "Father of English Poetry",
                            "person": "Geoffrey Chaucer", "authorId": "geoffrey-chaucer"}],
              "mcqs": [{
                "id": "q1", "topicId": "shakespeare", "authorId": "william-shakespeare",
                "question": "Who wrote Hamlet?", "options": ["a", "b", "c", "d"],
                "answer": 0, "explanation": "x", "page": 60,
                "difficulty": "Easy", "source": "s"
              }]
            }
        """.trimIndent()
        val content = ContentParser.parse(json)
        assertEquals(2, content.authors.size)
        val shakespeare = content.author("william-shakespeare")
        assertEquals("1564-1616", shakespeare?.dates)
        assertEquals("1603", shakespeare?.works?.get(0)?.year)
        assertEquals("c. 1606", shakespeare?.works?.get(1)?.year)
        assertEquals("Othello", shakespeare?.works?.get(2)?.title)
        assertEquals("shakespeare", shakespeare?.topicId)
        // Missing id slugified, JSON-null topicId stays null.
        assertEquals("john-milton", content.authors[1].id)
        assertEquals(null, content.authors[1].topicId)
        assertEquals(1, content.mcqsForAuthor("william-shakespeare").size)
        assertEquals("Hamlet", content.quotes[0].work)
        assertEquals("Geoffrey Chaucer", content.epithets[0].person)
    }
}
