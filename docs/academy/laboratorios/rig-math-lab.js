// Academia VillageMind: isolated mathematical teaching lab; NOT Minecraft test.
// Run: node rig-math-lab.js
const deg=Math.PI/180,rad=1/deg,eps=1e-10,small=1e-12;
const near=(a,b,t=eps)=>Math.abs(a-b)<=t;
const delta=(a,b)=>Math.atan2(Math.sin(b-a),Math.cos(b-a));
const A=179*deg,B=-179*deg,wrap=x=>Math.atan2(Math.sin(x),Math.cos(x)),ts=[0,.25,.5,.75,1];
const yawBad=ts.map(t=>wrap(A+(B-A)*t)*rad),yawGood=ts.map(t=>wrap(A+delta(A,B)*t)*rad);
const dot=(a,b)=>a.reduce((s,x,i)=>s+x*b[i],0), norm=a=>Math.hypot(...a);
const unit=a=>{let n=norm(a); if(n<small)throw Error('zero quaternion');return a.map(x=>x/n)};
const dist=(a,b)=>2*Math.acos(Math.min(1,Math.abs(dot(unit(a),unit(b)))))*rad;
const mix=(a,b,t)=>a.map((x,i)=>(1-t)*x+t*b[i]);
function slerp(a,b,t){a=unit(a);b=unit(b);let d=dot(a,b);if(d<0){b=b.map(x=>-x);d=-d}d=Math.min(1,d);if(d>.9995)return unit(mix(a,b,t));let th=Math.acos(d),s=Math.sin(th);return unit(a.map((x,i)=>(Math.sin((1-t)*th)*x+Math.sin(t*th)*b[i])/s))}
const q=[0,Math.sin(.7),0,Math.cos(.7)], nq=q.map(x=>-x), badNorm=norm(mix(q,nq,.5));
const qd=ts.map(t=>dist(q,slerp(q,nq,t)));
const q179=[0,Math.sin(A/2),0,Math.cos(A/2)],qm179=[0,Math.sin(B/2),0,Math.cos(B/2)],qHalf=slerp(q179,qm179,.5);
const MM=(a,b)=>a.map((r,i)=>b[0].map((_,j)=>r.reduce((s,x,k)=>s+x*b[k][j],0)));
const T=(x,y,z)=>[[1,0,0,x],[0,1,0,y],[0,0,1,z],[0,0,0,1]];
const Rz=a=>[[Math.cos(a),-Math.sin(a),0,0],[Math.sin(a),Math.cos(a),0,0],[0,0,1,0],[0,0,0,1]];
const Ry=a=>[[Math.cos(a),0,Math.sin(a),0],[0,1,0,0],[-Math.sin(a),0,Math.cos(a),0],[0,0,0,1]];
function invRigid(m){let r=m.slice(0,3).map((_,i)=>m.slice(0,3).map(row=>row[i]));return [...r.map(row=>[...row,-dot(row,m.slice(0,3).map(x=>x[3]))]),[0,0,0,1]]}
const error=(a,b)=>Math.max(...a.flatMap((r,i)=>r.map((v,j)=>Math.abs(v-b[i][j]))));
const p=(m,v)=>m.slice(0,3).map(r=>dot(r,[...v,1]));
const P=MM(T(4,3,-2),Rz(30*deg)),Q=MM(T(-3,6,5),Ry(-45*deg)),L=MM(T(.5,-1,2),Rz(70*deg));
const W=MM(P,L),Wbad=MM(Q,L),Lnew=MM(invRigid(Q),W),Wgood=MM(Q,Lnew);
const pairs=[0,15,30,45,60,75,90].map(d=>{let r=Rz(d*deg),K=[0,-2,0],tip=[0,-4,0],good=MM(MM(T(...K),r),T(...K.map(x=>-x))),bad=r;return {deg:d,badKnee:Math.hypot(...p(bad,K).map((x,i)=>x-K[i])),goodKnee:Math.hypot(...p(good,K).map((x,i)=>x-K[i])),goodShinLen:Math.hypot(...p(good,tip).map((x,i)=>x-K[i]))}});
const round=x=>JSON.parse(JSON.stringify(x,(k,v)=>typeof v==='number'?+v.toFixed(12):v));
const result={yaw:{rawDeg:(B-A)*rad,wrappedDeltaDeg:delta(A,B)*rad,bad:yawBad,good:yawGood,pass:near(delta(A,B)*rad,2)&&near(Math.abs(yawGood[2]),180)},quaternion:{negativeDot:dot(q,nq),geodesic:dist(q,nq),badMidpointNorm:badNorm,slerpDistances:qd,shortArcHalfAngleDeg:dist(q179,qHalf),pass:badNorm<small&&qd.every(x=>x<1e-5)&&near(dist(q179,qHalf),1,1e-8)},socket:{badMatrixMax: error(W,Wbad),goodMatrixMax:error(W,Wgood),badPointDrift:Math.hypot(...p(W,[0,0,0]).map((x,i)=>x-p(Wbad,[0,0,0])[i])),goodPointDrift:Math.hypot(...p(W,[0,0,0]).map((x,i)=>x-p(Wgood,[0,0,0])[i])),pass:error(W,Wbad)>1&&error(W,Wgood)<eps},pivot:{samples:pairs,pass:pairs.every(x=>x.goodKnee<eps&&near(x.goodShinLen,2))&&pairs[6].badKnee>2}};
console.log(JSON.stringify(round(result),null,2));if(!Object.values(result).every(x=>x.pass))throw Error('FAIL');
