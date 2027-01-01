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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

/** One of the 10 English Literature BCS-plan sections. */
data class EngLitSection(
    val number: Int,
    val title: String,
    val titleBn: String,
    val subtopic: String,
    val focus: String,
    val authors: List<String>
)

val ENGLIT_SECTIONS = listOf(
    EngLitSection(1, "Literary Periods", "ইংরেজি সাহিত্যের যুগবিভাগ",
        "EngLit 1 · Literary Periods",
        "450–present · dates, features, Golden/Elizabethan, Restoration, Augustan",
        listOf("Geoffrey Chaucer", "William Shakespeare", "John Milton", "William Wordsworth")),
    EngLitSection(2, "Renaissance & Elizabethan", "রেনেসাঁ ও এলিজাবেথীয় যুগ",
        "EngLit 2 · Renaissance & Elizabethan",
        "Shakespeare's plays, characters, dialogues · Marlowe, Bacon, Spenser, Kyd, Jonson",
        listOf("William Shakespeare", "Christopher Marlowe", "Francis Bacon", "Edmund Spenser", "Thomas Kyd", "Ben Jonson")),
    EngLitSection(3, "Metaphysical & Neoclassical", "মেটাফিজিক্যাল ও নিওক্লাসিক্যাল",
        "EngLit 3 · Metaphysical & Neoclassical",
        "Donne, Milton, Dryden, Pope, Swift, Defoe, Fielding, Johnson",
        listOf("John Donne", "John Milton", "John Dryden", "Alexander Pope", "Jonathan Swift", "Daniel Defoe", "Henry Fielding", "Samuel Johnson")),
    EngLitSection(4, "Romantic Period", "রোমান্টিক যুগ",
        "EngLit 4 · Romantic Period",
        "Five great Romantic poets · Lyrical Ballads, Lake Poets, French Revolution",
        listOf("William Wordsworth", "S. T. Coleridge", "Lord Byron", "P. B. Shelley", "John Keats", "Walter Scott", "Jane Austen", "Mary Shelley")),
    EngLitSection(5, "Victorian Period", "ভিক্টোরীয় যুগ",
        "EngLit 5 · Victorian Period",
        "Tennyson, Browning, Arnold · Dickens, Hardy, Brontë, Eliot, Wilde",
        listOf("Alfred Lord Tennyson", "Robert Browning", "Matthew Arnold", "Charles Dickens", "Thomas Hardy", "Charlotte Brontë", "Emily Brontë", "George Eliot", "Oscar Wilde")),
    EngLitSection(6, "Modern & Postmodern", "আধুনিক ও উত্তর-আধুনিক যুগ",
        "EngLit 6 · Modern & Postmodern",
        "Eliot, Yeats, Joyce, Lawrence, Shaw, Woolf, Orwell, Beckett, Conrad",
        listOf("T. S. Eliot", "W. B. Yeats", "James Joyce", "D. H. Lawrence", "G. B. Shaw", "Virginia Woolf", "George Orwell", "Samuel Beckett", "Joseph Conrad")),
    EngLitSection(7, "Literary Terms", "সাহিত্যিক পরিভাষা",
        "EngLit 7 · Literary Terms",
        "Simile to soliloquy · definition + example for every term",
        emptyList()),
    EngLitSection(8, "Literary Titles", "বিখ্যাত সাহিত্যিক উপাধি",
        "EngLit 8 · Literary Titles",
        "Bard of Avon, Father of English Poetry, Poet of Nature, Lake Poets…",
        listOf("William Shakespeare", "Geoffrey Chaucer", "Francis Bacon", "William Wordsworth", "John Keats", "P. B. Shelley", "John Donne", "Jonathan Swift", "John Milton", "Robert Burns")),
    EngLitSection(9, "Previous BCS Questions", "বিগত বিসিএসের প্রশ্ন",
        "EngLit 9 · Previous BCS Questions",
        "Previous-question patterns · author–work, character, period, quote, terms",
        listOf("D. H. Lawrence", "S. T. Coleridge", "G. B. Shaw", "Thomas Kyd", "John Dryden", "Alfred Lord Tennyson")),
    EngLitSection(10, "Strategy & Daily Revision", "কৌশল ও দৈনিক রিভিশন",
        "EngLit 10 · Strategy & Daily Revision",
        "30–40 authors · 5 facts each · daily 20–30 MCQ · wrong-answer notebook",
        listOf("William Wordsworth"))
)

/** Curated author card: the 5 facts to learn for every important author. */
data class EngLitAuthor(
    val name: String, val period: String, val title: String,
    val works: String, val genre: String, val characters: String
)

val ENGLIT_AUTHORS = listOf(
    EngLitAuthor("Geoffrey Chaucer", "Middle English · 1066–1500", "Father of English Poetry",
        "The Canterbury Tales, Troilus and Criseyde", "Poetry / frame narrative",
        "The Wife of Bath, the Knight, the Pardoner"),
    EngLitAuthor("William Shakespeare", "Renaissance / Elizabethan", "Bard of Avon",
        "Hamlet, Macbeth, Othello, King Lear, The Tempest, Romeo and Juliet, Julius Caesar",
        "Tragedy, comedy, history, sonnet",
        "Hamlet, Macbeth & Lady Macbeth, Othello & Iago, Lear, Prospero, Shylock"),
    EngLitAuthor("Christopher Marlowe", "Elizabethan", "University Wit · blank-verse pioneer",
        "Doctor Faustus, Tamburlaine, The Jew of Malta", "Tragedy",
        "Faustus, Tamburlaine, Barabas"),
    EngLitAuthor("Francis Bacon", "Renaissance", "Father of English Essay",
        "Essays, Of Studies, Of Truth", "Essay / prose", "—"),
    EngLitAuthor("Edmund Spenser", "Elizabethan", "Poet's poet",
        "The Faerie Queene", "Epic allegory", "Una, the Redcrosse Knight"),
    EngLitAuthor("Thomas Kyd", "Elizabethan", "Revenge-tragedy pioneer",
        "The Spanish Tragedy", "Revenge tragedy", "Hieronimo"),
    EngLitAuthor("Ben Jonson", "Jacobean", "Comedy of humours",
        "Volpone, The Alchemist", "Comedy", "Volpone, Mosca"),
    EngLitAuthor("John Donne", "Metaphysical", "Metaphysical Poet",
        "The Good-Morrow, The Sun Rising, A Valediction: Forbidding Mourning",
        "Metaphysical poetry", "—"),
    EngLitAuthor("John Milton", "Commonwealth / Neoclassical edge", "Blind Poet",
        "Paradise Lost, Paradise Regained, Areopagitica", "Epic / prose",
        "Satan, Adam, Eve"),
    EngLitAuthor("John Dryden", "Restoration", "Father of English Criticism",
        "All for Love, Absalom and Achitophel", "Heroic drama / satire", "Antony, Cleopatra"),
    EngLitAuthor("Alexander Pope", "Augustan", "Master of the heroic couplet",
        "The Rape of the Lock, An Essay on Criticism", "Mock-epic / verse essay", "Belinda"),
    EngLitAuthor("Jonathan Swift", "Augustan", "Satirist",
        "Gulliver's Travels, A Modest Proposal", "Satire / prose", "Gulliver"),
    EngLitAuthor("Daniel Defoe", "Augustan", "Father of the English Novel (with Richardson)",
        "Robinson Crusoe, Moll Flanders", "Novel", "Crusoe, Friday"),
    EngLitAuthor("Henry Fielding", "Age of Sensibility edge", "Father of the English Novel (with Defoe)",
        "Tom Jones, Joseph Andrews", "Comic novel", "Tom Jones, Sophia"),
    EngLitAuthor("Samuel Johnson", "Neoclassical", "Lexicographer",
        "Dictionary of the English Language, Rasselas", "Dictionary / prose", "Rasselas, Imlac"),
    EngLitAuthor("Robert Burns", "Romantic edge", "National Poet of Scotland",
        "Auld Lang Syne, Tam o' Shanter", "Song / poetry", "Tam o' Shanter"),
    EngLitAuthor("William Wordsworth", "Romantic", "Poet of Nature · Lake Poet",
        "Daffodils, Tintern Abbey, The Prelude, Lyrical Ballads (1798, with Coleridge)",
        "Lyric / autobiographical poem", "Lucy, Michael"),
    EngLitAuthor("S. T. Coleridge", "Romantic", "Lake Poet · poet of the supernatural",
        "The Rime of the Ancient Mariner, Kubla Khan, Lyrical Ballads",
        "Ballad / lyric", "The Ancient Mariner, the Wedding Guest"),
    EngLitAuthor("Lord Byron", "Romantic", "Rebel poet · Byronic hero",
        "Don Juan, Childe Harold's Pilgrimage", "Narrative poem / satire",
        "Don Juan, Childe Harold"),
    EngLitAuthor("P. B. Shelley", "Romantic", "Poet of Revolution",
        "Ode to the West Wind, To a Skylark, Prometheus Unbound", "Ode / lyric drama", "Prometheus"),
    EngLitAuthor("John Keats", "Romantic", "Poet of Beauty",
        "Ode to a Nightingale, Ode on a Grecian Urn, To Autumn", "Ode", "—"),
    EngLitAuthor("Walter Scott", "Romantic", "Father of the Historical Novel",
        "Ivanhoe, Waverley", "Historical novel", "Ivanhoe, Rebecca"),
    EngLitAuthor("Jane Austen", "Romantic / Regency", "Novelist of manners",
        "Pride and Prejudice, Emma, Sense and Sensibility", "Novel",
        "Elizabeth Bennet, Mr Darcy, Emma"),
    EngLitAuthor("Mary Shelley", "Romantic", "Creator of Frankenstein",
        "Frankenstein", "Gothic / science-fiction novel", "Victor Frankenstein, the Creature"),
    EngLitAuthor("Alfred Lord Tennyson", "Victorian", "Poet Laureate",
        "Ulysses, Tithonus, The Lotos-Eaters, In Memoriam", "Dramatic monologue / elegy",
        "Ulysses, Tithonus"),
    EngLitAuthor("Robert Browning", "Victorian", "Master of dramatic monologue",
        "My Last Duchess, Andrea del Sarto, Fra Lippo Lippi", "Dramatic monologue",
        "The Duke of Ferrara"),
    EngLitAuthor("Matthew Arnold", "Victorian", "Poet-critic",
        "Dover Beach, The Scholar-Gipsy", "Lyric / criticism", "The Scholar-Gipsy"),
    EngLitAuthor("Charles Dickens", "Victorian", "Greatest Victorian novelist",
        "Oliver Twist, David Copperfield, Great Expectations, A Tale of Two Cities",
        "Novel", "Oliver, Pip, Miss Havisham, Sydney Carton"),
    EngLitAuthor("Thomas Hardy", "Victorian", "Novelist of Wessex",
        "Tess of the d'Urbervilles, The Mayor of Casterbridge", "Novel",
        "Tess, Michael Henchard"),
    EngLitAuthor("Charlotte Brontë", "Victorian", "Pen name Currer Bell",
        "Jane Eyre", "Novel", "Jane Eyre, Mr Rochester"),
    EngLitAuthor("Emily Brontë", "Victorian", "Pen name Ellis Bell",
        "Wuthering Heights", "Novel", "Heathcliff, Catherine"),
    EngLitAuthor("George Eliot", "Victorian", "Real name Mary Ann Evans",
        "Middlemarch, Silas Marner", "Novel", "Silas Marner, Dorothea Brooke"),
    EngLitAuthor("Oscar Wilde", "Victorian / Aesthetic", "Wit of aestheticism",
        "The Picture of Dorian Gray, The Importance of Being Earnest",
        "Novel / comedy", "Dorian Gray, Lady Bracknell"),
    EngLitAuthor("T. S. Eliot", "Modern", "Modernist poet-critic · Nobel 1948",
        "The Waste Land, The Love Song of J. Alfred Prufrock", "Modernist poem",
        "J. Alfred Prufrock"),
    EngLitAuthor("W. B. Yeats", "Modern", "Irish national poet · Nobel 1923",
        "The Second Coming, Sailing to Byzantium", "Lyric", "—"),
    EngLitAuthor("James Joyce", "Modern", "Stream-of-consciousness master",
        "Ulysses (novel), A Portrait of the Artist as a Young Man, Dubliners",
        "Modernist novel", "Leopold Bloom, Stephen Dedalus"),
    EngLitAuthor("D. H. Lawrence", "Modern", "Novelist of instinct and nature",
        "Sons and Lovers, Lady Chatterley's Lover, The Rainbow", "Novel",
        "Paul Morel, Constance Chatterley"),
    EngLitAuthor("G. B. Shaw", "Modern", "Dramatist · Nobel 1925",
        "Man and Superman, Pygmalion, Arms and the Man", "Drama of ideas",
        "Eliza Doolittle, Professor Higgins"),
    EngLitAuthor("Virginia Woolf", "Modern", "Stream-of-consciousness novelist",
        "Mrs Dalloway, To the Lighthouse", "Modernist novel",
        "Clarissa Dalloway, Mrs Ramsay"),
    EngLitAuthor("George Orwell", "Modern / Postmodern edge", "Political satirist",
        "Animal Farm, Nineteen Eighty-Four", "Satire / dystopia",
        "Napoleon, Snowball, Winston Smith, Big Brother"),
    EngLitAuthor("Samuel Beckett", "Postmodern", "Absurd dramatist · Nobel 1969",
        "Waiting for Godot", "Absurd drama", "Vladimir, Estragon, Godot (never comes)"),
    EngLitAuthor("Joseph Conrad", "Modern", "Novelist of the sea and empire",
        "Heart of Darkness, Lord Jim", "Novel / novella", "Marlow, Kurtz, Lord Jim")
)

private val PERIOD_TIMELINE = listOf(
    "Old English" to "450–1066 · Anglo-Saxon · Beowulf, Caedmon, Bede",
    "Middle English" to "1066–1500 · Chaucer, Canterbury Tales",
    "Renaissance" to "1500–1660 · Elizabethan Golden Age, Shakespeare",
    "Neoclassical" to "1660–1798 · Restoration → Augustan → Sensibility",
    "Romantic" to "1798–1837 · Lyrical Ballads to Victoria's accession",
    "Victorian" to "1837–1901 · Tennyson, Dickens, Hardy",
    "Modern" to "1901–1945 · Eliot, Joyce, Woolf, Yeats",
    "Postmodern" to "1945–present · Beckett, Orwell's legacy, absurd & after"
)

@Composable
private fun EngLitAuthorCard(author: EngLitAuthor, index: Int) {
    Panel(Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                IconCircle(author.name.take(1), pastelFor(index), 48)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(author.name, color = C.Text, fontFamily = ElitFont,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(author.title, color = C.Purple, fontFamily = ElitFont,
                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 19.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("যুগ · Period: ${author.period}", color = C.Text, fontFamily = ElitFont,
                fontSize = 13.sp, lineHeight = 20.sp)
            Text("বিখ্যাত রচনা · Works: ${author.works}", color = C.Text, fontFamily = ElitFont,
                fontSize = 13.sp, lineHeight = 20.sp)
            Text("ধরন · Genre: ${author.genre}", color = C.Secondary, fontFamily = ElitFont,
                fontSize = 13.sp, lineHeight = 20.sp)
            Text("চরিত্র · Characters: ${author.characters}", color = C.Secondary,
                fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}

/**
 * English Literature hub: the 10-part BCS plan — periods timeline,
 * daily 25, wrong-answer revision and the ten study sections.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EngLitScreen(vm: AppViewModel, nav: NavController) {
    val content by vm.content.collectAsState()
    val attempts by vm.attempts.collectAsState()
    val pool = remember(content) { content.topicPool("english-literature") }
    val counts = remember(pool) { pool.groupingBy { it.subtopic }.eachCount() }
    val wrongCount = remember(attempts) { vm.wrongQuestionIds().size }
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                "English Literature · ইংরেজি সাহিত্য",
                "10-part BCS plan · ${formatCount(pool.size)} questions · " +
                    "${ENGLIT_AUTHORS.size} key author cards",
                onBack = { nav.popBackStack() }
            )
        }
        item {
            Panel(Modifier.fillMaxWidth(), background = C.MintSoft) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("সব লেখকের সবকিছু নয় — গুরুত্বপূর্ণ লেখক, রচনা, যুগ, উপাধি, চরিত্র, উক্তি ও terms",
                        color = C.Text, fontFamily = ElitFont, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, lineHeight = 23.sp)
                    Text("Read one section, then practise it. Daily 25 MCQs, note every wrong " +
                        "answer, and revise the author–work list weekly.",
                        color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillButton("Daily · 25", Modifier.weight(1f), primary = true) {
                            nav.navigate("quizSession/englitDaily/all")
                        }
                        PillButton("Wrong · $wrongCount", Modifier.weight(1f)) {
                            nav.navigate("quizSession/wrong/all")
                        }
                    }
                    PillButton("Timed exam · 25", Modifier.fillMaxWidth()) {
                        nav.navigate("quizSession/englitExam/all")
                    }
                }
            }
        }
        item { SectionHeader("Periods timeline · যুগের ধারাবাহিকতা") }
        item {
            Panel(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PERIOD_TIMELINE.forEachIndexed { i, (name, detail) ->
                        Row(verticalAlignment = Alignment.Top) {
                            IconCircle("${i + 1}", pastelFor(i), 36)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(name, color = C.Text, fontFamily = ElitFont,
                                    fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                                Text(detail, color = C.Secondary, fontFamily = ElitFont,
                                    fontSize = 12.sp, lineHeight = 18.sp)
                            }
                        }
                    }
                }
            }
        }
        item { SectionHeader("10 study sections · ১০টি ভাগে পড়ুন") }
        itemsIndexed(ENGLIT_SECTIONS) { i, s ->
            Panel(Modifier.fillMaxWidth(), onClick = { nav.navigate("englitSection/${s.number}") }) {
                Column {
                    Row(verticalAlignment = Alignment.Top) {
                        IconCircle("${s.number}", pastelFor(i), 48)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${s.number}. ${s.title}", color = C.Text, fontFamily = ElitFont,
                                fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(s.titleBn, color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 13.sp, lineHeight = 19.sp)
                            Text(s.focus, color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 12.sp, lineHeight = 18.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("›", color = C.Tertiary, fontFamily = ElitFont,
                            fontSize = 22.sp, lineHeight = 26.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TagChip("${formatCount(counts[s.subtopic] ?: 0)} new MCQs", pastelFor(i + 1))
                        TagChip("Reading EN + বাংলা", C.MintChip)
                        if (s.authors.isNotEmpty()) TagChip("${s.authors.size} author cards", C.YellowChip)
                    }
                }
            }
        }
        item { SectionHeader("Key authors · ৫টি তথ্য করে শিখুন") }
        item {
            Text("প্রতিটি লেখক: যুগ, বিখ্যাত রচনা, ধরন, উপাধি, চরিত্র — এই পাঁচটি জানলেই " +
                "বেশিরভাগ প্রশ্নের উত্তর মিলবে।",
                color = C.Secondary, fontFamily = ElitFont, fontSize = 13.sp, lineHeight = 20.sp)
        }
        itemsIndexed(ENGLIT_AUTHORS) { i, a -> EngLitAuthorCard(a, i) }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

/** One of the 10 sections: detailed reading EN+BN, author cards, practice. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EngLitSectionScreen(vm: AppViewModel, nav: NavController, number: Int) {
    val content by vm.content.collectAsState()
    val section = ENGLIT_SECTIONS.firstOrNull { it.number == number }
    val study = content.studySections.firstOrNull {
        it.id == "englit-" + number.toString().padStart(2, '0')
    }
    val pool = remember(content) { content.topicPool("english-literature") }
    val count = pool.count { it.subtopic == section?.subtopic }
    val cards = ENGLIT_AUTHORS.filter { it.name in (section?.authors ?: emptyList()) }
    LazyColumn(
        Modifier.fillMaxSize().background(C.Bg).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            ScreenHeader(
                section?.let { "${it.number}. ${it.title}" } ?: "English Literature",
                section?.titleBn,
                onBack = { nav.popBackStack() }
            )
        }
        if (section == null) {
            item { EmptyState("Section not found", "Go back and pick one of the 10 sections.") }
        } else {
            item {
                Panel(Modifier.fillMaxWidth(), background = C.MintSoft) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(section.focus, color = C.Text, fontFamily = ElitFont,
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TagChip("${formatCount(count)} section MCQs", C.YellowChip)
                            TagChip("Previous · Repeated · Important", C.MintChip)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillButton("Practice · 20", Modifier.weight(1f), primary = true) {
                                nav.navigate("quizSession/englitPractice/${section.number}")
                            }
                            PillButton("Exam · 25", Modifier.weight(1f)) {
                                nav.navigate("quizSession/englitExam/${section.number}")
                            }
                        }
                    }
                }
            }
            if (study != null) {
                item { SectionHeader("Read in detail") }
                item {
                    Panel(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            study.body.split("\n").filter { it.isNotBlank() }.forEach { para ->
                                Text(para.trim(), color = C.Text, fontFamily = ElitFont,
                                    fontSize = 14.sp, lineHeight = 23.sp)
                            }
                        }
                    }
                }
                if (study.bodyBn.isNotBlank()) {
                    item { SectionHeader("বাংলায় বিস্তারিত") }
                    item {
                        Panel(Modifier.fillMaxWidth(), background = C.MintSoft) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                study.bodyBn.split("\n").filter { it.isNotBlank() }.forEach { para ->
                                    Text(para.trim(), color = C.Text, fontFamily = ElitFont,
                                        fontSize = 14.sp, lineHeight = 23.sp)
                                }
                            }
                        }
                    }
                }
            }
            if (cards.isNotEmpty()) {
                item { SectionHeader("Author cards · লেখক কার্ড") }
                itemsIndexed(cards) { i, a -> EngLitAuthorCard(a, i) }
            }
            if (section.number == 7) {
                item { SectionHeader("Terms at a glance") }
                item {
                    Panel(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "Sonnet — 14-line poem (Shakespearean 4+4+4+2, Petrarchan 8+6)",
                                "Elegy — poem of mourning (Gray's Elegy, In Memoriam)",
                                "Soliloquy — a character speaks thoughts aloud, alone (Hamlet)",
                                "Blank verse — unrhymed iambic pentameter (Milton, Shakespeare)",
                                "Epic — long narrative poem (Paradise Lost, The Faerie Queene)",
                                "Simile — comparison with like/as · Metaphor — direct identification",
                                "Dramatic monologue — one speaker, silent listener (My Last Duchess)"
                            ).forEach {
                                Text("• $it", color = C.Text, fontFamily = ElitFont,
                                    fontSize = 13.sp, lineHeight = 20.sp)
                            }
                        }
                    }
                }
            }
            if (section.number == 8 && content.epithets.isNotEmpty()) {
                item { SectionHeader("All epithets in ELit · ${content.epithets.size}") }
                items(content.epithets.take(40)) { e ->
                    Panel(Modifier.fillMaxWidth()) {
                        Column {
                            Text(e.epithet, color = C.Text, fontFamily = ElitFont,
                                fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                            Text(e.person, color = C.Secondary, fontFamily = ElitFont,
                                fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }
                }
            }
            item {
                PillButton("Practice this section · 20", Modifier.fillMaxWidth(), primary = true) {
                    nav.navigate("quizSession/englitPractice/${section.number}")
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}
