#!/usr/bin/env bash
set -euo pipefail
D="$(cd "$(dirname "$0")" && pwd)"
C="$D/deps"
B="$D/input/villagemind-0.14.85-sprint.1.jar"
OUT="${C86_OUT:-$D/villagemind-0.14.86-sprint.1.jar}"
VERSION="${C86_VERSION:-0.14.86-sprint.1}"
echo "81aa9c9e75dd00d93e02d5220ade9034461567e5613867ac348e10d582dba2dc  $B"|sha256sum -c -
if [[ $# -eq 0 ]];then set -- profession social mob creature_audio luminium texture texture_ext pip_art;fi
TMP=$(mktemp -d);trap 'rm -rf "$TMP"' EXIT
mkdir -p "$TMP/classes"
SRC=();RES=()
for b in "$@";do
  mkdir -p "$TMP/snapshot/$b"
  if [[ -d "$D/$b/src" ]];then
    cp -a "$D/$b/src" "$TMP/snapshot/$b/"
    while IFS= read -r -d '' f;do SRC+=("$f");done < <(find "$TMP/snapshot/$b/src" -name '*.java' -print0)
  fi
  if [[ -d "$D/$b/res" ]];then cp -a "$D/$b/res" "$TMP/snapshot/$b/"; RES+=("$TMP/snapshot/$b/res");fi
done
if [ "${#SRC[@]}" -gt 0 ]; then
 "$C/jdk25/bin/javac" -encoding UTF-8 -proc:none -cp "$B:$C/client.jar:$C/libs/*:$C/api-jars/*:$C/loader.jar" -d "$TMP/classes" "${SRC[@]}"
fi
python3 - "$B" "$TMP/classes" "$VERSION" "${RES[@]}" <<'PY'
import json,zipfile,sys,pathlib,shutil
base,output,version,*paths=sys.argv[1:]; output=pathlib.Path(output)
with zipfile.ZipFile(base) as z:
 manifest=json.loads(z.read('fabric.mod.json'))
 def merge_manifest(src):
  for k,v in src.get('entrypoints',{}).items():
   for e in v:
    if e not in manifest['entrypoints'].setdefault(k,[]):manifest['entrypoints'][k].append(e)
  for m in src.get('mixins',[]):
   if m not in manifest['mixins']:manifest['mixins'].append(m)
 seen={}
 for root in map(pathlib.Path,paths):
  for p in sorted(root.rglob('*')):
   if not p.is_file():continue
   n=p.relative_to(root).as_posix()
   if n=='fabric.mod.json':
    merge_manifest(json.loads(p.read_text()));continue
   if n in seen and not n.endswith(('lang/en_us.json','lang/pt_br.json','sounds.json')):
    raise RuntimeError(f'duplicate resource: {n}, {p} vs {seen[n]}')
   dst=output/n;dst.parent.mkdir(parents=True,exist_ok=True)
   if n.endswith(('lang/en_us.json','lang/pt_br.json','sounds.json')) and (n in z.namelist() or dst.exists()):
    obj=json.loads(dst.read_bytes() if dst.exists() else z.read(n))
    new=json.loads(p.read_bytes())
    orig=json.loads(z.read(n)) if n in z.namelist() else {}
    for key,value in new.items():
     if key in orig and value!=orig[key]:raise RuntimeError(f'Unexpected base definition modification: {n}:{key}')
     if key in obj and value!=obj[key]:raise RuntimeError(f'Conflicting definition: {n}:{key}')
     obj[key]=value
    dst.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n')
   else:shutil.copyfile(p,dst)
   seen[n]=p
 manifest['version']=version
 (output/'fabric.mod.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2)+'\n')
PY
cp "$B" "$TMP/candidate.jar"
"$C/jdk25/bin/jar" uf "$TMP/candidate.jar" -C "$TMP/classes" .
python3 - "$B" "$TMP/candidate.jar" <<'PY'
import zipfile,sys,json
a,b=map(zipfile.ZipFile,sys.argv[1:]);assert b.testzip() is None
A=set(a.namelist());B=set(b.namelist());assert len(B)==len(b.namelist())
removed=A-B
assert not removed,removed
changed=sorted(i for i in A&B if a.read(i)!=b.read(i));added=sorted(i for i in B-A if not i.endswith('/'))
manifest=json.loads(b.read('fabric.mod.json'))
for k,elems in manifest['entrypoints'].items():
 for e in elems:
  if isinstance(e,str):assert e.replace('.','/')+'.class' in B,e
for mix in manifest['mixins']:
 if isinstance(mix,dict):mix=mix['config']
 obj=json.loads(b.read(mix)); pkg=obj.get('package','').replace('.','/')
 for k in ('mixins','client','server'):
  for cl in obj.get(k,[]):assert pkg+'/'+cl.replace('.','/')+'.class' in B,(mix,cl)
print(len(A&B)-len(changed),'unchanged',len(changed),'changed',len(added),'added',len(removed),'removed')
print('CHANGED:',*changed,sep='\n');print('ADDED:',*added,sep='\n')
PY
mv "$TMP/candidate.jar" "$OUT"
sha256sum "$OUT"
