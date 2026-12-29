"""VillageMind Astra dev bootstrap; Linux x86_64, no admin, no installs into saves."""
import argparse, concurrent.futures as cf, hashlib, json, os, platform, re, shutil, subprocess, sys, tarfile, zipfile
from pathlib import Path, PurePosixPath
from urllib.parse import urlsplit
import verify_delivery

REPO="bl366976-del/VillageMind"
BASE="0.14.99-regente-redesign.1"
BASE_SHA="bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b"
SAFE_HOSTS={"raw.githubusercontent.com","piston-data.mojang.com","libraries.minecraft.net","maven.fabricmc.net","github.com"}
MAX_UNPACK=3*1024**3

def safe_rel(value):
    if not isinstance(value,str) or not value or '\\' in value or ':' in value or value.startswith('/') or any(x in ('','.','..') for x in value.split('/')):
        raise ValueError("Unsafe path: "+str(value))
    return Path(*PurePosixPath(value).parts)

def allowed_url(url):
    u=urlsplit(url)
    if u.scheme!='https' or u.hostname not in SAFE_HOSTS or u.username or u.password or u.port:
        raise ValueError("Unexpected publisher URL")
    if u.hostname=='github.com' and not u.path.startswith('/adoptium/temurin25-binaries/releases/download/'):
        raise ValueError("Unexpected dependency")
    if u.hostname=='raw.githubusercontent.com' and not u.path.startswith('/'+REPO+'/'):
        raise ValueError("Unexpected project")
    return url

def sha256(path):
    with path.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()

def file_ok(path,row):
    return path.is_file() and (row.get('size') is None or path.stat().st_size==row['size']) and sha256(path)==row['sha256']

def fresh_destination(path):
    p=Path(path).resolve()
    if p.exists() or p.is_symlink():raise FileExistsError(f"Choose a new folder: {p}")
    if not p.parent.is_dir():raise FileNotFoundError(p.parent)
    return p

def download(row,base):
    dest=base/safe_rel(row['path'])
    url=allowed_url(row['url'])
    dest.parent.mkdir(parents=True,exist_ok=True)
    if file_ok(dest,row):return dest
    temp=dest.with_suffix(dest.suffix+'.download')
    try:
        subprocess.run(['curl','--fail','--silent','--show-error','--location','--proto','=https','--retry','2','--max-time','300',url,'-o',str(temp)],check=True)
        if not file_ok(temp,row):raise RuntimeError("Failed SHA-256/size: "+row['path'])
        temp.replace(dest)
        return dest
    finally:
        if temp.exists():temp.unlink()

def extract_zip(path,dest,predicate=lambda n:True):
    dest.mkdir(parents=True,exist_ok=False)
    with zipfile.ZipFile(path) as z:
        entries=[x for x in z.infolist() if not x.is_dir() and predicate(x.filename)]
        if sum(e.file_size for e in entries)>MAX_UNPACK:raise ValueError("Archive too large")
        names=set()
        for e in entries:
            rel=safe_rel(e.filename)
            if str(rel).casefold() in names:raise ValueError("Duplicate archive path: "+e.filename)
            names.add(str(rel).casefold())
            mode=(e.external_attr>>16)&0o170000
            if mode not in (0,0o100000):raise ValueError("Special archive entry")
        for e in entries:
            out=dest/safe_rel(e.filename);out.parent.mkdir(parents=True,exist_ok=True)
            with z.open(e) as source,out.open('xb') as target:shutil.copyfileobj(source,target)
        return len(entries)

def write_flat_nested(archive,dest,prefix,suffix):
    dest.mkdir(parents=True,exist_ok=True)
    with zipfile.ZipFile(archive) as z:
        for name in z.namelist():
            if name.startswith(prefix) and name.endswith(suffix):
                out=dest/safe_rel(name).name
                if out.exists():raise ValueError(f"Duplicate nested file {out.name}")
                with z.open(name) as source,out.open('xb') as target:shutil.copyfileobj(source,target)

def setup_runtime(lock,dep):
    if platform.system()!='Linux' or platform.machine() not in ('x86_64','AMD64'):
        raise RuntimeError("Runtime installer supports Linux x86_64; use --mod-only elsewhere.")
    dep.mkdir()
    for row in lock: safe_rel(row['path']);allowed_url(row['url'])
    if len({r['path'] for r in lock})!=len(lock):raise ValueError("Repeated lock path")
    with cf.ThreadPoolExecutor(max_workers=10) as pool:
        futures={pool.submit(download,row,dep):row for row in lock}
        for future in cf.as_completed(futures):
            p=future.result();print("OK runtime",p.relative_to(dep),flush=True)
    write_flat_nested(dep/'server.jar',dep/'server-runtime',('META-INF/libraries/','META-INF/versions/'),'.jar')
    with zipfile.ZipFile(dep/'server.jar') as z:
        for descriptor in ('META-INF/libraries.list','META-INF/versions.list'):
            for line in z.read(descriptor).decode().splitlines():
                digest,_,path=line.split('\t')
                if sha256(dep/'server-runtime'/safe_rel(path).name)!=digest:
                    raise ValueError("Server nested JAR checksum mismatch")
    write_flat_nested(dep/'api.jar',dep/'api-jars','META-INF/jars/','.jar')
    for name in ('gametest.jar','client-gametest.jar'):shutil.copy2(dep/name,dep/'api-jars'/name)
    for p in sorted((dep/'libs').glob('*natives-linux.jar')):
        # Read only native binaries from official, hash-pinned JARs
        with zipfile.ZipFile(p) as z:
            for name in z.namelist():
                if name.endswith('.so'):
                    dst=dep/'natives'/safe_rel(name).name;dst.parent.mkdir(exist_ok=True)
                    if dst.exists() and dst.read_bytes()!=z.read(name):raise ValueError("Conflicting native "+dst.name)
                    if not dst.exists():dst.write_bytes(z.read(name))
    jdk_temp=dep/'jdk-extract';jdk_temp.mkdir()
    with tarfile.open(dep/'jdk25.tar.gz') as z:
        roots={m.name.split('/')[0] for m in z.getmembers() if m.name}
        if len(roots)!=1 or sum(m.size for m in z.getmembers())>MAX_UNPACK:raise ValueError("Unexpected JDK archive")
        z.extractall(jdk_temp,filter='data')
    top=next(jdk_temp.iterdir());top.rename(dep/'jdk25');jdk_temp.rmdir()
    java=dep/'jdk25/bin/java';javac=dep/'jdk25/bin/javac'
    result=subprocess.run([str(java),'-version'],capture_output=True,text=True,check=True)
    if '25.' not in result.stderr:raise ValueError("Wrong Java version")
    subprocess.run([str(javac),'-version'],check=True)
    return {'downloaded_dependencies':len(lock),'java':result.stderr.splitlines()[0]}

def build_classpath(root):
    dep=root/'deps'
    jar=root/'delivery'/f'villagemind-{BASE}.jar'
    return os.pathsep.join(map(str,[jar,dep/'client.jar',dep/'libs/*',dep/'api-jars/*',dep/'loader.jar']))

def compile_source(root,src,out):
    root=Path(root).resolve();src=Path(src).resolve();out=fresh_destination(out)
    sources=sorted(src.rglob('*.java')) if src.is_dir() else [src]
    if not sources or not all(p.is_file() and p.suffix=='.java' for p in sources):raise ValueError("Provide .java file or directory")
    out.mkdir()
    subprocess.run([str(root/'deps/jdk25/bin/javac'),'-proc:none','-g:none','-encoding','UTF-8','-cp',build_classpath(root),'-d',str(out),*map(str,sources)],check=True)
    print("Compiled",len(sources),"source files into",out)

def native_smoke(root,run_dir,qa):
    root=Path(root).resolve();run=fresh_destination(run_dir);dep=root/'deps';qa=Path(qa).resolve()
    if not qa.is_file():raise FileNotFoundError(qa)
    run.mkdir();mods=run/'mods';mods.mkdir()
    base=root/'delivery'/f'villagemind-{BASE}.jar'
    if sha256(base)!=BASE_SHA:raise ValueError("Base JAR changed")
    for p in (base,dep/'api.jar',dep/'gametest.jar',qa):shutil.copy2(p,mods/p.name)
    cp=os.pathsep.join(map(str,[dep/'loader.jar',dep/'server-runtime/*',*sorted((dep/'libs').glob('asm*.jar')),*sorted((dep/'libs').glob('sponge-mixin*.jar')),*sorted((dep/'libs').glob('mixinextras*.jar'))]))
    cmd=[str(dep/'jdk25/bin/java'),'-Xmx1200m','-XX:ActiveProcessorCount=2',f'-Dfabric.gameJarPath={dep}/server-runtime/server-26.4.1.jar','-Dfabric-api.gametest=1',f'-Dfabric-api.gametest.report-file={run}/report.xml','-cp',cp,'net.fabricmc.loader.impl.launch.knot.KnotServer','nogui']
    with (run/'run.log').open('w') as log:
        result=subprocess.run(cmd,cwd=run,stdout=log,stderr=subprocess.STDOUT,timeout=240)
    (run/'exit').write_text(str(result.returncode)+'\n')
    if result.returncode:raise RuntimeError("Native server failed; inspect run.log")
    if not (run/'report.xml').is_file():raise RuntimeError("No native report generated")
    print("Native server completed:",run/'report.xml')

def prepare(root,manifest,lock,mod_only=False):
    root=fresh_destination(root);root.mkdir()
    # Archive the proven game build before retrieving optional dependencies.
    result=verify_delivery.verify(manifest,root/'delivery')
    if result['sha256']!=BASE_SHA:raise ValueError("Unexpected C99")
    jar=root/'delivery'/manifest['jar']['name']
    count=extract_zip(jar,root/'mod-unpacked')
    source_dir=root/'source-snapshots';source_dir.mkdir()
    nsource=0
    for entry in manifest['files']:
        if entry['role']=='sources':
            nsource+=extract_zip(root/'delivery'/entry['name'],source_dir/Path(entry['name']).stem)
    status={'base':BASE,'jar_sha256':BASE_SHA,'artifact_count':result['files_verified'],'unpacked_entries':count,'source_snapshot_entries':nsource,'runtime_ready':False}
    (root/'status.json').write_text(json.dumps(status,indent=2)+'\n')
    print("Full compiled mod and source snapshots verified.",flush=True)
    if not mod_only:
        status.update(setup_runtime(lock,root/'deps'));status['runtime_ready']=True
        (root/'status.json').write_text(json.dumps(status,indent=2)+'\n')
        # Compile a real, unchanged C99 model as a smoke test; do not change the base.
        src=source_dir/'VillageMind-C99-Fontes-e-Provas/c99/solar_redesign_art/src/br/villagemind/client/SolarOrcGeometry.java'
        compile_source(root,src,root/'compile-smoke')
        status['compile_smoke']='SolarOrcGeometry.java passed'
    (root/'status.json').write_text(json.dumps(status,indent=2)+'\n')
    print(json.dumps(status,indent=2),flush=True)
    return root

def recover_history(root,history_lock):
    root=Path(root).resolve()
    if not (root/'status.json').is_file():raise ValueError("Run setup first")
    archives=fresh_destination(root/'history-archives');archives.mkdir()
    out=fresh_destination(root/'historical-source-snapshots');out.mkdir()
    with cf.ThreadPoolExecutor(max_workers=5) as pool:
        futures=[pool.submit(download,row,archives) for row in history_lock]
        for f in cf.as_completed(futures):
            p=f.result();extract_zip(p,out/p.stem)
    print("Verified and extracted",len(history_lock),"historical source archives")

def source_index(root):
    root=Path(root).resolve()
    index={}
    for directory in ['source-snapshots','historical-source-snapshots']:
        p=root/directory
        if not p.is_dir():continue
        for name in p.rglob('*.java'):
            m=re.search(r'^\s*package\s+([\w.]+)\s*;',name.read_text(encoding='utf-8',errors='replace'),re.M)
            cls=(m.group(1)+'.' if m else '')+name.stem
            index.setdefault(cls,[]).append(str(name.relative_to(root)))
    for values in index.values():values.sort()
    (root/'source-index.json').write_text(json.dumps(dict(sorted(index.items())),indent=2)+'\n')
    print("Source index:",len(index),"qualified names (including old/test variants)")

def cli(manifest,lock,history_lock=None):
    p=argparse.ArgumentParser(description=__doc__)
    sub=p.add_subparsers(dest='command',required=True)
    s=sub.add_parser('setup');s.add_argument('destination',type=Path);s.add_argument('--mod-only',action='store_true');s.add_argument('--history',action='store_true')
    c=sub.add_parser('compile');c.add_argument('root',type=Path);c.add_argument('source',type=Path);c.add_argument('output',type=Path)
    h=sub.add_parser('history');h.add_argument('root',type=Path)
    n=sub.add_parser('native-smoke');n.add_argument('root',type=Path);n.add_argument('run_directory',type=Path);n.add_argument('qa_jar',type=Path)
    a=p.parse_args()
    try:
        if a.command=='setup':
            root=prepare(a.destination,manifest,lock,a.mod_only)
            if a.history:
                if not history_lock:raise ValueError('Missing history lock')
                recover_history(root,history_lock)
            source_index(root)
        elif a.command=='history':
            if not history_lock:raise ValueError('Missing history lock')
            recover_history(a.root,history_lock);source_index(a.root)
        elif a.command=='compile':compile_source(a.root,a.source,a.output)
        else:native_smoke(a.root,a.run_directory,a.qa_jar)
        return 0
    except Exception as exc:
        print("ERROR:",exc,file=sys.stderr);return 1
