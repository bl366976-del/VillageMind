"""VillageMind C106 • Python 3.9+ • só biblioteca padrão."""
import hashlib, json, sys, time, urllib.request
from pathlib import Path

def verified(data, info):
    return len(data) == info['size'] and hashlib.sha256(data).hexdigest() == info['sha256']

def get(m,part,folder):
    if folder:
        block = (folder/part['name']).read_bytes()
        if not verified(block,part):
            raise ValueError(part['name']+' inválida')
        return block
    for attempt in range(3):
        try:
            with urllib.request.urlopen(m['url']+part['name'],timeout=90) as r:
                block = r.read(part['size']+1)
            if not verified(block,part):
                raise ValueError('Falha de integridade em '+part['name'])
            return block
        except (OSError,ValueError):
            if attempt==2: raise
            time.sleep(2**attempt)

def main():
    m=json.loads(Path(__file__).with_name('manifest.json').read_text('utf8'))
    dest=Path(m['name'])
    folder=Path(sys.argv[1]) if len(sys.argv)>1 else None
    if dest.exists():
        if verified(dest.read_bytes(),m):
            print('JAR já verificado',dest.resolve())
            return
        raise FileExistsError('O destino já existe com outro conteúdo. Escolha uma pasta vazia.')
    buf=bytearray()
    for i,part in enumerate(m['parts'],1):
        print(f"{i:02}/{len(m['parts'])}   {part['name']}",flush=True)
        buf.extend(get(m,part,folder))
    if not verified(buf,m): raise ValueError('SHA-256 final incorreto')
    with dest.open('xb') as f: f.write(buf)
    print('JAR verificado',dest.resolve(),m['sha256'])
if __name__=='__main__': main()
