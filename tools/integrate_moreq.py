#!/usr/bin/env python3
"""Add moreq_a..f.json batches into Topic Guru assets. Dedupe vs all existing."""
import collections, glob, json, os, re, unicodedata
ROOT=os.path.expanduser("~/workspace/english-lit-app"); ASSETS=os.path.join(ROOT,"app/src/main/assets"); WORK=os.path.join(ROOT,"work")
MAX=1_150_000
BN=str.maketrans("০১২৩৪৫৬৭৮৯","0123456789")
def norm(s): return re.sub(r"[^0-9a-z\u0980-\u09ff]+","",unicodedata.normalize("NFKC",s or "").translate(BN).lower())
def load(p): return json.load(open(p,encoding="utf-8"))
def main():
    content=load(os.path.join(ASSETS,"content.json")); existing=list(content["mcqs"])
    for f in sorted(glob.glob(os.path.join(ASSETS,"bcs*.json"))): existing+=load(f)["questions"]
    old_topic=[]
    for f in sorted(glob.glob(os.path.join(ASSETS,"topicq*.json")),key=lambda p:int(re.search(r"topicq(\d+)",p).group(1))): old_topic+=load(f)["questions"]
    topic=load(os.path.join(ASSETS,"topic.json")); defs=topic["topicDefs"]; valid={d["id"] for d in defs}
    seen={norm(q["question"]) for q in existing+old_topic}; seen_ids={q["id"] for q in existing+old_topic}
    report={}; new=[]
    for letter in "abcdef":
        p=os.path.join(WORK,f"moreq_{letter}.json")
        if not os.path.exists(p): report[letter]={"missing":True}; continue
        d=load(p); qs=d if isinstance(d,list) else d.get("questions",[]); kept=dup=invalid=0
        for q in qs:
            opts=[str(o).strip() for o in q.get("options",[])]
            stem=norm(q.get("question",""))
            if q.get("topicId") not in valid or len(opts)!=4 or not all(opts) or len({o.lower() for o in opts})!=4 or q.get("answer") not in (0,1,2,3) or not stem or not str(q.get("explanation","")).strip() or not str(q.get("explanationBn","")).strip():
                invalid+=1; continue
            if stem in seen: dup+=1; continue
            seen.add(stem); qid=q.get("id") or f"more{letter}-{kept+1}"
            if qid in seen_ids: qid=f"{qid}-{letter}"
            seen_ids.add(qid)
            tier=q.get("tier") if q.get("tier") in ("Repeated ★","Important","High-yield") else "Important"
            new.append({"id":qid,"topicId":q["topicId"],"subtopic":(q.get("subtopic") or "General").strip(),"question":str(q["question"]).strip(),"options":opts,"answer":q["answer"],"explanation":str(q["explanation"]).strip(),"explanationBn":str(q["explanationBn"]).strip(),"page":0,"difficulty":q.get("difficulty") or ("Hard" if tier=="High-yield" else "Medium"),"source":"Topic Guru","exams":[ {"other-govt":"other"}.get(e,e) for e in (q.get("exams") or ["bcs","other"])],"tier":tier}); kept+=1
        report[letter]={"input":len(qs),"kept":kept,"dup":dup,"invalid":invalid}
    all_topic=old_topic+new
    # rewrite chunks, remove stale
    for f in glob.glob(os.path.join(ASSETS,"topicq*.json")): os.remove(f)
    chunks=[]; cur=[]; size=64
    for q in all_topic:
        n=len(json.dumps(q,ensure_ascii=False,separators=(",",":")).encode())+1
        if cur and size+n>MAX: chunks.append(cur);cur=[];size=64
        cur.append(q);size+=n
    if cur: chunks.append(cur)
    files=[]
    for i,ch in enumerate(chunks,1):
        name=f"topicq{i}.json"; files.append(name)
        json.dump({"questions":ch},open(os.path.join(ASSETS,name),"w",encoding="utf-8"),ensure_ascii=False,separators=(",",":"))
    # update defs counts: existingCount stays classified 4880; newCount = topicq count per topic/subtopic
    by=collections.defaultdict(collections.Counter)
    for q in all_topic: by[q["topicId"]][q["subtopic"]]+=1
    for d in defs:
        subs={s["name"]:s for s in d["subtopics"]}
        for name,n in by[d["id"]].items():
            if name in subs: subs[name]["newCount"]=n; subs[name]["count"]=subs[name]["existingCount"]+n
            else: d["subtopics"].append({"name":name,"count":n,"newCount":n,"existingCount":0})
        d["subtopics"].sort(key=lambda s:-s["count"])
        d["newCount"]=sum(by[d["id"]].values()); d["questionCount"]=d["existingCount"]+d["newCount"]
    meta=topic["meta"]; meta["newQuestions"]=len(all_topic); meta["totalQuestions"]=len(existing)+len(all_topic); meta["questionFiles"]=files; meta["moreqReport"]=report; meta["moreqAdded"]=len(new)
    json.dump(topic,open(os.path.join(ASSETS,"topic.json"),"w",encoding="utf-8"),ensure_ascii=False,separators=(",",":"))
    print(json.dumps({"report":report,"added":len(new),"topicNewTotal":len(all_topic),"grandTotal":len(existing)+len(all_topic),"files":files},ensure_ascii=False,indent=1))
    for d in defs: print(d["id"],d["questionCount"],"new",d["newCount"],"subtopics",len(d["subtopics"]))
    for f in ["topic.json"]+files: print(f,os.path.getsize(os.path.join(ASSETS,f)))
if __name__=="__main__": main()
