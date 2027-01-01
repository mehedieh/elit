"""Apply rewritten detailed explanations from work/expl_out/chunk_*.json to assets."""
import json, glob, os, statistics, collections
ROOT=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
expl={}
for fn in sorted(glob.glob(os.path.join(ROOT,'work/expl_out/chunk_*.json'))):
    expl.update(json.load(open(fn)))
print('explanations',len(expl))
for asset,key in [('app/src/main/assets/content.json','mcqs'),('app/src/main/assets/bcs.json','questions')]:
    path=os.path.join(ROOT,asset); data=json.load(open(path)); missing=[]
    for q in data[key]:
        pair=expl.get(q['id'])
        if not pair: missing.append(q['id']); continue
        q['explanation'],q['explanationBn']=pair
    print(asset,len(data[key]),'missing',missing)
    assert not missing
    json.dump(data,open(path,'w'),ensure_ascii=False,separators=(',',':'))
