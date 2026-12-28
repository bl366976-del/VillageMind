"""Deterministic authored voxel atlas refinements, using exact existing UV rectangles.
No model/geometry/UV/alpha or texture dimensions changes. Source is C84.1 user project."""
from PIL import Image,ImageDraw
import numpy as np,zipfile,json,io,hashlib,random,pathlib,collections
ROOT=pathlib.Path(__file__).parent
BASE=ROOT.parent.parent/'c84/villagemind-0.14.84-sprint.1.jar'
OUT=ROOT/'res/assets/villagemind/textures/entity/catalog'
IDS=[78,82,95]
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
def bronze(im,kind,face):
    w,h=im.size
    im=tx(im,rgb('796044'),.78)
    edge(im,rgb('b19a72'),rgb('4d3b2d'))
    if kind=='column':
        if w>=4 and h>=7:
            # Narrow cast bronze column: alternating oxidized recess and narrow polish strip.
            lines(im,[(1,1),(1,h-2)],rgb('b38c52'))
            lines(im,[(w-2,1),(w-2,h-2)],rgb('453b31'))
            for yy in [2,h-3]:
                lines(im,[(0,yy),(w-1,yy)],rgb('d0a668'))
    elif kind=='roof':
        if w>=9 and h>=5:
            for x in range(4,w-2,5):
                stud(im,x,h-3,rgb('c1a67b'),rgb('363127'))
        # Top face roofing seams, drawn as a shallow framed panel rather than noise.
        if face=='up' and min(w,h)>=10:
            inset(im,rgb('9f825a'),rgb('473b2d'))
            lines(im,[(w//2,2),(w//2,h-3)],rgb('493f32'))
            lines(im,[(w//2+1,2),(w//2+1,h-3)],rgb('b69762'))
    elif kind=='foot':
        if h>=5 and face in ('north','east','south','west'):
            rect(im,(1,h-3,w-2,h-2),rgb('363732'))
        if face=='up' and w>=6 and h>=6:
            inset(im,rgb('b29564'),rgb('413629'))
    else:
        if w>=7 and h>=7:
            inset(im,rgb('ac8d60'),rgb('3f352a'))
            for xx in [2,w-3]:
                for yy in [2,h-4]:stud(im,xx,yy,rgb('c8a772'),rgb('45372d'))
    return im
def lantern_core(im,face):
    w,h=im.size
    # Warm lens glass, dark bronze perimeter and a bright faceted center with amber gradient.
    arr=np.zeros((h,w,3),dtype=np.uint8)
    y,x=np.mgrid[:h,:w]
    d=np.maximum(np.abs((x+.5)/w-.5)*2,np.abs((y+.5)/h-.5)*2)
    pal=[rgb('66412b'),rgb('bd7132'),rgb('eaa04a'),rgb('f7cb78'),rgb('ffeab4'),rgb('fff6cf')]
    intensity=np.clip((1-d)*5.5,0,5).astype(int)
    arr[:]=np.array(pal)[intensity]
    im=Image.fromarray(arr)
    edge(im,rgb('f1bd5f'),rgb('71462a'))
    if w>=8 and h>=8:
        # Wide lens glints (pixel stair-step, not smooth blur)
        lines(im,[(2,h//2-5),(2,h//2-1),(3,h//2),(3,h//2+5)],rgb('fff0be'))
        lines(im,[(w-3,h//2+5),(w-3,h//2+2),(w-4,h//2+1)],rgb('e1953e'))
        for yy in [2,h-3]:
            lines(im,[(2,yy),(w-3,yy)],rgb('f6c56a'))
    return im
def solar(im,kind,face):
    w,h=im.size
    gold=tx(im,rgb('b9934b'),.56);edge(gold,rgb('d9bb72'),rgb('81622f'))
    if kind=='ray':
        if face in ('north','south') and w>=5 and h>=8:
            # Gold collector frame with precise blue solar glass channel, white facet along one side.
            rect(gold,(1,2,w-2,h-3),rgb('324f63'))
            lines(gold,[(1,3),(1,h-4)],rgb('76a9b0'))
            if w>=6:
                lines(gold,[(w-2,3),(w-2,h-4)],rgb('182e42'))
            for yy in range(5,h-3,4):lines(gold,[(2,yy),(w-3,yy)],rgb('58808a'))
            stud(gold,2,2,rgb('d8f0d6'),rgb('749a9e'))
        return gold
    if kind=='collector':
        if w>=5 and h>=3:
            rect(gold,(1,1,w-2,h-2),rgb('2c495c'))
            if w>=7:
                for xx in range(2,w-2,3):lines(gold,[(xx,1),(xx,h-2)],rgb('88acb0'))
            if h>=6:lines(gold,[(2,h//2),(w-3,h//2)],rgb('b7d2c3'))
        return gold
    if kind=='disc' and w>=8 and h>=8:
        # Radial, solar inlay physically attached to the existing charge disc.
        d=ImageDraw.Draw(gold);cx,cy=w//2,h//2;rr=min(w,h)//2-2
        d.ellipse((cx-rr,cy-rr,cx+rr,cy+rr),fill=rgb('74552b'),outline=rgb('e8c567'))
        if rr>=3:d.ellipse((cx-rr+2,cy-rr+2,cx+rr-2,cy+rr-2),fill=rgb('ffdc83'),outline=rgb('a97c37'))
        if rr>=4:d.rectangle((cx-1,cy-1,cx+1,cy+1),fill=rgb('fff1b5'))
        return gold
    if kind=='body' and w>=8 and h>=7:
        inset(gold,rgb('ebc675'),rgb('775229'))
        if face in ('north','south') and h>=10:
            # Small central recessed heat transfer bars, preserving the gold shell.
            x=w//2;rect(gold,(x-3,3,x+3,h-4),rgb('73512c'))
            for yy in range(4,h-4,3):lines(gold,[(x-2,yy),(x+2,yy)],rgb('dfb15f'))
    elif kind=='foot':
        if h>=5 and face not in ('up','down'):rect(gold,(1,h-3,w-2,h-2),rgb('654b2d'))
    return gold
def steel(im,kind,face):
    w,h=im.size
    palette={'deck':'667581','plate':'526978','torso':'687985','counter':'475360','joint':'293943','fork':'66717a','piston':'7c8990','foot':'424c51','strut':'536874','head':'697987'}
    a=tx(im,rgb(palette[kind]),.76)
    edge(a,rgb('8e9da7'),rgb('374650'))
    if kind in ('plate','torso','counter','head','strut') and min(w,h)>=7:
        inset(a,rgb('8198a6'),rgb('3c4d58'))
        # Riveted seam pairs, bright upper edge and dark socket below.
        for xx in [2,w-3]:
            for yy in [2,h-4]:stud(a,xx,yy,rgb('c0c9cb'),rgb('283844'))
        if kind=='plate' and h>=10:
            x=w//2
            lines(a,[(x,3),(x,h-4)],rgb('2d434e'))
            lines(a,[(x+1,3),(x+1,h-4)],rgb('899aa2'))
    if kind=='deck' and face=='up' and min(w,h)>=8:
        # Raised-texture traction ribs and a central plate seam, not random grain.
        for yy in range(3,h-3,5):
            for xx in range(3,w-3,5):
                lines(a,[(xx,yy),(xx+1,yy),(xx+1,yy+1)],rgb('acb8bd'))
                lines(a,[(xx+2,yy),(xx+2,yy+1)],rgb('384953'))
    if kind=='deck' and face in ('north','south','east','west') and w>=9 and h>=5:
        # Restrained safety band only at the outer edge of the lifting platform.
        for y in range(h-3,h-1):
            for x in range(2,w-2):a.putpixel((x,y),rgb('cda457') if (x+y)%6<3 else rgb('35434c'))
    if kind=='piston' and h>=5 and w>=5:
        rect(a,(1,1,w-2,h-2),rgb('53636e'))
        lines(a,[(2,1),(2,h-2)],rgb('d3dce0'))
        if w>=6:lines(a,[(3,1),(3,h-2)],rgb('a7b7be'))
        lines(a,[(w-2,1),(w-2,h-2)],rgb('34434a'))
    if kind=='joint' and h>=6:
        for yy in range(2,h-1,3):lines(a,[(1,yy),(w-2,yy)],rgb('536471'))
    if kind=='fork':
        if face in ('up','north') and w>=6 and h>=4:
            # Scarred steel loading face with wear near the real fork tip.
            for x in range(1,w-1):
                lines(a,[(x,1),(x,1)],rgb('b5c4cb') if x%3==0 else rgb('8a9ba4'))
        if face=='north' and w>=6 and h>=3:
            for x in range(1,w-1):a.putpixel((x,h-2),rgb('cda457') if (x%4)<2 else rgb('34434b'))
    if kind=='foot' and face not in ('up','down') and h>=4:
        rect(a,(1,h-2,w-2,h-1),rgb('283338'))
        for xx in range(2,w-1,3):stud(a,xx,h-2,rgb('58666b'),rgb('283338'))
    return a
def kind(id,n):
    if id==78:
        if n=='illuminating_core':return 'core'
        if n.startswith('marker_eye') or n=='slit_face_black':return None
        if n.startswith('canopy'):return 'roof'
        if n.startswith('lamp_column'):return 'column'
        if 'foot' in n:return 'foot'
        if 'Projetor' in n:return None # preserve existing small projector details
        return 'body'
    if id==82:
        if n.startswith(('eye','socket','mouth')) or n=='head':return None
        if n.startswith(('radiant_ray','central_solar_ray')):return 'ray'
        if 'Placas fototérmicas' in n:return 'collector'
        if n=='charge_disc':return 'disc'
        if 'foot' in n:return 'foot'
        return 'body'
    if id==95:
        if n in ('slit','mouth','slit_frame'):return None
        if n=='carrier_deck':return 'deck'
        if n.startswith('double_tension_plate'):return 'plate'
        if n=='rear_counterweight':return 'counter'
        if n=='load_bearing_torso':return 'torso'
        if n.startswith('lifting_fork'):return 'fork'
        if n.startswith('support_hydraulic'):return 'piston'
        if 'foot' in n:return 'foot'
        if 'ankle' in n or 'grip' in n:return 'joint'
        if n.startswith('Escora'):return 'strut'
        return 'head' if n=='head' else 'plate'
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
                if id==78:new=lantern_core(rgbIm,face) if k=='core' else bronze(rgbIm,k,face)
                elif id==82:new=solar(rgbIm,k,face)
                else:new=steel(rgbIm,k,face)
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
