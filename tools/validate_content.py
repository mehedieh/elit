#!/usr/bin/env python3
"""Validate app/src/main/assets/content.json against the SPEC schema."""
import json, os, re, sys, collections
ROOT = os.path.expanduser("~/workspace/english-lit-app")
path = os.path.join(ROOT, "app/src/main/assets/content.json")
data = json.load(open(path, encoding="utf-8"))
errors = []
def chk(cond, msg):
    if not cond: errors.append(msg)

VER = {"Ready to learn","Check the spelling","Careful: dates may vary",
       "Careful: double-check this one","Learn with care"}
BANNED = ["source book","the book mentions","book states","according to",
          "the pdf","verification","verified from","externally",
          "mojibake","handbook","sharif"]
LEGACY = set("†‡ˆ‰Š‹ŒŽ•˜™š›œžŸ¡¢£¤¥¦§¨©ª«¬®¯°±²³´µ¶·¸¹º»¼½¾¿")

topics = data["topics"]; topic_ids = [t["id"] for t in topics]
chk(len(topic_ids) == len(set(topic_ids)), "duplicate topic ids")
for t in topics:
    for k in ("id","title","period","category","intro","english","bangla","facts",
              "authors","examNotes","confused","terms","pageStart","pageEnd","status"):
        chk(k in t, f"topic {t.get('id')} missing {k}")
    chk(t["status"] in VER, f"topic {t['id']} bad status {t['status']}")
    chk(1 <= t["pageStart"] <= t["pageEnd"] <= 250, f"topic {t['id']} bad pages")
    chk(5 <= len(t["facts"]) <= 14, f"topic {t['id']} facts={len(t['facts'])}")
    chk(any("\u0980" <= c <= "\u09ff" for c in t["bangla"]), f"topic {t['id']} bangla has no Bangla script")
    chk(not any(c in LEGACY for c in t["english"] + t["bangla"]), f"topic {t['id']} contains legacy glyphs")

mcqs = data["mcqs"]; seen = set()
for m in mcqs:
    chk(m["topicId"] in topic_ids, f"{m['id']} unknown topicId {m['topicId']}")
    chk(len(m["options"]) == 4 and all(o.strip() for o in m["options"]), f"{m['id']} options")
    chk(m["answer"] in (0,1,2,3), f"{m['id']} answer index")
    chk(1 <= m["page"] <= 250, f"{m['id']} page")
    chk(m["difficulty"] in ("Easy","Medium","Hard"), f"{m['id']} difficulty")
    chk(not any(c in LEGACY for c in m["question"] + " ".join(m["options"])), f"{m['id']} legacy glyphs")
    key = re.sub(r"[^a-z0-9]", "", (m["question"]+"|"+"|".join(m["options"])+"|"+str(m["answer"])).lower())
    chk(key not in seen, f"{m['id']} duplicate question"); seen.add(key)

for name in ("flashcards","timeline","facts"):
    for i, x in enumerate(data[name]):
        chk(1 <= x["page"] <= 250, f"{name}[{i}] page {x['page']}")
for f in data["facts"]:
    chk(f["status"] in VER, f"fact bad status {f}")
pages = data["pages"]
chk([p["page"] for p in pages] == list(range(2,250)), "pages must be PDF 2..249 in order")

blob = open(path, encoding="utf-8").read().lower()
for term in BANNED:
    chk(term not in blob, f"banned phrase in content.json: {term!r}")
authors = data.get("authors", [])
author_ids = [a["id"] for a in authors]
chk(len(author_ids) == len(set(author_ids)), "duplicate author ids")
for a in authors:
    chk(a["topicId"] in topic_ids, f"author {a['id']} bad topicId")
    chk(any("\u0980" <= c <= "\u09ff" for c in a["explanationBn"]), f"author {a['id']} no Bangla")
for m in mcqs:
    if m.get("authorId"):
        chk(m["authorId"] in author_ids, f"{m['id']} authorId {m['authorId']} unresolved")
chk(len(data.get("quotes",[])) > 200, "quotes missing")
chk(len(data.get("epithets",[])) > 80, "epithets missing")
print(f"authors={len(authors)} quotes={len(data.get('quotes',[]))} epithets={len(data.get('epithets',[]))}")
print(f"topics={len(topics)} mcqs={len(mcqs)} flashcards={len(data['flashcards'])} "
      f"timeline={len(data['timeline'])} facts={len(data['facts'])} pages={len(pages)} "
      f"size={os.path.getsize(path)/1e6:.2f}MB")
print("mcq topics:", dict(collections.Counter(m['topicId'] for m in mcqs)))
print("difficulty:", dict(collections.Counter(m['difficulty'] for m in mcqs)))
if errors:
    print("FAIL", len(errors)); [print(" -", e) for e in errors[:50]]; sys.exit(1)
print("VALIDATION PASSED")
