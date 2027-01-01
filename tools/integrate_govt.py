#!/usr/bin/env python3
"""Integrate Govt Job Practice into content.json.

- Links existing MCQs to the five overview topics (periods-overview,
  nobel-prize-literature, university-wits, famous-quotations,
  shakespeare-plays) via topicIds so they no longer show 0 MCQs.
- Tags existing high-frequency MCQs with exam sets + tier.
- Adds new bank questions from work/govt_bank_a.json / govt_bank_b.json
  (deduplicated against existing + each other).
- Adds govtExams metadata. Idempotent-ish: re-running replaces govt fields
  and drops previously added govt questions (ids g####) before re-adding.
"""
import json, re, collections, pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
CONTENT = ROOT / "app/src/main/assets/content.json"

GOVT_EXAMS = [
    {
        "id": "bcs", "title": "BCS Preliminary", "shortName": "BCS",
        "pattern": "English Literature carries 15 marks in the BCS Preliminary (within English Language & Literature, 30). Writers from the Elizabethan period to the 21st century and quotations from drama and poetry are the named areas — periods, terms, characters, epithets and pen names fill the rest.",
        "focus": ["Literary period dates (near-certain every year)", "Quotations — 2 to 3 questions", "Author of the work & type of writing", "Characters of famous plays and novels", "Epithets: father / poet of…", "Real names, pen names, odd-one-out", "Nobel laureates and national poets"],
        "tip": "Learn the 55 most important writers deeply instead of 300 names lightly. Repeated ★ questions first.",
    },
    {
        "id": "bb-ad", "title": "Bangladesh Bank AD", "shortName": "BB AD",
        "pattern": "Preliminary is 100 MCQs in 60 minutes. English is mostly grammar and language, with literature as a smaller fast-recall slice — author/work, famous quotations and epithets. Speed matters: one minute per question across the whole paper. Check the latest circular for the exact split.",
        "focus": ["Author of famous works (instant recall)", "Famous quotations", "Epithets and titles", "Nobel Prize in Literature", "Shakespeare, Dickens, Austen, Orwell, Hemingway"],
        "tip": "Practise in timed mode. If a literature question takes over 30 seconds, mark it and move on.",
    },
    {
        "id": "nsi-ad", "title": "NSI Assistant Director", "shortName": "NSI AD",
        "pattern": "Recent NSI AD papers follow the IBA pattern: 80 MCQs, 100 marks, 60 minutes, with English around a quarter of the paper including literature basics. Older papers were BCS-style 100 MCQs, so prepare for both. Always check the current circular.",
        "focus": ["Literature basics: authors, works, periods", "Quotations and characters", "Literary terms and figures of speech", "Pen names and real names", "Mixed concept + recall questions"],
        "tip": "NSI rewards concepts, not only memorised lists — read the explanation of every question you miss.",
    },
    {
        "id": "petrobangla", "title": "Petrobangla", "shortName": "Petrobangla",
        "pattern": "Petrobangla officer exams mix English grammar and vocabulary with general knowledge; literature questions are the classic recall type shared with BCS and bank papers — authors, works, quotations and epithets. Check the latest circular for marks and stages.",
        "focus": ["Author of the work", "Famous quotations", "Epithets and titles", "Periods and movements", "Nobel laureates"],
        "tip": "The same core canon repeats here as in BCS — master the Repeated ★ set and you cover most of it.",
    },
    {
        "id": "bank", "title": "Bank (BSC Combined)", "shortName": "Bank",
        "pattern": "Combined bank preliminary exams are 100 MCQs in 60 minutes with a strong English section. Literature appears as quick author/work, quotation and epithet questions inside English and general knowledge.",
        "focus": ["Most repeated quotations (Keats, Shakespeare, Shelley)", "Author of famous novels and plays", "Characters: Shylock, Hamlet, Elizabeth Bennet…", "Epithets, pen names, Nobel laureates"],
        "tip": "Bank papers love the single most repeated questions — drill Repeated ★ until they are automatic.",
    },
    {
        "id": "other-govt", "title": "Other Govt Jobs", "shortName": "Other Govt",
        "pattern": "PSC non-cadre, primary teacher, ministries and other government recruitment exams draw literature questions from the same core: periods, authors, works, quotations, epithets and Nobel laureates, usually at an easier recall level than BCS.",
        "focus": ["Period names and dates", "Shakespeare and the University Wits", "Famous quotations", "Titles and epithets", "National poets and Nobel winners"],
        "tip": "Start with topic-wise practice, then come here for mixed sets before the exam.",
    },
]

WITS = ["marlowe", "robert-greene", "thomas-kyd", "john-lyly", "thomas-lodge",
        "thomas-nashe", "george-peele"]
QUOTE_PAT = re.compile(r'[“"][^”"]{8,}[”"]|‘[^’]{8,}’|who said|quotation|famous (line|quote)', re.I)
PERIOD_PAT = re.compile(r'\b(period|age|era|century)\b', re.I)
WITS_PAT = re.compile(r'marlowe|university wit|\bkyd\b|lyly|nashe|robert greene|thomas lodge|george peele', re.I)

# Keyword -> tier/exam tagging for existing questions (high-frequency canon).
REPEATED_KEYS = [
    "to be or not to be", "beauty is truth", "shylock", "paradise lost",
    "hamlet", "macbeth", "pride and prejudice", "ode to a nightingale",
    "animal farm", "lyrical ballads", "jacobean", "restoration period",
    "victorian period", "limerick", "alliteration", "candida",
    "merchant of venice", "time machine", "nobel", "canterbury tales",
    "doctor faustus", "great expectations", "oliver twist", "war and peace",
    "ulysses", "waste land", "old man and the sea", "gitanjali",
]

def norm(q):
    return re.sub(r'[^a-z0-9 ]', '', q.lower()).split()

def key(q):
    return ' '.join(norm(q))

def main():
    c = json.loads(CONTENT.read_text())
    mcqs = [m for m in c["mcqs"] if not m["id"].startswith("g0")]
    existing_keys = {key(m["question"]) for m in mcqs}

    # 1) Link existing MCQs to overview topics + tag exams/tier.
    for m in mcqs:
        q = m["question"]
        extra = []
        if m["topicId"] == "shakespeare":
            extra.append("shakespeare-plays")
        if "nobel" in q.lower():
            extra.append("nobel-prize-literature")
        if PERIOD_PAT.search(q):
            extra.append("periods-overview")
        if WITS_PAT.search(q) or (m.get("authorId") in WITS):
            extra.append("university-wits")
        if QUOTE_PAT.search(q):
            extra.append("famous-quotations")
        m["topicIds"] = sorted(set(extra) - {m["topicId"]})
        low = q.lower()
        if any(k in low for k in REPEATED_KEYS):
            m["tier"] = "Repeated ★"
            m["exams"] = ["bcs", "bb-ad", "nsi-ad", "petrobangla", "bank", "other-govt"]
        elif m["topicId"] in ("shakespeare", "romantic", "victorian", "modern",
                              "titles-epithets", "important-facts", "figures-forms"):
            m["tier"] = "Important"
            m["exams"] = ["bcs", "other-govt"]
        else:
            m["tier"] = "High-yield"
            m["exams"] = ["bcs"]
        m.setdefault("explanationBn", "")

    # 2) Add new bank questions.
    added, skipped = [], 0
    seen = set(existing_keys)
    for name in ("govt_bank_a.json", "govt_bank_b.json"):
        path = ROOT / "work" / name
        if not path.exists():
            print(f"missing {name}")
            continue
        for item in json.loads(path.read_text()):
            k = key(item["question"])
            if k in seen or len(item.get("options", [])) != 4:
                skipped += 1
                continue
            seen.add(k)
            added.append(item)
    for i, item in enumerate(added, 1):
        mcqs.append({
            "id": f"g{i:04d}",
            "topicId": item["topicId"],
            "question": item["question"].strip(),
            "options": [o.strip() for o in item["options"]],
            "answer": int(item["answer"]),
            "explanation": item["explanation"].strip(),
            "explanationBn": item.get("explanationBn", "").strip(),
            "page": next((t["pageStart"] for t in c["topics"] if t["id"] == item["topicId"]), 2),
            "difficulty": item.get("difficulty", "Medium"),
            "source": "Govt job practice",
            "authorId": item.get("authorId"),
            "topicIds": item.get("topicIds", []),
            "exams": item.get("exams", ["bcs"]),
            "tier": item.get("tier", "Important"),
        })

    c["mcqs"] = mcqs
    c["govtExams"] = GOVT_EXAMS
    CONTENT.write_text(json.dumps(c, ensure_ascii=False, separators=(",", ":")))

    # Report
    cnt = collections.Counter()
    for m in mcqs:
        cnt[m["topicId"]] += 1
        for t in m.get("topicIds", []):
            cnt[t] += 1
    print(f"total MCQs: {len(mcqs)} (new {len(added)}, skipped dup/invalid {skipped})")
    for t in c["topics"]:
        print(f"  topic {t['id']}: {cnt[t['id']]}")
    for e in GOVT_EXAMS:
        n = sum(1 for m in mcqs if e["id"] in m.get("exams", []))
        r = sum(1 for m in mcqs if e["id"] in m.get("exams", []) and m.get("tier", "").startswith("Repeated"))
        print(f"  exam {e['id']}: {n} (Repeated {r})")
    print("tiers:", dict(collections.Counter(m.get("tier", "") for m in mcqs)))

if __name__ == "__main__":
    main()
