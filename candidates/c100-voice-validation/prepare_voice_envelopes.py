#!/usr/bin/env python3
"""Build 20 Hz jaw-motion amplitude curves from the supplied voice assets.
Does not synthesize or modify audio; not phoneme alignment or a game integration.
"""
import argparse, array, hashlib, json, math, pathlib, re, subprocess, sys, zipfile
RATE=16000
WINDOW=800
MAX_AUDIO_BYTES=16*1024*1024
MAX_SECONDS=180

def curve(pcm):
    if pcm.itemsize != 2: raise ValueError('expected signed 16-bit PCM')
    rms=[math.sqrt(sum(x*x for x in pcm[i:i+WINDOW])/len(pcm[i:i+WINDOW]))/32768 for i in range(0,len(pcm),WINDOW)]
    if not rms: raise ValueError('empty audio')
    ordered=sorted(rms)
    reference=max(.025,ordered[min(len(ordered)-1,int(.90*len(ordered)))])
    # Absolute noise floor, not per-utterance maximum: real silence stays closed.
    floor=.007
    span=max(.018,reference-floor)
    raw=[min(1,max(0,(r-floor)/span))**.65 for r in rms]
    # Retain silence; limited smoothing across adjacent voiced frames only.
    out=[round((.7*x+.15*(raw[i-1] if i else x)+.15*(raw[i+1] if i+1<len(raw) else x)) if x else 0,5) for i,x in enumerate(raw)]
    return out

def clip(p, data):
    # No path traversal: ffmpeg receives bytes via stdin only.
    r=subprocess.run(['ffmpeg','-nostdin','-v','error','-xerror','-i','pipe:0','-t',str(MAX_SECONDS+1),'-ac','1','-ar',str(RATE),'-f','s16le','pipe:1'],input=data,capture_output=True,check=True)
    if len(r.stdout)>MAX_SECONDS*RATE*2 or len(r.stdout)%2: raise ValueError('oversized/malformed decoded audio: '+p)
    a=array.array('h');a.frombytes(r.stdout)
    if sys.byteorder!='little':a.byteswap()
    return {'source_sha256':hashlib.sha256(data).hexdigest(),'source_bytes':len(data),'samples_16khz':len(a),'duration_seconds':round(len(a)/RATE,6),'jaw_open':curve(a)}

def process(source):
    source=pathlib.Path(source)
    with zipfile.ZipFile(source) as z:
        names=set(); results={}
        for i in z.infolist():
            if not i.filename.lower().endswith('.ogg'):continue
            if not re.fullmatch(r'[a-z0-9_]+\.ogg',i.filename) or i.filename in names or not 0<i.file_size<=MAX_AUDIO_BYTES:raise ValueError('unsafe, duplicate, or oversized voice asset: '+i.filename)
            names.add(i.filename)
            results[i.filename.removesuffix('.ogg')]=clip(i.filename,z.read(i))
        if not results:raise ValueError('missing OGG voice assets')
    return {'schema':'villagemind.voice-envelope.v1','frame_ms':50,'source_zip_sha256':hashlib.sha256(source.read_bytes()).hexdigest(),'purpose':'amplitude-driven jaw motion; not phonemes, not integrated into runtime','clips':dict(sorted(results.items()))}

def main():
    p=argparse.ArgumentParser();p.add_argument('source');p.add_argument('output');a=p.parse_args()
    result=process(a.source);out=pathlib.Path(a.output)
    with out.open('x',encoding='utf-8') as f:json.dump(result,f,ensure_ascii=False,separators=(',',':'));f.write('\n')
    print('Verified',len(result['clips']),'clips; generated',sum(len(x['jaw_open']) for x in result['clips'].values()),'frames, no audio modified')
if __name__=='__main__':main()
