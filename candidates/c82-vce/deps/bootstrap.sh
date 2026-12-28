#!/bin/bash
# Authorized official download only: reconstructs dependencies from publisher endpoints.
set -euo pipefail
D="$(cd "$(dirname "$0")" && pwd)"
cd "$D"
mkdir -p libs api-jars natives server-runtime slots
fetch() { curl -fsSL --retry 3 --max-time 230 "$1" -o "$2"; }
fetch https://piston-meta.mojang.com/mc/game/version_manifest_v2.json versions.json
python3 - <<'PY'
import json, subprocess,hashlib
v=next(x for x in json.load(open('versions.json'))['versions'] if x['id']=='26.4.1')
assert v['sha1']=='2e78ccd27d8b41f8450ba452a9d47689ee544578'
subprocess.check_call(['curl','-fsSL','--retry','3',v['url'],'-o','version.json'])
assert hashlib.sha1(open('version.json','rb').read()).hexdigest()==v['sha1']
PY
# adoptium.json is pinned release metadata captured directly from api.adoptium.net:
# /v3/assets/latest/25/hotspot?architecture=x64&image_type=jdk&os=linux&vendor=eclipse
# Do not replace with "latest": verify checksum before downloading the pinned package.
python3 - <<'VERIFY'
import json
p=json.load(open('adoptium.json'))[0]['binary']['package']
assert p['checksum']=='760f91b22c3efc9bd1b64ff950598231be82928cc807e30691a0e7a2995a62c0'
assert 'jdk-25.0.5.1' in p['link']
VERIFY
fetch https://meta.fabricmc.net/v2/versions/loader/26.4.1/0.20.1 fabric-meta.json
fetch https://maven.fabricmc.net/net/fabricmc/fabric-loader/0.20.1/fabric-loader-0.20.1.jar loader.jar
fetch 'https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/0.169.5+26.4.1/fabric-api-0.169.5+26.4.1.jar' api.jar
python3 setup.py
sha1sum -c SHA1-FABRIC.txt
python3 - <<'PY'
import hashlib,zipfile,pathlib
with zipfile.ZipFile('server.jar') as z:
    for desc in ['META-INF/libraries.list','META-INF/versions.list']:
        for line in z.read(desc).decode().splitlines():
            h,m,path=line.split('\t')
            p=pathlib.Path('server-runtime')/pathlib.Path(path).name
            assert hashlib.sha256(p.read_bytes()).hexdigest()==h,p
PY
printf 'D=%s\nJDK=Temurin25.0.5.1+2\nMC=26.4.1\nFABRIC_LOADER=0.20.1\nFABRIC_API=0.169.5+26.4.1\n' "$D" > DEPS_READY
