import sys,os,subprocess,hashlib,shutil
from pathlib import Path
dep=Path(sys.argv[1]).resolve()/'deps'
jar=Path(sys.argv[2]).resolve();run=Path(sys.argv[3]).resolve();run.mkdir(parents=True)
mods=run/'mods';mods.mkdir()
for f in [jar,dep/'api.jar',dep/'gametest.jar']:shutil.copy2(f,mods/f.name)
for i,arg in enumerate(sys.argv[4:]):
 p=Path(arg).resolve()
 if p.is_file():shutil.copy2(p,mods/p.name);continue
 dst=run/('qa'+str(i));prefix=''
 if p.name.endswith('-src'):prefix=p.name[:-3];p=p.parent
 shutil.copytree(p/(prefix+'res'),dst)
 sources=list((p/(prefix+'src')).rglob('*.java'))
 cp=os.pathsep.join(map(str,[jar,run/'qa0',dep/'client.jar',dep/'libs/*',dep/'api-jars/*',dep/'loader.jar']))
 subprocess.run([dep/'jdk25/bin/javac','-proc:none','-encoding','UTF-8','-cp',cp,'-d',dst,*sources],check=True)
 subprocess.run([dep/'jdk25/bin/jar','cf',mods/(dst.name+'.jar'),'-C',dst,'.'],check=True)
(run/'candidate.sha256').write_text(hashlib.sha256((mods/jar.name).read_bytes()).hexdigest()+'  '+jar.name+'\n')
cp=os.pathsep.join(map(str,[dep/'loader.jar',dep/'server-runtime/*',*sorted((dep/'libs').glob('asm*.jar')),*sorted((dep/'libs').glob('sponge-mixin*.jar')),*sorted((dep/'libs').glob('mixinextras*.jar'))]))
cmd=[str(dep/'jdk25/bin/java'),'-Xmx1500m','-XX:ActiveProcessorCount=3',f'-Dfabric.gameJarPath={dep}/server-runtime/server-26.4.1.jar','-Dfabric-api.gametest=1',f'-Dfabric-api.gametest.report-file={run}/report.xml','-cp',cp,'net.fabricmc.loader.impl.launch.knot.KnotServer','nogui']
with (run/'run.log').open('w') as log:
    result=subprocess.run(cmd,cwd=run,stdout=log,stderr=subprocess.STDOUT,timeout=1200)
(run/'exit').write_text(str(result.returncode)+'\n')
if result.returncode:raise RuntimeError("Native server failed; inspect run.log")
if not (run/'report.xml').is_file():raise RuntimeError("No native report generated")
print("Native server completed:",run/'report.xml')
