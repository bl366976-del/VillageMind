"""Recupera os insumos exatos da build. Execute na raiz das fontes."""
from pathlib import Path
import csv,hashlib,sys,urllib.request,zipfile,time
def check(data,digest):
    if hashlib.sha256(data).hexdigest()!=digest:raise ValueError('SHA-256 inesperado')
def save(path,data,digest):
    check(data,digest)
    if path.exists():
        check(path.read_bytes(),digest)
        return
    path.parent.mkdir(parents=True,exist_ok=True)
    with path.open('xb') as f:f.write(data)
def get(i):
    url='https://raw.githubusercontent.com/bl366976-del/VillageMind/615027597d80df7fa88b93b504a302f3984b5988/candidates/c105-aurora/villagemind-0.15.5-aurora.1.jar.part%02d'%i
    print('C105',i,'/5',flush=True)
    for n in range(3):
        try:
            with urllib.request.urlopen(url,timeout=90) as r:return r.read(7200001)
        except OSError:
            if n==2:raise
            time.sleep(2**n)
def main():
    if len(sys.argv)!=2:sys.exit('python3 extrair.py caminho/para/villagemind-0.15.6-vesper.1.jar')
    jar=Path(sys.argv[1])
    check(jar.read_bytes(),'e71e510b3d64b3b5ce0609cd2592899a826de38eb1e2f1131e37eb64a3083239')
    with zipfile.ZipFile(jar) as z,open('music/audit.csv',encoding='utf8') as f:
        rows=list(csv.DictReader(f))
        if {int(r['id']) for r in rows}!=set(range(1,101)):raise ValueError('Auditoria incompleta')
        for r in rows:
            name='%03d.ogg'%int(r['id'])
            save(Path('music/ogg')/name,z.read('assets/villagemind/sounds/elyon/song/'+name),r['sha256'])
    print('100 OGG verificados')
    b=Path('base/c105.jar')
    sha='f7bd90e69a249d76a62e72d9da881a8118ca2306a771901a08b02cdcf6967241'
    if b.exists():check(b.read_bytes(),sha)
    else:save(b,b''.join(get(i) for i in range(1,6)),sha)
    print('Base C105 verificada')
if __name__=='__main__':main()
