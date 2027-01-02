#!/usr/bin/env python3
"""Read raw Minecraft test output, save sanitized observations and reproduce timing tables.
Run from project root: python3 qa/measure.py --collect .
Offline: python3 qa/measure.py
"""
from pathlib import Path
import argparse, collections, hashlib, json, math, re, statistics, struct, xml.etree.ElementTree as ET
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--collect',type=Path,help='root containing before, take3, baseline.log, take3.log and extended')
parser.add_argument('--data',type=Path,default=Path(__file__).with_name('timings.json'))
args=parser.parse_args()

def scan(root,folder,log):
    content=(root/log).read_text(errors='replace')
    events={kind:int(t) for t,kind in re.findall(r'ELYON_MARK (\d+) (\w+)',content)}
    stats=re.findall(r'ELYON_PERF (\d+) (\d+) (\[[0-9, ]+\]) heap (\d+) gc (\d+)',content)
    assert len(stats)==1 and 'C70_CAPTURE_ERROR' not in content
    tick,mean,samples,heap,gc=stats[0]
    ticks=json.loads(samples)
    assert all(t>0 for t in ticks)
    images=sorted(f for f in (root/folder/'frames').glob('*.png') if f.stem.isdigit())
    times=[int(f.stem) for f in images]
    assert len(times)==len(set(times)) and len(times)>1
    with images[0].open('rb') as f: size=struct.unpack('>II',f.read(24)[16:])
    hashes=[line.split()[0] for line in (root/folder/'INPUT-SHA256SUMS.txt').read_text().splitlines()]
    return dict(marks=events,frame_ns=times,dimensions=size,server_tick=int(tick),tick_ns=ticks,
        reported_avg_ns=int(mean),heap_B=int(heap),gc_ms=int(gc),mod=hashes[0],harness=hashes[1],
        music_cursor_ms=list(map(int,re.findall(r'C104_CURSOR id=villagemind:elyon.song.001 .*? ms=(\d+)',content))))
def collect(root):
    v=root/'extended'
    raw=(v/'report.xml').read_bytes()
    xml=ET.fromstring(raw);cases=xml.findall('.//testcase')
    assert cases and all(len(c)==0 for c in cases) and (v/'exit').read_text().strip()=='0'
    assert f'All {len(cases)} required tests passed' in (v/'run.log').read_text()
    suite=dict(xml_sha256=hashlib.sha256(raw).hexdigest(),cases=[c.attrib['name'] for c in cases],
        time_s=float(xml.find('.//testsuite').attrib['time']),mod=(v/'candidate.sha256').read_text().split()[0])
    data={'C105':scan(root,'before','baseline.log'),'C106':scan(root,'take3','take3.log'),'suite':suite}
    assert data['C106']['mod']==suite['mod']
    return data

def q(a,p):
    x=sorted(a);pos=(len(x)-1)*p;lo=math.floor(pos)
    return x[lo]+(x[math.ceil(pos)]-x[lo])*(pos-lo)

def percentiles(a):return '/'.join(f'{q(a,p):.3f}' for p in [.50,.95,.99])

def window(run,start,end):
    begin=run['marks'][start];finish=run['marks'][end]
    frames=[t for t in run['frame_ns'] if begin<=t<finish]
    dt=[(r-l)/1e6 for l,r in zip(frames,frames[1:])]
    assert dt and min(dt)>0
    print(f'{start}–{end} | {(finish-begin)/1e9:.3f}s | {len(frames)} frames | {1000/statistics.mean(dt):.3f} FPS | {percentiles(dt)} ms | max={max(dt):.3f} ms | >50ms={sum(t>50 for t in dt)}/{len(dt)}')
if args.collect:
    args.data.write_text(json.dumps(collect(args.collect),ensure_ascii=False,indent=2)+'\n')
data=json.loads(args.data.read_text())
test=data['suite']
print('Server tests:',len(test['cases']),collections.Counter(t.split(':')[0] for t in test['cases']),test['time_s'],'s')
for label in ['C105','C106']:
    r=data[label];print(label,r['mod'],r['dimensions'],r['harness'])
    events=sorted(r['marks'],key=r['marks'].get)
    if len(events)>2:window(r,'SONG','END')
    for start,end in zip(events,events[1:]):window(r,start,end)
    ticks=[t/1e6 for t in r['tick_ns']]
    print(f"Tick {r['server_tick']} (n={len(ticks)}) | reported={r['reported_avg_ns']/1e6:.3f} ms | simple={statistics.mean(ticks):.3f} ms | p50/95/99={percentiles(ticks)} ms | max={max(ticks):.3f} ms | used={r['heap_B']/2**20:.2f} MiB | GC={r['gc_ms']} ms")
