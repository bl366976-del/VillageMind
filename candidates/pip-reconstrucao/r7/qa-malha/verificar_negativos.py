import verificar_glb as V
from pathlib import Path
import zipfile, struct, json, tempfile
p=Path('normal.zip')
j,b,_,_=V.load(p); name='fixture.glb'
def glb(j,b):
 js=json.dumps(j,separators=(',',':')).encode();js+=b' '*((-len(js))%4);b+=b'\0'*((-len(b))%4)
 return struct.pack('<4sII',b'glTF',2,28+len(js)+len(b))+struct.pack('<I4s',len(js),b'JSON')+js+struct.pack('<I4s',len(b),b'BIN\0')+b
def check(label,edit):
 jj=json.loads(json.dumps(j));bb=bytearray(b);edit(jj,bb)
 with tempfile.TemporaryDirectory() as d:
  f=Path(d)/'fixture.zip'
  with zipfile.ZipFile(f,'w') as z:z.writestr(name,glb(jj,bytes(bb)))
  try:V.audit(f)
  except AssertionError:print(label,'PASS rejeitado')
  else:raise AssertionError(label+' accepted')
def accessor_offset(j,i):
 a=j['accessors'][i];v=j['bufferViews'][a['bufferView']];return v.get('byteOffset',0)+a.get('byteOffset',0),a
def uv(j,b):
 p=j['meshes'][0]['primitives'][0];o,a=accessor_offset(j,p['attributes']['TEXCOORD_0']);assert a['componentType']==5126;struct.pack_into('<f',b,o,1.5)
def index(j,b):
 p=j['meshes'][0]['primitives'][0];o,a=accessor_offset(j,p['indices']);fmt={5121:'<B',5123:'<H',5125:'<I'}[a['componentType']];struct.pack_into(fmt,b,o,2**(8*struct.calcsize(fmt))-1)
def transform(j,b):
 node=next(n for n in j['nodes'] if 'mesh' in n);node['scale']=[-1,1,1]
check('UV fora do atlas',uv);check('Índice fora da malha',index);check('Reflexão inesperada',transform)
