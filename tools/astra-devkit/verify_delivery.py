"""Reconstruct and verify a published VillageMind delivery. No installation."""
import argparse
import hashlib
import json
import re
import shutil
import sys
import urllib.request
import zipfile
from pathlib import Path, PurePosixPath
from urllib.parse import quote

REPO="bl366976-del/VillageMind"
SHA=re.compile(r"[0-9a-f]{64}\Z")
COMMIT=re.compile(r"[0-9a-f]{40}\Z")
NAME=re.compile(r"[A-Za-z0-9][A-Za-z0-9_.-]*\Z")
MAX_BYTES=2*1024**3
ROLES={"part","sources","native_video","report","installer","patch","image"}
class DeliveryError(Exception):pass

def need(condition,message):
    if not condition:raise DeliveryError(message)

def safe_name(value):
    return isinstance(value,str) and NAME.fullmatch(value) and value not in ('.','..')

def valid_artifact(entry):
    need(isinstance(entry,dict),"Invalid artifact")
    need(safe_name(entry.get('name')),"Invalid output filename")
    need(isinstance(entry.get('sha256'),str) and SHA.fullmatch(entry['sha256']),"Invalid SHA-256")
    size=entry.get('size')
    need(type(size) is int and 0<size<=MAX_BYTES,"Invalid artifact size")

def validate_manifest(m):
    need(isinstance(m,dict) and type(m.get('schema')) is int and m['schema']==1,"Unsupported schema")
    need(m.get('repo')==REPO,"Unexpected repository")
    need(isinstance(m.get('version'),str) and bool(m['version']),"Missing version")
    jar=m.get('jar')
    valid_artifact(jar)
    need(jar['name'].endswith('.jar'),"Expected .jar")
    files=m.get('files')
    need(isinstance(files,list) and bool(files),"Missing files")
    by_name={}
    total=0
    for item in files:
        valid_artifact(item)
        name=item['name']
        role=item.get('role')
        need(isinstance(role,str) and role in ROLES,"Invalid role")
        need(name.casefold() not in by_name and name.casefold()!=jar['name'].casefold() and name.casefold()!='verification.json',"Duplicate or reserved filename")
        by_name[name.casefold()]=item
        need(isinstance(item.get('commit'),str) and COMMIT.fullmatch(item['commit']),"Commit must be a full immutable SHA")
        path=item.get('path')
        need(isinstance(path,str) and all(safe_name(part) for part in path.split('/')),"Invalid repository path")
        need(PurePosixPath(path).name==name,"Path/name mismatch")
        total+=item['size']
    need(total<=MAX_BYTES,"Delivery exceeds size limit")
    roles={x['role'] for x in files}
    need({'part','sources','native_video','report'}<=roles,"Missing required evidence category")
    parts=jar.get('parts')
    need(isinstance(parts,list) and bool(parts) and all(isinstance(n,str) for n in parts),"Missing parts")
    expected=[x['name'] for x in files if x['role']=='part']
    need(len(parts)==len(set(parts)) and set(parts)==set(expected),"Part list mismatch")
    need(sum(by_name[n.casefold()]['size'] for n in parts)==jar['size'],"Part size sum mismatch")
    return {item['name']:item for item in files}

def download(entry):
    path=quote(entry['path'],safe='/')
    url=f"https://raw.githubusercontent.com/{REPO}/{entry['commit']}/{path}"
    response=urllib.request.urlopen(url,timeout=90)
    if response.geturl()!=url:
        response.close()
        raise DeliveryError("Unexpected redirect")
    return response

def copy_verified(stream, dst, size, digest):
    h=hashlib.sha256()
    count=0
    with dst.open('xb') as output:
        while chunk:=stream.read(1024*1024):
            count+=len(chunk)
            need(count<=size,f"Too much data: {dst.name}")
            h.update(chunk)
            output.write(chunk)
    need(count==size and h.hexdigest()==digest,f"Integrity mismatch: {dst.name}")

def archive_check(path):
    try:
        with zipfile.ZipFile(path) as archive:
            need(bool(archive.namelist()),f"Empty archive: {path.name}")
            need(archive.testzip() is None,f"CRC failure: {path.name}")
    except (OSError,zipfile.BadZipFile,RuntimeError) as exc:
        raise DeliveryError(f"Invalid archive: {path.name}") from exc

def verify(m, destination, fetch=download):
    by_name=validate_manifest(m)
    dest=Path(destination)
    created=False
    try:
        dest.mkdir(parents=False,exist_ok=False)
        created=True
        for item in m['files']:
            path=dest/item['name']
            with fetch(item) as stream:
                copy_verified(stream,path,item['size'],item['sha256'])
            if item['role'] in {'sources','patch','installer'}:
                archive_check(path)
        jar=m['jar']
        target=dest/jar['name']
        h=hashlib.sha256()
        size=0
        with target.open('xb') as out:
            for name in jar['parts']:
                with (dest/name).open('rb') as stream:
                    while chunk:=stream.read(1024*1024):
                        h.update(chunk);size+=len(chunk);out.write(chunk)
        need(size==jar['size'] and h.hexdigest()==jar['sha256'],"Rebuilt JAR integrity mismatch")
        archive_check(target)
        with zipfile.ZipFile(target) as z:
            need('fabric.mod.json' in z.namelist(),"Missing Fabric mod manifest")
        result={'version':m['version'],'sha256':h.hexdigest(),'size':size,'files_verified':len(by_name),'status':'verified'}
        (dest/'verification.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
        return result
    except Exception as exc:
        if created:shutil.rmtree(dest)
        if isinstance(exc,DeliveryError):raise
        raise DeliveryError(str(exc)) from exc

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('manifest',type=Path);parser.add_argument('destination',type=Path)
    args=parser.parse_args()
    try:
        m=json.loads(args.manifest.read_text(encoding='utf-8'))
        print(json.dumps(verify(m,args.destination),indent=2))
        return 0
    except (DeliveryError,OSError,ValueError) as exc:
        print(f"Delivery failed: {exc}",file=sys.stderr)
        return 1

if __name__=='__main__':sys.exit(main())
