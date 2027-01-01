#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Integrate Topic Guru / Job Solution / Study data into ELit assets.

Inputs (work/): topic_pdf_a.json, topic_pdf_b.json, topic_pdf_c.json,
topic_online.json. Existing bank: assets/content.json (1,007 literature MCQs)
+ assets/bcs*.json (3,873 BCS/Supplement questions) = 4,880.

Outputs (app/src/main/assets/, each < 1.3 MB):
  topic.json        topicDefs (12, Bangla titles, subtopics+counts),
                    classification {existingId: [topicId, subtopic]},
                    topicCounts (194 BCS topic-count rows), meta/accounting
  topicq1..N.json   new deduped questions {"questions":[...]}
  study1..N.json    study sections {"studySections":[...]}

New questions are deduped against the existing 4,880 and internally by
normalised stem. Existing questions are classified into the 12 topics
(keyword heuristics; content -> English Literature; BCS subjects mapped,
Bangla/English split literature vs language) and stored only as a
classification map, so topic counts are real with no double counting:
every question (existing or new) belongs to exactly one topic/subtopic.
"""
import collections, glob, json, os, re, unicodedata

ROOT = os.path.expanduser("~/workspace/english-lit-app")
ASSETS = os.path.join(ROOT, "app/src/main/assets")
WORK = os.path.join(ROOT, "work")
MAX_BYTES = 1_150_000  # split well under the 1.3 MB asset cap

# ---------------------------------------------------------------- 12 topics
TOPICS = [
    ("bangla-literature", "Bangla Literature", "বাংলা সাহিত্য"),
    ("bangla-language", "Bangla Language", "বাংলা ভাষা ও ব্যাকরণ"),
    ("english-literature", "English Literature", "ইংরেজি সাহিত্য"),
    ("english-language", "English Language", "ইংরেজি ভাষা"),
    ("bangladesh-affairs", "Bangladesh Affairs", "বাংলাদেশ বিষয়াবলি"),
    ("international-affairs", "International Affairs", "আন্তর্জাতিক বিষয়াবলি"),
    ("geography-environment", "Geography & Environment", "ভূগোল ও পরিবেশ"),
    ("general-science", "General Science", "সাধারণ বিজ্ঞান"),
    ("computer-ict", "Computer & ICT", "কম্পিউটার ও তথ্যপ্রযুক্তি"),
    ("mathematical-reasoning", "Mathematical Reasoning", "গাণিতিক যুক্তি"),
    ("mental-ability", "Mental Ability", "মানসিক দক্ষতা"),
    ("ethics-governance", "Ethics & Governance", "নৈতিকতা ও সুশাসন"),
]
TITLE = {t[0]: t[1] for t in TOPICS}

SUBJECT_MAP = {
    "bangla literature": "bangla-literature", "bangla sahitya": "bangla-literature",
    "বাংলা সাহিত্য": "bangla-literature",
    "bangla language": "bangla-language", "bangla bhasha": "bangla-language",
    "bangla grammar": "bangla-language", "বাংলা ভাষা": "bangla-language",
    "বাংলা ভাষা ও ব্যাকরণ": "bangla-language",
    "english literature": "english-literature",
    "english language": "english-language",
    "bangladesh affairs": "bangladesh-affairs",
    "international affairs": "international-affairs",
    "geography & environment": "geography-environment",
    "geography and environment": "geography-environment",
    "geography": "geography-environment",
    "general science": "general-science", "science": "general-science",
    "computer & ict": "computer-ict", "ict": "computer-ict",
    "computer and ict": "computer-ict", "computer": "computer-ict",
    "mathematical reasoning": "mathematical-reasoning", "math": "mathematical-reasoning",
    "mathematics": "mathematical-reasoning",
    "mental ability": "mental-ability",
    "ethics & governance": "ethics-governance",
    "ethics & good governance": "ethics-governance",
    "ethics and governance": "ethics-governance", "ethics": "ethics-governance",
}

def subject_id(name):
    return SUBJECT_MAP.get((name or "").strip().lower())

# ---------------------------------------------------------------- normalisers
JOB_MAP = {
    "bcs": "bcs", "bank": "bank", "private bank": "private-bank",
    "private-bank": "private-bank", "primary": "primary", "ntrca": "ntrca",
    "grade9-13": "grade9-13", "grade 9-13": "grade9-13", "9-13": "grade9-13",
    "grade14-20": "grade14-20", "grade 14-20": "grade14-20", "14-20": "grade14-20",
    "other": "other", "other govt": "other", "govt job": "other",
    "govt": "other", "other-govt": "other",
    "bb-ad": "bb-ad", "bb ad": "bb-ad", "bangladesh bank ad": "bb-ad",
    "nsi-ad": "nsi-ad", "nsi ad": "nsi-ad", "petrobangla": "petrobangla",
    "petro": "petrobangla",
}
JOB_ORDER = ["bcs", "bank", "private-bank", "primary", "ntrca", "grade9-13",
             "grade14-20", "other", "bb-ad", "nsi-ad", "petrobangla"]

def norm_jobs(jobs):
    out = []
    for j in jobs or []:
        v = JOB_MAP.get(str(j).strip().lower())
        if v and v not in out:
            out.append(v)
    return sorted(out, key=JOB_ORDER.index) or ["other"]

def norm_tier(tier):
    t = (tier or "").strip().lower()
    if "★★★" in t or "high" in t or t == "advanced":
        return "High-yield"
    if "★★" in t or "repeated" in t:
        return "Repeated ★"
    return "Important"  # ★ standard / Core / Important / blank

BN_DIGITS = str.maketrans("০১২৩৪৫৬৭৮৯", "0123456789")

def norm_stem(s):
    s = unicodedata.normalize("NFKC", s or "").translate(BN_DIGITS).lower()
    s = re.sub(r"^\s*\d+\s*[.)]\s*", "", s)
    return re.sub(r"[^0-9a-z\u0980-\u09ff]+", "", s)

# ------------------------------------------------- classification heuristics
# (subtopic, keywords) tried in order against question+options+explanation.
SUBTOPIC_RULES = {
    "bangla-language": [
        ("সন্ধি", ["সন্ধি", "sandhi"]),
        ("সমাস", ["সমাস", "samas"]),
        ("কারক ও বিভক্তি", ["কারক", "বিভক্তি", "karak"]),
        ("উপসর্গ ও প্রত্যয়", ["উপসর্গ", "প্রত্যয়", "upasarga", "pratyaya"]),
        ("বানান ও শুদ্ধ প্রয়োগ", ["বানান", "শুদ্ধ", "অশুদ্ধ", "ষত্ব", "ণত্ব", "spelling"]),
        ("সমার্থক ও বিপরীত শব্দ", ["সমার্থক", "বিপরীত শব্দ", "synonym", "antonym"]),
        ("বাগধারা ও এককথায় প্রকাশ", ["বাগধারা", "এককথায়", "এক কথায়", "idiom"]),
        ("ধ্বনি, বর্ণ ও শব্দ", ["ধ্বনি", "বর্ণ", "স্বরবর্ণ", "ব্যঞ্জন", "শব্দের", "তৎসম", "তদ্ভব", "দেশি শব্দ", "বিদেশি শব্দ"]),
        ("বাক্য ও ব্যাকরণ", ["বাক্য", "ব্যাকরণ", "সাধু", "চলিত", "যতিচিহ্ন", "লিঙ্গ", "বচন", "ক্রিয়া", "বিশেষণ", "সর্বনাম"]),
    ],
    "bangla-literature": [
        ("প্রাচীন ও মধ্যযুগ", ["চর্যাপদ", "চর্যাগীতি", "মঙ্গলকাব্য", "বৈষ্ণব", "পুঁথি", "শ্রীকৃষ্ণকীর্তন", "মনসামঙ্গল", "চণ্ডীমঙ্গল", "অন্নদামঙ্গল", "লালন", "মধ্যযুগ", "প্রাচীন যুগ"]),
        ("ছদ্মনাম ও উপাধি", ["ছদ্মনাম", "উপাধি", "pen name"]),
        ("লেখক ও গ্রন্থ", ["রবীন্দ্র", "নজরুল", "বঙ্কিম", "শরৎচন্দ্র", "বিভূতি", "মানিক", "জসীম", "সুকান্ত", "জীবনানন্দ", "মাইকেল", "মধুসূদন", "হুমায়ূন", "সৈয়দ ওয়ালীউল্লাহ", "আখতারুজ্জামান", "শওকত ওসমান", "জহির রায়হান", "সেলিনা হোসেন", "গ্রন্থ", "উপন্যাস", "রচয়িতা", "লেখক", "কবি", "নাটক", "কাব্যগ্রন্থ", "গল্পগ্রন্থ", "প্রবন্ধ"]),
    ],
    "english-language": [
        ("Synonyms & Antonyms", ["synonym", "antonym", "closest in meaning", "opposite in meaning", "nearest in meaning"]),
        ("Idioms & Phrases", ["idiom", "phrase means", "phrasal"]),
        ("Vocabulary", ["what does", "meaning of the word", "means—", "means -", "vocabulary"]),
        ("Spelling", ["spelling", "spelt", "correctly spelt", "misspelt"]),
        ("Grammar & Usage", ["preposition", "article", "tense", "voice", "narration", "conditional", "verb", "noun", "adjective", "adverb", "pronoun", "clause", "sentence", "grammar", "fill in", "correct form", "right form", "transformation", "comparative", "superlative", "plural", "gender", "punctuation"]),
    ],
    "english-literature": [
        ("Characters, Quotations & Terms", ["quotation", "quote", "character", "soliloquy", "metaphor", "simile", "sonnet", "elegy", "ode", "tragedy", "comedy", "epithet", "pen name", "father of", "bard of"]),
        ("Periods & Movements", ["period", "age of", "renaissance", "romantic", "victorian", "elizabethan", "modern period", "century"]),
        ("Author & Work", ["shakespeare", "wordsworth", "keats", "shelley", "byron", "dickens", "austen", "milton", "chaucer", "poet", "novelist", "playwright", "author", "wrote", "written by", "nobel"]),
    ],
    "bangladesh-affairs": [
        ("Constitution", ["সংবিধান", "constitution", "অনুচ্ছেদ", "article ", "মৌলিক অধিকার", "fundamental rights", "সংশোধনী", "amendment"]),
        ("Liberation War & Language Movement", ["মুক্তিযুদ্ধ", "liberation war", "ভাষা আন্দোলন", "language movement", "১৯৭১", "1971", "সেক্টর", "মুজিবনগর", "ছয় দফা", "six points", "৭ মার্চ", "শেখ মুজিব", "বঙ্গবন্ধু"]),
        ("History of Bangladesh", ["পলাশী", "plassey", "ব্রিটিশ", "ঔপনিবেশিক", "১৯৪৭", "1947", "পাকিস্তান আমল", "নবাব", "সুলতান", "মুঘল", "mughal", "স্বদেশী", "বঙ্গভঙ্গ"]),
        ("Economy, Agriculture & Institutions", ["অর্থনীতি", "economy", "কৃষি", "agriculture", "রপ্তানি", "export", "জিডিপি", "gdp", "ব্যাংক", "bank", "শিল্প", "ধান", "পাট", "jute", "বাজেট", "budget"]),
        ("Culture, Population & Achievements", ["সংস্কৃতি", "culture", "জনসংখ্যা", "population", "জাতীয়", "national", "পুরস্কার", "award", "ক্রিকেট", "cricket", "উৎসব", "পহেলা বৈশাখ"]),
        ("Government & Administration", ["সংসদ", "parliament", "মন্ত্রী", "minister", "প্রধানমন্ত্রী", "রাষ্ট্রপতি", "president", "জেলা", "district", "উপজেলা", "বিভাগ", "division", "নির্বাচন", "election", "আদালত", "court", "পুলিশ"]),
    ],
    "international-affairs": [
        ("International Organisations", ["জাতিসংঘ", "united nations", "un ", "unesco", "who", "imf", "world bank", "বিশ্বব্যাংক", "সার্ক", "saarc", "আসিয়ান", "asean", "ন্যাটো", "nato", "সদর দপ্তর", "headquarters"]),
        ("World History, Treaties & Awards", ["বিশ্বযুদ্ধ", "world war", "চুক্তি", "treaty", "নোবেল", "nobel", "অস্কার", "oscar", "স্বাধীনতা", "independence", "বিপ্লব", "revolution"]),
        ("Geopolitics & Current Anchors", ["জলবায়ু", "climate", "cop", "sdg", "টেকসই", "সম্মেলন", "summit", "বাণিজ্য", "trade", "তেল", "oil", "যুদ্ধ", "war"]),
    ],
    "geography-environment": [
        ("Rivers, Coast & Landforms", ["নদী", "river", "হাওর", "haor", "উপকূল", "coast", "দ্বীপ", "island", "পাহাড়", "hill", "বন", "forest", "সুন্দরবন", "sundarban"]),
        ("Climate, Disaster & Environment", ["জলবায়ু", "climate", "বন্যা", "flood", "ঘূর্ণিঝড়", "cyclone", "ভূমিকম্প", "earthquake", "পরিবেশ", "environment", "দূষণ", "pollution", "মনসুন", "monsoon", "খরা"]),
        ("World Capitals & Places", ["রাজধানী", "capital", "মহাদেশ", "continent", "মহাসাগর", "ocean", "প্রণালী", "strait", "খাল", "canal", "মরুভূমি", "desert", "পর্বত", "mountain"]),
        ("Bangladesh & World Geography", ["ভূগোল", "geography", "অক্ষাংশ", "latitude", "দ্রাঘিমা", "longitude", "মানচিত্র", "map", "সীমানা", "border"]),
    ],
    "general-science": [
        ("Physics & Daily Science", ["আলো", "light", "শব্দ", "sound", "তাপ", "heat", "বিদ্যুৎ", "electric", "চুম্বক", "magnet", "শক্তি", "energy", "গতি", "velocity", "একক", "unit", "লেন্স", "lens", "তরঙ্গ", "wave"]),
        ("Chemistry Basics", ["অ্যাসিড", "acid", "ক্ষার", "base", "ph", "মৌল", "element", "যৌগ", "compound", "পরমাণু", "atom", "রাসায়নিক", "chemical", "ধাতু", "metal", "গ্যাস", "gas"]),
        ("Biology, Body & Health", ["কোষ", "cell", "dna", "জিন", "gene", "ভিটামিন", "vitamin", "রোগ", "disease", "ভাইরাস", "virus", "ব্যাকটেরিয়া", "bacteria", "রক্ত", "blood", "হৃদ", "heart", "মস্তিষ্ক", "brain", "উদ্ভিদ", "plant", "প্রাণী", "animal", "পুষ্টি", "nutrition"]),
        ("Modern Science & Space", ["মহাকাশ", "space", "গ্রহ", "planet", "সূর্য", "sun", "চাঁদ", "moon", "উপগ্রহ", "satellite", "নাসা", "nasa"]),
    ],
    "computer-ict": [
        ("Number Systems & Logic", ["বাইনারি", "binary", "অক্টাল", "octal", "হেক্সা", "hexa", "লজিক গেট", "logic gate", "বুলিয়ান", "boolean"]),
        ("Hardware, Storage & Memory", ["হার্ডওয়্যার", "hardware", "ram", "rom", "মেমোরি", "memory", "cpu", "প্রসেসর", "processor", "হার্ড ডিস্ক", "ssd", "কীবোর্ড", "keyboard", "মনিটর", "monitor"]),
        ("Software & Programming", ["সফটওয়্যার", "software", "অপারেটিং সিস্টেম", "operating system", "প্রোগ্রাম", "program", "কম্পাইলার", "compiler", "ডাটাবেস", "database", "অ্যালগরিদম", "algorithm"]),
        ("Network, Internet & Security", ["ইন্টারনেট", "internet", "নেটওয়ার্ক", "network", "ওয়েব", "web", "ইমেইল", "email", "ভাইরাস", "virus", "হ্যাক", "hack", "প্রোটোকল", "protocol", "ip ", "www", "ব্রাউজার", "browser"]),
        ("Abbreviations & ICT Concepts", ["পূর্ণরূপ", "full form", "abbreviation", "ict", "তথ্য ও যোগাযোগ", "ডিজিটাল", "digital"]),
    ],
    "mathematical-reasoning": [
        ("Percentage, Profit & Interest", ["শতকরা", "percent", "লাভ", "profit", "ক্ষতি", "loss", "সুদ", "interest", "ছাড়", "discount"]),
        ("Ratio, Average & Proportion", ["অনুপাত", "ratio", "গড়", "average", "সমানুপাত", "proportion", "মিশ্রণ", "mixture"]),
        ("Time, Work & Speed", ["কাজ", "work", "গতি", "speed", "দূরত্ব", "distance", "সময়", "time", "ট্রেন", "train", "নৌকা", "boat"]),
        ("HCF, LCM & Number Theory", ["গসাগু", "hcf", "লসাগু", "lcm", "মৌলিক সংখ্যা", "prime", "ভাগশেষ", "remainder", "পূর্ণসংখ্যা"]),
        ("Algebra", ["বীজগণিত", "algebra", "সমীকরণ", "equation", "x =", "x=", "উৎপাদক", "factor", "সূচক", "log"]),
        ("Geometry & Mensuration", ["ত্রিভুজ", "triangle", "বৃত্ত", "circle", "আয়ত", "rectangle", "বর্গ", "square", "ক্ষেত্রফল", "area", "পরিসীমা", "perimeter", "কোণ", "angle", "ঘন", "cube", "সিলিন্ডার"]),
        ("Series, Probability & Age", ["ধারা", "series", "সম্ভাবনা", "probability", "বয়স", "age", "ক্রম", "sequence"]),
    ],
    "mental-ability": [
        ("Number & Letter Series", ["ধারা", "series", "পরবর্তী সংখ্যা", "next number", "অক্ষর", "letter"]),
        ("Coding-Decoding", ["কোড", "code", "coding", "decoding", "সাংকেতিক"]),
        ("Logic, Direction & Relations", ["দিক", "direction", "সম্পর্ক", "relation", "রক্তের", "blood relation", "যুক্তি", "logic", "সিলোজিজম", "syllogism"]),
        ("Ranking, Clock & Calendar", ["ক্রম", "ranking", "ঘড়ি", "clock", "ক্যালেন্ডার", "calendar", "বার", "সারি", "row"]),
        ("Analytical & Verbal Ability", ["বিশ্লেষণ", "analytical", "সাদৃশ্য", "analogy", "বিজোড়", "odd one", "বানান", "spelling"]),
    ],
    "ethics-governance": [
        ("Concepts & Thinkers", ["নৈতিকতা", "ethics", "মূল্যবোধ", "values", "কান্ট", "kant", "মিল", "mill", "রলস", "rawls", "সততা", "integrity", "ন্যায়", "justice"]),
        ("Good Governance & Institutions", ["সুশাসন", "good governance", "স্বচ্ছতা", "transparency", "জবাবদিহি", "accountability", "দুর্নীতি", "corruption", "আইনের শাসন", "rule of law", "দুদক", "acc", "মানবাধিকার", "human rights", "গণতন্ত্র", "democracy"]),
    ],
}
GENERAL_SUB = {tid: TITLE[tid] + " — General" for tid, _, _ in TOPICS}
GENERAL_SUB["bangla-language"] = "বাংলা ভাষা — সাধারণ"
GENERAL_SUB["bangla-literature"] = "বাংলা সাহিত্য — সাধারণ"

def pick_subtopic(topic_id, hay):
    for sub, kws in SUBTOPIC_RULES.get(topic_id, []):
        if any(k in hay for k in kws):
            return sub
    return GENERAL_SUB[topic_id]

def score_rules(topic_id, hay):
    return sum(1 for _, kws in SUBTOPIC_RULES.get(topic_id, []) for k in kws if k in hay)

BCS_SUBJECT_MAP = {
    "bangladesh": "bangladesh-affairs", "international": "international-affairs",
    "geography": "geography-environment", "science": "general-science",
    "ict": "computer-ict", "math": "mathematical-reasoning",
    "mental": "mental-ability", "ethics": "ethics-governance",
}

def classify_existing(q, source, content_topic_titles):
    hay = " ".join([q.get("question", "")] + list(q.get("options", [])) +
                   [q.get("explanation", "")]).lower()
    if source == "content":
        return "english-literature", content_topic_titles.get(q.get("topicId"), "English Literature — General")
    subj = q.get("topicId", "")
    if subj == "bangla":
        lang = score_rules("bangla-language", hay)
        lit = score_rules("bangla-literature", hay)
        tid = "bangla-language" if lang > lit else "bangla-literature"
        return tid, pick_subtopic(tid, hay)
    if subj == "english":
        lang = score_rules("english-language", hay)
        lit = score_rules("english-literature", hay)
        tid = "english-language" if lang > lit else "english-literature"
        return tid, pick_subtopic(tid, hay)
    tid = BCS_SUBJECT_MAP.get(subj, "bangladesh-affairs")
    return tid, pick_subtopic(tid, hay)

# ---------------------------------------------------------------- study groups
def study_group(s, source):
    title = s.get("title", "")
    low = title.lower()
    if "vocabulary" in low:
        return "Vocabulary"
    if s.get("id", "").startswith("topic-c-study-0") and s.get("id", "") <= "topic-c-study-07" \
            or "constitution" in low or "fundamental" in low or "reform proposals" in low:
        return "Constitution"
    if "high-yield map" in low or "last-minute" in low:
        return "Topic counts & high-yield"
    if "job exams" in low or "priorities" in low or "marks distribution" in low \
            or "where the questions" in low:
        return "Job analysis & priorities"
    if s.get("subject") in ("General Science", "Computer & ICT"):
        return "Science & ICT"
    return "Subject study"

# ---------------------------------------------------------------- chunk writer
def write_chunks(prefix, key, items):
    """Write items as prefix1.json..prefixN.json, each < MAX_BYTES. Returns names."""
    for old in glob.glob(os.path.join(ASSETS, prefix + "*.json")):
        os.remove(old)
    chunks, cur, cur_bytes = [], [], 64
    for it in items:
        n = len(json.dumps(it, ensure_ascii=False, separators=(",", ":")).encode()) + 1
        if cur and cur_bytes + n > MAX_BYTES:
            chunks.append(cur); cur, cur_bytes = [], 64
        cur.append(it); cur_bytes += n
    if cur or not chunks:
        chunks.append(cur)
    names = []
    for i, chunk in enumerate(chunks, 1):
        name = f"{prefix}{i}.json"
        with open(os.path.join(ASSETS, name), "w", encoding="utf-8") as f:
            json.dump({key: chunk}, f, ensure_ascii=False, separators=(",", ":"))
        names.append(name)
    return names

def load(p):
    with open(p, encoding="utf-8") as f:
        return json.load(f)

def main():
    content = load(os.path.join(ASSETS, "content.json"))
    content_topic_titles = {t["id"]: t["title"] for t in content["topics"]}
    existing = [("content", q) for q in content["mcqs"]]
    bcs_files = sorted(glob.glob(os.path.join(ASSETS, "bcs*.json")))
    for bf in bcs_files:
        existing += [("bcs", q) for q in load(bf)["questions"]]
    assert len(existing) == 4880, len(existing)

    # classify existing (exactly one topic/subtopic each; no double count)
    classification = {}
    for source, q in existing:
        tid, sub = classify_existing(q, source, content_topic_titles)
        classification[q["id"]] = [tid, sub]
    assert len(classification) == 4880

    seen_stems = {norm_stem(q["question"]) for _, q in existing}
    seen_ids = {q["id"] for _, q in existing}

    # priority: PDF A/C (extracted), online (written), PDF B vocabulary last
    sources = [("topic_pdf_a.json", "pdf-a"), ("topic_pdf_c.json", "pdf-c"),
               ("topic_online.json", "online"), ("topic_pdf_b.json", "pdf-b")]
    new_qs, report, accounting, study = [], {}, [], []
    topic_counts = []
    for fname, tag in sources:
        data = load(os.path.join(WORK, fname))
        accounting += data.get("accounting", [])
        if data.get("researchNotes"):
            accounting.append({"file": fname, "researchNotes": data["researchNotes"]})
        topic_counts += data.get("topicCounts", [])
        kept = dup_existing = dup_internal = invalid = 0
        before = set(seen_stems)
        for q in data.get("questions", []):
            opts = [str(o).strip() for o in q.get("options", [])]
            if len(opts) != 4 or q.get("answer") not in (0, 1, 2, 3) \
                    or not str(q.get("q", "")).strip() \
                    or len({o.lower() for o in opts}) != 4 or not all(opts):
                invalid += 1; continue
            stem = norm_stem(q["q"])
            if stem in seen_stems:
                if stem in before: dup_existing += 1
                else: dup_internal += 1
                continue
            tid = subject_id(q.get("subject"))
            if tid is None:
                invalid += 1; continue
            seen_stems.add(stem)
            qid = q["id"]
            if qid in seen_ids:
                qid = f"{tag}-{qid}"
            seen_ids.add(qid)
            tier = norm_tier(q.get("tier"))
            subtopic = (q.get("subtopic") or GENERAL_SUB[tid]).strip()
            # PDF-A subtopics are per-question ("Biotechnology — curd");
            # group by the head so subtopic counts are meaningful.
            if tag == "pdf-a" and " — " in subtopic:
                subtopic = subtopic.split(" — ")[0].strip()
            new_qs.append({
                "id": qid, "topicId": tid, "subtopic": subtopic,
                "question": str(q["q"]).strip(), "options": opts, "answer": q["answer"],
                "explanation": q.get("explanation", ""), "explanationBn": q.get("explanationBn", ""),
                "page": 0, "difficulty": "Hard" if tier == "High-yield" else "Medium",
                "source": "Topic Guru", "exams": norm_jobs(q.get("jobs")), "tier": tier,
            })
            kept += 1
        report[fname] = {"input": len(data.get("questions", [])), "kept": kept,
                         "dupVsExistingOrEarlier": dup_existing,
                         "dupInternal": dup_internal, "invalid": invalid}
        for s in data.get("studySections", []):
            tid = subject_id(s.get("subject")) or "bangladesh-affairs"
            study.append({
                "id": s["id"], "title": s.get("title", ""), "titleBn": s.get("titleBn", ""),
                "subject": TITLE[tid], "topicId": tid, "group": study_group(s, tag),
                "body": s.get("body", ""), "bodyBn": s.get("bodyBn", ""),
            })

    # topic defs with real counts (existing classified + new)
    sub_counts = {tid: collections.Counter() for tid, _, _ in TOPICS}
    sub_new = {tid: collections.Counter() for tid, _, _ in TOPICS}
    sub_existing = {tid: collections.Counter() for tid, _, _ in TOPICS}
    for tid, sub in classification.values():
        sub_counts[tid][sub] += 1; sub_existing[tid][sub] += 1
    for q in new_qs:
        sub_counts[q["topicId"]][q["subtopic"]] += 1
        sub_new[q["topicId"]][q["subtopic"]] += 1
    study_by_topic = collections.Counter(s["topicId"] for s in study)
    topic_defs = []
    for tid, title, title_bn in TOPICS:
        subs = [{"name": name, "count": n, "newCount": sub_new[tid][name],
                 "existingCount": sub_existing[tid][name]}
                for name, n in sub_counts[tid].most_common()]
        topic_defs.append({
            "id": tid, "title": title, "titleBn": title_bn,
            "questionCount": sum(sub_counts[tid].values()),
            "newCount": sum(sub_new[tid].values()),
            "existingCount": sum(sub_existing[tid].values()),
            "studyCount": study_by_topic[tid], "subtopics": subs,
        })

    # topicCounts rows: normalise subject to canonical id/title
    tc_out = []
    for r in topic_counts:
        tid = subject_id(r.get("subject"))
        tc_out.append({"subject": TITLE.get(tid, r.get("subject", "")), "topicId": tid or "",
                       "subtopic": r.get("subtopic", ""), "count": r.get("count", 0),
                       "note": r.get("note", "")})

    q_files = write_chunks("topicq", "questions", new_qs)
    s_files = write_chunks("study", "studySections", study)
    meta = {
        "existingQuestions": len(existing), "newQuestions": len(new_qs),
        "totalQuestions": len(existing) + len(new_qs),
        "studySections": len(study), "topicCountRows": len(tc_out),
        "questionFiles": q_files, "studyFiles": s_files,
        "dedupeReport": report, "accounting": accounting,
    }
    with open(os.path.join(ASSETS, "topic.json"), "w", encoding="utf-8") as f:
        json.dump({"meta": meta, "topicDefs": topic_defs, "topicCounts": tc_out,
                   "classification": classification}, f,
                  ensure_ascii=False, separators=(",", ":"))

    print(json.dumps({"report": report, "new": len(new_qs), "study": len(study),
                      "total": len(existing) + len(new_qs),
                      "qFiles": q_files, "sFiles": s_files}, ensure_ascii=False, indent=1))
    for d in topic_defs:
        print(f"{d['title']:28s} total={d['questionCount']:5d} existing={d['existingCount']:5d} "
              f"new={d['newCount']:5d} subtopics={len(d['subtopics']):3d} study={d['studyCount']}")
    for name in ["topic.json"] + q_files + s_files:
        print(name, os.path.getsize(os.path.join(ASSETS, name)))

if __name__ == "__main__":
    main()
