#!/usr/bin/env python3
"""Build assets/bcs.json from work/bcs_*.json question files + subject reading.

Re-runnable. Questions: {bcs, subject, question, options[4], answer,
explanation, explanationBn}. Deduplicated by normalised question+options.
Honest counts printed per exam/subject; exams with no collected questions
still listed with their held date (labelled in note)."""
import json, os, re, glob, collections

ROOT = os.path.expanduser("~/workspace/english-lit-app")

EXAMS = [
    # number, date, type, totalQuestions, minutes, note
    (35, "6 March 2015", "General", 200, 120, ""),
    (36, "8 January 2016", "General", 200, 120, ""),
    (37, "30 September 2016", "General", 200, 120, ""),
    (38, "29 December 2017", "General", 200, 120, ""),
    (39, "3 August 2018", "Special", 100, 60, "Special BCS (Health) — general part included; medical part excluded."),
    (40, "3 May 2019", "General", 200, 120, ""),
    (41, "19 March 2021", "General", 200, 120, ""),
    (42, "26 February 2021", "Special", 100, 60, "Special BCS (Health) — general part included; medical part excluded."),
    (43, "29 October 2021", "General", 200, 120, ""),
    (44, "27 May 2022", "General", 200, 120, ""),
    (45, "19 May 2023", "General", 200, 120, ""),
    (46, "26 April 2024", "General", 200, 120, ""),
    (47, "19 September 2025", "General", 200, 120, ""),
    (48, "18 July 2025", "Special", 100, 60, "Special BCS (Health) — general part included; medical part excluded."),
    (49, "10 October 2025", "Special", 100, 60, "Special BCS (Education) — general part included; subject part excluded."),
    (50, "30 January 2026", "General", 200, 120, ""),
    (51, "11 December 2026", "Special", 100, 60, "Special BCS (Medical/Dental) — general part included; medical part excluded."),
]

SUBJECTS = [
    dict(id="bangla", title="Bangla Language & Literature", banglaTitle="বাংলা ভাষা ও সাহিত্য", marks=35,
         focus=["বানান ও শুদ্ধি", "সন্ধি, সমাস, কারক, উপসর্গ-প্রত্যয়", "প্রাচীন ও মধ্যযুগের সাহিত্য",
                "রবীন্দ্রনাথ, নজরুল, বঙ্কিম, শরৎচন্দ্র", "আধুনিক কবি-সাহিত্যিক ও বিখ্যাত গ্রন্থ", "ছদ্মনাম ও উপাধি"],
         reading=[
             dict(heading="How Bangla is tested (35 marks)",
                  body="Bangla is the joint-highest scoring subject. Roughly half is grammar (ব্যাকরণ): spelling, sandhi, samas, karak, upasarga-pratyaya, sentence correction, terminology and synonyms/antonyms. The other half is literature: ancient and medieval texts (চর্যাপদ, শ্রীকৃষ্ণকীর্তন, মঙ্গলকাব্য), then Rabindranath, Nazrul, Bankim, Sarat Chandra, Jasimuddin, Jibanananda and modern writers — who wrote what, pen names, titles and famous lines. Learn grammar by rules with examples, and literature by author-work pairs; examiners repeat both.",
                  bodyBn="বাংলা সবচেয়ে বেশি নম্বরের বিষয়গুলোর একটি। প্রায় অর্ধেক ব্যাকরণ আর অর্ধেক সাহিত্য। ব্যাকরণ নিয়ম-উদাহরণে, সাহিত্য লেখক-গ্রন্থ জোড়া ধরে পড়লে প্রশ্ন কমন পড়ে।"),
             dict(heading="Grammar traps that repeat",
                  body="Watch ষ/স/শ and ণ/ন spelling rules, ি/ী and ু/ূ length, sandhi of common words, samas identification (দ্বন্দ্ব, কর্মধারয়, বহুব্রীহি, তৎপুরুষ), karak-vibhakti in sentences, and correct sentence choice. Terminology questions (পরিভাষা) ask the Bangla term for an English word. Practise by reading each option aloud — the correct one usually sounds like standard written Bangla.",
                  bodyBn="বানান, সন্ধি, সমাস, কারক আর শুদ্ধ বাক্য বারবার আসে। প্রতিটি বিকল্প পড়ে শুনলে শুদ্ধটি আলাদা করা সহজ হয়।"),
             dict(heading="Literature map",
                  body="Anchor the timeline: চর্যাপদ (প্রাচীন), শ্রীকৃষ্ণকীর্তন ও মঙ্গলকাব্য (মধ্যযুগ), ফোর্ট উইলিয়াম ও ঈশ্বরচন্দ্র বিদ্যাসাগর (গদ্যের সূচনা), বঙ্কিমচন্দ্র (উপন্যাস), রবীন্দ্রনাথ (সব শাখা), নজরুল (বিদ্রোহী কবিতা), তারপর জীবনানন্দ, জসীমউদ্দীন, মানিক, বিভূতিভূষণ, শওকত ওসমান, সৈয়দ শামসুল হক, হুমায়ূন আহমেদ. For each author fix 3–5 famous works, one pen name/title, and one famous line.",
                  bodyBn="প্রতিটি লেখকের ৩–৫টি বিখ্যাত গ্রন্থ, একটি ছদ্মনাম/উপাধি আর একটি বিখ্যাত পঙ্‌ক্তি মুখস্থ রাখুন।"),
         ]),
    dict(id="english", title="English Language & Literature", banglaTitle="ইংরেজি ভাষা ও সাহিত্য", marks=35,
         focus=["Grammar: tense, voice, narration, preposition", "Synonym/antonym, idioms, spelling",
                "Literature: Shakespeare to modern", "Quotations and who wrote what", "Sentence correction"],
         reading=[
             dict(heading="How English is tested (35 marks)",
                  body="About half grammar and vocabulary, half literature. Grammar repeats: subject-verb agreement, tense, passive voice, narration, prepositions, articles, conditionals, right form of verbs, sentence correction and transformation. Vocabulary: synonyms, antonyms, idioms, one-word substitution and spelling. Literature: period dates, Shakespeare, Romantic and Victorian poets, novelists, famous quotations, characters and pen names.",
                  bodyBn="ইংরেজিতে ব্যাকরণ-শব্দভাণ্ডার আর সাহিত্য প্রায় সমান। নিয়মের পাশাপাশি লেখক-গ্রন্থ ও উক্তি মুখস্থ জরুরি।"),
             dict(heading="Grammar approach",
                  body="Read the whole sentence before choosing. Find the subject and verb first, then check tense consistency and preposition pairs (good at, depend on, refrain from). In correction questions, three options usually break one clear rule each — eliminate by rule, not by feel. Idioms are pure memory: learn 10 a day with a sentence of your own.",
                  bodyBn="বাক্য পুরোটা পড়ে কর্তা-ক্রিয়া ধরুন, তারপর নিয়ম মিলিয়ে বিকল্প বাদ দিন।"),
             dict(heading="Literature approach",
                  body="Fix the period ladder (Old, Middle, Renaissance/Elizabethan, Jacobean, Restoration, Augustan, Romantic, Victorian, Modern) with dates. For Shakespeare know the major tragedies/comedies and famous lines. Pair every famous work with its author and one character. Quotations give free marks if you revise them weekly.",
                  bodyBn="যুগের ধারাবাহিকতা তারিখসহ, শেক্সপিয়রের নাটক আর বিখ্যাত উক্তি নিয়মিত ঝালাই করুন।"),
         ]),
    dict(id="bangladesh", title="Bangladesh Affairs", banglaTitle="বাংলাদেশ বিষয়াবলি", marks=30,
         focus=["মুক্তিযুদ্ধ ও বঙ্গবন্ধু", "সংবিধান ও সরকার ব্যবস্থা", "ইতিহাস: প্রাচীন থেকে আধুনিক",
                "অর্থনীতি, কৃষি, শিল্প", "জনসংখ্যা, জাতিগোষ্ঠী, সংস্কৃতি"],
         reading=[
             dict(heading="How Bangladesh Affairs is tested (30 marks)",
                  body="History, Liberation War, constitution and government, economy, agriculture, population and culture. Dates around 1947, 1952, 1966, 1969, 1970 and 1971 are near-certain. Constitution articles on rights, parliament, president, judiciary and local government repeat often. Keep a one-page timeline and update current facts (budget, census, projects) before the exam.",
                  bodyBn="মুক্তিযুদ্ধ, সংবিধান আর ইতিহাসের তারিখ সবচেয়ে বেশি আসে। একটি টাইমলাইন ধরে পড়ুন।"),
             dict(heading="High-yield clusters",
                  body="Language movement and Ekushey, Six Points, Mass Upsurge, 7 March speech, Mujibnagar government, sector commanders, surrender of 16 December. Geography-linked facts (rivers, haor, Sundarbans) overlap with the geography subject. Economy: main exports, remittance, agriculture crops and seasons, major bridges and power plants.",
                  bodyBn="ভাষা আন্দোলন থেকে বিজয় দিবস পর্যন্ত ধারাবাহিক ঘটনা আর অর্থনীতির মূল তথ্য বারবার আসে।"),
         ]),
    dict(id="international", title="International Affairs", banglaTitle="আন্তর্জাতিক বিষয়াবলি", marks=20,
         focus=["জাতিসংঘ ও আন্তর্জাতিক সংস্থা", "বিশ্ব ইতিহাস ও যুদ্ধ", "ভূ-রাজনীতি ও জোট",
                "পুরস্কার, সম্মেলন, চুক্তি", "সাম্প্রতিক বিশ্ব ঘটনা"],
         reading=[
             dict(heading="How International Affairs is tested (20 marks)",
                  body="UN and its agencies (headquarters, founding years, current heads), world history turning points, treaties, alliances, Nobel and other prizes, famous straits/canals, and recent global events. Learn organisations as a table: name, HQ city, founded, head. Current-affairs questions reward reading a newspaper summary weekly.",
                  bodyBn="জাতিসংঘ ও সংস্থাগুলো ছক আকারে — সদর দপ্তর, প্রতিষ্ঠা, প্রধান — মুখস্থ করুন।"),
             dict(heading="Traps",
                  body="Similar names (UNESCO/UNICEF/UNDP), HQ cities that are not capitals (Geneva, The Hague, Vienna), and founding years close together. For treaties, fix year + parties + subject as one unit.",
                  bodyBn="একই রকম নাম আর সদর দপ্তরের শহর নিয়ে বিভ্রান্তি তৈরি করা হয় — ছক ধরে আলাদা করুন।"),
         ]),
    dict(id="geography", title="Geography, Environment & Disaster", banglaTitle="ভূগোল, পরিবেশ ও দুর্যোগ", marks=10,
         focus=["বাংলাদেশের নদী, হাওর, পাহাড়", "জলবায়ু ও ঋতু", "দুর্যোগ ব্যবস্থাপনা",
                "বিশ্ব ভূগোল: মহাদেশ, সাগর, পর্বত", "পরিবেশ ও টেকসই উন্নয়ন"],
         reading=[
             dict(heading="How Geography is tested (10 marks)",
                  body="Bangladesh physical geography first: river system (Padma, Meghna, Jamuna and tributaries), haor and beel, hills of Chattogram and Sylhet, coast and islands, climate and monsoon. Then disaster management (cyclone, flood, earthquake, early warning) and environment (Sundarbans, biodiversity, climate change). World geography asks capitals, straits, deserts, mountains and oceans.",
                  bodyBn="নদী-হাওর-পাহাড় আর দুর্যোগ ব্যবস্থাপনা থেকে প্রশ্ন বেশি আসে; মানচিত্র দেখে পড়ুন।"),
         ]),
    dict(id="science", title="General Science", banglaTitle="সাধারণ বিজ্ঞান", marks=15,
         focus=["পদার্থ: একক, গতি, আলো, শব্দ", "রসায়ন: মৌল, যৌগ, pH", "জীববিজ্ঞান: কোষ, মানবদেহ, রোগ",
                "খাদ্য ও পুষ্টি", "দৈনন্দিন বিজ্ঞান"],
         reading=[
             dict(heading="How Science is tested (15 marks)",
                  body="School-level physics, chemistry and biology applied to daily life: units and measurements, light and sound, electricity basics, elements and compounds, acids/bases and pH, human body systems, vitamins and deficiency diseases, plants and photosynthesis. Formula questions are simple — know speed, density, work and Ohm's law cold.",
                  bodyBn="স্কুল পর্যায়ের বিজ্ঞানই আসে; একক, pH, ভিটামিন আর মানবদেহের মূল তথ্য ঝালাই করুন।"),
         ]),
    dict(id="ict", title="Computer & ICT", banglaTitle="কম্পিউটার ও তথ্যপ্রযুক্তি", marks=15,
         focus=["হার্ডওয়্যার ও সফটওয়্যার", "নেটওয়ার্ক ও ইন্টারনেট", "নম্বর সিস্টেম ও লজিক গেট",
                "ডেটাবেজ ও প্রোগ্রামিং ধারণা", "AI, IoT, সাইবার নিরাপত্তা"],
         reading=[
             dict(heading="How ICT is tested (15 marks)",
                  body="Computer fundamentals, number systems (binary/decimal/hex conversion), logic gates, networking (LAN/WAN, protocols, IP), internet and web terms, database basics, and newer topics: AI, IoT, cloud, cyber security. Abbreviations are free marks — learn full forms in batches. Practise number conversions until they are automatic.",
                  bodyBn="নম্বর রূপান্তর আর পূর্ণরূপ অনুশীলনে আয়ত্ত করুন; AI/IoT-এর মতো নতুন বিষয়ও আসছে।"),
         ]),
    dict(id="math", title="Mathematical Reasoning", banglaTitle="গাণিতিক যুক্তি", marks=15,
         focus=["শতকরা, লাভ-ক্ষতি, সুদ", "অনুপাত, গড়, বয়স", "বীজগণিত ও সমীকরণ",
                "জ্যামিতি ও পরিমিতি", "ধারা ও সম্ভাবনা"],
         reading=[
             dict(heading="How Math is tested (15 marks)",
                  body="Arithmetic dominates: percentage, profit-loss, interest, ratio, average, age, work-time, speed-distance. Then algebra (factorisation, equations, indices/log) and geometry/mensuration. Speed matters more than difficulty: learn shortcuts, estimate options, and skip-and-return on long calculations. Practise 20 questions timed every day.",
                  bodyBn="পাটিগণিতই বেশি; শর্টকাট শিখে প্রতিদিন সময় ধরে অনুশীলন করুন।"),
         ]),
    dict(id="mental", title="Mental Ability", banglaTitle="মানসিক দক্ষতা", marks=15,
         focus=["সংখ্যা ও বর্ণ ধারা", "কোডিং-ডিকোডিং", "রক্তের সম্পর্ক ও দিক",
                "ঘড়ি, ক্যালেন্ডার, আসন বিন্যাস", "যুক্তি ও সিদ্ধান্ত"],
         reading=[
             dict(heading="How Mental Ability is tested (15 marks)",
                  body="Series (number and letter), coding-decoding, blood relations, direction sense, clock and calendar, seating arrangement, odd-one-out and logical deduction. These are pattern skills: solve previous questions by type until the pattern jumps out. Draw small diagrams for relations, directions and seating instead of holding them in your head.",
                  bodyBn="ধারা, কোডিং, সম্পর্ক আর দিক — ধরন ধরে অনুশীলন করলেই প্যাটার্ন ধরা পড়ে।"),
         ]),
    dict(id="ethics", title="Ethics, Values & Good Governance", banglaTitle="নৈতিকতা, মূল্যবোধ ও সুশাসন", marks=10,
         focus=["নৈতিকতার ধারণা ও দার্শনিক", "সুশাসনের উপাদান", "দুর্নীতি ও প্রতিকার",
                "মূল্যবোধ শিক্ষা", "প্রশাসনিক নৈতিকতা"],
         reading=[
             dict(heading="How Ethics is tested (10 marks)",
                  body="Concepts of ethics and values, major thinkers (Socrates, Plato, Aristotle, Kant, Mill), good governance elements (transparency, accountability, rule of law, participation), corruption and its remedies, and administrative ethics. Definitions repeat — learn each term with one example. Scenario questions reward the most honest, public-interest option.",
                  bodyBn="সংজ্ঞা উদাহরণসহ শিখুন; পরিস্থিতিমূলক প্রশ্নে জনস্বার্থের বিকল্পটিই সাধারণত সঠিক।"),
         ]),
]

SUBJECT_IDS = {s["id"] for s in SUBJECTS}
ALIASES = {
    "bangla-literature": "bangla", "bangla-language": "bangla",
    "english-literature": "english", "english-language": "english",
    "gk": "bangladesh", "general-knowledge": "bangladesh",
    "bangladesh-affairs": "bangladesh", "international-affairs": "international",
    "computer": "ict", "technology": "ict", "mathematics": "math",
    "mental-ability": "mental", "ethics-values": "ethics",
    "environment": "geography", "disaster": "geography",
}

def ord_suffix(n):
    return "th" if 11 <= n % 100 <= 13 else {1:"st",2:"nd",3:"rd"}.get(n % 10, "th")

def norm(q, opts):
    return re.sub(r"[^a-z0-9\u0980-\u09ff]", "", (q + "|" + "|".join(opts)).lower())

def main():
    questions, seen = [], set()
    per_exam, per_subject = collections.Counter(), collections.Counter()
    for path in sorted(glob.glob(os.path.join(ROOT, "work", "bcs_*.json"))):
        if "notes" in path:
            continue
        try:
            rows = json.load(open(path, encoding="utf-8"))
        except Exception as e:
            print("skip", path, e); continue
        for r in rows:
            bcs = int(r.get("bcs", 0))
            subject = ALIASES.get(str(r.get("subject", "")).strip().lower(),
                                  str(r.get("subject", "")).strip().lower())
            opts = [str(o).strip() for o in r.get("options", [])]
            q = str(r.get("question", "")).strip()
            ans = r.get("answer")
            if bcs < 35 or bcs > 51 or subject not in SUBJECT_IDS:
                continue
            if len(opts) != 4 or not all(opts) or not q or ans not in (0, 1, 2, 3):
                continue
            key = norm(q, opts)
            if key in seen:
                continue
            seen.add(key)
            per_exam[bcs] += 1
            per_subject[subject] += 1
            questions.append({
                "id": f"bcs{bcs}-{subject}-{per_exam[bcs]:03d}",
                "topicId": subject,
                "question": q,
                "options": opts,
                "answer": ans,
                "explanation": str(r.get("explanation", "")).strip(),
                "explanationBn": str(r.get("explanationBn", "")).strip(),
                "page": 0,
                "difficulty": "Medium",
                "source": "",
                "exams": [f"bcs{bcs}"],
                "tier": f"{bcs}{ord_suffix(bcs)} BCS",
            })
    exams = []
    for number, date, typ, total, minutes, note in EXAMS:
        count = per_exam.get(number, 0)
        extra = f"{count} questions included in the app." if count else \
            "Questions for this exam are being added."
        exams.append({
            "number": number, "title": f"{number}{ord_suffix(number)} BCS Preliminary",
            "date": date, "type": typ, "totalQuestions": total,
            "minutes": minutes, "note": (note + " " + extra).strip(),
        })
    out = {"exams": exams, "subjects": SUBJECTS, "questions": questions}
    dest = os.path.join(ROOT, "app/src/main/assets/bcs.json")
    with open(dest, "w", encoding="utf-8") as f:
        json.dump(out, f, ensure_ascii=False, separators=(",", ":"))
    print(f"total={len(questions)} size={os.path.getsize(dest)/1e6:.2f}MB")
    print("per exam:", dict(sorted(per_exam.items())))
    print("per subject:", dict(per_subject))

if __name__ == "__main__":
    main()
