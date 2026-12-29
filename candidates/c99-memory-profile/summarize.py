#!/usr/bin/env python3
"""Summarize exact native fixture, no extrapolation or RSS claims."""
import json, pathlib, sys, statistics
p=pathlib.Path('.')
results={}
for name in sys.argv[1:]:
 r=json.loads((p/(name+'-analysis.json')).read_text())
 if not r['complete']:
  results[name]={'complete':False,'aborts':r['aborts'],'exit':r['exit']};continue
 q=r['result'];c=r['capacity']
 results[name]={'complete':True,'n':int(q['population']),'active':int(q['min_active']),'moved':int(q['moved']),'samples':int(q['samples']),'mean_ms':float(q['mean_mspt']),'p95_ms':float(q['p95_mspt']),'p99_ms':float(q['p99_mspt']),'max_ms':float(q['max_mspt']),'peak_sampled_heap_mib':int(c['peak_sampled_heap'])/2**20,'max_heap_mib':int(c['max_heap'])/2**20,'heap_peak_fraction':int(c['peak_sampled_heap'])/int(c['max_heap']),'gc_millis':int(q['gc_millis']),'gc_collections':int(q['gc_collections']),'gc_fraction':float(c['gc_fraction']),'ticks_over50':int(c['ticks_over_50']),'ticks_over100':int(c['ticks_over_100']),'gate':r['eligible_for_optional_500']}
print(json.dumps(results,indent=2))
