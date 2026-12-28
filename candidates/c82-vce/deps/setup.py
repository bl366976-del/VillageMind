from pathlib import Path
import concurrent.futures as cf, json, hashlib, subprocess, zipfile, shutil, os
P=Path('.').resolve()
v=json.load(open('version.json')); fm=json.load(open('fabric-meta.json')); ad=json.load(open('adoptium.json'))[0]['binary']['package']
downloads=[]
def add(url,path,hash=None,algo='sha1',size=None):
    downloads.append((url,Path(path),hash,algo,size))
for name,data in v['downloads'].items():
    add(data['url'],name+'.jar',data['sha1'],size=data['size'])
for lib in v['libraries']:
    rules=lib.get('rules',[]); ok=not rules
    for r in rules:
        o=r.get('os',{})
        if (not o.get('name') or o['name']=='linux') and (not o.get('arch') or o['arch'] in ['x86_64','amd64']): ok=r['action']=='allow'
    if not ok:continue
    a=lib.get('downloads',{}).get('artifact')
    if not a:continue
    if ('aarch_64' in a['path'] or 'arm64' in a['path']) and 'linux' in a['path']:continue
    add(a['url'],'libs/'+Path(a['path']).name,a['sha1'],size=a['size'])
for x in fm['launcherMeta']['libraries']['common']+fm['launcherMeta']['libraries']['development']:
    g,a,v=x['name'].split(':');file=f'{a}-{v}.jar';url=x['url']+g.replace('.','/')+'/'+a+'/'+v+'/'+file
    add(url,'libs/'+file,x['sha256'],'sha256',x['size'])
add(ad['link'],'jdk25.tar.gz',ad['checksum'],'sha256',ad['size'])
for name,artifact,ver in [('gametest.jar','fabric-gametest-api-v1','4.0.55+24b2efa96b'),('client-gametest.jar','fabric-client-gametest-api-v1','6.0.26+fae1020b6b')]:
    add(f'https://maven.fabricmc.net/net/fabricmc/fabric-api/{artifact}/{ver}/{artifact}-{ver}.jar',name)
def dl(a):
    url,path,h,algo,size=a;path.parent.mkdir(exist_ok=True,parents=True)
    def verify():
        if not path.is_file() or (size and path.stat().st_size!=size):return False
        if h and hashlib.new(algo,path.read_bytes()).hexdigest()!=h:return False
        if path.suffix=='.jar':
            try:
                with zipfile.ZipFile(path) as z:return len(z.namelist())>0
            except:return False
        return True
    if not verify():
        tmp=path.with_suffix(path.suffix+'.part')
        subprocess.check_call(['curl','-fsSL','--retry','3','--retry-delay','1','--max-time','240',url,'-o',str(tmp)])
        tmp.replace(path)
        if not verify():raise RuntimeError(f'Verification failed: {path}, size={path.stat().st_size}')
    print('OK',path,path.stat().st_size,flush=True)
    return {'url':url,'path':str(path),'expected':h,'algorithm':algo,'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),'size':path.stat().st_size}
if __name__=='__main__':
    errors=[]; ledger=[]
    with cf.ThreadPoolExecutor(max_workers=10) as pool:
        futures={pool.submit(dl,a):a for a in downloads}
        for f in cf.as_completed(futures):
            try:
                ledger.append(f.result())
            except Exception as e:errors.append((str(futures[f]),repr(e))); print('ERROR',errors[-1],flush=True)
    Path('downloads.json').write_text(json.dumps(ledger,indent=2))
    if errors: raise SystemExit(str(errors))
    with zipfile.ZipFile('server.jar') as z:
        for n in z.namelist():
            if n.startswith(('META-INF/libraries/','META-INF/versions/')) and n.endswith('.jar'):
                out=Path('server-runtime')/Path(n).name
                out.write_bytes(z.read(n))
    with zipfile.ZipFile('api.jar') as z:
        for n in z.namelist():
            if n.startswith('META-INF/jars/') and n.endswith('.jar'):
                (Path('api-jars')/Path(n).name).write_bytes(z.read(n))
    for f in ['gametest.jar','client-gametest.jar']:shutil.copy2(f,'api-jars/'+f)
    for p in Path('libs').glob('*natives-linux.jar'):
        with zipfile.ZipFile(p) as z:
            for n in z.namelist():
                if n.endswith('.so'):
                    (Path('natives')/Path(n).name).write_bytes(z.read(n))
    if not Path('jdk25/bin/java').exists():
        Path('jdk25').mkdir(exist_ok=True)
        subprocess.check_call(['tar','xzf','jdk25.tar.gz','--strip-components=1','-C','jdk25'])
    subprocess.check_call(['jdk25/bin/java','-version'])
    print('READY',flush=True)
