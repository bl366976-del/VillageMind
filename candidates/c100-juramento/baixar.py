from pathlib import Path
import hashlib,subprocess,tempfile
base='https://raw.githubusercontent.com/bl366976-del/VillageMind/4972ed602ed5aa32a8ae0280fb5d1535b0b23bb0/candidates/c100-juramento/'
data={'jar': 'villagemind-0.15.0-juramento.1.jar', 'sha256': 'fc026dea60faffb58adab004fa4b282c9058790ef171784ba195e42351737b11', 'bytes': 30397549, 'base': 'bc46e8dc83c9d5984937f48285f6f20f0fbd67aa352afdf8cde6cb323524db8b', 'parts': [{'file': 'VillageMind-C100-01.bin', 'sha256': 'f5d851c2b41fe322fa656ea581c5430c86db4be82556f9c49617dcbaf3eed77d', 'bytes': 6200000}, {'file': 'VillageMind-C100-02.bin', 'sha256': '1de5ee5b0c1f612b9c24e6e25acc106852959669da0d7c49dac5e74e3f97e5eb', 'bytes': 6200000}, {'file': 'VillageMind-C100-03.bin', 'sha256': '54e980c7b71ce53d48ead42d60c86791e71c5ff8b21d44840026c20dc9308ca8', 'bytes': 6200000}, {'file': 'VillageMind-C100-04.bin', 'sha256': 'a0ae40a97d1c6c5b342f73c5d325e9593066a3be64898f580be88bda6437eddb', 'bytes': 6200000}, {'file': 'VillageMind-C100-05.bin', 'sha256': '01f13067a712a206cc4f59739b66f8af78ca884322d2c15f69c41b79a75ea239', 'bytes': 5597549}]}
out=Path(__file__).resolve().with_name(data['jar'])
if out.exists():raise FileExistsError(out)
payload=bytearray()
for part in data['parts']:
 print('Baixando',part['file'],flush=True)
 b=subprocess.check_output(['curl','-fsSL','--retry','3',base+part['file']])
 if hashlib.sha256(b).hexdigest()!=part['sha256']:raise ValueError(part['file'])
 payload.extend(b)
if hashlib.sha256(payload).hexdigest()!=data['sha256']:raise ValueError('JAR incompleto')
with out.open('xb') as f:f.write(payload)
print('JAR verificado:',out)
