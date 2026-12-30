import zipfile,struct,sys,collections
u2=lambda b,i: int.from_bytes(b[i:i+2],"big")
def cp(b):
 n=u2(b,8);p=10;i=1;c={}
 while i<n:
  tag=b[p];p+=1
  if tag==1:
   l=u2(b,p);p+=2;c[i]=(tag,b[p:p+l].decode("utf8","replace"));p+=l
  elif tag in (3,4):c[i]=(tag,);p+=4
  elif tag in (5,6):c[i]=(tag,);p+=8;i+=1
  elif tag in (7,8,16,19,20):c[i]=(tag,u2(b,p));p+=2
  elif tag in (9,10,11,12,17,18):c[i]=(tag,u2(b,p),u2(b,p+2));p+=4
  elif tag==15:c[i]=(tag,b[p],u2(b,p+1));p+=3
  else:raise ValueError((tag,p))
  i+=1
 return c,p
with zipfile.ZipFile(sys.argv[1]) as z:
 for name in z.namelist():
  if not name.startswith("br/villagemind/") or not name.endswith(".class"):continue
  b=z.read(name);c,p=cp(b);matches={}
  for k,v in c.items():
   if v[0] not in (10,11):continue
   owner=c[c[v[1]][1]][1];nt=c[v[2]]
   m,desc=c[nt[1]][1],c[nt[2]][1]
   if ('Navigation' in owner or 'PathFinder' in owner) and m in ('moveTo','createPath','recomputePath'):
    matches[k]=(owner,m,desc)
  if matches:
   print(name,*[(k,*v) for k,v in matches.items()],sep="\t")
