"""Deterministic authored voxel atlas refinements, using exact existing UV rectangles.
No model/geometry/UV/alpha or texture dimensions changes. Source is C84.1 user project."""
from PIL import Image,ImageDraw
import numpy as np,zipfile,json,io,hashlib,random,pathlib,collections
ROOT=pathlib.Path(__file__).parent
BASE=ROOT.parent.parent/'c85/villagemind-0.14.85-sprint.1.jar'
OUT=ROOT/'res/assets/villagemind/textures/entity/catalog'
IDS=[77,84,86,89,92]
def rgb(hex):return tuple(bytes.fromhex(hex))
def tx(a,color,amount=.65):
    # Retain source tonal microstructure rather than flat recolor.
    v=np.asarray(a.convert('RGB')).astype(float); med=np.median(v,axis=(0,1)); l=(v-med).mean(axis=2)*.75
    target=np.array(color)[None,None,:]+l[:,:,None]
    arr=np.clip(v*(1-amount)+target*amount,0,255).astype('uint8')
    return Image.fromarray(arr)
def lines(im, pts, c):
    if len(pts)>1:ImageDraw.Draw(im).line(pts,fill=c,width=1)
def rect(im, box, color,outline=False):
    x0,y0,x1,y1=box;w,h=im.size
    if x1<x0 or y1<y0:return
    ImageDraw.Draw(im).rectangle((max(0,x0),max(0,y0),min(w-1,x1),min(h-1,y1)),outline=color if outline else None,fill=None if outline else color)
def edge(im,hi,lo):
    w,h=im.size
    if w<3 or h<3:return
    lines(im,[(0,h-1),(0,0),(w-1,0)],hi)
    lines(im,[(w-1,1),(w-1,h-1),(1,h-1)],lo)
def stud(im,x,y,hi,lo):
    w,h=im.size
    if 0<=x<w and 0<=y<h:
        im.putpixel((x,y),hi)
        if y+1<h:im.putpixel((x,y+1),lo)
def inset(im,hi,lo):
    w,h=im.size
    if w<5 or h<5:return
    rect(im,(1,1,w-2,h-2),lo,True)
    lines(im,[(2,h-3),(2,2),(w-3,2)],hi)
def noise_frag(im,seed,palette,count=6):
    w,h=im.size;r=random.Random(seed)
    if w<5 or h<5:return
    for i in range(count):
        x=r.randrange(1,w-1);y=r.randrange(1,h-1)
        c=palette[i%len(palette)]
        im.putpixel((x,y),c)
        if i%3==0 and x+1<w-1:im.putpixel((x+1,y),c)
def facet(im,hi,lo,seed):
    # Pixel stair-stepped reflection, asymmetric across each face. Never copy same stripe to whole mesh.
    w,h=im.size
    if min(w,h)<5:return
    r=random.Random(seed);x=max(1,min(w-3,w//4+r.randrange(-1,2)))
    y=max(1,h//5);d=ImageDraw.Draw(im)
    for k in range(min(w-x-1,h-y-1,6)):
        u=x+k;v=y+k//2
        if u<w-1 and v<h-1:
            im.putpixel((u,v),hi)
            if v+1<h-1:im.putpixel((u,v+1),lo)
def nocturite(im,k,f,seed):
    w,h=im.size
    pal={'cowl':'34495e','mantle':'2e3d51','spine':'465869','plate':'405467','foot':'293644','joint':'344253','ear':'3b4867'}
    a=tx(im,rgb(pal[k]),.58)
    if k in ('cowl','mantle','plate','spine'):
        # Schist-like reflection over deep glass: fine chipped edge and offset facets.
        if min(w,h)>=6:
            if f in ('up','north','south'):
                facet(a,rgb('8499aa'),rgb('52677e'),seed)
            noise_frag(a,seed,[rgb('526b7c'),rgb('647c91'),rgb('28394a')],max(2,w*h//43))
        if f=='up' and w>=8 and h>=6:
            lines(a,[(2,2),(w-4,2)],rgb('637b8d'))
            lines(a,[(2,3),(w-5,3)],rgb('34495d'))
        if k=='plate' and h>=7:
            lines(a,[(1,2),(1,h-3)],rgb('7991a5'))
            lines(a,[(2,2),(2,h-3)],rgb('314353'))
    if k=='foot' and h>=4 and f not in ('up','down'):
        rect(a,(1,h-2,w-2,h-1),rgb('202b35'))
        for xx in range(2,w-1,3):stud(a,xx,h-2,rgb('435a68'),rgb('26333e'))
    if k=='joint' and h>=6:
        lines(a,[(1,h-3),(w-2,h-3)],rgb('1c2e40'))
        lines(a,[(1,h-4),(w-2,h-4)],rgb('607b90'))
    if k=='ear' and min(w,h)>=3:
        lines(a,[(0,0),(w-1,0)],rgb('8195b6'))
    return a

def vein(im,base,accent,seed,branch=True):
    w,h=im.size
    if min(w,h)<5:return
    r=random.Random(seed);x=w//2+r.randrange(-1,2)
    pts=[(x,h-2),(x,h*2//3),(max(1,x-1),h//2),(x,h//3),(x,1)]
    lines(im,pts,base)
    if x+1<w-1:lines(im,[(x+1,h-2),(x+1,h//2),(x+1,2)],accent)
    if branch and w>=8 and h>=7:
        for sign in [-1,1]:
            yy=h//2+(sign>0);xx=max(1,min(w-2,x+sign*(w//2-2)))
            pts=[(x,yy),(x+sign,yy-1),(xx, max(1,yy-3))]
            lines(im,pts,accent)
def vital(im,k,f,seed):
    w,h=im.size
    pal={'shell':'326f56','germ':'5b9d69','leaf':'73ad70','root':'42644e','palm':'598f6e','node':'c4e6b9'}
    a=tx(im,rgb(pal[k]),.63)
    if k=='node':
        # Seed core, bright center with dark emerald socket.
        if min(w,h)>=5:
            d=ImageDraw.Draw(a);cx=w//2;cy=h//2;r=min(w,h)//2-1
            d.polygon([(cx,cy-r),(cx+r,cy),(cx,cy+r),(cx-r,cy)],fill=rgb('26644e'))
            d.polygon([(cx,cy-r+1),(cx+r-1,cy),(cx,cy+r-1),(cx-r+1,cy)],fill=rgb('a9e6b5'))
            if r>=3:d.point((cx,cy),fill=rgb('edf8ce'))
        return a
    if k in ('germ','leaf','palm'):
        if min(w,h)>=5 and f!='down':
            vein(a,rgb('32694e'),rgb('a5cf8d'),seed,k!='palm')
            facet(a,rgb('c2e5a1'),rgb('75aa74'),seed)
    if k=='shell':
        if w>=8 and h>=7:
            # Carapace plates contain irregular verdigris channels rather than a repeated metal frame.
            yr=h//2
            lines(a,[(2,yr+1),(w//4,yr),(w//2,yr+2),(3*w//4,yr),(w-3,yr)],rgb('235846'))
            lines(a,[(2,yr),(w//4,yr-1),(w//2,yr+1),(3*w//4,yr-1),(w-3,yr-1)],rgb('79b682'))
            noise_frag(a,seed,[rgb('51966b'),rgb('91bd85'),rgb('295e4c')],max(4,w*h//38))
    if k=='root':
        # Moss-darker contact pads with bark-root veins; exact feet unchanged geometry.
        if h>=5 and f!='up':rect(a,(1,h-2,w-2,h-1),rgb('30463d'))
        if min(w,h)>=5:vein(a,rgb('304b3c'),rgb('6d9564'),seed,False)
    return a

def fissure(im,seed,light,dark,heat=True):
    w,h=im.size
    if min(w,h)<4:return
    r=random.Random(seed);x=r.randrange(1,w-1);y=1;pts=[(x,y)]
    for y in range(2,h-1):
        x=max(1,min(w-2,x+r.choice([-1,0,0,1])))
        pts.append((x,y))
    lines(im,pts,dark)
    for i,(x,y) in enumerate(pts):
        if heat and i%3!=1:im.putpixel((x,y),light)
        if i%4==0 and x+1<w-1:im.putpixel((x+1,y),dark)
def forge(im,k,f,seed):
    w,h=im.size
    if k=='hearth':
        # Actual kiln cavity stays brightest; layered vertical heat inlay on original crack texture.
        a=tx(im,rgb('e67a30'),.48)
        if min(w,h)>=7 and f in ('north','south'):
            yr=h//2;cx=w//2
            d=ImageDraw.Draw(a);d.polygon([(2,h-2),(4,yr),(cx-2,yr-2),(cx,2),(cx+3,yr),(w-4,yr-1),(w-2,h-2)],fill=rgb('f2a83e'))
            d.polygon([(cx-3,h-2),(cx-2,yr+1),(cx,yr-2),(cx+2,yr+1),(cx+4,h-2)],fill=rgb('ffdc80'))
            fissure(a,seed,rgb('ffd289'),rgb('f17928'))
        return a
    if k=='grate':
        a=tx(im,rgb('60433b'),.82)
        if min(w,h)>=3:
            lines(a,[(1,0),(w-2,0)],rgb('e69b52'))
            lines(a,[(1,h-1),(w-2,h-1)],rgb('382a2c'))
        return a
    pal={'kiln':'5d4239','lintel':'69473a','base':'57433c','foot':'3d3839','joint':'4b3c37','tong':'5b4841','tip':'98512f','needle':'8c4a2e','head':'a36942'}
    a=tx(im,rgb(pal[k]),.72)
    if k=='head' and min(w,h)>=5:
        facet(a,rgb('d4a56a'),rgb('98704d'),seed)
        fissure(a,seed,rgb('cf7d3c'),rgb('87543a'),True)
    if k in ('kiln','lintel') and min(w,h)>=6:
        # Heat-resistant masonry seams (alternating bricks), with limited hot fissure at one side.
        for yy in range(4,h-1,6):
            lines(a,[(1,yy),(w-2,yy)],rgb('3d3030'))
            for xx in range(3+(yy//6%2)*3,w-1,7):lines(a,[(xx,max(1,yy-4)),(xx,yy)],rgb('463335'))
        if f in ('north','east','west'):fissure(a,seed,rgb('b96a3b'),rgb('563532'))
        noise_frag(a,seed,[rgb('775143'),rgb('4d3a34'),rgb('88634e')],max(2,w*h//55))
    if k in ('tip','needle'):
        if min(w,h)>=4:
            edge(a,rgb('d18b51'),rgb('563930'));fissure(a,seed,rgb('eeb066'),rgb('8a432f'))
    if k in ('foot','base') and h>=4 and f not in ('up','down'):
        rect(a,(1,h-2,w-2,h-1),rgb('2b292c'))
    if k in ('tong','joint') and min(w,h)>=5:
        lines(a,[(1,1),(1,h-2)],rgb('866b57'))
        lines(a,[(w-2,1),(w-2,h-2)],rgb('3a3233'))
    return a

def stratum(im,seed,dark,light):
    w,h=im.size
    if w<5 or h<5:return
    r=random.Random(seed)
    for row in range(h//3,h-2,max(6,h//2)):
        offset=r.randrange(-1,2)
        pts=[(1,row)]
        for x in range(2,w-1,3):
            y=max(1,min(h-2,row+offset+r.choice([-1,0,1])))
            pts.append((x,y))
        pts.append((w-2, row));lines(im,pts,dark)
        lines(im,[(x,max(0,y-1)) for x,y in pts],light)
def quartz(im,seed):
    w,h=im.size
    if min(w,h)<4:return
    r=random.Random(seed);x=w//3;pts=[]
    for y in range(1,h-1):
        x=max(1,min(w-2,x+r.choice([-1,0,1,1])))
        pts.append((x,y))
    lines(im,pts,rgb('c2bc9c'))
    for i,(x,y) in enumerate(pts):
        if i%2==0:im.putpixel((x,y),rgb('eee6c8'))
        if i%3==1 and x+1<w-1:im.putpixel((x+1,y),rgb('aaa98f'))
def earth(im,k,f,seed):
    w,h=im.size
    pal={'foundation':'696757','buttress':'79735f','outcrop':'8b876f','foot':'454942','joint':'66675b','survey':'787465','scale':'8b8266','head':'817963'}
    a=tx(im,rgb(pal[k]),.63)
    if k in ('foundation','buttress','foot','joint','survey'):
        if f not in ('up','down') and k in ('foundation','buttress','survey'):stratum(a,seed,rgb('535549'),rgb('908e7a'))
        noise_frag(a,seed,[rgb('4d5348'),rgb('a19d85'),rgb('86856f')],max(2,w*h//40))
    if k=='head':
        noise_frag(a,seed,[rgb('787766'),rgb('aaa28a'),rgb('676655')],max(2,w*h//55))
    if k=='outcrop':
        if min(w,h)>=4:
            quartz(a,seed)
            facet(a,rgb('c6c3a6'),rgb('a29f86'),seed)
    if k=='scale' and w>=5 and h>=3:
        # Instrument markings along the actual vibration ruler, not imaginary UI.
        for x in range(2,w-1,3):stud(a,x,h//2,rgb('dfc38a'),rgb('5f5745'))
    if k=='foot' and h>=4 and f not in ('up','down'):
        rect(a,(1,h-2,w-2,h-1),rgb('353c36'))
    return a

def void(im,k,f,seed):
    w,h=im.size
    pal={'pillar':'33344e','bridge':'3c3656','arch':'4c3f6b','line':'6f53a7','foot':'292f43','joint':'343650','arm':'3f4663'}
    a=tx(im,rgb(pal[k]),.62)
    if k=='line':
        if w>=3:
            lines(a,[(w//2,0),(w//2,h-1)],rgb('d8bfff'))
            if w>=4:lines(a,[(max(0,w//2-1),0),(max(0,w//2-1),h-1)],rgb('8b6fc0'))
        return a
    if k in ('pillar','bridge','arch'):
        if min(w,h)>=5:
            # Obsidian glass striations; one asymmetric lavender vein near an inlaid corner.
            facet(a,rgb('9282bc'),rgb('5d527e'),seed)
            noise_frag(a,seed,[rgb('776995'),rgb('51476e'),rgb('393650')],max(2,w*h//55))
        if k=='pillar' and w>=6 and h>=10 and f in ('east','west','north'):
            # Narrow engraved dimensional seam, no whole face border.
            xx=2 if f=='west' else w-3
            lines(a,[(xx,2),(xx,h-3)],rgb('211e37'))
            lines(a,[(xx+(1 if xx<w//2 else -1),3),(xx+(1 if xx<w//2 else -1),h-4)],rgb('8068b1'))
            for yy in [h//3,2*h//3]:stud(a,xx,yy,rgb('b7a2e3'),rgb('443465'))
    if k=='arch' and min(w,h)>=3:
        lines(a,[(1,1),(w-2,1)],rgb('ac8cd1'))
    if k in ('foot','joint') and h>=4 and f not in ('up','down'):
        rect(a,(1,h-2,w-2,h-1),rgb('252a3d'))
        if h>=7:lines(a,[(1,h-4),(w-2,h-4)],rgb('5e527e'))
    return a

def kind(id,n):
    if id==77:
        if n in ('head','slit','slit_frame','mouth'):return None
        if n=='sloping_cowl':return 'cowl'
        if n=='crouched_mantle':return 'mantle'
        if n=='low_spine':return 'spine'
        if n.startswith('Orelhas'):return 'ear'
        if 'foot' in n:return 'foot'
        if 'ankle' in n:return 'joint'
        return 'plate'
    if id==84:
        if n=='head' or n.startswith(('socket','eye','mouth')):return None
        if n=='life_node':return 'node'
        if n.startswith('vital_germ'):return 'germ'
        if n.startswith(('leaf_spire','Folhas')):return 'leaf'
        if n.startswith('root'):return 'root'
        if n.startswith(('careArm','protective_palm')):return 'palm'
        return 'shell'
    if id==86:
        if n in ('slit','slit_frame','mouth'):return None
        if n=='head':return 'head'
        if n=='thermal_hearth':return 'hearth'
        if n.startswith('heat_grate'):return 'grate'
        if n=='kiln_lintel':return 'lintel'
        if n=='kiln_base':return 'base'
        if n.startswith('kiln'):return 'kiln'
        if 'foot' in n:return 'foot'
        if 'ankle' in n or 'grip' in n:return 'joint'
        if n.startswith('gripper_tip'):return 'tip'
        if n.startswith('Agulha'):return 'needle'
        return 'tong'
    if id==89:
        if n.startswith(('eye','socket','mouth')):return None
        if n=='head':return 'head'
        if n=='stone_foundation':return 'foundation'
        if n=='rock_buttress':return 'buttress'
        if n.startswith('outcrop'):return 'outcrop'
        if n.startswith('Escala'):return 'scale'
        if 'foot' in n:return 'foot'
        if 'ankle' in n:return 'joint'
        return 'survey'
    if id==92:
        if n=='singular_sensor':return None
        if n.startswith('anomaly_pillar'):return 'pillar'
        if n=='inner_void_line':return 'line'
        if n.startswith('Calço'):return 'arch'
        if 'foot' in n:return 'foot'
        if 'ankle' in n:return 'joint'
        if n.startswith('sensor_arm'):return 'arm'
        return 'bridge'
def modify(id,im,j):
    target=im.copy();used=np.zeros((im.height,im.width),dtype=np.int16);detail=collections.Counter();changedFace=[]
    for part in j['parts']:
        for cube in part['cubes']:
            n=cube['name']; k=kind(id,n)
            for face, spec in cube['faces'].items():
                assert spec.get('rotation',0)==0
                uv=spec['uv'];assert all(float(x).is_integer() for x in uv)
                x0,y0,x1,y1=map(int,uv);assert x0<x1 and y0<y1
                used[y0:y1,x0:x1]+=1
                if not k:continue
                src=im.crop((x0,y0,x1,y1)).convert('RGBA')
                if min(src.size)<3:continue
                rgbIm=src.convert('RGB')
                seed=int.from_bytes(hashlib.sha256((str(id)+n+face).encode()).digest()[:4],'big')
                new={77:nocturite,84:vital,86:forge,89:earth,92:void}[id](rgbIm,k,face,seed)
                # Preserve all alpha (including any original transparent texels).
                new.putalpha(src.getchannel('A')); target.paste(new,(x0,y0)); detail[k]+=1
                if new.tobytes()!=src.tobytes():changedFace.append([part['name'],n,face,k,uv])
    assert used.max()==1, f'overlapping UV {id}'
    orig=np.asarray(im);a=np.asarray(target);diff=np.any(orig!=a,axis=2)
    assert np.array_equal(orig[:,:,3],a[:,:,3])
    assert not np.any(diff & (used==0))
    return target,dict(id=id,usedTexels=int(np.count_nonzero(used)),faceCount=sum(len(c['faces']) for p in j['parts'] for c in p['cubes']),changedTexels=int(diff.sum()),changedFaceCount=len(changedFace),faceKinds=dict(detail),changedFaces=changedFace)
def main():
    results=[]
    with zipfile.ZipFile(BASE) as z:
        for id in IDS:
            n=f'golem_{id:03}';asset=f'assets/villagemind/textures/entity/catalog/{n}.png';jp=f'assets/villagemind/catalog/{n}.json'
            orig=z.read(asset);jbytes=z.read(jp)
            j=json.loads(jbytes);im=Image.open(io.BytesIO(orig)).convert('RGBA')
            # Exact owned project asset, preserve and make traceable.
            t,report=modify(id,im,j);p=OUT/f'{n}.png';t.save(p,optimize=True)
            report['baseTextureSHA256']=hashlib.sha256(orig).hexdigest();report['newTextureSHA256']=hashlib.sha256(p.read_bytes()).hexdigest();report['exactModelSHA256']=hashlib.sha256(jbytes).hexdigest()
            report['textureSize']=list(im.size);results.append(report)
            print(id,report['changedTexels'],report['changedFaceCount'],report['faceKinds'])
    (ROOT/'qa/refinement.json').write_text(json.dumps(results,indent=2,ensure_ascii=False)+'\n')
if __name__=='__main__':main()
