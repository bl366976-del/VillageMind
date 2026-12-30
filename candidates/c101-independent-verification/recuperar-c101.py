#!/usr/bin/env python3
"""Recupera os originais C101 publicados, sem instalar ou sobrescrever mods."""
import argparse, hashlib, json, os, pathlib, tempfile, urllib.request, zipfile

BASE = "https://raw.githubusercontent.com/bl366976-del/VillageMind/aaa6b3e9cd31d6b505cf0d9ec585754dec018c56/candidates/c101-regente/"
MANIFEST_SHA = "4241201812e40f412434a4436d79a879d47867ce910b151d47786c6a9c0a4dc9"
def digest(data):
    return hashlib.sha256(data).hexdigest()
def get(name):
    if pathlib.PurePath(name).name != name or name in (".",".."):
        raise ValueError(f"Nome inválido: {name}")
    with urllib.request.urlopen(BASE+name, timeout=90) as response:
        return response.read()
def restore(root, selected):
    manifest_bytes=get("manifest.json")
    if digest(manifest_bytes) != MANIFEST_SHA:
        raise ValueError("Manifesto divergente.")
    manifest=json.loads(manifest_bytes)
    names=list(manifest) if selected=="all" else [selected]
    root.mkdir(parents=True,exist_ok=True)
    for name in names:
        spec=manifest[name]
        dest=root/name
        if dest.exists():
            if digest(dest.read_bytes())==spec["sha256"]:
                print("Já verificado:",name)
                continue
            raise FileExistsError(f"Arquivo diferente existente: {dest}")
        with tempfile.TemporaryDirectory(dir=root) as tmp:
            out=pathlib.Path(tmp)/name
            with out.open("wb") as stream:
                for part in spec["parts"]:
                    data=get(part["file"])
                    if digest(data)!=part["sha256"]:
                        raise ValueError("Parte divergente: "+part["file"])
                    stream.write(data)
            if out.stat().st_size != spec["size"] or digest(out.read_bytes())!=spec["sha256"]:
                raise ValueError("Arquivo reconstruído divergente: "+name)
            if name.endswith((".jar",".zip")):
                with zipfile.ZipFile(out) as archive:
                    bad=archive.testzip()
                    if bad: raise ValueError("Entrada corrompida: "+bad)
            # Link creates the final file atomically and fails if a file already exists.
            os.link(out,dest)
        print("Verificado:",name,spec["sha256"])
    return 0
if __name__=="__main__":
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument("destino",type=pathlib.Path)
    p.add_argument("--arquivo",default="all",
        choices=["all","villagemind-0.15.1-regente.1.jar","VillageMind-C101-Fontes.zip","C101-Juramento.mp4","C101-Modelo.mp4","C101-Regente.jpg","C101-Voz-Juramento.mp3","C101-Voz-Solar.mp3","take101f-video.json"])
    a=p.parse_args()
    raise SystemExit(restore(a.destino,a.arquivo))
