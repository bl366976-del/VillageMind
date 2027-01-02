from pathlib import Path
import tempfile,subprocess,hashlib,sys,os,json,zipfile
dep=Path(sys.argv[1]).resolve()/'deps'
base=Path(sys.argv[2]).resolve()
out=Path(sys.argv[3]).resolve()
assert hashlib.sha256(base.read_bytes()).hexdigest()=='f7bd90e69a249d76a62e72d9da881a8118ca2306a771901a08b02cdcf6967241'
os.chdir(Path(__file__).resolve().parent)
def j(d):return (json.dumps(d,ensure_ascii=False,indent=2)+'\n').encode()
with zipfile.ZipFile(base) as original,tempfile.TemporaryDirectory() as tmp:
 sources=sorted(f for path in ['src','art/src','mind/src'] for f in Path(path).rglob('*.java'))
 cp=os.pathsep.join(map(str,[base,dep/'client.jar',dep/'loader.jar',dep/'libs/*',dep/'api-jars/*']))
 subprocess.run([dep/'jdk25/bin/javac','-J-XX:ActiveProcessorCount=3','-proc:none','-g:none','-encoding','UTF-8','-cp',cp,'-d',tmp,*sources],check=True)
 changes={f.relative_to(path).as_posix():f.read_bytes() for path in (Path(tmp),Path('art/resources'),Path('resources')) for f in path.rglob('*') if f.is_file()}
 assert 'dev/villagemind/elyon/Elyon.class' in changes
 meta=json.loads(original.read('fabric.mod.json'));meta['version']='0.15.6-vesper.1'
 meta['entrypoints']['main'].append('dev.villagemind.elyon.Elyon');meta['entrypoints']['client'].append('dev.villagemind.elyon.ElyonClient')
 meta['mixins']+=['villagemind_elyon_voice.mixins.json',{'config':'villagemind_elyon_art.mixins.json','environment':'client'}]
 changes['fabric.mod.json']=j(meta)
 root='assets/villagemind/'
 sounds=json.loads(original.read(root+'sounds.json'))
 changes['elyon/tracks.tsv']=Path('music/tracks.tsv').read_bytes()
 for file in Path('music/cues').glob('*.csv'):changes['elyon/cues/'+file.name]=file.read_bytes()
 for file in Path('music/ogg').glob('*.ogg'):changes[root+'sounds/elyon/song/'+file.name]=file.read_bytes()
 for name in list(changes):
  if name.endswith('.ogg'):
   path=name.removeprefix(root+'sounds/')[:-4]
   sounds[path.replace('/','.')]=dict(sounds=[dict(name='villagemind:'+path,stream='/song/' in path,attenuation_distance=24 if '/song/' in path else 15)])
 changes[root+'sounds.json']=j(sounds)
 for language,name in [('en_us','Silver Rose Lute'),('pt_br','Alaúde da Rosa Prateada')]:
  k=root+'lang/'+language+'.json';lang=json.loads(original.read(k));lang['item.villagemind.elyon_lute']=name;changes[k]=j(lang)
 n=sum('/song/' in p and p.endswith('.ogg') for p in changes)
 assert n==100
 assert sum(p.endswith('.ogg') for p in changes)==44+n
 out.parent.mkdir(exist_ok=True,parents=True)
 with zipfile.ZipFile(out,'w') as new:
  for name in sorted(set(original.namelist())|changes.keys()):
   blob=changes[name] if name in changes else original.read(name)
   new.writestr(zipfile.ZipInfo(name,(2027,1,1,0,0,0)),blob,compress_type=zipfile.ZIP_STORED if name.endswith('.ogg') else zipfile.ZIP_DEFLATED,compresslevel=5)
 with zipfile.ZipFile(out) as new:
  assert new.testzip() is None
  preserved=sum(original.read(k)==new.read(k) for k in original.namelist())
  assert len(original.namelist())-preserved==4
  print('C105',len(original.namelist()),'preserved byte-for-byte',preserved,'total',len(new.namelist()),'tracks',n,'sha256',hashlib.sha256(out.read_bytes()).hexdigest())
