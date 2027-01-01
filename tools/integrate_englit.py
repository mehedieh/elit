#!/usr/bin/env python3
"""Integrate English Literature 10-part plan content.

Reads work/englit_{a,b,c}_questions.json + _study.json, deduplicates
against every existing question (content/bcs/topicq), appends new
questions to topicq11.json (Store loads topicq1..12) and study
sections to study2.json, and updates topic.json english-literature
counts/subtopics. Re-runnable: removes previous englit* ids first.
"""
import json, re, collections, pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
A = ROOT / "app/src/main/assets"
W = ROOT / "work"

def load(p, default):
    return json.loads(p.read_text()) if p.exists() else default

def norm(q):
    return re.sub(r"[^a-z0-9]+", " ", q.lower()).strip()

# existing questions
existing = []
c = load(A / "content.json", {})
existing += c.get("mcqs", [])
for part in ["bcs.json", "bcs2.json", "bcs3.json", "bcs4.json"]:
    existing += load(A / part, {}).get("questions", [])
topic_parts = {}
for i in range(1, 13):
    d = load(A / f"topicq{i}.json", {"questions": []})
    topic_parts[i] = [q for q in d.get("questions", [])
                      if not q["id"].startswith("englit")]
    existing += topic_parts[i]
seen = {norm(q["question"]) for q in existing}
seen_ids = {q["id"] for q in existing}

new_q, dropped = [], 0
for part in "abc":
    d = load(W / f"englit_{part}_questions.json", {"questions": []})
    for q in d["questions"]:
        if norm(q["question"]) in seen or q["id"] in seen_ids:
            dropped += 1
            continue
        q["tier"] = {"★★★ high-yield": "High-yield",
                     "★ repeated-style": "Repeated ★",
                     "★★ important": "Important"}.get(q.get("tier", ""), q.get("tier", ""))
        seen.add(norm(q["question"])); seen_ids.add(q["id"])
        new_q.append(q)

# write topicq11 (only englit new; keep any non-englit already there)
base11 = topic_parts.get(11, [])
(A / "topicq11.json").write_text(json.dumps(
    {"questions": base11 + new_q}, ensure_ascii=False, separators=(",", ":")))

# study sections -> study2.json
sections = []
for part in "abc":
    sections += load(W / f"englit_{part}_study.json",
                     {"studySections": []})["studySections"]
sections.sort(key=lambda s: s["id"])
(A / "study2.json").write_text(json.dumps(
    {"studySections": sections}, ensure_ascii=False, separators=(",", ":")))

# update topic.json english-literature def
topic = load(A / "topic.json", {})
per_sub = collections.Counter(q["subtopic"] for q in new_q)
for d in topic["topicDefs"]:
    if d["id"] != "english-literature":
        continue
    # remove previous englit subtopics, recompute from scratch
    subs = [s for s in d["subtopics"] if not s["name"].startswith("EngLit ")]
    old_new = sum(s["newCount"] for s in d["subtopics"]
                  if s["name"].startswith("EngLit "))
    for name in sorted(per_sub):
        subs.append({"name": name, "count": per_sub[name],
                     "newCount": per_sub[name], "existingCount": 0})
    d["subtopics"] = subs
    d["questionCount"] = d["questionCount"] - old_new + len(new_q)
    d["newCount"] = d["newCount"] - old_new + len(new_q)
    d["studyCount"] = 1 + len(sections)
    print("english-literature:", d["questionCount"], "subtopics", len(subs))
(A / "topic.json").write_text(json.dumps(topic, ensure_ascii=False,
                                         separators=(",", ":")))
print(f"new questions kept {len(new_q)}, duplicates dropped {dropped}")
print("per section:", dict(sorted(per_sub.items())))
print("study sections:", len(sections))
total = sum(d["questionCount"] for d in topic["topicDefs"])
print("app total questions:", total)
