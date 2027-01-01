#!/usr/bin/env python3
"""Merge verified supplement GK questions into assets/bcs.json.

Accounting: every extracted question is either added, or merged as an exact
duplicate of an existing question (same normalised question text).
Re-runnable: removes previous supplement-gk entries first.
"""
import json, re, glob, collections, pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
BCS = ROOT / "app/src/main/assets/bcs.json"

def norm(s):
    return re.sub(r"[^0-9a-z\u0980-\u09ff]+", "", (s or "").lower())

def subject_of(section, page):
    s = section or ""
    if "আন্তর্জাতিক" in s: return "international"
    if "ভূগোল" in s or "পরিবেশ" in s or "দুর্যোগ" in s: return "geography"
    if "সুশাসন" in s or "নৈতিকতা" in s or "মূল্যবোধ" in s: return "ethics"
    if "বাংলাদেশ" in s: return "bangladesh"
    # Page ranges in the supplement: 2-32 international, 33-39 geography,
    # 40-45 ethics/governance, 46-80 Bangladesh affairs.
    if page <= 32: return "international"
    if page <= 39: return "geography"
    if page <= 45: return "ethics"
    return "bangladesh"

def main():
    data = json.loads(BCS.read_text(encoding="utf-8"))
    existing = [q for q in data["questions"] if not q["id"].startswith("supp-")]
    for q in existing:  # strip previous supplement tag; re-added below if duplicate
        q["exams"] = [e for e in q.get("exams", []) if e != "supplement-gk"]
    seen = {}
    by_id = {}
    for q in existing:
        seen.setdefault(norm(q["question"]), q["id"])
        by_id[q["id"]] = q
    # Also dedupe against literature bank
    # Literature-bank duplicates are still added: the GK set must contain
    # every supplement question in its own section.

    items = []
    for f in sorted(glob.glob(str(ROOT / "work/supp_verified_*.json"))):
        items += json.loads(pathlib.Path(f).read_text(encoding="utf-8"))
    items.sort(key=lambda x: (x["page"], str(x.get("section", "")), x.get("qnum") or 0))

    added, merged = [], []
    supp_seen = {}
    for i, x in enumerate(items, 1):
        key = norm(x["question"])
        if key in seen:
            # Tag the existing copy so the Supplement GK set contains
            # every supplement question, duplicates included once.
            target = by_id.get(seen[key])
            if target is not None and "supplement-gk" not in target.get("exams", []):
                target.setdefault("exams", []).append("supplement-gk")
            merged.append({"page": x["page"], "section": x.get("section"), "qnum": x.get("qnum"),
                           "question": x["question"], "mergedInto": seen[key]})
            continue
        if key in supp_seen:
            merged.append({"page": x["page"], "section": x.get("section"), "qnum": x.get("qnum"),
                           "question": x["question"], "mergedInto": supp_seen[key]})
            continue
        qid = f"supp-{i:04d}"
        supp_seen[key] = qid
        # Clean stale "no correct option" phrasing left in explanations.
        expl = re.sub(r"[^.।]*(no (single|correct) (answer|option)|not among the options|none of the options)[^.।]*[.।]?\s*",
                      "", x.get("explanation", ""), flags=re.I).strip()
        expl_bn = x.get("explanationBn", "").strip()
        if not expl:
            expl = f"The correct answer is {x['options'][x['verifiedAnswerIndex']]}."
        added.append({
            "id": qid,
            "topicId": subject_of(x.get("section", ""), x["page"]),
            "question": x["question"].strip(),
            "options": [str(o).strip() for o in x["options"]],
            "answer": x["verifiedAnswerIndex"],
            "explanation": expl,
            "explanationBn": expl_bn,
            "page": x["page"],
            "difficulty": "Medium",
            "source": "",
            "exams": ["supplement-gk"],
            "tier": "Supplement GK",
        })

    data["questions"] = existing + added
    BCS.write_text(json.dumps(data, ensure_ascii=False, indent=1), encoding="utf-8")
    report = {
        "extracted": len(items), "added": len(added), "mergedDuplicates": len(merged),
        "bySubject": dict(collections.Counter(q["topicId"] for q in added)),
        "merged": merged,
    }
    (ROOT / "work/supplement_accounting.json").write_text(
        json.dumps(report, ensure_ascii=False, indent=1), encoding="utf-8")
    print(f"extracted={len(items)} added={len(added)} merged={len(merged)} "
          f"total_bcs_questions={len(data['questions'])} bySubject={report['bySubject']}")

if __name__ == "__main__":
    main()
