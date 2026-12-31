#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Build ELit content.json from extracted source book text.

Source: work/full.txt (pdftotext -layout of the 250-page PDF; pages split
by form feed, PDF page N = index N-1). Bangla in the PDF is legacy Bijoy
mojibake and is never copied: mojibake MCQs are skipped, mojibake tokens
are stripped from page text, Bangla explanations are hand-written in
content_data.py.
Outputs: app/src/main/assets/content.json, work/content_report.md,
work/content_stats.json
"""
import collections, json, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import content_data as D
import friendly_content

ROOT = os.path.expanduser("~/workspace/english-lit-app")
FULL = open(os.path.join(ROOT, "work/full.txt"), encoding="utf-8", errors="ignore").read()
PAGES_RAW = FULL.split("\f")
assert len(PAGES_RAW) >= 250, len(PAGES_RAW)

LEGACY = set("†‡ˆ‰Š‹ŒŽ•˜™š›œžŸ¡¢£¤¥¦§¨©ª«¬®¯°±²³´µ¶·¸¹º»¼½¾¿"
             "ÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏÐÑÒÓÔÕÖ×ØÙÚÛÜÝÞßàáâãäåæçèéêëìíîïðñòóôõö÷øùúûüýþÿ")

def has_mojibake(s):
    if any(ord(c) >= 0xE000 for c in s):
        return True
    if any(c in LEGACY for c in s):
        return True
    if re.search(r"[A-Za-z]_[A-Za-z]", s):   # legacy Bijoy word fragments
        return True
    return False

def clean(s):
    s = s.replace("„", "'").replace("‟", "'").replace("“", "'").replace("”", "'")
    s = s.replace("‘", "'").replace("’", "'").replace("`", "'")
    s = " ".join(s.split())
    s = re.sub(r"\s+([?.!,;:])", r"\1", s)
    s = re.sub(r"\(\s+", "(", s); s = re.sub(r"\s+\)", ")", s)
    s = s.replace(" - ", " - ").strip(" ")
    return s

# ---------------------------------------------------------------- MCQs
SECTIONS = [
    (53, 67, "Old English to Renaissance", "renaissance"),
    (86, 89, "Neoclassical", "neoclassical"),
    (103, 113, "Romantic", "romantic"),
    (133, 137, "Victorian", "victorian"),
    (193, 214, "Modern & Postmodern / general", "modern"),
]

KEYWORD_TOPICS = [
    (r"\b(caedmon|beowulf|cynewulf|anglo[- ]saxon|old english|alfred the great|venerable bede)\b", "old-english"),
    (r"\b(chaucer|canterbury|wycliffe|langland|piers plowman|malory|dante|middle english|anglo[- ]norman)\b", "middle-english"),
    (r"\b(shakespeare|hamlet|macbeth|othello|king lear|merchant of venice|as you like it|tempest|midsummer|twelfth night|romeo|juliet|shylock|cordelia|desdemona)\b", "shakespeare"),
    (r"\b(donne|metaphysical|herbert|marvell|jacobean|james i)\b", "jacobean"),
    (r"\b(herrick|cavalier|caroline|charles i|roundhead)\b", "caroline"),
    (r"\b(cromwell|commonwealth|hobbes|leviathan|bunyan|pilgrim)\b", "commonwealth"),
    (r"\b(marlowe|spenser|faerie|sidney|jonson|kyd|bacon|wyatt|elizabethan|university wits|faustus)\b", "elizabethan"),
    (r"\b(renaissance|humanism|petrarch|utopia|thomas more)\b", "renaissance"),
    (r"\b(milton|paradise lost|dryden|congreve|restoration|aphra behn)\b", "restoration"),
    (r"\b(pope|swift|defoe|richardson|addison|steele|spectator|augustan|gulliver|robinson crusoe)\b", "augustan"),
    (r"\b(johnson|fielding|goldsmith|gray|elegy written|graveyard|sensibility|walter scott|ivanhoe)\b", "sensibility"),
    (r"\b(wordsworth|coleridge|shelley|keats|byron|blake|lamb|austen|romantic|lyrical ballads|ozymandias|daffodil)\b", "romantic"),
    (r"\b(tennyson|browning|arnold|dickens|hardy|thackeray|bronte|george eliot|victorian|darwin|stevenson)\b", "victorian"),
    (r"\b(simile|metaphor|alliteration|assonance|personification|apostrophe|onomatopoeia|anaphora)\b", "figures-sound"),
    (r"\b(allegory|allusion|irony|paradox|oxymoron|hyperbole|euphemism|metonymy|synecdoche|pun|satire|litotes)\b", "figures-meaning"),
    (r"\b(sonnet|ode|elegy|lyric|ballad|blank verse|couplet|tragedy|comedy|soliloquy|aside|melodrama|refrain|limerick|anecdote|protagonist|antagonist)\b", "figures-forms"),
    (r"\b(father of|poet of|bard of|graveyard poet|mock heroic)\b", "titles-epithets"),
    (r"\b(socrates|plato|aristotle|homer|iliad|odyssey|achilles|helen of troy|virgil|aeneid|herodotus)\b", "important-facts"),
    (r"\b(beckett|pinter|golding|soyinka|lessing|rushdie|postmodern|godot)\b", "postmodern"),
    (r"\b(shaw|yeats|eliot|woolf|joyce|forster|lawrence|hemingway|nobel|modern)\b", "modern"),
]

def topic_for(question, options, answer, default):
    for hay in (question.lower(), options[answer].lower(), " ".join(options).lower()):
        for pat, tid in KEYWORD_TOPICS:
            if re.search(pat, hay):
                return tid
    return default

def difficulty(q):
    ql = q.lower()
    if re.search(r"\b(not|except|chronolog|sequence|arrange|which of the following is not)\b", ql) or len(q) > 150:
        return "Hard"
    if len(q) < 55 and re.search(r"^(who|which|what|the |'|\")", ql):
        return "Easy"
    return "Medium"

# chapter text (non-MCQ) for tracing an answer mention
MCQ_PAGES = set()
for a, b, _, _ in SECTIONS:
    MCQ_PAGES.update(range(a, b + 1))
CHAPTER = {i + 1: PAGES_RAW[i] for i in range(249) if (i + 1) not in MCQ_PAGES}

def trace_answer(answer):
    a = answer.strip().strip("'\".,")
    if len(a) < 5 or a.lower() in ("none of the above", "all of the above", "both a and b"):
        return None
    pat = re.compile(r"\b" + re.escape(a) + r"\b", re.I)
    for pg in sorted(CHAPTER):
        if pat.search(CHAPTER[pg]):
            return pg
    return None

def parse_mcqs():
    mcqs, seen = [], set()
    per_section, skip_reasons = {}, collections.Counter()
    for a, b, label, default_topic in SECTIONS:
        text, pagemap = "", []
        for pg in range(a, b + 1):
            s = re.sub(r"[^\n]*(?:English Literature by|the source book)[^\n]*\n", "", PAGES_RAW[pg - 1])  # running header
            pagemap.append((len(text), pg)); text += s + "\n"
        def page_at(off):
            pg = a
            for o, p in pagemap:
                if o <= off: pg = p
            return pg
        starts, expected = [], 1
        for m in re.finditer(r"(?m)^[ \t]*(\d{1,3})\.[ \t]+(?=\S)", text):
            n = int(m.group(1))
            if n == expected or (expected < n <= expected + 3 and n > 1):
                starts.append((m.start(), m.end(), n)); expected = n + 1
        stats = collections.Counter(found=len(starts))
        for idx, (s, e, n) in enumerate(starts):
            raw = text[e: starts[idx + 1][0] if idx + 1 < len(starts) else len(text)]
            page = page_at(s)
            def skip(reason):
                stats[reason] += 1; skip_reasons[reason] += 1
            # strip exam-source brackets [ ... ] (mostly mojibake) before parsing
            raw_nob = re.sub(r"\[[^\]]*\]", " ", raw, flags=re.S)
            ans = list(re.finditer(r"\bAns\.?\s*[:.]?\s*([a-dA-D](?:\s*/\s*[a-dA-D])?)", raw_nob))
            if not ans:
                skip("no_answer_marker"); continue
            if "/" in ans[0].group(1):
                skip("ambiguous_answer"); continue
            answer = "abcd".index(ans[0].group(1).lower())
            first_opt = re.search(r"\([aA]\)", raw_nob)
            if first_opt and ans[0].start() < first_opt.start():
                skip("misplaced_answer_marker"); continue
            # remove the Ans token (it is sometimes printed mid-options);
            # if a second Ans follows, the next question was merged into
            # this segment (its number was not at line start): truncate.
            body = raw_nob[:ans[0].start()] + " " + (raw_nob[ans[0].end():] if len(ans) == 1 else "")
            pos = {}
            for L in "abcd":
                m = re.search(r"\(" + L + r"\)", body, re.I)
                if m: pos[L] = (m.start(), m.end())
            if len(pos) < 4:
                skip("missing_options"); continue
            if [pos[L][0] for L in "abcd"] != sorted(pos[L][0] for L in "abcd"):
                skip("option_order"); continue
            q = clean(body[:pos["a"][0]])
            q = re.sub(r"^(Previous Questions|The [A-Za-z &]+Period[s]?)\s+", "", q)
            options = []
            for i, L in enumerate("abcd"):
                end = pos["abcd"[i + 1]][0] if i < 3 else len(body)
                o = body[pos[L][1]:end]
                if i == 3:
                    o = re.split(r"\n\s*\n", o)[0]          # drop trailing footer matter
                    o = re.split(r"Please share your opinion", o)[0]
                options.append(clean(o).strip(" .") if clean(o) not in (".",) else clean(o))
            if has_mojibake(q) or any(has_mojibake(o) for o in options):
                skip("mojibake"); continue
            if len(q) < 8 or any(len(o) == 0 for o in options):
                skip("empty_question_or_option"); continue
            if len(set(o.lower() for o in options)) < 4:
                skip("duplicate_options"); continue
            key = re.sub(r"[^a-z0-9]", "", q.lower())
            if key in seen:
                skip("duplicate_question"); continue
            seen.add(key)
            stats["kept"] += 1
            expl = (f"Correct answer per the source book's Previous Questions (PDF p.{page}): "
                    f"{options[answer]}.")
            tp = trace_answer(options[answer])
            if tp:
                expl += f" The source book also mentions '{options[answer]}' in its chapter text (PDF p.{tp})."
            mcqs.append(dict(
                id=f"q{len(mcqs)+1:04d}",
                topicId=topic_for(q, options, answer, default_topic),
                question=q, options=options, answer=answer,
                explanation=expl, page=page, difficulty=difficulty(q),
                source=f"Previous Questions (PDF p.{page})"))
        per_section[label] = dict(stats)
    return mcqs, per_section, skip_reasons

# ---------------------------------------------------------------- pages
def clean_page(raw):
    lines = []
    for line in raw.splitlines():
        if "English Literature by" in line or ("the source book" in line and len(line) < 70):  # running header
            continue
        # drop mojibake tokens, keep English words
        raw_toks = line.split()
        if raw_toks and sum(has_mojibake(t) for t in raw_toks) / len(raw_toks) > 0.35:
            continue
        toks = []
        for tok in raw_toks:
            if has_mojibake(tok):
                continue
            tok = "".join(c for c in tok if ord(c) < 0xE000)
            core = tok.strip(".,;:!?()[]'\"-")
            # drop legacy-Bijoy fragments that happen to be pure Latin:
            # no-vowel strings, odd internal capitals, stray single letters
            if len(core) >= 3 and core.isalpha() and not re.search(r"[aeiouAEIOU]", core):
                continue
            if re.search(r"[a-z][A-Z]|[A-Z]{2}[a-z]", core) and core not in ("Mc",):
                continue
            if len(core) == 1 and core.lower() not in ("a", "i"):
                continue
            if tok:
                toks.append(tok)
        s = " ".join(toks).strip(" -|")
        # drop lines that are mostly punctuation/numbers or too short to search
        letters = sum(c.isalpha() for c in s)
        if letters >= 12:
            lines.append(s)
    return "\n".join(lines)

def build_pages():
    out = []
    for pg in range(2, 250):   # PDF pp.2-249; 1 and 250 are covers
        if pg <= 5:  # front matter omitted (title/edition/preface pages)
            out.append(dict(page=pg, text="Front matter omitted. Study content "
                            "begins with the Table of Contents (PDF p.6)."))
        else:
            out.append(dict(page=pg, text=clean_page(PAGES_RAW[pg - 1])))
    return out

# ---------------------------------------------------------------- rest
def build_flashcards():
    cards = []
    def add(front, back, cat, page):
        cards.append(dict(id=f"f{len(cards)+1:03d}", front=front, back=back,
                          category=cat, page=page))
    for name, epithet in D.EPITHETS:
        add(f"{name} — title/epithet?", epithet, "Titles & Epithets", 190)
        add(f"Who is: {epithet}?", name, "Titles & Epithets", 190)
    for name, dates, pg in D.PERIOD_DATES:
        add(f"{name} — dates?", dates, "Period Dates", pg)
    for term, definition, pg in D.FIGURES:
        add(f"{term} — definition?", definition, "Figures of Speech", pg)
    for work, author, pg in D.AUTHOR_WORK:
        add(f"Who wrote '{work}'?", author, "Author & Work", pg)
    for q, a, pg in D.QUOTES:
        add(q, a, "Famous Quotations", pg)
    return cards

def build_facts():
    facts = [dict(text=f"{n}: {e}.", page=190, verification="Verified from PDF")
             for n, e in D.EPITHETS]
    facts += [dict(text=f"{n}: {d}.", page=pg, verification="Verified from PDF")
              for n, d, pg in D.PERIOD_DATES]
    facts += [dict(text=t, page=pg, verification=v) for t, pg, v in D.FACTS_EXTRA]
    return facts

def main():
    mcqs, per_section, skips = parse_mcqs()
    flashcards = build_flashcards()
    facts = build_facts()
    timeline = [dict(year=y, title=t, detail=d, page=pg) for y, t, d, pg in D.TIMELINE]
    pages = build_pages()
    content = dict(
        meta=dict(
            title="ELit — English Literature",
            appName="ELit — English Literature",
            repo="mehedieh/elit",
            author="Mehedi",
            developer="Mehedi",
            github="https://github.com/mehedieh",
            source="English Literature study content (for BCS and other competitive exams)",
            sourcePdfPages=250,
            note=("Content built from the source book PDF (250 pages; printed page = PDF page - 1). "
                  "Previous Questions MCQs are parsed from the book; Bangla explanations are "
                  "written fresh in Unicode Bangla because the PDF's Bangla is legacy-encoded. "
                  "Book facts that look wrong are kept and flagged, not silently corrected.")),
        topics=D.TOPICS, mcqs=mcqs, flashcards=flashcards,
        timeline=timeline, facts=facts, pages=pages)
    # Friendly-teacher voice: strip source-attribution framing before writing.
    friendly_content.make_friendly(content)
    out = os.path.join(ROOT, "app/src/main/assets/content.json")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with open(out, "w", encoding="utf-8") as f:
        json.dump(content, f, ensure_ascii=False, separators=(",", ":"))
    stats = dict(topics=len(D.TOPICS), mcqs=len(mcqs), flashcards=len(flashcards),
                 timeline=len(timeline), facts=len(facts), pages=len(pages),
                 per_section=per_section, skips=dict(skips),
                 mcq_by_topic=dict(collections.Counter(m["topicId"] for m in mcqs)),
                 mcq_by_difficulty=dict(collections.Counter(m["difficulty"] for m in mcqs)),
                 size_bytes=os.path.getsize(out))
    with open(os.path.join(ROOT, "work/content_stats.json"), "w") as f:
        json.dump(stats, f, indent=1)
    print(json.dumps(stats, indent=1))
    write_report(stats)

def write_report(s):
    lines = []
    lines.append("# ELit content report\n")
    lines.append("App: **ELit — English Literature** (repo `mehedieh/elit`, not created/pushed by this task). "
                 "Source: *the source book* by Mehedi, "
                 "250 PDF pages (printed page = PDF page − 1). Extraction: `work/full.txt` "
                 "(pdftotext -layout). Build: `tools/build_content.py` + `tools/content_data.py`; "
                 "validation: `tools/validate_content.py`.\n")
    lines.append("## Counts\n")
    lines.append(f"- Topics: **{s['topics']}**")
    lines.append(f"- MCQs (clean, deduplicated): **{s['mcqs']}**")
    lines.append(f"- Flashcards: **{s['flashcards']}**")
    lines.append(f"- Timeline entries: **{s['timeline']}**")
    lines.append(f"- Facts: **{s['facts']}**")
    lines.append(f"- Searchable pages: **{s['pages']}** (PDF pp.2–249)")
    lines.append(f"- content.json size: **{s['size_bytes']/1e6:.2f} MB**\n")
    lines.append("## MCQ extraction quality per section\n")
    lines.append("| Section (PDF pp.) | Found | Kept | Skipped detail |")
    lines.append("|---|---:|---:|---|")
    ranges = {"Old English to Renaissance": "53–67", "Neoclassical": "86–89",
              "Romantic": "103–113", "Victorian": "133–137",
              "Modern & Postmodern / general": "193–214"}
    for label, st in s["per_section"].items():
        skipped = {k: v for k, v in st.items() if k not in ("found", "kept")}
        detail = ", ".join(f"{k} {v}" for k, v in sorted(skipped.items())) or "—"
        lines.append(f"| {label} ({ranges[label]}) | {st.get('found',0)} | {st.get('kept',0)} | {detail} |")
    lines.append("")
    lines.append("Skip reasons (all sections): " +
                 ", ".join(f"{k} = {v}" for k, v in sorted(s["skips"].items(), key=lambda x: -x[1])) + ".\n")
    lines.append("Notes on parsing: exam-source brackets `[...]` (mostly Bangla mojibake) are stripped; "
                 "the `Ans.` token is sometimes printed mid-options and is removed before option parsing; "
                 "a question whose `Ans.` appears before option (a) is skipped as misplaced/ambiguous; "
                 "questions with a repeated/missing option label in print (e.g. two `(d)`s, no `(c)`) are "
                 "skipped as missing_options; Bangla-medium questions and any question/option containing "
                 "legacy-Bijoy mojibake glyphs are skipped, never transliterated. Duplicates are removed "
                 "globally by normalised question text. Book spelling/typos inside kept questions are "
                 "preserved (only whitespace/quote normalisation), so a few options keep print typos.\n")
    lines.append("MCQs by topic: " + ", ".join(f"{k} {v}" for k, v in sorted(s["mcq_by_topic"].items())) + ".\n")
    lines.append("MCQs by difficulty (heuristic: negation/chronology/long = Hard; short who/wrote = Easy; else Medium): " +
                 ", ".join(f"{k} {v}" for k, v in sorted(s["mcq_by_difficulty"].items())) + ".\n")
    lines.append("## Topics\n")
    lines.append("21 topics: 15 period/sub-period topics (Old, Middle, Renaissance, Elizabethan, Jacobean, "
                 "Caroline, Commonwealth, Neoclassical, Restoration, Augustan, Sensibility, Romantic, "
                 "Victorian, Modern, Postmodern), Shakespeare (author focus, PDF pp.35–44), Figures of "
                 "Speech split into 3, Titles & Epithets, Important Facts. Each has intro, English "
                 "explanation, fresh Unicode-Bangla explanation, 6–12 facts, authors with works, exam "
                 "notes, commonly-confused pairs, terms, PDF page range and verification status. "
                 "English facts are traced to the chapter text; no mojibake is copied.\n")
    lines.append("## Verification notes & known PDF errors flagged\n")
    lines.append("- **Fabian Society date (PDF p.115):** book prints 'In 1833, Fabian society was formed'. "
                 "Kept as printed in the Victorian topic/facts/timeline but marked "
                 "`Conflicting information` (standard founding is 1884). Victorian topic verification = "
                 "`Conflicting information`.")
    lines.append("- **First woman Nobel laureate (PDF p.139):** book names Selma Lagerlof without a year. "
                 "She won in 1909; the year is supplied in timeline/facts and marked "
                 "`Requires external verification`. Modern topic verification = same.")
    lines.append("- **First Nobel winner spelling (PDF p.139):** printed 'Sully Prodhomme' for Sully Prudhomme; "
                 "noted, not silently normalised in topic text.")
    lines.append("- **Epithet list (PDF p.190):** 'Venerable Bade' is a misprint for Bede; 'founder of English "
                 "prose' (Alfred) and 'father of English prose' (Wycliffe) coexist in the same list — both kept "
                 "and flagged as a confused pair.")
    lines.append("- **Age of Sensibility = Age of Reason (PDF pp.11, 79):** kept as the book's naming; other "
                 "books place 'Age of Reason' differently, so it is flagged in confused pairs.")
    lines.append("- **Romantic slogan 'Art for Art's Sake' (PDF p.91)** and **Seven Years' War 1754–1763 "
                 "(PDF p.79)** are kept as printed.")
    lines.append("- MCQ answers are the book's printed `Ans.` keys, including any book errors; explanations "
                 "cite the Previous Questions page and, where the answer is mentioned in chapter text, that page too.")
    lines.append("- Some chapter author lists mix non-English/world figures (Dante, Tolstoy, Marx, Kalam, etc.); "
                 "topics note this instead of presenting them as English-literature period writers.\n")
    lines.append("## Pages text\n")
    lines.append("`pages[]` holds cleaned extracted text for PDF pp.2–249: running header removed, "
                 "mojibake tokens dropped line-wise (English words on mixed lines are kept), "
                 "near-empty lines dropped. It is search/reader text, not a faithful transcription; "
                 "Bangla passages are absent because the source encoding is legacy Bijoy.\n")
    with open(os.path.join(ROOT, "work/content_report.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")

if __name__ == "__main__":
    main()
