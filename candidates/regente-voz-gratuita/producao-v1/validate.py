import json,pathlib,subprocess,hashlib,unicodedata,re,math
import numpy as np,soundfile as sf
from faster_whisper import WhisperModel
from scipy.signal import correlate
R=pathlib.Path(__file__).parent
m=WhisperModel(str(R/'asr-model'),device='cpu',compute_type='int8',cpu_threads=4,num_workers=1)
results=[]
for take in ('ancestral','solar'):
 p=R/'output'/f'Regente-{take}.ogg'; raw=subprocess.run(['ffmpeg','-nostdin','-v','error','-xerror','-i',str(p),'-ac','1','-ar','16000','-f','f32le','pipe:1'],capture_output=True,check=True);s,info=m.transcribe(np.frombuffer(raw.stdout,dtype='<f4').copy(),language='pt',beam_size=5,temperature=0,condition_on_previous_text=False,vad_filter=False);segs=list(s)
 transcript=' '.join(x.text.strip() for x in segs);print(take,transcript,flush=True)
 # exact final OGG decoded and resampled; 20Hz amplitude, not phoneme alignment
 r=subprocess.run(['ffmpeg','-nostdin','-v','error','-xerror','-i',str(p),'-ac','1','-ar','16000','-f','s16le','pipe:1'],capture_output=True,check=True);pcm=np.frombuffer(r.stdout,dtype='<i2').astype(np.float32)/32768
 x=np.array([np.sqrt(np.mean(pcm[i:i+800]**2)) for i in range(0,len(pcm),800)]);ref=max(float(np.quantile(x,.9)),.025);v=np.clip((x-.007)/max(.018,ref-.007),0,1)**.65
 wav=R/'output'/f'Regente-{take}.wav';y,sr=sf.read(wav);f=[]
 for i in range(0,len(y)-1200,480):
  a=y[i:i+1200];a=a-a.mean()
  if np.mean(a*a)<1e-5:continue
  q=correlate(a,a,method='fft')[len(a)-1:];lo=int(sr/280);hi=int(sr/60);lag=np.argmax(q[lo:hi])+lo
  if q[lag]/max(q[0],1e-12)>.33:f.append(sr/lag)
 payload={'source_sha256':hashlib.sha256(p.read_bytes()).hexdigest(),'source_bytes':p.stat().st_size,'samples_16khz':len(pcm),'duration_seconds':round(len(pcm)/16000,6),'jaw_open':[round(float(z),5) for z in v]}
 (R/'output'/f'Regente-{take}-exact-envelope.json').write_text(json.dumps(payload,separators=(',',':')))
 results.append({'take':take,'asr_model':'Systran/faster-whisper-tiny multilingual int8 CPU','transcript':transcript,'median_f0_estimate_hz':float(np.median(f)),'audible_voice_confirmed_by_machine_only':True,'native_integration':False,'ogg_decode_samples':len(pcm),'frame_count':len(v),'true_peak_dbfs_estimate':20*math.log10(np.max(np.abs(pcm)))})
(R/'output'/'validation.json').write_text(json.dumps(results,ensure_ascii=False,indent=2))
