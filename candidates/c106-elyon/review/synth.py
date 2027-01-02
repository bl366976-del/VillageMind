"""Formant synthesis + damped plucked chord bank. No training data or external samples."""
import numpy as np,subprocess,json
from pathlib import Path
from scipy.signal import butter,sosfilt
R=32000
rng=np.random.default_rng(8158)
root=Path('resources/assets/villagemind/sounds/elyon')
def write(name,x):
 x=np.tanh(x*1.6/np.max(np.abs(x)))
 subprocess.run(['ffmpeg','-loglevel','error','-y','-f','f32le','-ar',str(R),'-ac','1','-i','-','-c:a','libvorbis','-q:a','5',str(root/(name+'.ogg'))],input=(x*.77).astype('<f4').tobytes(),check=True)
tones={'question':(138,208,156,.22),'yes':(184,132,180,.155),'no':(152,114,128,.205),'surprise':(185,215,282,.145),'laugh':(219,159,257,.137),'sad':(160,105,143,.31),'angry':(124,113,184,.18),'fear':(207,189,256,.185),'shy':(141,167,133,.25),'love':(168,176,202,.29),'effort':(106,122,158,.145),'rest':(123,108,118,.31)}
for name,(lo,hi,mid,d) in tones.items():
 for variant,(f1,f2,f3) in enumerate([(470,970,2230),(345,1900,2470),(660,1300,2560)]):
  t=np.arange(int(R*d))/R;q=t/d;vib=1+.016*np.sin(2*np.pi*6*t)
  hz=np.interp(q,[0,.43,1],[lo,mid,hi])*vib*(.96+.04*variant)
  phase=np.cumsum(2*np.pi*hz/R+rng.normal(0,.00027,len(t)))
  a=np.zeros(len(t))
  for i in range(1,32):
   h=i*hz
   f=.16+1.6*np.exp(-((h-(f1*(.73+.27*np.sin(q*np.pi))))/115)**2)+1.55*np.exp(-((h-f2)/155)**2)+.9*np.exp(-((h-f3)/210)**2)
   a+=np.sin(phase*i+.12*i)*f/i**.94
  env=np.minimum(q*8,1)*np.maximum(0,1-q**1.7)**1.4
  if name=='laugh':env*=.48+.52*np.cos(4*np.pi*q)
  breath=sosfilt(butter(2,[600,6500],fs=R,btype='band',output='sos'),rng.normal(size=len(q)))
  write('voice/'+name+str(variant),(a+breath*(.018+.12*np.exp(-20*q)))*env)
def chord(name,ns,delay):
 x=np.zeros(int(R*(delay+1.45)))
 for i,n in enumerate(ns):
  t=np.maximum(0,np.arange(len(x))/R-(i*delay/(len(ns)-1)))
  f=440*2**((n-69)/12)
  x+=sum(np.sin(2*np.pi*f*k*(1+.00017*k**2)*t)*np.exp(-(3+k*.87)*t)/k**1.12 for k in range(1,10))*np.minimum(1,t*210)
  x+=.19*np.sin(2*np.pi*(f*2+.6)*t)*np.exp(-2.6*t)*np.minimum(1,t*32)
 write(name,x)
for i,(notes,ticks) in enumerate([([50,57,62,66,76],18),([48,55,60,64,67,72],14),([46,52,58,47],11),([57,60,64,69,76,72],16),([43,55,62,67,71],20),([50,57,65,69,72,77,76,64,62],38),([38,50,45,57,64,69,74,86],12)]):
 chord('spell/'+str(i),notes,ticks/20)
chord('tune',[43,48,53,57,62,67],1.6)
Path('resources/elyon_voice.json').write_text(json.dumps(tones,indent=2))
