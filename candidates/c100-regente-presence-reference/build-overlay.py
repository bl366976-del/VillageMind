import sys,hashlib,zipfile,json,pathlib
base=pathlib.Path(sys.argv[1]);out=pathlib.Path(sys.argv[2]);classes=pathlib.Path(sys.argv[3]);digest=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
assert digest(base)=='fc026dea60faffb58adab004fa4b282c9058790ef171784ba195e42351737b11','C100 reference only; never apply to C101 blindly'
assert not out.exists()
with zipfile.ZipFile(base) as b:
 edits={x.relative_to(classes).as_posix():x.read_bytes() for x in classes.rglob('*.class')}
 meta=json.loads(b.read('fabric.mod.json'));meta['version']='0.15.0-juramento.1-presence-preview';edits['fabric.mod.json']=(json.dumps(meta,indent=2,ensure_ascii=False)+'\n').encode()
 assert all(n in b.namelist() for n in edits),'no missing classes'
 with zipfile.ZipFile(out,'w') as z:
  for n in b.namelist():
   if not n.endswith('/'):z.writestr(zipfile.ZipInfo(n,(2026,12,29,0,0,0)),edits.get(n,b.read(n)),compress_type=zipfile.ZIP_DEFLATED,compresslevel=6)
 with zipfile.ZipFile(out) as z:
  assert z.testzip() is None
  changes=[n for n in b.namelist() if not n.endswith('/') and z.read(n)!=b.read(n)];print('changed:',changes,'unchanged',len(z.namelist())-len(changes))
print(out.name,digest(out),out.stat().st_size)
