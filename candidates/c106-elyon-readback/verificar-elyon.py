#!/usr/bin/env python3
"""Read-back verification of the preserved C106 studio assets, not a game test."""
import hashlib,json,pathlib,subprocess,sys,urllib.request
from PIL import Image
BASE='https://raw.githubusercontent.com/bl366976-del/VillageMind/b83bf42f0bc0911418c34047337a1d20037399ce/candidates/c106-elyon/'
EXPECTED={
'Elyon-Review.png':('0b0219de7a89d8b4729bc7f6f7eaea0ee9b7235d28310b3533c37793b74c352e',1338828),
'Elyon-Seis-Temas.mp3':('17daa8948305aca45ac2ad81721e7a65316b03271070edda45329fc94860d27a',891779),
'Elyon-Studio.blend':('1d69f65f064f26eed8eac0bc92b67096ea0937ee70531b7254ae3844bc990823',157766)}
out=pathlib.Path(sys.argv[1] if len(sys.argv)>1 else 'readback');out.mkdir(parents=True,exist_ok=True)
report={'source_commit':'b83bf42f0bc0911418c34047337a1d20037399ce','files':{}}
for name,(sha,size) in EXPECTED.items():
 p=out/name
 data=urllib.request.urlopen(BASE+name,timeout=60).read()
 assert len(data)==size and hashlib.sha256(data).hexdigest()==sha,name
 p.write_bytes(data);report['files'][name]={'sha256':sha,'bytes':size,'match':True}
with Image.open(out/'Elyon-Review.png') as im:
 report['png']={'width':im.width,'height':im.height,'mode':im.mode};im.verify()
report['mp3']=json.loads(subprocess.check_output(['ffprobe','-v','error','-show_entries','format=duration,size:stream=codec_name,channels,sample_rate','-of','json',str(out/'Elyon-Seis-Temas.mp3')]))
subprocess.run(['ffmpeg','-v','error','-i',str(out/'Elyon-Seis-Temas.mp3'),'-f','null','-'],check=True);report['mp3_full_decode']=True
expr="import bpy,json; print('VM_BLEND='+json.dumps({'objects':len(bpy.data.objects),'mesh_objects':len([o for o in bpy.data.objects if o.type=='MESH']),'armatures':len(bpy.data.armatures),'actions':len(bpy.data.actions),'materials':len(bpy.data.materials),'images':len(bpy.data.images),'scenes':[s.name for s in bpy.data.scenes],'frames':[(s.frame_start,s.frame_end) for s in bpy.data.scenes]}))"
log=subprocess.check_output(['blender','-b','--disable-autoexec',str(out/'Elyon-Studio.blend'),'--python-expr',expr],stderr=subprocess.STDOUT,text=True)
report['blend']=json.loads(next(x[len('VM_BLEND='):] for x in log.splitlines() if x.startswith('VM_BLEND=')))
report['limits']=['Only the three studio artifacts at this exact commit were validated.','No JAR, Java source, full repertoire or actual native gameplay proof was present under candidates/c106-elyon at the checked commit.','The Blender file opens with mesh objects; zero armatures and zero Actions does not prove a runtime rig or gameplay animation.','No claim about artistic quality, full song count, or original composition provenance is made by this format validation.']
print(json.dumps(report,indent=2,ensure_ascii=False))
