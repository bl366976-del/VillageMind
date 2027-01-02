"""Élyon Vesper — caderno de composição. Run from this directory, Python 3.11+, NumPy and libsndfile."""
from pathlib import Path
import math, time, subprocess, csv, json, os, sys, hashlib, io, functools, random, wave, struct
from concurrent.futures import ProcessPoolExecutor
os.environ["OPENBLAS_NUM_THREADS"]="1"
import numpy as np
S=32000
TUNING=[67,62,57,53,48,43]
TONICS={'C':60,'D':62,'E':64,'F':65,'G':55,'A':57,'Bb':58,'B':59}
MODES={'dor':[0,2,3,5,7,9,10],'mix':[0,2,4,5,7,9,10],'min':[0,2,3,5,7,8,10],'maj':[0,2,4,5,7,9,11],'lyd':[0,2,4,6,7,9,11],'phr':[0,1,3,5,7,8,10]}
FORM=['ABACa','ABaBCA','AaBCCbA','ABCaB','ABBCaA','AABCa','ABaCBaA','AaBCbA','ABaCBA','ABCaA']
CATEGORY=['Romance e rejeição','Vila e cotidiano','Festas e dança','Humor e sátira','Melancolia e intimidade','Aventura e exploração','Épico e combate','Magia e mistério','Natureza e descanso','Relações e legado']
COLORS=[('harp','vowel'),('flute','tap'),('fiddle','drum'),('pizz','click'),('harp','bow'),('flute','drum'),('drum','fiddle'),('bell','harmonic'),('flute',),('harp','bow','vowel')]
BOOK=[line.split('|') for line in Path('catalogue.txt').read_text().splitlines()]
def theme(num):
    title,bpm,scale,motif,chords=BOOK[num-1]
    return title,int(bpm),['4/4','3/4','6/8','4/4','3/4','4/4','3/4','6/8','4/4','3/4'][(num-1)%10],scale,list(map(int,motif)),list(map(int,chords))
RHYTHMS={'4/4':[(0,2,3,5),(0,1,4,6),(0,3,4,7),(0,2,4,6),(0,1,2,5),(1,3,4,6),(0,3,5,6),(0,2,5,7)],
         '3/4':[(0,1,2,4),(0,2,3,4),(0,2,4,5),(0,1,3,4),(1,2,4,5),(0,1,2,5)],
         '6/8':[(0,2,3,5),(0,1,3,4),(0,1,2,3),(0,3,4,5),(0,1,3,5),(0,2,3,4)]}
def nearest(target,values): return min(values,key=lambda v:abs(target-v))
def music(num):
    title,bpm,meter,scale,motif,changes=theme(num)
    cat,idx=divmod(num-1,10)
    r=random.Random(num*391+60587)
    tonic=TONICS[scale[:-3]]; mode=MODES[scale[-3:]]
    def pitch(degree,low=55,high=79):
        octave,pos=divmod(degree-1,7)
        val=tonic+mode[pos]+12*octave
        while val>high: val-=12
        while val<low: val+=12
        return val
    rhythm=RHYTHMS[meter]; unit=8 if meter=='4/4' else 6
    eighth=30000/bpm
    form=FORM[(idx+cat*3)%len(FORM)]
    while (len(form)*4+2)*eighth*unit < 49500: form=form[:-1]+'b'+form[-1]
    if num!=62: form=form.replace('bbbb','bCdB').replace('bbb','bDd')
    bars=len(form)*4+2
    duration=round(bars*unit*eighth+2300)
    notes=[]; finger=[]; sections=[]
    accent=(0,3) if meter=='6/8' else (0,4) if meter=='4/4' else (0,2,4)
    previous=3
    for bar in range(bars):
        group,k=divmod(bar,4)
        section=form[group] if group<len(form) else 'Z'
        letter=section.upper()
        if k==0: sections.append([round(bar*unit*eighth),section])
        cycle=(k+(4 if letter=='B' or (group%2 and letter!='C') else 0))%8
        chord=changes[cycle]
        if letter=='C': chord=changes[(k+idx+3)%8]
        if letter=='D': chord=changes[(7-k+(idx%3))%8]
        if letter=='Z': chord=changes[-2] if k==0 else 1
        triad=[chord+offset+octave for octave in (-7,0,7) for offset in (0,2,4)]
        line=motif[:]
        if num==100 and letter=='C': line=[1,8,5,7,6,8,9,5]
        if letter=='B': line=[10-d for d in (line[4:]+line[:4])]
        if letter=='C': line=line[::2]+line[1::2]
        if letter=='D': line=line[::-1] if section=='D' else line[3:]+line[:3]
        if section.islower(): line=line[:3]+[max(1,line[3]-1)]+line[4:7]+[min(9,line[7]+1)]
        degrees=line[4*(k%2):4*(k%2)+4]
        if k>=2: degrees=[d+(1 if (idx%2)==0 else -1) for d in degrees]
        onsets=list(rhythm[(idx+k+(0 if letter=='A' else group+1))%len(rhythm)])
        if k==0: onsets[0]=0
        if k==3: onsets=onsets[:3]
        if letter=='C' and k in (0,2): onsets=[0,3 if meter=='6/8' else 2]
        if cat in (4,8) and k>=2: onsets=onsets[:2+(bar%2)]
        if num==32 and k%2==0: onsets=onsets[:3]
        if cat==3 and k==3: onsets=[0,unit-2]
        if section=='D' and k in (0,2):onsets=[0,unit-2]
        if section=='d' and k in (1,3):onsets=[1,2,3,unit-1]
        if letter=='Z': degrees=[5,4,2] if not k else [8 if idx%2 else 1];onsets=[0,2,unit-2] if not k else [0]
        if letter=='B' and cat in (2,5,6) and k!=3 and len(onsets)<unit:
            gap=next((x for x in range(unit) if x not in onsets),None)
            if gap is not None:
                degrees.insert(sum(x<gap for x in onsets),nearest(previous,triad));onsets=sorted(onsets+[gap])
        loud=[.88,.97,1.08,.90,.76,1.00,1.13,.85,.77,.94][cat]
        loud*=1+(.09 if letter=='B' else -.13 if letter=='C' else .0)+.07*math.sin(math.pi*bar/bars)
        if letter=='Z' and k==1: loud*=.91
        if letter=='D': loud*=.76+.07*k
        start=round(bar*unit*eighth)
        def add(inst,at,dur,key,vel,stroke='normal',string=0,fret=0,jitter=0):
            t=max(0,round(start+at*eighth+jitter))
            notes.append([t,max(36,round(dur*eighth)),inst,key,min(124,max(10,round(vel*loud+r.uniform(-4,4)))),string,fret,stroke])
        local=[]
        for j,at in enumerate(onsets):
            deg=degrees[j]
            if j==0 and (bar>1 or letter!='A') and letter!='Z': deg=nearest(deg,[d for d in triad if 1<=d<=9])
            if j==len(onsets)-1 and k==3: deg=nearest(4 if letter=='B' else 2,[d for d in triad if 1<=d<=8])
            if j>0 and abs(previous-deg)>6 and k>=2: deg=previous+(-2 if deg<previous else 2)
            previous=deg
            key=pitch(deg)
            avail=[(s+1,key-base) for s,base in enumerate(TUNING) if 0<=key-base<=12]
            string,fret=min(avail,key=lambda p:abs(p[1]-min(7,finger[-1][1] if finger else 2))+.60*p[1]-(2 if p[1]==0 else 0))
            finger.append((string,fret))
            nextat=onsets[j+1] if j+1<len(onsets) else unit
            dur=(nextat-at)*(.47 if cat==3 and k%2 else .98)
            if j==len(onsets)-1 and k==3: dur*=.73
            stroke='mute' if dur<.8 else 'bright' if at==0 or (letter=='B' and j%2==0) else 'soft' if at not in accent else 'normal'
            if letter=='Z' and k: dur=unit+2
            jitter=r.uniform(-7,10) if at else 6
            vel=(101 if at==0 else 89 if at in accent else 78)+(4 if j%2==0 else -3)
            add('lute',at,dur,key,vel,stroke,string,fret,jitter)
            local.append((at,key,string,fret,deg))
        def backing(at,degree,low,high,vel,duration):
            _,top,topstring,pos,_=next((v for v in reversed(local) if v[0]<=at),local[0])
            cand=[]
            for string,base in enumerate(TUNING,1):
                if string<=topstring: continue
                for fret in range(13):
                    val=base+fret
                    if not(low<=val<=min(high,top-3)): continue
                    if val%12!=pitch(degree)%12 or (fret and pos and abs(fret-pos)>4): continue
                    cand.append((abs(val-(low+high)*.5)*.24+abs(fret-pos)*.3+fret*.12-(1.4 if fret==0 else 0),string,fret,val))
            if not cand:return False
            _,string,fret,val=min(cand)
            add('lute',at,duration,val,vel,'thumb' if low<45 else 'brush',string,fret,r.uniform(-4,2) if at==0 else 16)
            return True
        if bar>0 or idx%3!=0:
            backing(0,chord,43,56,85,unit*.68)
            if letter!='Z' or k==0:
                if cat not in (4,8) or k%2==1:
                    a=accent[1] if meter!='3/4' else (4 if idx%2 else 2)
                    backing(a,chord+4,43,57,67,unit-a)
                if k%2==0 or (cat in (2,6) and letter!='C'):
                    backing(2 if unit==8 else (2 if meter=='6/8' else 4),chord+2,46,61,55,1.7)
            else:
                backing(.17,5,46,61,64,unit)
        for color in COLORS[cat]:
            if group==0 and k<=1 and color not in ('drum','tap'): continue
            if color in ('drum','tap','click'):
                if letter=='Z' or (letter in ('C','D') and k<2): continue
                for a in range(unit):
                    if a==0: add(color,a,1,38,72,'heel')
                    elif a==accent[1] or (cat==3 and a==unit-1): add(color,a,.6,48,62,'rim')
                    elif (a+idx)%2==1 and (cat==6 or letter=='B'): add('tap',a,.4,59,42,'air')
            elif color in ('harp','pizz'):
                if letter=='Z' and k: grid=[.25,.5,.75]
                elif color=='pizz': grid=[a+.08 for a in range(1,unit,2) if k!=3 or a<2]
                elif cat==4 and letter!='C': grid=[0,unit/2]
                else: grid=[1,2,3,5] if unit==6 else [1,2,3,5,6,7]
                for n,a in enumerate(grid):
                    d=chord+[0,4,2,4,7,4][n]
                    add(color,a,2.4 if color=='harp' else .64,pitch(d,50,73),49 if color=='harp' else 61,jitter=r.uniform(-15,13))
            elif color in ('bell','harmonic'):
                if color=='bell' and (k==0 or letter=='Z' or k==3):add(color,0,unit*1.6,pitch(local[0][-1],72,89),48)
                if color=='harmonic':
                    for i,a in enumerate([2,unit-1] if letter!='Z' else [1]):add(color,a,2.3,pitch(chord+[4,2][i],65,84),48)
            elif color in ('flute','fiddle','bow','vowel'):
                if color=='vowel' and letter not in ('C','B','Z'):continue
                if color=='bow' and (group==0 or (cat==9 and letter=='B')):continue
                if letter=='Z' and k:
                    if color!='vowel': add(color,0,unit*.78,pitch(1,55,70),41,'release')
                    continue
                if letter in ('C','D') or (letter=='B' and k%2==1 and color!='vowel'):
                    grid=[0,unit/2,unit-1] if letter=='C' and k!=3 else [1,unit/2]
                    ds=[local[0][-1],nearest(local[-1][-1]+2,triad),local[-1][-1]]
                elif color in ('bow','fiddle'):grid=[0];ds=[chord if k%2 else chord+2]
                elif k in (1,3):grid=[unit/2];ds=[nearest(local[-1][-1]+2,triad)]
                else:continue
                for i,a in enumerate(grid):
                    dur=(grid[i+1] if i+1<len(grid) else unit)-a
                    low,high={'flute':(67,83),'fiddle':(55,74),'bow':(48,65),'vowel':(50,65)}[color]
                    add(color,a,dur*.93,pitch(ds[i],low,high),58 if len(grid)>1 else 45,'legato',jitter=11)
    notes.sort()
    stringtime={}
    for event in reversed(notes):
        t,d,inst,key,v,s,f,style=event
        if inst=='lute':
            if s in stringtime: event[1]=max(1,min(d,stringtime[s]-t-1))
            stringtime[s]=t
    notes=[note for note in notes if note[1]>=32]
    return notes,dict(id=num,title=title,context=CATEGORY[cat],bpm=bpm,beat='quarter',meter=meter,tonic=scale[:-3],mode=scale[-3:],duration_ms=duration,motif=motif,chord_degrees=changes,sections_ms=sections,instruments=sorted(set(e[2] for e in notes)),accompaniment='encantamento da rosa prateada',loop=False,tuning_midi=TUNING)
def fretting(notes):
    held=[]
    gate=[n[1] for n in notes]
    for j,(t,d,inst,key,v,s,fret,style) in enumerate(notes):
        if inst!='lute' or not fret:continue
        held=[k for k in held if notes[k][0]+gate[k]>t-16]
        for k in held:
            if abs(notes[k][6]-fret)>4:
                gate[k]=min(gate[k],t-notes[k][0]-16)
                assert gate[k]>0
        held.append(j)
    return gate
def write_plans():
    for path in ('ogg','cues','scores','bank','midi'): Path(path).mkdir(exist_ok=True)
    metadata=[]
    with open('tracks.tsv','w') as f:
        for i in range(1,101):
            notes,meta=music(i);metadata.append(meta)
            print('%03d'%i,meta['title'],meta['bpm'],meta['meter'],meta['duration_ms'],sep='\t',file=f)
            with open(f'cues/{i:03}.csv','w') as w:
                for t,d,inst,key,v,s,fret,art in notes:
                    if inst=='lute': print(t,s,fret,v,sep=',',file=w)
            with open(f'scores/{i:03}.csv','w') as w:
                gate=fretting(notes)
                print('onset_ms,duration_ms,instrument,midi,velocity,string_1_high,fret,articulation,gate_ms',file=w)
                for n,g in zip(notes,gate):print(*n,g,sep=',',file=w)
    Path('metadata.json').write_text(json.dumps(metadata,ensure_ascii=False,indent=2))
from snd import write
TAU=math.tau
def raised_cosine(n):
    return (.5-.5*np.cos(np.linspace(0,math.pi,n,dtype=np.float32)))
def resonance(f,peaks):
    return sum(g/(1+((f-fc)/w)**2) for fc,w,g in peaks)
@functools.lru_cache(maxsize=840)
def oscillator(inst,key,style,variant):
    sustained=inst in ['vowel','bow','fiddle','flute']
    percussion=inst in ['tap','click','drum']
    fs=440*2**((key-69+(.018 if variant else -.013))/12)
    seed=int.from_bytes(hashlib.sha256(f'{inst}-{key}-{style}-{variant}'.encode()).digest()[:4],'big')
    rng=np.random.default_rng(seed)
    length=4.8 if sustained else .46 if percussion else .49 if style=='mute' else 1.65 if inst in ('lute','pizz') else 2.85
    t=np.arange(round(S*length),dtype=np.float32)/S
    y=np.zeros_like(t)
    attack=.002
    noise=rng.standard_normal(len(t),dtype=np.float32)
    if percussion:
        if style=='heel':
            f={'drum':89,'tap':182,'click':386}[inst]
            y=(np.sin(TAU*(f*t+1.68*(1-np.exp(-58*t))))+.3*np.sin(TAU*f*1.52*t)) * np.exp(-15*t) + .18*noise*np.exp(-42*t)
        elif style=='rim':
            y=(np.sin(TAU*t*563)+.45*np.sin(TAU*t*1271)) * np.exp(-52*t)+.60*noise*np.exp(-45*t)
        else:y=np.diff(noise,prepend=np.float32(0))*np.exp(-53*t)
    elif sustained:
        attack=dict(flute=.057,fiddle=.039,bow=.128,vowel=.093)[inst]
        phase=TAU*(fs*t-.036*(1-np.exp(-45*t)))+.052*(fs/330)*np.sin(TAU*(4.7+variant*.53)*t)*(1-np.exp(-4*t))
        for h in range(1,min(19,int(11700/fs))):
            fq=h*fs
            if inst=='flute': gain=[1,.27,.15,.046,.023,.01][h-1] if h<=6 else .003
            elif inst=='vowel':
                gain=(.23+resonance(fq,[(495+70*variant,85,2.4),(1130+250*variant,127,1.9),(2530,177,1.14)]))/h**.93
            else:
                gain=(.78+resonance(fq,[(453,184,1.48),(923,117,.75),(2581,320,1.18)]))/h**(1.22 if inst=='bow' else 1.03)
            y+=gain*np.sin(phase*h+.24*h*h)
        y*=1+.017*np.sin(t*TAU*5.2)+.052*np.sin(t*TAU*.87)
        y+=noise*(.018 if inst=='flute' else .008)*(np.exp(-11*t)+.21)
    elif inst=='bell':
        for partial,wt in zip([.5,1,1.998,2.396,3.019,4.217,5.46],[.13,1,.41,.13,.18,.07,.07]):
            y+=wt*np.sin(TAU*fs*partial*t)*np.exp(-(1.36+.56*partial)*t)
    else:
        pos={'bright':.142,'thumb':.238,'mute':.166,'brush':.196,'soft':.255}.get(style,.185)+.008*variant
        damp={'lute':3.04,'harp':1.69,'harmonic':2.14,'pizz':7.3}[inst]*(fs/280)**.27
        if style=='mute': damp*=4
        if style=='thumb':damp*=.86
        attack=.004 if inst=='harp' else .0012
        body=[(126,21,.58),(212,38,1.08),(373,72,.71),(532,71,.52),(784,116,.69),(1375,287,.39),(2810,425,.34)]
        angle=TAU*fs*(t+.000104*(1-np.exp(-41*t)))
        for h in range(1,min(21,int(12800/fs))):
            f=fs*h
            gain=(.64+resonance(f,body))*math.sin(math.pi*h*pos)/(h**(1.14 if inst=='lute' else 1.46))
            if inst=='harmonic' and h>1: gain*=.31
            if style=='bright' and h>=3:gain*=1.32
            phase=angle*h*(1+.000018*h*h)+.061*h*h
            course=np.sin(phase)
            if inst=='lute' and h<=5:course+=.36*np.sin(phase*1.00171+.087*h)
            y+=gain*course*np.exp(-(damp+.58*h+.057*h*h)*t)
        y+=.079*noise*np.exp(-188*t)
        if inst=='lute':
            y+=.087*np.sin(TAU*117*t)*np.exp(-32*t)
            if style in ('thumb','bright'): y+=.035*noise*np.exp(-67*t)
    n=round(S*attack);y[:n]*=raised_cosine(n)
    y[-160:]*=raised_cosine(160)[::-1]
    y*=1/max(abs(y).max(),1e-5)
    return y
LEVEL={'lute':1.,'harp':.58,'fiddle':.34,'bow':.31,'flute':.34,'drum':.67,'click':.58,'vowel':.39,'pizz':.67,'bell':.51,'harmonic':.58,'tap':.58}
def render(num):
    notes,metadata=music(num)
    mix=np.zeros(round(metadata['duration_ms']*S/1000),dtype=np.float32)
    rng=np.random.default_rng(18000+num)
    last_fret=None
    for i,(t,d,inst,key,v,s,fret,style) in enumerate(notes):
        at=t*S//1000
        tone=oscillator(inst,key,style,(i+num)%2)
        sustain=inst in ('vowel','flute','bow','fiddle')
        release=.045 if inst=='lute' else .129 if sustain else .197
        n=min(len(tone),len(mix)-at,round((d/1000+release)*S))
        vel=v/100*LEVEL[inst]*(.84 if style=='thumb' else 1.)
        buf=tone[:n]*vel
        fade=min(round(release*S),n//2)
        buf[-fade:]*=raised_cosine(fade)[::-1]
        if sustain and n>S*.2: buf*=1.0+.155*np.sin(np.linspace(-1.,3.8,n))
        if inst=='lute':
            if last_fret is not None and abs(last_fret-fret)>4 and at>S*.05 and style not in ('thumb','brush'):
                l=int(.042*S);x=np.arange(l)/S
                mix[at-l:at]+=.018*np.sin(math.pi*x/.042)**2*(np.sin(TAU*x*(1110+6430*x))+.37*rng.normal(size=l))
            if style not in ('thumb','brush'):last_fret=fret
        mix[at:at+n]+=buf
    for delay,amount in [(.031,.153),(.047,.094),(.076,.073),(.103,.087),(.149,.061),(.219,.048),(.263,.028),(.349,.011)]:
        n=round(delay*S)
        mix[n:]+=amount*mix[:-n]
    fade=int(1.35*S);mix[-fade:]*=raised_cosine(fade)[::-1]
    rms=np.sqrt(np.mean(mix*mix))
    mix=.796*np.tanh(mix*(.187/rms))
    out=f'ogg/{num:03}.ogg'
    subprocess.run(['ffmpeg','-hide_banner','-v','error','-y','-f','f32le','-ar',str(S),'-ac','1','-i','pipe:0','-c:a','libvorbis','-q:a','3.6','-metadata','title='+metadata['title'],'-metadata','artist=VillageMind • Élyon Vesper','-metadata','album=Corações que Não Deveriam Importar','-f','ogg',out+'.part'],input=mix.astype('<f4').tobytes(),check=True)
    os.replace(out+'.part',out)
    return num,round(float(np.max(abs(mix))),4),round(20*math.log10(np.sqrt(np.mean(mix*mix))),2),Path(out).stat().st_size
def bank():
    mapping=[]
    for key in range(43,80):
        for v,style in [(0,'soft'),(1,'bright'),(0,'mute')]:
            tone=oscillator('lute',key,style,v)
            tag=f'n{key}_{style}'
            write(f'bank/{tag}.ogg',tone*(.42 if style=='soft' else .68),S)
            mapping.append([tag,key,style,' '.join(str(s+1)+'/'+str(key-base) for s,base in enumerate(TUNING) if 0<=key-base<=12)])
    with open('bank/index.tsv','w') as f:
        print('id','midi','articulation','string/fret',sep='\t',file=f)
        for row in mapping:print(*row,sep='\t',file=f)
if __name__=='__main__':
    write_plans()
    jobs=int(os.getenv('JOBS',3))
    order=[1,31,41,71,62,100]
    order.extend(i for i in range(1,101) if i not in order)
    with ProcessPoolExecutor(max_workers=jobs) as pool:
        for report in pool.map(render,list(map(int,sys.argv[1:])) or order):
            print(*report,flush=True)
    bank()
