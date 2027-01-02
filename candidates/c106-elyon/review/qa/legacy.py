from pathlib import Path
import hashlib, json,subprocess,zipfile
for i in [97,98]:
 e=next(x for xs in json.load(open('kit/C99-manifest.json')).values() if type(xs)==list for x in xs if x.get('name')==f'VillageMind-C{i}-Fontes-e-Provas.zip')
 out=Path('base')/e['name']
 if not out.exists():subprocess.run(['curl','-fsSL','--retry','2','https://raw.githubusercontent.com/bl366976-del/VillageMind/'+e['commit']+'/'+e['path'],'-o',out],check=True)
 assert hashlib.sha256(out.read_bytes()).hexdigest()==e['sha256']
 with zipfile.ZipFile(out) as z:
  for name in z.namelist():
   if 'regente-legacy/sword-' in name or name.endswith('/wind-qa.jar'):
    z.extract(name,'base/legacy')
