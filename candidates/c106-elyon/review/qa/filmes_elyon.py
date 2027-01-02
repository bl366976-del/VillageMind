#!/usr/bin/env python3
"""Remonta as duas tomadas nativas de Élyon. Rodar na raiz do pacote de capturas.
Requer Python 3.10+, FFmpeg com libx264 e libass, ffprobe, fonte Noto Sans.
A entrada consiste em take2 e take3 (frames/*.png e live.wav), take2.log e take3.log.
Nada é sintetizado ou interpolado. Os PNGs são duplicados para o quadro mais próximo.
"""
from pathlib import Path
import tempfile, hashlib, subprocess, re, json, os, math, bisect
ROOT=Path(__file__).resolve().parents[1]
OUT=ROOT/'out'
LIMIT=6_850_000
FPS=30
# Primeiro PNG da tomada 3, primeira nota da peça da tomada 2. Ver music/Audio-Real.md.
WAV_START={3:22.88197267,2:30.283667}
SONG_MARK={3:22.81885694,2:29.49215746}
WAV_DIGEST={3:'a1f0f703455a8383a962eb6ca7f1da0f3f15580904079075cdb5bc729ac5bdcb',
            2:'d933565e4a0e6a1464d80f56419299af5b3030627396fe432e8eddacf8c2200f'}
CAPTIONS=[
 (.16,2.50,'Élyon Vesper, bardo dos corações partidos.'),
 (2.50,5.75,'Se veio pedir uma serenata, comece pelo seu nome.'),
 (6.58,9.00,'Obrigado por dizer. Prefiro uma resposta sincera\na um bis por pena.'),
 (9.08,11.67,'Com licença, preciso de espaço para a bainha.'),
 (15.22,17.90,'Bela máscara! Perdeu o rosto?'),
 (20.30,22.95,'Dois metros de músculos, um machado gigantesco'),
 (22.95,25.39,'e nenhuma noção de moda. Fascinante.')]
def srt_time(t):
    n=round(t*1000)
    return f'00:00:{n//1000:02},{n%1000:03}'
def prepare(n,working):
    take=ROOT/f'take{n}';log=take.with_suffix('.log').read_text()
    wav=take/'live.wav'
    assert hashlib.sha256(wav.read_bytes()).hexdigest()==WAV_DIGEST[n], 'WAV inesperado'
    marks={key:int(ns) for ns,key in re.findall(r'ELYON_MARK (\d+) (\w+)',log)}
    frames=sorted((take/'frames').glob('*.png'))
    assert len(frames)==(626 if n==3 else 488)
    times=[(int(f.stem)-marks['SONG'])/1e9+SONG_MARK[n] for f in frames]
    span=(marks['END']-int(frames[0].stem))/1e9 if n==3 else 14.
    count=math.ceil(span*FPS)
    sequence=[]
    for j in range(count):
        now=WAV_START[n]+j/FPS
        i=bisect.bisect_left(times,now)
        idx=min(max(i,0),len(frames)-1)
        if i and now-times[i-1]<abs(times[idx]-now):idx=i-1
        sequence.append(idx)
    assert sequence[0]==(0 if n==3 else 2)
    if n==3:assert sequence[-1]==len(frames)-1
    # Compensate for samples arriving faster than the target frame rate only via time sampling.
    # Preserve runs of the same original still on slower frame intervals.
    subtitles=CAPTIONS if n==3 else [(0,2.34,CAPTIONS[0][2]),(2.34,5.59,CAPTIONS[1][2])]
    spoken=' '.join(re.findall('§bÉlyon §7» §f([^\n]+)',log))
    assert spoken.startswith(' '.join(t.replace('\n',' ') for _,_,t in subtitles))
    (working/'elyon.srt').write_text(''.join(f'{j}\n{srt_time(begin)} --> {srt_time(end)}\n{text}\n\n' for j,(begin,end,text) in enumerate(subtitles,1)),encoding='utf-8')
    return frames,sequence,wav
def encode(n):
    name={2:'Elyon-Recital',3:'Elyon-Minecraft'}[n]
    title={2:'Élyon Vesper • A Balada dos Idiotas que Me Perderam',3:'Élyon Vesper • O Bardo dos Corações Partidos'}[n]
    OUT.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='elyon_') as td:
        tmp=Path(td)
        frames,selection,wav=prepare(n,tmp)
        dst=tmp/(name+'.mp4')
        args=['ffmpeg','-hide_banner','-v','error','-y','-threads','2','-f','image2pipe','-c:v','png','-framerate',str(FPS),'-i','pipe:0',
              '-ss',str(WAV_START[n]),'-t',str(len(selection)/FPS),'-i',str(wav)]
        args+=['-map','0:v:0','-map','1:a:0']
        if n==3:
            # Single high-contrast subtitle track embedded in the demonstration.
            args+=['-vf', "subtitles=elyon.srt:force_style='FontName=Noto Sans,FontSize=14,Bold=1,PrimaryColour=&H00F5FBFF,OutlineColour=&H001F0D15,BackColour=&H70130710,Outline=1.5,Shadow=0.8,MarginV=8,Alignment=2,WrapStyle=2'"]
        # The alternate recital intentionally has no subtitle overlay.
        args+=['-c:v','libx264','-preset','veryfast','-threads','3','-pix_fmt','yuv420p','-g','60',
               '-c:a','aac','-b:a','144k','-ar','48000','-movflags','+faststart','-metadata','title='+title,
               '-metadata','comment=VillageMind • Captura nativa do cliente • Áudio OpenAL • Sem interpolação']
        for crf in ([22,24,26,28] if n==3 else [16,18,20,22,24]):
            with subprocess.Popen(args+['-crf',str(crf),str(dst)],stdin=subprocess.PIPE,cwd=tmp) as proc:
                last=-1
                try:
                    for idx in selection:
                        if idx!=last:png=frames[idx].read_bytes();last=idx
                        proc.stdin.write(png)
                finally:proc.stdin.close()
                if proc.wait():raise RuntimeError('Falha ao codificar')
            if dst.stat().st_size<LIMIT:break
        verify=json.loads(subprocess.check_output(['ffprobe','-v','error','-show_format','-show_streams','-of','json',str(dst)]))
        v,a=verify['streams'][:2]
        assert v['codec_name']=='h264' and v['r_frame_rate']=='30/1' and int(v['nb_frames'])==len(selection)
        assert [v['width'],v['height']]==[768,432] and a['codec_name']=='aac' and a['channels']==2
        assert abs(float(v['duration'])-float(a['duration']))<.03
        assert dst.stat().st_size<LIMIT
        subprocess.run(['ffmpeg','-v','error','-xerror','-i',str(dst),'-f','null','-'],check=True)
        print(name,'frames',len(selection),'sources',len(set(selection)),'CRF',crf,'seconds',v['duration'],'bytes',dst.stat().st_size,'sha256',hashlib.sha256(dst.read_bytes()).hexdigest(),flush=True)
        import shutil
        shutil.copyfile(dst,OUT/dst.name)
if __name__=='__main__':
    import sys
    for take in (list(map(int,sys.argv[1:])) or [3,2]):encode(take)
