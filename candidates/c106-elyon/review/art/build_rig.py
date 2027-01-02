"""Modelagem cúbica de Élyon. Unidades em pixels-modelo (16 por bloco), +Y para baixo, -Z para frente."""
import math,json
from pathlib import Path
palette=[s.split()[0] for s in open("palette.tsv")]
joints={}
def joint(name,parent,x=0,y=0,z=0,rx=0,ry=0,rz=0):
 assert parent=='base' or parent in joints
 assert name not in joints
 joints[name]=dict(parent=parent,pivot=[x,y,z],rotation=[rx,ry,rz],boxes=[])
 return name
def b(name,key,x,y,z,w,h,d):
 assert key in palette and w+d<=16 and h+d<=16, (key,w,h,d)
 joints[name]['boxes'].append([key,x,y,z,w,h,d])
def c(name,key,x,y,z,w,h,d):
 b(name,key,x-w*.5,y,z-d*.5,w,h,d)
def jewel(name,x,y,z,r):
 c(name,"gold",x,y,z,r*1.5,r*1.5,.4)
 c(name,"amethyst",x,y+.1,z-.23,r,r*1.25,.27)
 c(name,"facet",x-r*.2,y+.14,z-.41,r*.43,r*.46,.1)
def line(parent,name,key,x,y,z,dx,dy,w=.16,d=.15):
 a=joint(name,parent,x,y,z,0,0,-math.atan2(dx,dy))
 c(a,key,0,0,0,w,math.hypot(dx,dy),d)
def heart(parent,name,x,y,z,sc):
 a=joint(name,parent,x,y,z,0,0,-.17)
 rows=['.sss.sss.','sgggsgggs','sggssgggs','sgggssggs','.sggssgs.','..gssgs..','...ssg...','....s....']
 for i,row in enumerate(rows):
  j=0
  while j<len(row):
   col=row[j];k=j+1
   while k<len(row) and row[k]==col:k+=1
   if col!='.':b(a,'steel' if col=='s' else 'silver',sc*(j-4.5),i*sc,0,sc*(k-j),sc,.25)
   j=k
 b(a,"white",-sc*2,sc,-.02,sc*1.6,sc,.08)
sides=[(-1,'r'),(1,'l')]
joint('hips','base',0,10.8,0)
sp=joint('spine','hips',0,-.7,0)
joint('neck',sp,0,-10,0)
hd=joint('head','neck',0,-.94,0)
c('neck','skin',0,-1.5,0,3.8,2.2,3.1)
c('neck','belt',0,-.67,0,3.95,.56,3.29)
c('neck','silver',0,-.59,-1.69,.55,.44,.28)
c(hd,'skin',0,-6.9,0,7.56,6.9,6.9)
c(hd,'skin2',0,-.18,.45,6.4,.28,5.5)
c(hd,'skin2',0,-1.82,-3.48,.45,.17,.13)
joint('jaw',hd,0,-.99,-3.49)
c('jaw','lip',0,-.11,0,1.46,.24,.13)
c('jaw','rose',0,.1,.02,.85,.11,.08)
c('jaw','lip',.72,-.21,0,.25,.18,.12)
joint('blush',hd)
joint('tears',hd)
for s,n in sides:
 c(hd,'skin',s*3.83,-3.45,-1.2,.69,1.57,1.18)
 c(hd,'skin2',s*3.99,-3.08,-1.84,.32,.72,.15)
 a=joint('ear_'+n,hd,s*4.19,-1.94,-2.62)
 b(a,"silver",-.09,0,0,.18,2.13,.22)
 b(a,"silver",-.08,.15,0,.52,.24,.22)
 b(a,"steel",-.46,1.91,0,.54,.46,.3)
 b(a,"glint",-.39,2.02,-.08,.25,.19,.11)
 eye=joint("eye_"+n,hd,s*1.92,-2.61,-3.48)
 c(eye,"white",0,-.69,0,2.12,1.22,.13)
 iris=joint("iris_"+n,eye,0,0,-.095)
 c(iris,"eye",0,-.67,0,1.17,1.16,.11)
 c(iris,"eye2",0,.14,-.066,1.03,.3,.07)
 c(iris,"ink",0,-.46,-.08,.58,.68,.069)
 c(iris,"white",-.33,-.43,-.14,.36,.33,.1)
 c(iris,"glint",.35,.17,-.141,.21,.17,.08)
 lid=joint("lid_"+n,hd,s*1.88,-3.25,-3.78,0,0,-s*.07)
 c(lid,'ink',0,-.16,0,2.35,.31,.16)
 c(lid,'ink',s*1.15,-.3,0,.36,.27,.15)
 brow=joint("brow_"+n,hd,s*1.81,-3.94,-3.53,0,0,-s*.04)
 c(brow,'hair0',0,-.11,0,1.94,.23,.15)
 c("blush","rose",s*2.52,-1.88,-3.48,1.13,.22,.09)
 c("tears","tear",s*2.57,-1.99,-3.67,.24,1.44,.24)
c(hd,"hair1",0,-7.46,.17,8.24,3.0,7.72)
c(hd,"hair2",0,-7.93,.11,7.45,.64,6.77)
c(hd,"hair1",0,-6.19,3.15,8.34,5.28,1.78)
for i,(x,ln,rot,col,z) in enumerate([(-3.12,3.13,.19,2,-3.41),(-2.01,2.32,.19,3,-3.53),(-1.06,3.26,.27,3,-3.67),(-.28,4.35,-.24,4,-3.86),(.73,2.98,-.31,3,-3.76),(1.6,2.54,-.22,4,-3.51),(2.65,3.12,-.19,3,-3.44)]):
 lock=joint('bang'+str(i),hd,x,-7.36,z,0,0,rot)
 c(lock,'hair'+str(col),0,0,0,1.81,ln*.69,1.2)
 c(lock,'hair'+str(col-1),0,ln*.66,0,1.4,ln*.25,1.11)
 c(lock,'hair'+str(max(1,col-2)),-.12,ln*.86,0,.88,ln*.22,.91)
 c(lock,'hair5' if col>=4 else 'hair4',-.16,.81+(i%3)*.17,-.62,.92,.35,.12)
 c(lock,'hair4' if col>=4 else 'hair3',.36,1.13+(i%3)*.17,-.62,.55,.28,.12)
for s,n in sides:
 for i,(y,z,ln,rot) in enumerate([(-6.48,-2.8,4.53,.042),(-6.79,-.56,3.27,.155),(-5.4,1.13,4.81,.165),(-4.3,2.6,6.58,-.06)]):
  a=joint("lock"+n+str(i),hd,s*3.47,y,z,0,0,-rot*s)
  c(a,"hair3" if i<2 else "hair2",0,0,0,1.52,ln*.58,2.04)
  c(a,"hair2" if i<2 else "hair1",s*.08,ln*.5,0,1.28,ln*.32,1.96)
  c(a,"tip1",s*.21,ln*.8,0,1.14,ln*.27,1.62)
  c(a,"tip2",s*.42,ln,0,.76,ln*.16,1.24)
for i in range(-2,3):
 a=joint("tail"+str(i+2),hd,i*1.42,-3.8,3.66,.08,0,-i*.04)
 c(a,"hair1",0,0,0,1.61,3.53,1.23)
 c(a,"tip1",0,3.43,0,1.41,1.64,.98)
 c(a,"tip2",0,5,0,1.11,.88-(i%2)*.48,.83)
line(hd,'cowlick','hair4',-.47,-7.64,-1.07,-1.22,-1.12,.66,.94)
line(hd,'cowlick2','hair3',-1.42,-8.51,-1.07,-1.27,.07,.45,.64)
heart(hd,"clip",2.69,-6.72,-4.41,.236)
line(hd,"pin","silver",1.3,-4.94,-4.28,1.45,-1,.16)
for s,n in sides:
 line(hd,'tuft'+n,'hair3',s*3.74,-6.14,1.18,s*1.32,-.37,.68,1.52)
 line(hd,'flick'+n,'tip1',s*3.84,-3.66,1.5,s*1.31,.38,.65,1.34)
 line(hd,'flickend'+n,'tip2',s*5.01,-3.31,1.5,s*.51,-.14,.42,1.01)
c(sp,'shirt',0,-10.03,0,7.25,5.83,4.1)
c(sp,'coat',0,-4.74,0,6.4,4.9,3.95)
c(sp,'belt',0,-.51,0,7.47,1.11,4.61)
c(sp,'gold2',0,-.47,-2.34,1.52,.83,.3)
c(sp,'belt',0,-.29,-2.52,.98,.44,.16)
for s,n in sides:
 lapel=joint("lapel"+n,sp,s*1.97,-10.44,-2,0,0,s*.43)
 c(lapel,"fold",0,.1,0,1.83,2.97,.71)
 c(lapel,"trim",0,0,-.12,1.64,2.71,.66)
 line(sp,"seam"+n,"fold",s*1.4,-9.41,-2.08,-s*1.35,3.73,.19)
 c(sp,'coat2',s*2.26,-4.82,-1.99,1.77,4.45,.31)
 c(sp,'gold2',s*1.35,-4.84,-2.22,.15,4.43,.17)
 c(sp,'gold2',s*3.12,-4.84,-2.22,.16,4.46,.17)
 c(sp,'gold',s*2.24,-4.89,-2.21,2.05,.21,.17)
 for k in range(3):
  line(sp,f"lace{n}{k}","lilac",s*.89,-4.23+k*1.18,-2.11-.08*s,-s*1.78,1.14,.17)
  c(sp,"gold2",s*.91,-4.34+k*1.18,-2.1,.31,.28,.23)
c(sp,'silver',0,-9.56,-2.18,.24,.97,.16)
c(sp,'silver',-.17,-8.73,-2.18,.55,.38,.16)
c(sp,'velvet',3.31,-10.41,.36,3.58,2.78,5.35)
c(sp,'plum',3.12,-8.34,-1.82,2.88,.97,1.53)
jewel(sp,2.72,-9.72,-2.64,1.04)
line(sp,"strand","gold2",2.33,-8.64,-2.45,-2.05,1.12,.11)
joint("beads",sp,3.42,-8.67,-2.6)
c("beads","gold2",0,0,0,.14,2.11,.14)
c("beads","gold",0,2,0,.47,.74,.36)
joint("cape",sp,1.48,-9.6,2.52,.17,0,-.05)
joint("train","cape",0,9.3,0,.1)
for k,x in enumerate([-3.39,-1.69,0,1.69,3.39]):
 color=['plum','velvet','shadow','plum','velvet'][k]
 z=(k%2)*.34
 c('cape',color,x,0,z,1.73,9.6,.69)
 end=8.9+(2-abs(2-k))*.97
 c('train',color,x,0,z,1.74,end,.73)
 c('train','satin',x,end-.66,z,1.76,.86,.81)
 c('train','gold2',x,end-.71,z+.42,1.74,.19,.15)
 c('train','gold',x,end-1.42,z+.42,.36,.48,.13)
for s in [-1,1]:
 c('cape','gold',s*4.11,0,0,.21,9.6,.82)
 c('train','gold',s*4.11,0,0,.21,8.8,.82)
c("hips","skirt",0,-.03,0,7.36,3.66,4.52)
for side,tag in [(-1,"front"),(1,"back")]:
 for k in range(-2,3):
  a=joint(tag+str(k+2),"hips",k*1.41,.03,side*1.98,.241*side,0,-k*.087)
  c(a,"skirt2" if k%2 else "skirt",0,0,0,1.96,4.72,.88+(k%2)*.26)
  c(a,"velvet" if k%2 else "satin",0,4.67,0,2.05,.68,.94)
  c(a,"gold",0,4.19,.67*side,1.88,.13,.14)
  c(a,"gold2",0,3.72,.67*side,.25,.36,.13)
  if k%2==0:
   c(a,"gold",-.39,3.48,.67*side,.33,.23,.12)
   c(a,"gold",.39,3.48,.67*side,.33,.23,.12)
for s,n in sides:
 a=joint("flank"+n,"hips",s*3.23,0,0,0,0,-s*.275)
 c(a,"skirt",0,0,0,1.24,4.7,5.51)
 c(a,"plum",0,4.61,0,1.39,.71,5.8)
 c(a,"gold",s*.618,4.18,0,.15,.13,5.41)
 jewel(a,0,.24,-3.02,.58)
 chain=joint("chain"+n,"hips",s*2.83,-.39,-2.61,-.3,0,-s*.105)
 c(chain,"silver",0,.06,0,.16,1.6,.19)
 jewel(chain,0,1.52,0,.49)
heart("hips","pendant",1.78,.53,-3.19,.159)
line("hips","chainline","silver",.5,-.4,-2.78,1.22,1,.12)
for s,n in sides:
 a=joint("arm"+n,sp,s*4.65,-8.49,0)
 c(a,"fold",0,-1.03,0,2.88,5.35,2.94)
 c(a,"shirt",0,-.87,0,3.07,4.56,3.08)
 f=joint("fore"+n,sp,s*4.65,-4.18,0)
 c(f,"shirt",0,-.35,0,3.14,3.91,3.21)
 c(f,"trim",0,.66,0,3.23,.38,3.31)
 c(f,"fold",0,2.68,0,3.36,.96,3.45)
 c(f,"gold",0,3.62,0,2.48,.34,2.56)
 c(f,"trim",0,3.93,0,2.82,.74,2.81)
 h=joint("hand"+n,sp,s*4.65,.32,-1)
 c(h,"skin",0,-.59,0,1.87,1.62,1.65)
 c(h,"skin2",-.84*s,-.14,-.42,.51,1.09,.93)
 g=joint("fingers"+n,h,0,.87,-.38)
 c(g,"skin",-.53,0,0,.53,.72,.95)
 c(g,"skin",0,0,0,.49,.79,1.05)
 c(g,"skin",.53,0,0,.51,.69,.97)
 c(g,"gold2",s*.37,.12,0,.32,.27,1.05)
 t=joint("thigh"+n,"hips",s*1.77,.27,0)
 c(t,"skin",0,-.34,0,3.16,6.45,3.34)
 col='lace' if s<0 else 'sock'
 c(t,col,0,3.37 if s<0 else 5.29,0,3.24,2.98 if s<0 else 1.06,3.43)
 c(t,'belt',0,3.3 if s<0 else 5.18,0,3.32,.56,3.51)
 if s>0:c(t,'belt',-.61,3.1,-1.69,.32,2.37,.28)
 sh=joint("shin"+n,t,0,6.16,0)
 c(sh,col,0,-.16,0,3.05,3.68,3.19)
 c(sh,"boot",0,2.97,0,3.28,3.13,3.5)
 c(sh,"boot2",0,2.66,0,3.49,.77,3.67)
 c(sh,"gold",0,2.66,0,3.52,.16,3.69)
 for j in range(3):
  line(sh,n+"cross"+str(j),"metal",-.61,3.39+j*.68,-1.8,1.22,.58,.13)
  line(sh,n+"knot"+str(j),"belt",.61,3.39+j*.68,-1.86,-1.22,.58,.16)
 foot=joint('foot'+n,sh,0,5.32,0)
 c(foot,"boot2",0,-.33,-.55,3.37,1.34,4.8)
 c(foot,"boot",0,.89,-.55,3.43,.56,4.86)
 c(foot,"gold",0,.69,-2.97,2.89,.13,.12)
a=joint('lute',sp,-2.37,-2.33,-4.22,0,0,-.48)
for j,(x,w,h) in enumerate([(-4.84,.77,3.59),(-4.08,1.11,5.83),(-2.98,3.81,6.78),(.82,1.12,5.72),(1.93,1.06,4.76),(2.98,.97,3.57)]):
 b(a,'walnut',x,-h/2,-.91,w, h,2.14)
 b(a,'gold',x+.02,-h/2+.03,-1.04,w-.01,h-.06,.24)
 b(a,'maple',x+.045,-h/2+.24,-1.17,w-.05,h-.48,.26)
b(a,"walnut",3.41,-.94,-1.03,8.94,1.88,1.15)
b(a,"rosette",3.38,-.88,-1.17,8.96,1.76,.17)
b(a,"walnut",12.12,-1.16,-.95,2.66,2.32,1.24)
b(a,"gold2",12.28,-1.02,-1.06,2.26,2.04,.23)
b(a,"walnut",12.48,-.8,-1.18,1.92,1.6,.28)
for j in range(3):
 for s in (-1,1):
  c(a,'metal',12.58+j*.84,s*1.41-.34,-.32,.38,.72,.69)
for j in range(13):
 k=12-16.76*(1-2**(-j/12))
 c(a,'metal',k,-.89,-1.21,.083,1.78,.1)
c(a,'walnut',-3.15,-1.68,-1.32,.45,3.36,.51)
for i in range(12):
 j=2*math.pi*i/12
 c(a,'gold2',1.33*math.cos(j),1.33*math.sin(j)-.25,-1.27,.51,.51,.17)
c(a,'rosette',0,-1.13,-1.32,2.06,2.26,.19)
c(a,'ink',0,-.88,-1.43,2.34,1.76,.08)
for k in range(6):
 b(a,"glint" if k<3 else "metal",-3.31,-.68+k*.255,-1.53,15.54,.063,.071)
for s in [-1,1]:
 jewel(a,1.54,s*1.98-.43,-1.32,.51)
 line(a,"vine"+str(s+1),"silver",-2.01,s*2.71,-1.3,2.62,-.51*s,.155)
for i in range(6):
 t=i*math.pi/3
 c(a,'silver' if i%2 else 'steel',-1.81+.47*math.cos(t),2.11+.45*math.sin(t)-.27,-1.37,.59,.56,.19)
c(a,'white',-1.81,1.85,-1.49,.51,.53,.15)
a=joint('diary',sp,-.11,-2.55,-4.69,-.55)
c(a,"book",0,-1.82,0,5.34,3.64,.72)
c(a,"page",0,-1.63,.37,4.91,3.32,.23)
c(a,"gold",0,-1.61,-.37,.2,3.2,.11)
jewel(a,1.22,-.52,-.37,.8)
def ff(x):return f'{round(x,5)}f'
def fs(xs):return ','.join(map(ff,xs))
def save():
 code=['''package dev.villagemind.elyon;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
/** Generated by build_rig.py. Material swatches are sampled at two texels per model pixel. */
final class ElyonMesh {
 static ModelPart bake(){
  MeshDefinition mesh=new MeshDefinition();
  PartDefinition base=mesh.getRoot();''']
 for name,data in joints.items():
  stmt='  PartDefinition '+name+'='+data['parent']+'.addOrReplaceChild("'+name+'",CubeListBuilder.create()'
  for key,*box in data["boxes"]:
   idx=palette.index(key)
   stmt+=f'\n      .texOffs({idx%8*32},{idx//8*16}).addBox({fs(box)})'
  stmt+=',PartPose.offsetAndRotation('+fs(data['pivot']+data['rotation'])+'));'
  code.append(stmt)
 code.append('  return LayerDefinition.create(mesh,256,256).bakeRoot();\n }\n}')
 Path('src/dev/villagemind/elyon/ElyonMesh.java').write_text('\n'.join(code)+'\n')
 Path('rig.json').write_text(json.dumps(joints,indent=2,ensure_ascii=False))
 print(len(joints),'nodes',sum(len(p['boxes']) for p in joints.values()),'cuboids')
save()
root=Path("resources/assets/villagemind")
def vec(*args):return [round(x,4) for x in args]
elements=[]
for key,x,y,z,w,h,d in joints["lute"]["boxes"]:
 cx=8+(x-5)*.8;cy=8-y*.8;cz=8-z*.8
 i=palette.index(key)
 u=i%8*2+.06;v=i//8+.06
 side=dict(texture="#body",uv=vec(u,v,u+1.86,v+.86))
 elements.append({"from":vec(cx,cy-.8*h,cz-.8*d),"to":vec(cx+.8*w,cy,cz),"faces":{s:side for s in ("up","down","north","south","west","east")}})
def show(a,b,c,tx,ty,tz,sc): return {"rotation":[a,b,c],"translation":[tx,ty,tz],"scale":[sc]*3}
model={"textures":{"body":"villagemind:item/elyon_lute","particle":"#body"},"gui_light":"front","elements":elements,"display":{
 "gui":show(-12,10,39,0,0,0,1.10),
 "ground":show(90,0,0,0,1.9,0,.81),
 "fixed":show(0,180,40,0,0,0,1),
 "thirdperson_righthand":show(0,-90,66,0,.8,-1.7,.98),
 "thirdperson_lefthand":show(0,90,-66,0,.8,-1.7,.98),
 "firstperson_righthand":show(0,-44,50,.6,2.4,.4,.83),
 "firstperson_lefthand":show(0,44,-50,.6,2.4,.4,.83)
}}
(root/"models/item/elyon_lute.json").write_text(json.dumps(model,separators=(',',':')))
(root/"items/elyon_lute.json").write_text(json.dumps({"model":{"type":"minecraft:model","model":"villagemind:item/elyon_lute"}}))
(root/"textures/item").mkdir(exist_ok=True,parents=True)
if (root/"textures/entity/elyon/vesper.png").exists():
 (root/"textures/item/elyon_lute.png").write_bytes((root/"textures/entity/elyon/vesper.png").read_bytes())
