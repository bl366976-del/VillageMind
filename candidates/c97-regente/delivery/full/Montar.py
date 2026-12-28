
from pathlib import Path
import hashlib,os,sys,tempfile,shutil
D=Path(sys.argv[1]) if len(sys.argv)>1 else Path(".")
def sha(p):
 m=hashlib.sha256()
 with p.open("rb") as f:
  for b in iter(lambda:f.read(65536),b""):m.update(b)
 return m.hexdigest()
P=dict(x.strip().split("=",1) for x in (D/"manifest.properties").read_text().splitlines() if "=" in x)
out=D/P["jar"]
if out.exists():raise SystemExit("Arquivo de saída já existe; nada foi sobrescrito.")
fd,t=tempfile.mkstemp(dir=D,prefix="villagemind-",suffix=".tmp");tmp=Path(t)
try:
 with os.fdopen(fd,"wb") as dst:
  for i in range(1,int(P["parts"])+1):
   k=f"part.{i:02d}";part=D/P[k]
   if sha(part)!=P[k+".sha256"]:raise RuntimeError(f"Parte alterada: {part.name}")
   with part.open("rb") as src:shutil.copyfileobj(src,dst)
 if sha(tmp)!=P["sha256"]:raise RuntimeError("SHA-256 incorreto")
 # Hardlink is no-overwrite atomic in same directory, then remove temporary.
 os.link(tmp,out)
 print("JAR exato:",out,sha(out))
finally:tmp.unlink(missing_ok=True)
