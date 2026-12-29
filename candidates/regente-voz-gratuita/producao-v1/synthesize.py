from pathlib import Path
import onnxruntime as ort,numpy as np,soundfile as sf,json,hashlib,time
from kokoro_onnx import Kokoro
root=Path(__file__).parent
ort.set_default_logger_severity(3)
opt=ort.SessionOptions();opt.intra_op_num_threads=4;opt.inter_op_num_threads=1
if hasattr(opt,'enable_cpu_mem_arena'):opt.enable_cpu_mem_arena=True
session=ort.InferenceSession(str(root/'kokoro-v1.0.onnx'),sess_options=opt,providers=['CPUExecutionProvider']);kokoro=Kokoro.from_session(session,str(root/'voices-v1.0.bin'))
# Deliberate 5-beat acting; different actual inference speeds and punctuation, not a single flat read.
versions={
 'ancestral':('pm_santa',[("Finalmente…",.86,.46), ("A língua dos homens é minha.",.94,.37),("Que os céus testemunhem o nascimento do Regente Solar!",.96,.68),("O machado sussurra...",.86,.35),("Assim como o Golem protegeu, eu também protegerei.",.90,.24)]),
 'solar':('pm_alex',[("Finalmente!",.91,.54),("A língua dos homens é minha.",.90,.32),("Que os céus testemunhem o nascimento do Regente Solar!",.99,.64),("O machado sussurra...",.83,.40),("Assim como o Golem protegeu, eu também protegerei.",.87,.25)])}
rows=[]
for name,(voice,parts) in versions.items():
 for i,(text,speed,pause) in enumerate(parts):
  t=time.monotonic();y,sr=kokoro.create(text,voice=voice,speed=speed,lang='pt-br',trim=True)
  assert sr==24000 and len(y)>sr*.15 and np.isfinite(y).all(),(name,i,len(y),sr)
  file=root/'raw'/f'{name}-{i}.wav';sf.write(file,y,sr,subtype='FLOAT');rows.append({'take':name,'voice':voice,'segment':i,'text':text,'speed':speed,'pause_after':pause,'seconds':len(y)/sr,'sha256':hashlib.sha256(file.read_bytes()).hexdigest()});print(name,i,text,len(y)/sr,'took',time.monotonic()-t,flush=True)
(root/'raw'/'manifest.json').write_text(json.dumps(rows,ensure_ascii=False,indent=2))
