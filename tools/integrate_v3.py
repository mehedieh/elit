#!/usr/bin/env python3
"""Integrate v3 completeness data (authors, missing topics/extras, recovered
MCQs, author tags) from tools/data/ into app assets content.json.
Idempotent: safe to re-run. Nothing from the book is excluded: 635 printed
MCQ items = 608 in app + 27 exact duplicates merged (see work audit)."""
import json, os, re, copy
ROOT = os.path.expanduser("~/workspace/english-lit-app")
C = os.path.join(ROOT, "app/src/main/assets/content.json")
D = os.path.join(ROOT, "tools/data")
load = lambda p: json.load(open(p, encoding="utf-8"))
data = load(C)
authors = load(f"{D}/authors.json")
missing_topics = load(f"{D}/missing_topics.json")
extras = load(f"{D}/missing_extras.json")
recovered = load(f"{D}/mcqs_recovered.json")
tags = load(f"{D}/mcq_author_tags.json")

# --- author slug aliases (tag slug -> directory id) ---
ALIAS = {
 "percy-bysshe-shelley": "p-b-shelley", "philip-sidney": "sir-philip-sidney",
 "samuel-taylor-coleridge": "s-t-coleridge", "thomas-stearns-eliot": "t-s-eliot",
 "william-butler-yeats": "w-b-yeats", "walter-scott": "sir-walter-scott",
 "arthur-conan-doyle": "sir-arthur-conan-doyle", "goethe": "johann-wolfgang-von-goethe",
 "charles-darwin": "charles-robert-darwin",
}
def slug_fix(s):
    return ALIAS.get(s, s) if s else None

# --- authors named in MCQs but not in chapter directory: add entries ---
EXTRA_AUTHORS = [
 ("abul-kalam-azad","Abul Kalam Azad","1888–1958","The Modern Period","Indian","modern",
  [("India Wins Freedom","1959")],["First Education Minister of independent India."]),
 ("alex-haley","Alex Haley","1921–1992","The Postmodern Period","American","postmodern",
  [("Roots","1976"),("The Autobiography of Malcolm X","1965")],["Roots traces his family history back to Africa."]),
 ("alexander-solzhenitsyn","Alexander Solzhenitsyn","1918–2008","The Postmodern Period","Russian","postmodern",
  [("One Day in the Life of Ivan Denisovich","1962"),("The Gulag Archipelago","1973")],["Won the Nobel Prize in Literature in 1970."]),
 ("alfred-north-whitehead","Alfred North Whitehead","1861–1947","The Modern Period","English","modern",
  [("Process and Reality","1929")],["Philosopher who co-wrote Principia Mathematica with Bertrand Russell."]),
 ("charles-darwin-x","Charles Darwin","1809–1882","The Victorian Period","English","victorian",
  [("On the Origin of Species","1859")],["His theory of evolution changed science forever."]),
 ("franz-kafka","Franz Kafka","1883–1924","The Modern Period","Czech","modern",
  [("The Metamorphosis","1915"),("The Trial","1925")],["Kafkaesque means nightmarish and absurd, like his stories."]),
 ("gustave-flaubert","Gustave Flaubert","1821–1880","The Victorian Period","French","victorian",
  [("Madame Bovary","1857")],["A master of realism who polished every sentence."]),
 ("guy-de-maupassant","Guy de Maupassant","1850–1893","The Victorian Period","French","victorian",
  [("Boule de Suif","1880")],["One of the greatest short-story writers ever."]),
 ("j-k-galbraith","J. K. Galbraith","1908–2006","The Postmodern Period","Canadian-American","postmodern",
  [("The Affluent Society","1958")],["Economist famous for The Affluent Society."]),
 ("james-shirley","James Shirley","1596–1666","The Jacobean Period","English","jacobean",
  [("The Lady of Pleasure","1635")],["A leading Caroline dramatist."]),
 ("julian-barnes","Julian Barnes","1946–","The Postmodern Period","English","postmodern",
  [("Flaubert's Parrot","1984"),("The Sense of an Ending","2011")],["Won the Booker Prize for The Sense of an Ending."]),
 ("kazi-nazrul-islam","Kazi Nazrul Islam","1899–1976","The Modern Period","Bengali","modern",
  [("Bidrohi","1922"),("Agnibina","1922")],["The Rebel Poet and national poet of Bangladesh."]),
 ("khaled-hosseini","Khaled Hosseini","1965–","The Postmodern Period","Afghan-American","postmodern",
  [("The Kite Runner","2003"),("A Thousand Splendid Suns","2007")],["His novels bring modern Afghanistan to life."]),
 ("kuldip-nayar","Kuldip Nayar","1923–2018","The Postmodern Period","Indian","postmodern",
  [("Between the Lines","1969")],["Famous Indian journalist and columnist."]),
 ("langston-hughes","Langston Hughes","1901–1967","The Modern Period","American","modern",
  [("The Weary Blues","1926")],["A leading voice of the Harlem Renaissance."]),
 ("lewis-carroll","Lewis Carroll","1832–1898","The Victorian Period","English","victorian",
  [("Alice's Adventures in Wonderland","1865"),("Through the Looking-Glass","1871")],["Real name Charles Lutwidge Dodgson, a mathematics teacher."]),
 ("lord-denning","Lord Denning","1899–1999","The Postmodern Period","English","postmodern",
  [("The Due Process of Law","1980")],["One of England's most famous judges."]),
 ("marjorie-kinnan-rawlings","Marjorie Kinnan Rawlings","1896–1953","The Modern Period","American","modern",
  [("The Yearling","1938")],["Won the Pulitzer Prize for The Yearling."]),
 ("nissim-ezekiel","Nissim Ezekiel","1924–2004","The Postmodern Period","Indian","postmodern",
  [("A Time to Change","1952")],["A founder of modern Indian poetry in English."]),
 ("r-d-blackmore","R. D. Blackmore","1825–1900","The Victorian Period","English","victorian",
  [("Lorna Doone","1869")],["Lorna Doone is his best-known romance."]),
 ("ralph-hodgson","Ralph Hodgson","1871–1962","The Modern Period","English","modern",
  [("The Last Blackbird","1907")],["A Georgian poet known for animal poems."]),
 ("richard-francis-burton","Richard Francis Burton","1821–1890","The Victorian Period","English","victorian",
  [("The Arabian Nights (translation)","1885")],["Explorer and translator of the Arabian Nights."]),
 ("syed-amir-ali","Syed Ameer Ali","1849–1928","The Victorian Period","Indian","victorian",
  [("The Spirit of Islam","1891")],["A leading Muslim scholar and jurist."]),
 ("vikram-seth","Vikram Seth","1952–","The Postmodern Period","Indian","postmodern",
  [("A Suitable Boy","1993"),("The Golden Gate","1986")],["A Suitable Boy is one of the longest novels in English."]),
 ("vladimir-lenin","Vladimir Lenin","1870–1924","The Modern Period","Russian","modern",
  [("What Is to Be Done?","1902")],["Leader of the Russian Revolution of 1917."]),
 ("william-gladstone","William Gladstone","1809–1898","The Victorian Period","English","victorian",
  [("Studies on Homer","1858")],["Four times Prime Minister of Britain."]),
]
have = {a["id"] for a in authors}
for aid, name, dates, period, nat, topic, works, facts in EXTRA_AUTHORS:
    if aid in have or aid.endswith("-x"):
        continue
    wtxt = ", ".join(w[0] for w in works)
    authors.append({
        "id": aid, "name": name, "dates": dates, "period": period,
        "nationality": nat,
        "works": [{"title": t, "year": y} for t, y in works],
        "facts": facts + [f"Remember {name} with {works[0][0]}."],
        "explanationEn": f"Meet {name} ({dates}), a name that comes up in exam questions. "
                         f"Start with {wtxt}. {facts[0]}",
        "explanationBn": f"{name} ({dates}) পরীক্ষায় আসা একটি পরিচিত নাম। "
                         f"প্রথমে {wtxt} মনে রাখুন, তারপর মূল তথ্যটি যোগ করুন।",
        "topicId": topic})
authors.sort(key=lambda a: a["name"].lower())
data["authors"] = authors
author_ids = {a["id"] for a in authors}

# --- topics: add missing ---
topic_ids = {t["id"] for t in data["topics"]}
for t in missing_topics:
    if t["id"] not in topic_ids:
        data["topics"].append(t); topic_ids.add(t["id"])

# --- MCQs: tag existing + add recovered ---
for m in data["mcqs"]:
    m["authorId"] = slug_fix(tags.get(m["id"]))
mcq_ids = {m["id"] for m in data["mcqs"]}
for m in recovered:
    m = copy.deepcopy(m)
    m["authorId"] = slug_fix(m.get("authorId"))
    if m["id"] not in mcq_ids:
        data["mcqs"].append(m); mcq_ids.add(m["id"])
for m in data["mcqs"]:
    if m.get("authorId") and m["authorId"] not in author_ids:
        print("WARN unresolved authorId", m["authorId"], m["id"])
        m["authorId"] = None

# --- extras: quotes / epithets arrays for Reference UI ---
data["quotes"] = extras["quotes"]
data["epithets"] = extras["epithets"]

# --- flashcards: quotes, epithets, figures (dedup by front) ---
fronts = {f["front"].strip().lower() for f in data["flashcards"]}
n = len(data["flashcards"])
def add_card(front, back, category, page=190):
    global n
    if front.strip().lower() in fronts or not front.strip() or not back.strip():
        return
    n += 1
    data["flashcards"].append({"id": f"f{n:03d}", "front": front, "back": back,
                                "category": category, "page": page})
    fronts.add(front.strip().lower())
for q in extras["quotes"]:
    who = q["author"] + (f" — {q['work']}" if q.get("work") else "")
    add_card(f"Who said: “{q['text']}”", who, "Famous Quotations", 191)
for e in extras["epithets"]:
    add_card(f"{e['person']} — title/epithet?", e["title"], "Titles & Epithets", 189)
    add_card(f"Who is called “{e['title']}”?", e["person"], "Titles & Epithets", 189)
for fg in extras["figures"]:
    add_card(f"What is {fg['name']}?",
             fg["definition"] + (f" Example: {fg['example']}" if fg.get("example") else ""),
             "Figures of Speech", 220)
for a in authors:
    if a["works"]:
        add_card(f"{a['name']} — major work?",
                 ", ".join(w["title"] + (f" ({w['year']})" if w.get("year") else "")
                           for w in a["works"][:4]),
                 "Authors", 100)

# --- facts: add missing ---
fact_texts = {f["text"].strip().lower() for f in data["facts"]}
for t in extras["facts"]:
    if t.strip().lower() not in fact_texts:
        data["facts"].append({"text": t, "page": 190, "status": "Ready to learn"})
        fact_texts.add(t.strip().lower())
for fg in extras["figures"]:
    t = f"{fg['name']}: {fg['definition']}"
    if t.lower() not in fact_texts:
        data["facts"].append({"text": t, "page": 220, "status": "Ready to learn"})
        fact_texts.add(t.lower())

# --- timeline: dated works by every author (dedup year+title) ---
tl = {(x["year"], x["title"].lower()) for x in data["timeline"]}
for a in authors:
    for w in a["works"]:
        y = str(w.get("year", "")).strip()
        if re.fullmatch(r"\d{4}", y):
            title = f"{w['title']} — {a['name']}"
            if (y, title.lower()) not in tl:
                data["timeline"].append({"year": y, "title": title,
                    "detail": f"{a['name']}, {a['period']}.", "page": 100})
                tl.add((y, title.lower()))
data["timeline"].sort(key=lambda x: int(x["year"]) if str(x["year"]).isdigit() else 9999)

data["meta"]["note"] = ("Welcome to ELit! Learn every topic and author in English and Bangla, "
    "practise past exam questions with friendly explanations, and revise with flashcards, "
    "a timeline, quotations and quick facts — all offline, at your own pace.")
json.dump(data, open(C, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print(f"topics={len(data['topics'])} authors={len(data['authors'])} mcqs={len(data['mcqs'])} "
      f"flashcards={len(data['flashcards'])} timeline={len(data['timeline'])} "
      f"facts={len(data['facts'])} quotes={len(data['quotes'])} epithets={len(data['epithets'])}")
