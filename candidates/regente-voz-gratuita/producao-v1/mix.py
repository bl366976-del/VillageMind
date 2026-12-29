import numpy as np,soundfile as sf,scipy.signal as sig,subprocess,pathlib,json,math,hashlib
R=pathlib.Path(__file__).parent; SR=24000
spec={
 'ancestral': {'pitch':[.76,.81,.82,.73,.78], 'gain':[-1.5,0,1.2,-2.0,.4], 'layer':.075,'drive':1.32,'description':'grave ancestral, solene, acolhedor e imponente'},
 'solar': {'pitch':[.69,.75,.77,.68,.72], 'gain':[.6,-.3,1.6,-1.7,.5], 'layer':.115,'drive':1.62,'description':'monstruoso solar: grave mais pesado, áspero, confiante, compromisso protetor'}}
rows=json.load(open(R/'raw'/'manifest.json'))
def render(infile,outfile,pitch):
 subprocess.run(['ffmpeg','-hide_banner','-loglevel','error','-y','-i',str(infile),'-af',f'rubberband=pitch={pitch}:tempo=1:formant=shifted:pitchq=quality:transients=mixed','-ar',str(SR),'-ac','1','-c:a','pcm_f32le',str(outfile)],check=True)
def eq(y,hz,kind,order=2):return sig.sosfilt(sig.butter(order,hz,kind,fs=SR,output='sos'),y)
def fade(y,n):
 n=min(n,len(y)//2);y[:n]*=np.linspace(0,1,n);y[-n:]*=np.linspace(1,0,n);return y
results=[]
for take,s in spec.items():
 parts=[];times=[]; clock=.22; parts.append(np.zeros(round(SR*clock)))
 for r in [x for x in rows if x['take']==take]:
  i=r['segment']; p=R/'raw'/f'{take}-{i}.wav'; q=R/'raw'/f'{take}-{i}-pitch.wav'; low=R/'raw'/f'{take}-{i}-low.wav'
  render(p,q,s['pitch'][i]);render(p,low,s['pitch'][i]*.81)
  y,_=sf.read(q);z,_=sf.read(low);z=np.pad(z,(0,max(0,len(y)-len(z))))[:len(y)];y=eq(y,54,'highpass');z=eq(eq(z,75,'highpass'),360,'lowpass')
  # The sub layer adds body to voiced sound, never replaces the words. Keep both in phase as far as the independent DSP permits.
  y=y+s['layer']*z; y=eq(y,9100,'lowpass'); y+=.12*eq(eq(y,1500,'highpass'),4200,'lowpass')
  y=np.tanh(y*s['drive'])/s['drive'];rms=np.sqrt(np.mean(y*y)); y*=10**((-20+s['gain'][i])/20)/max(rms,1e-8)
  y=fade(y.copy(),int(.012*SR));times.append({'text':r['text'],'start':round(clock,4),'duration':round(len(y)/SR,4),'synthesis_speed':r['speed'],'pitch_ratio':s['pitch'][i]});parts.append(y);clock+=len(y)/SR
  parts.append(np.zeros(int(SR*r['pause_after'])));clock+=r['pause_after']
 y=np.concatenate(parts);# restrained low-frequency early reflections, no long cave reverb
 z=y.copy()
 for ms,amount in [(31,.045),(57,.025),(89,.011)]:
  d=round(ms/1000*SR);z[d:]+=amount*eq(y[:-d],2800,'lowpass')
 # Peak guarding; preserve quiet/strong beats rather than heavy uniform compression.
 if max(abs(z))>.88:z*=.88/max(abs(z))
 wav=R/'output'/f'Regente-{take}.wav';sf.write(wav,z,SR,subtype='PCM_16')
 for ext,codec in [('mp3',['-c:a','libmp3lame','-b:a','112k']),('ogg',['-c:a','libvorbis','-q:a','5'])]:
  f=wav.with_suffix('.'+ext);subprocess.run(['ffmpeg','-hide_banner','-loglevel','error','-y','-i',str(wav),*codec,str(f)],check=True)
  subprocess.run(['ffmpeg','-v','error','-xerror','-i',str(f),'-f','null','-'],check=True)
 # 50 ms RMS envelope can integrate with existing dialogue cursor library after user picks.
 w=SR//20;rms=np.array([np.sqrt(np.mean(z[i:i+w]**2)) for i in range(0,len(z),w)]);scale=max(float(np.quantile(rms,.9)),.025);curve=np.clip((rms-.007)/max(scale-.007,.018),0,1)**.65
 ogg=wav.with_suffix('.ogg');payload={'schema':'villagemind.voice-envelope.v1','frame_ms':50,'source_sha256':hashlib.sha256(ogg.read_bytes()).hexdigest(),'source':'measure original rendered PCM after mix, validate against OGG before runtime integration','jaw_open':[round(float(x),5) for x in curve],'duration_seconds':len(z)/SR,'timeline':times};(wav.with_suffix('.json')).write_text(json.dumps(payload,ensure_ascii=False,indent=2))
 results.append({'take':take,'voice':next(x['voice']for x in rows if x['take']==take),'style':s['description'],'seconds':len(z)/SR,'peak':float(np.max(np.abs(z))),'rms':float(np.sqrt(np.mean(z*z))),'frames':len(curve),'mp3_sha256':hashlib.sha256(wav.with_suffix('.mp3').read_bytes()).hexdigest(),'ogg_sha256':payload['source_sha256'],'timeline':times})
(R/'output'/'manifest.json').write_text(json.dumps(results,ensure_ascii=False,indent=2));print(json.dumps(results,ensure_ascii=False,indent=2))
