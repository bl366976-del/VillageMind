#!/usr/bin/env python3
"""Original, sample-free short impact Foley; no melodies, music models, external assets or loops.
Each voice combines independently damped nonharmonic resonances from imagined material
impact and filtered noise textures; random seed per take. Short attack, clean terminal fade.
"""
import json, pathlib, subprocess, wave, tempfile, numpy as np
from scipy.signal import butter,sosfilt
P=pathlib.Path(__file__).resolve().parents[1]
OUT=P/"res/assets/villagemind/sounds/golem/c85"; OUT.mkdir(parents=True,exist_ok=True)
SR=48000
def noise(rng,t,lo,hi):
    f=butter(2,[lo,hi],btype="bandpass",fs=SR,output="sos")
    y=sosfilt(f,rng.normal(size=t.size))
    return y/max(0.00001,np.sqrt(np.mean(y*y)))
def burst(t,start,decay,attack=.001):
    a=np.maximum(t-start,0)
    return (t>=start)*(1-np.exp(-a/attack))*np.exp(-a/decay)
def mode(t,rng,start,decay,hz):
    return np.sin(2*np.pi*hz*(1+rng.uniform(-.055,.055))*np.maximum(t-start,0)+rng.uniform(-.1,.1))*burst(t,start,decay,.001)
def make(kind,i):
    rng=np.random.default_rng(849000+100*list(spec).index(kind)+i)
    duration=spec[kind]
    t=np.arange(int(duration*SR))/SR
    def n(lo,hi,start,decay,attack=.001):return noise(rng,t,lo,hi)*burst(t,start,decay,attack)
    def m(freq,decay,start=0):return mode(t,rng,start,decay,freq)
    # One contact, not a repeated musical pattern. Second microimpacts imply flex/rubble.
    if kind=="gem":
        y=.35*n(700,5800,0,.012)+.32*m(741,.065)+.22*m(1789,.048)+.15*m(3263,.024)+.20*n(180,800,0,.035)+.12*n(1400,6000,.022,.011)
    elif kind=="glass":
        y=.32*n(4200,11500,0,.009)+.25*m(2371,.043)+.16*m(4019,.032)+.12*m(6837,.017)+.24*n(400,1500,0,.02)+.08*n(3000,9000,.032,.007)
    elif kind=="logic":
        y=.42*n(1200,5400,0,.005)+.28*n(220,900,0,.021)+.19*m(1098,.01)+.18*n(1700,7500,.035,.007)+.15*n(650,2500,.058,.013)+.18*m(467,.038)
    elif kind=="magma":
        y=.34*n(60,240,0,.055)+.30*m(119,.06)+.27*n(220,1900,0,.045)+.18*n(3900,10000,.013,.068,.005)+.11*n(800,5000,.05,.018)+.07*n(1300,7500,.105,.017)
    elif kind=="fungus":
        e=burst(t,0,.05,.005); ch=2*np.pi*(290*t - 540*np.minimum(t,.16)**2)
        y=.32*np.sin(ch)*e+.34*n(110,620,0,.055,.003)+.15*n(700,1800,.007,.028,.008)+.10*n(1500,3800,.041,.015)+.10*n(160,400,.075,.024,.004)
    elif kind=="gold":
        y=.30*n(160,1550,0,.016)+.35*m(263,.077)+.22*m(527,.066)+.18*m(1181,.047)+.10*m(2479,.025)+.16*n(80,270,0,.05)+.08*n(1900,5300,.014,.015)
    else: raise ValueError(kind)
    # DC cleanup, controlled crest factor and zero boundary; headroom accommodates native gain.
    y-=np.mean(y[:min(len(y),SR//8)])*.08
    y=np.tanh(y*1.4)
    y[:96]*=np.linspace(0,1,96); y[-int(.035*SR):]*=np.linspace(1,0,int(.035*SR))
    y*=.68/max(.001,np.max(np.abs(y)))
    return y
spec={"gem":.24,"glass":.20,"logic":.20,"magma":.30,"fungus":.23,"gold":.30}
stats={}
for kind in spec:
    stats[kind]=[]
    for i in range(1,4):
        y=make(kind,i); pcm=np.asarray(np.clip(y,-1,1)*32767,dtype="<i2")
        dest=OUT/f"{kind}_{i}.ogg"
        with tempfile.TemporaryDirectory() as td:
            w=pathlib.Path(td)/"temp.wav"
            with wave.open(str(w),"wb") as f:
                f.setnchannels(1);f.setsampwidth(2);f.setframerate(SR);f.writeframes(pcm.tobytes())
            subprocess.run(["ffmpeg","-hide_banner","-loglevel","error","-y","-i",str(w),"-c:a","libvorbis","-q:a","6",str(dest)],check=True)
        energy=np.abs(np.fft.rfft(y*np.hanning(len(y))))**2
        hz=np.fft.rfftfreq(len(y),1/SR)
        center=float((energy*hz).sum()/energy.sum())
        stats[kind].append({"sample":dest.name,"seconds":len(y)/SR,"peak":float(np.max(np.abs(y))),"rms":float(np.sqrt(np.mean(y*y))),"centroid_hz":center,"bytes":dest.stat().st_size})
(P/"art/foley-audit.json").write_text(json.dumps(stats,indent=2)+"\n")
