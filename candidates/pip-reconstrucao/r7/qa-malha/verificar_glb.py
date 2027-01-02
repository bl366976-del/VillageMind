"""Offline R7 GLB structural audit; no model mutation, no GPU/FPS claims."""
import hashlib, json, struct, zipfile, pathlib, sys, collections
import numpy as np
from PIL import Image
from io import BytesIO
def sha(x):return hashlib.sha256(x).hexdigest()
def load(path):
 z=zipfile.ZipFile(path);assert z.testzip() is None
 name=next(x for x in z.namelist() if x.endswith('.glb'))
 b=z.read(name);magic,version,length=struct.unpack_from('<4sII',b);assert magic==b'glTF' and version==2 and length==len(b)
 n,t=struct.unpack_from('<I4s',b,12);assert t==b'JSON'
 j=json.loads(b[20:20+n]);k,t=struct.unpack_from('<I4s',b,20+n);assert t==b'BIN\x00' and 28+n+k==len(b)
 return j,b[28+n:],sha(b),sha(path.read_bytes())
def mat(node):
 if 'matrix' in node:return np.array(node['matrix'],dtype=np.float64).reshape(4,4).T
 x,y,z,w=node.get('rotation',[0,0,0,1]);q=np.array([x,y,z,w]);assert abs(np.linalg.norm(q)-1)<1e-5
 R=np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])
 T=np.eye(4);T[:3,:3]=R@np.diag(node.get('scale',[1,1,1]));T[:3,3]=node.get('translation',[0,0,0]);return T
def read_accessor(j,b,i):
 a=j['accessors'][i];assert 'sparse' not in a;v=j['bufferViews'][a['bufferView']];assert v['buffer']==0
 dt=np.dtype({5121:'u1',5123:'<u2',5125:'<u4',5126:'<f4'}[a['componentType']])
 assert not a.get('normalized',False)
 count=a['count'];width={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}[a['type']]
 off=v.get('byteOffset',0)+a.get('byteOffset',0);stride=v.get('byteStride',width*dt.itemsize)
 assert off+(count-1)*stride+width*dt.itemsize <= v.get('byteOffset',0)+v['byteLength'] <=len(b)
 return np.ndarray((count,width),dtype=dt,buffer=b,offset=off,strides=(stride,dt.itemsize)).copy()
def audit(path):
 j,b,glb,zipsha=load(path)
 parents={};world={}
 for idx,node in enumerate(j['nodes']):
  for child in node.get('children',[]):assert child not in parents;parents[child]=idx
 def get(i):
  if i not in world:
   m=mat(j['nodes'][i]);world[i]=get(parents[i])@m if i in parents else m
  return world[i]
 for i in range(len(j['nodes'])):assert np.isfinite(get(i)).all()
 # Exact material signature excludes name only (all other parameters must match).
 signatures={i:json.dumps({k:v for k,v in m.items() if k!='name'},sort_keys=True) for i,m in enumerate(j['materials'])}
 groups=collections.defaultdict(list);counts=collections.Counter();max_pos=max_norm=0.;bounds=[]
 for i,node in enumerate(j['nodes']):
  if 'mesh' not in node: continue
  pi=parents[i];assert 'mesh' not in j['nodes'][pi],'mesh ancestor needs special adapter'
  W=get(i);P=get(pi);L=np.linalg.solve(P,W);assert np.linalg.det(L[:3,:3])>0
  for pr in j['meshes'][node['mesh']]['primitives']:
   assert pr.get('mode',4)==4
   pos=read_accessor(j,b,pr['attributes']['POSITION']).astype('float64')
   norm=read_accessor(j,b,pr['attributes']['NORMAL']).astype('float64')
   uv=read_accessor(j,b,pr['attributes']['TEXCOORD_0'])
   idx=read_accessor(j,b,pr['indices']).ravel().astype('int64')
   assert len(idx)%3==0 and idx.min()>=0 and idx.max()<len(pos)
   assert np.isfinite(pos).all() and np.isfinite(norm).all() and np.isfinite(uv).all()
   assert (uv>=-1e-6).all() and (uv<=1+1e-6).all()
   hp=np.c_[pos,np.ones(len(pos))]
   old=(hp@W.T)[:,:3]
   new_local=(hp@L.T)[:,:3].astype('float32').astype('float64')
   new=(np.c_[new_local,np.ones(len(pos))]@P.T)[:,:3]
   max_pos=max(max_pos,float(np.max(np.abs(old-new))))
   oldn=norm@np.linalg.inv(W[:3,:3])
   newn=(norm@np.linalg.inv(L[:3,:3])).astype('float32').astype('float64')@np.linalg.inv(P[:3,:3])
   oldn/=np.linalg.norm(oldn,axis=1)[:,None];newn/=np.linalg.norm(newn,axis=1)[:,None]
   max_norm=max(max_norm,float(np.max(np.abs(oldn-newn))))
   tri=old[idx.reshape(-1,3)]
   area=np.linalg.norm(np.cross(tri[:,1]-tri[:,0],tri[:,2]-tri[:,0]),axis=1)/2.
   counts['degenerate_world_triangles']+=int(np.sum(area<1e-10))
   counts['triangles']+=len(idx)//3;counts['primitives']+=1;counts['accessor_vertices']+=len(pos);counts['indices']+=len(idx)
   mi=pr['material'];m=j['materials'][mi];counts['emissive_triangles']+=(len(idx)//3 if any(m.get('emissiveFactor',[0,0,0])) else 0)
   groups[pi,signatures[mi]].append((idx,pos,uv))
   bounds.append((old.min(0),old.max(0)))
 # Verify batching concatenated indices and UV without altering ordering.
 for members in groups.values():
  offset=0;merged=[];all_uv=[]
  for idx,pos,uv in members:merged.append(idx+offset);all_uv.append(uv);offset+=len(pos)
  indices=np.concatenate(merged);merged_uv=np.concatenate(all_uv);start=0;p=0
  for idx,pos,uv in members:
   assert np.array_equal(indices[start:start+len(idx)]-p,idx)
   assert np.array_equal(merged_uv[p:p+len(pos)],uv)
   start+=len(idx);p+=len(pos)
 assert max_pos<1e-5 and max_norm<1e-5
 images=[]
 for image in j.get('images',[]):
  v=j['bufferViews'][image['bufferView']];o=v.get('byteOffset',0);buf=b[o:o+v['byteLength']]
  with Image.open(BytesIO(buf)) as im:images.append({'size':im.size,'sha256':sha(buf)})
 return {'archive':path.name,'archiveSHA256':zipsha,'glbSHA256':glb,'nodes':len(j['nodes']),'meshes':len(j['meshes']),'pivots':sum('mesh' not in n for n in j['nodes']),'materials':len(j['materials']),'distinct_material_signatures':len(set(signatures.values())),'images':images,**counts,'rigid_pivot_material_groups':len(groups),'padded_quad_vertices_if_exported':4*counts['triangles'],'max_world_position_error_float32_study_units':max_pos,'max_world_normal_absolute_error':max_norm,'UVs_indices_preserved_in_grouping':True,'bounds':[np.min([x[0] for x in bounds],axis=0).tolist(),np.max([x[1] for x in bounds],axis=0).tolist()],'note':'Offline candidate batching; groups do not equal draw calls. No game runtime/GPU test. Materials remain distinct where signatures differ. No geometry reduction.'}
if __name__=='__main__': print(json.dumps([audit(pathlib.Path(f)) for f in sys.argv[1:]],indent=2))
