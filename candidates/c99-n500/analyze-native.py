#!/usr/bin/env python3
"""Interpret native capacity results; no ABBA comparison or extrapolation."""
import re,sys,json,statistics,math,xml.etree.ElementTree as ET
from pathlib import Path
p=Path(sys.argv[1]);text=(p/'run.log').read_text()
def rows(key):return [l.split(key+' ',1)[1] for l in text.splitlines() if key+' ' in l]
def kv(s):return dict(re.findall(r'(\w+)=([^\s]+)',s))
raw_blocks=[kv(x)for x in rows('C90_STRESS_RAW_BLOCK')]
partial=[int(v)for x in raw_blocks for v in x['ns'].split(',')]
full=rows('C90_STRESS_RAW_NS');results=rows('C90_STRESS_RESULT');cap=rows('C90_STRESS_CAPACITY')
out={'exit':int((p/'exit').read_text())if (p/'exit').exists()else None,'partial_raw_completed':len(partial),'setup':[kv(x)for x in rows('C90_STRESS_SETUP')],'warmup_heap':[kv(x)for x in rows('C90_STRESS_PREHEAP')],'measured_heap':[kv(x)for x in rows('C90_STRESS_HEAP')],'aborts':rows('C90_STRESS_ABORT'),'complete':False,'eligible_for_optional_500':False}
if (p/'report.xml').exists():
 cases=ET.parse(p/'report.xml').findall('.//testcase');out['native_cases']=[{'case':c.attrib['name'],'failures':[e.get('message')for e in c if e.tag in ('failure','error','skipped')]}for c in cases]
if full and results and cap:
 assert len(full)==len(results)==len(cap)==1
 raw=[int(v)for v in full[0].split(',')];assert partial==raw
 q=kv(results[0]);c=kv(cap[0]);groups=[kv(x)for x in rows('C90_STRESS_GROUP')];n=int(q['population'])
 assert len(raw)==600 and min(raw)>0 and int(q['samples'])==600
 assert int(q['min_active'])==n and int(q['min_entity_tick_delta'])>=598 and int(q['foreign_mobs_max'])==0
 assert {x['role']:int(x['active'])for x in groups}=={'villager':n*3//10,'sheep':n//10,'cow':n//10,'zombie':n//10,'slime':n//5,'catalog':n//5}
 assert int(q['last_tick'])-int(q['first_tick'])+1==600
 assert out['exit']==0 and all(not x['failures']for x in out['native_cases'])
 ordered=sorted(raw);p95=ordered[math.ceil(.95*len(raw))-1]/1e6;p99=ordered[math.ceil(.99*len(raw))-1]/1e6
 over50=sum(x>50_000_000 for x in raw);over100=sum(x>100_000_000 for x in raw)
 eligible=p95<=40 and p99<=75 and over50<=30 and over100<=1 and int(c['peak_sampled_heap'])<=int(c['max_heap'])*.75 and float(c['gc_fraction'])<=.10
 assert eligible==(c['eligible_for_optional_500']=='true')
 out.update(complete=True,eligible_for_optional_500=eligible,result=q,capacity=c,groups=groups,raw_ns=raw)
else:
 out['note']='Native setup/fixture or capacity guards did not complete. No measured capacity claim.'
print(json.dumps(out,indent=2))
