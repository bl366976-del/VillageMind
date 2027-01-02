// VillageMind AAA laboratory. Isolated original numeric/data exercises, not Minecraft or production approval.
// Node: node aaa-lab.js
const checks=[];function check(name,condition){checks.push({name,pass:!!condition});if(!condition)throw Error(name)}
const V=[[0,0,0],[1,0,0],[1,1,0],[0,1,0],[0,0,1],[1,0,1],[1,1,1],[0,1,1]];
const F=[[0,2,1],[0,3,2],[4,5,6],[4,6,7],[0,1,5],[0,5,4],[1,2,6],[1,6,5],[2,3,7],[2,7,6],[3,0,4],[3,4,7]];
function mesh(faces){let edge=new Map,degenerate=0;for(let f of faces){let [a,b,c]=f.map(k=>V[k]),u=b.map((x,i)=>x-a[i]),v=c.map((x,i)=>x-a[i]),cross=[u[1]*v[2]-u[2]*v[1],u[2]*v[0]-u[0]*v[2],u[0]*v[1]-u[1]*v[0]];if(Math.hypot(...cross)<1e-10)degenerate++;for(let i=0;i<3;i++){let x=f[i],y=f[(i+1)%3],k=Math.min(x,y)+','+Math.max(x,y);let list=edge.get(k)||[];list.push(x<y?1:x>y?-1:0);edge.set(k,list)}}let e=[...edge.values()];return{V:V.length,F:faces.length,E:e.length,boundary:e.filter(x=>x.length===1).length,nonManifold:e.filter(x=>x.length>2).length,orientation:e.filter(x=>x.length===2&&x[0]===x[1]).length,degenerate}}
let top={good:mesh(F),open:mesh(F.slice(2)),duplicate:mesh([...F,F[0]]),reversed:mesh([[...F[0]].reverse(),...F.slice(1)]),degenerate:mesh([...F,[0,0,1]])};
check("closed cube",top.good.boundary===0&&top.good.nonManifold===0&&top.good.orientation===0&&top.good.degenerate===0);
check("missing faces",top.open.boundary===4);
check("duplicate face",top.duplicate.nonManifold===3);
check("inverted triangle",top.reversed.orientation===3);
check("degenerate triangle",top.degenerate.degenerate===1);
const keys=['hip','kneeL','kneeR','spine','shoulder','elbow','jaw'];
const mix=(a,b,u)=>a+(b-a)*u,smooth=u=>u*u*(3-2*u);
const walk=t=>({hip:4*Math.sin(2*Math.PI*t),kneeL:32+18*Math.sin(2*Math.PI*t),kneeR:32-18*Math.sin(2*Math.PI*t),spine:5,shoulder:-8,elbow:18,jaw:0});
const gesture={hip:0,kneeL:0,kneeR:0,spine:12,shoulder:65,elbow:80,jaw:0};
const hurt={hip:0,kneeL:0,kneeR:0,spine:-15,shoulder:12,elbow:25,jaw:8};
const mask={hip:0,kneeL:0,kneeR:0,spine:.5,shoulder:1,elbow:1,jaw:0};
const hurtMask={...mask,jaw:1};
const blend=(base,layer,m,weight)=>Object.fromEntries(keys.map(k=>[k,mix(base[k],layer[k],(m[k]||0)*weight)]));
const error=(a,b,ks=keys)=>Math.max(...ks.map(k=>Math.abs(a[k]-b[k])));
let redLeg=0,greenLeg=0,greenShoulder=0;
for(let i=0;i<101;i++){let base=walk(i/100),bad=blend(base,gesture,Object.fromEntries(keys.map(k=>[k,1])),.8),good=blend(base,gesture,mask,.8);redLeg=Math.max(redLeg,error(bad,base,['hip','kneeL','kneeR']));greenLeg=Math.max(greenLeg,error(good,base,['hip','kneeL','kneeR']));greenShoulder=Math.max(greenShoulder,Math.abs(good.shoulder-mix(base.shoulder,gesture.shoulder,.8)))}
let t0=.37,base=walk(t0),before=blend(base,gesture,mask,smooth(.6)),badStart=blend(base,hurt,hurtMask,0),snapFrom={...before},copy={...snapFrom};
const interruption=(u,baseNow)=>{let target=blend(baseNow,hurt,hurtMask,1);return Object.fromEntries(keys.map(k=>[k,hurtMask[k]?mix(snapFrom[k],target[k],smooth(u)):baseNow[k]]))};
let goodStart=interruption(0,base),monotone=true,last=goodStart.shoulder,goodLegMax=0;for(let i=1;i<=100;i++){let u=i/100,b=walk(t0+u*.2),cur=interruption(u,b);monotone&&=cur.shoulder<=last+1e-10;last=cur.shoulder;goodLegMax=Math.max(goodLegMax,error(cur,b,['hip','kneeL','kneeR']))}
const maskResult={samples:101,redMaxLegErrorDeg:redLeg,greenMaxLegErrorDeg:greenLeg,greenShoulderTargetErrorDeg:greenShoulder,redStartJumpDeg:error(before,badStart),greenStartJumpDeg:error(before,goodStart),greenLegDuringInterrupt:goodLegMax,shoulderEndDeg:last,monotoneShoulder:monotone,sourceUnchanged:error(snapFrom,copy)===0};
check("full-body contamination reproduced",redLeg===40);
check("mask legs and shoulder preserved",greenLeg<1e-10&&greenShoulder<1e-10);
check("reset snap reproduced",error(before,badStart)>40);
check("interruption from current pose continuous",error(before,goodStart)<1e-10&&goodLegMax<1e-10&&monotone&&Math.abs(last-12)<1e-10&&error(snapFrom,copy)===0);
const masks={walk:['legs'],talk:['jaw','face','neck'],greet:['armR','neck'],play:['armL','armR'],panic:['legs','armL','armR','neck','jaw','face']};
class Arbiter{constructor(epoch){this.epoch=epoch;this.active=new Map;this.lastSeq=0}apply(e){if(e.epoch!==this.epoch||e.seq<=this.lastSeq)return false;this.lastSeq=e.seq;if(e.cancel){this.active.delete(e.cancel);return true}let conflict=[...this.active.values()].filter(x=>masks[x.kind].some(b=>masks[e.kind].includes(b)));if(conflict.some(x=>x.priority>=e.priority))return false;for(let x of conflict)this.active.delete(x.id);this.active.set(e.id,e);return true}}
const a=new Arbiter(1);const ev=(seq,kind,priority,epoch=1)=>({id:kind,seq,epoch,kind,priority});
let writes=Object.values(masks).flat();check("blind overlap",writes.length-new Set(writes).size===8);
check("walk accepted",a.apply(ev(1,'walk',10)));
check("talk accepted",a.apply(ev(2,'talk',20)));
check("play accepted",a.apply(ev(3,'play',40)));
check("three compatible layers",a.active.size===3);
check("greet rejected atomically",!a.apply(ev(4,'greet',15))&&a.active.size===3);
check("duplicate sequence rejected",!a.apply(ev(3,'play',40)));
check("panic accepted",a.apply(ev(5,'panic',100)));
check("panic preempts incompatible",a.active.size===1&&a.active.has('panic'));
check("cancel accepted",a.apply({epoch:1,seq:6,cancel:'panic'}));
check("cancel cleanup",a.active.size===0);
const fresh=new Arbiter(2);
check("old epoch rejected",!fresh.apply(ev(7,'walk',10,1)));
check("new epoch accepted",fresh.apply(ev(1,'walk',10,2)));
check("fresh active walk",fresh.active.size===1&&fresh.active.has('walk'));
function simulate(cap,dependent){let particles=[],rejected=0,max=0,cues=0,expected=0,impacts=0;for(let t=0;t<2000;t++){if(t===1000)particles=[];particles=particles.filter(expiry=>expiry>t);for(let n=0;n<12;n++){if(particles.length<cap)particles.push(t+1+((t+n)%9));else rejected++}max=Math.max(max,particles.length);if(t%7<5){expected++;if(!dependent||particles.length)cues++}if(t%7===5)impacts++}return{cap,rejected,max,cues,expected,impacts,expiredRemaining:particles.filter(e=>e<=1999).length}}
const fxRed=simulate(0,true),fxGreen=[0,16,64].map(c=>simulate(c,false));
check("coupled off loses all cues",fxRed.cues===0&&fxRed.expected===1430);
for(let f of fxGreen){check("separate telegraph cap "+f.cap,f.cues===f.expected&&f.impacts===285&&f.max<=f.cap&&f.expiredRemaining===0)}
const ids=['geometry','texture','animation','audio','server','multiplayer','performance','reopen','license'];
const sha='a'.repeat(64),rows=ids.map(id=>({id,status:'PASS',jarSha:sha,ref:'https://example.invalid/qa/'+id,kind:['server','multiplayer','performance'].includes(id)?'native':'artifact'}));
const report={jarSha:sha,rows,nativeFPS:30,p95:39,avOffset:50,blockers:[]};
function gate(r){return /^[a-f0-9]{64}$/.test(r.jarSha)&&r.blockers.length===0&&Number.isFinite(r.nativeFPS)&&r.nativeFPS>=30&&Number.isFinite(r.p95)&&r.p95<=40&&Number.isFinite(r.avOffset)&&Math.abs(r.avOffset)<=80&&ids.every(id=>{let a=r.rows.filter(x=>x.id===id);if(a.length!==1)return false;let x=a[0];return x.status==='PASS'&&x.jarSha===r.jarSha&&x.ref.startsWith('https://example.invalid/qa/')&&(!['server','multiplayer','performance'].includes(id)||x.kind==='native')})}
const clone=()=>JSON.parse(JSON.stringify(report));
let gateCases=[["positive",true,r=>{}],["missing texture",false,r=>r.rows=r.rows.filter(x=>x.id!=='texture')],["simulated MP",false,r=>r.rows.find(x=>x.id==='multiplayer').kind='simulation'],["stale hash",false,r=>r.rows[0].jarSha='b'.repeat(64)],["duplicate",false,r=>r.rows.push(r.rows[0])],["export FPS only",false,r=>{delete r.nativeFPS;r.exportFPS=60}],["temporary",false,r=>r.rows[0].ref='sandbox:/tmp/file'],["AV 101ms",false,r=>r.avOffset=101],["P0 open",false,r=>r.blockers=['P0']],["NaN",false,r=>r.p95=NaN],["BLOCKED",false,r=>r.rows[0].status='BLOCKED'],["invalid hash",false,r=>r.jarSha='not-hash']];
let gateResults=gateCases.map(([name,expected,mut])=>{let r=clone();mut(r);let actual=gate(r);check("gate "+name,actual===expected);return{name,expected,actual}});
const instrument={active:new Set(),seen:new Set(),epoch:1,processed:0};
function gestureEvent(e){if(e.epoch!==instrument.epoch||instrument.seen.has(e.seq))return false;instrument.seen.add(e.seq);if(e.type==='cancel'){instrument.active.clear();return true}if(!['press','release'].includes(e.type)||!['A','B'].includes(e.anchor))return false;if(e.type==='press'){if(instrument.active.has(e.anchor))return false;instrument.active.add(e.anchor)}else if(!instrument.active.delete(e.anchor))return false;instrument.processed++;return true}
const ge=(seq,type,anchor,epoch=1)=>({seq,type,anchor,epoch});
check("gesture invalid release",!gestureEvent(ge(1,'release','A')));
check("gesture valid press",gestureEvent(ge(2,'press','A')));
check("gesture duplicate",!gestureEvent(ge(2,'press','A')));
check("gesture conflicting press",!gestureEvent(ge(3,'press','A')));
check("gesture invalid anchor",!gestureEvent(ge(4,'press','C')));
check("gesture second anchor",gestureEvent(ge(5,'press','B')));
check("gesture valid release",gestureEvent(ge(6,'release','A')));
check("gesture cancel clears",gestureEvent(ge(7,'cancel','B'))&&instrument.active.size===0);
instrument.epoch=2;instrument.seen.clear();
check("gesture stale epoch",!gestureEvent(ge(8,'release','B',1)));
check("gesture new epoch valid",gestureEvent(ge(1,'press','A',2)));
const result={scope:"Isolated synthetic data only; no native Minecraft/real assets, audio, rendering or performance.",topology:top,mask:maskResult,arbiter:{blindWrites:writes.length,uniqueChannels:new Set(writes).size,conflicts:writes.length-new Set(writes).size},fx:{red:fxRed,green:fxGreen},qaGate:gateResults,instrument:{processed:instrument.processed,epoch:instrument.epoch,active:[...instrument.active]},checks,pass:checks.every(x=>x.pass),checksPassed:checks.filter(x=>x.pass).length};
console.log(JSON.stringify(result,null,2));