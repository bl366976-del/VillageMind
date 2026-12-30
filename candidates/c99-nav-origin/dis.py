import sys,zipfile
exec(open('scan.py').read().split('with zipfile.ZipFile')[0])
def u4(b,i):return int.from_bytes(b[i:i+4],"big")
ops=['nop','aconst_null','iconst_m1','iconst_0','iconst_1','iconst_2','iconst_3','iconst_4','iconst_5','lconst_0','lconst_1','fconst_0','fconst_1','fconst_2','dconst_0','dconst_1','bipush','sipush','ldc','ldc_w','ldc2_w','iload','lload','fload','dload','aload','iload_0','iload_1','iload_2','iload_3','lload_0','lload_1','lload_2','lload_3','fload_0','fload_1','fload_2','fload_3','dload_0','dload_1','dload_2','dload_3','aload_0','aload_1','aload_2','aload_3','iaload','laload','faload','daload','aaload','baload','caload','saload','istore','lstore','fstore','dstore','astore','istore_0','istore_1','istore_2','istore_3','lstore_0','lstore_1','lstore_2','lstore_3','fstore_0','fstore_1','fstore_2','fstore_3','dstore_0','dstore_1','dstore_2','dstore_3','astore_0','astore_1','astore_2','astore_3','iastore','lastore','fastore','dastore','aastore','bastore','castore','sastore','pop','pop2','dup','dup_x1','dup_x2','dup2','dup2_x1','dup2_x2','swap','iadd','ladd','fadd','dadd','isub','lsub','fsub','dsub','imul','lmul','fmul','dmul','idiv','ldiv','fdiv','ddiv','irem','lrem','frem','drem','ineg','lneg','fneg','dneg','ishl','lshl','ishr','lshr','iushr','lushr','iand','land','ior','lor','ixor','lxor','iinc','i2l','i2f','i2d','l2i','l2f','l2d','f2i','f2l','f2d','d2i','d2l','d2f','i2b','i2c','i2s','lcmp','fcmpl','fcmpg','dcmpl','dcmpg','ifeq','ifne','iflt','ifge','ifgt','ifle','if_icmpeq','if_icmpne','if_icmplt','if_icmpge','if_icmpgt','if_icmple','if_acmpeq','if_acmpne','goto','jsr','ret','tableswitch','lookupswitch','ireturn','lreturn','freturn','dreturn','areturn','return','getstatic','putstatic','getfield','putfield','invokevirtual','invokespecial','invokestatic','invokeinterface','invokedynamic','new','newarray','anewarray','arraylength','athrow','checkcast','instanceof','monitorenter','monitorexit','wide','multianewarray','ifnull','ifnonnull','goto_w','jsr_w']
def strcp(c,i):
 v=c[i]
 if v[0]==1:return v[1]
 if v[0] in(7,8):return strcp(c,v[1])
 if v[0] in(9,10,11,12):return strcp(c,v[1])+'.'+strcp(c,v[2])
 return str(v)
def insns(b,c):
 p=0
 while p<len(b):
  i=p;t=b[p];p+=1;a=''
  if t==170 or t==171:
   p=(p+3)&~3;p+=4
   if t==170:
    l=u4(b,p);h=u4(b,p+4);p+=8+4*(h-l+1)
   else:
    n=u4(b,p);p+=4+8*n
  elif t==196:
   n=b[p];p+=5 if n==132 else 3
  elif t in (185,186):
   a=strcp(c,u2(b,p));p+=4
  elif t in (178,179,180,181,182,183,184,187,189,192,193,19,20):
   a=strcp(c,u2(b,p));p+=2
  elif t==197:a=strcp(c,u2(b,p));p+=3
  elif t==18:a=strcp(c,b[p]);p+=1
  elif t in range(153,169) or t in(198,199):
   a=str(i+int.from_bytes(b[p:p+2],"big",signed=True));p+=2
  elif t in (200,201):
   a=str(i+int.from_bytes(b[p:p+4],"big",signed=True));p+=4
  elif t in (17,132):a=b[p:p+2].hex();p+=2
  elif t in (16,169,188) or t in range(21,26) or t in range(54,59):
   a=str(b[p]);p+=1
  yield i,ops[t] if t<len(ops) else str(t),a
def members(b,c,p):
 p+=8+2*u2(b,p+6)
 def readmember(p):
  n,de,ac=u2(b,p+2),u2(b,p+4),u2(b,p+6); p+=8; attrs={}
  for j in range(ac):
   a=u2(b,p);l=u4(b,p+2);p+=6;attrs[c[a][1]]=b[p:p+l];p+=l
  return p,c[n][1],c[de][1],attrs
 nf=u2(b,p);p+=2
 for j in range(nf):p,*_=readmember(p)
 nm=u2(b,p);p+=2
 for j in range(nm):
  p,n,de,attrs=readmember(p)
  if 'Code' in attrs:
   data=attrs['Code'];code=data[8:8+u4(data,4)]
   yield n,de,list(insns(code,c))
with zipfile.ZipFile(sys.argv[1]) as z:
 for name in z.namelist():
  if not name.startswith("br/villagemind/") or not name.endswith(".class"):continue
  if len(sys.argv)>2 and not any(s in name for s in sys.argv[2:]):continue
  b=z.read(name);c,p=cp(b)
  for n,de,code in members(b,c,p):
   if any(x[1].startswith('invoke') and 'Navigation.' in x[2] and any('/'+y in x[2] or '.'+y+'.' in x[2] for y in ('createPath','moveTo','recomputePath')) for x in code):
    print('\n',name,n,de)
    for i,op,a in code:print(i,op,a)
