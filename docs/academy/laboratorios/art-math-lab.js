// Academia VillageMind advanced art tests. Node: node art-math-lab.js
// Isolated color/luminance and half-open rectangle packing, not rendering or game QA.
const linear=c=>{c/=255;return c<=.04045?c/12.92:((c+.055)/1.055)**2.4};
const Y=rgb=>rgb.map(linear).reduce((a,c,i)=>a+c*[.2126,.7152,.0722][i],0);
const ratio=(a,b)=>{let x=Y(a),y=Y(b);return(Math.max(x,y)+.05)/(Math.min(x,y)+.05)};
const contrast=[['red_green',[212,67,61],[63,132,76]],['light_night',[222,217,185],[28,34,41]],['gold_gray',[217,170,86],[120,120,120]]].map(([name,a,b])=>({name,a,b,Y1:Y(a),Y2:Y(b),ratio:ratio(a,b)}));
const islands=[{id:'A',u:1,v:1,w:8,h:4},{id:'B',u:11,v:1,w:4,h:8},{id:'C',u:1,v:7,w:8,h:6},{id:'D',u:11,v:11,w:4,h:4}];
const pad=1,boxes=islands.map(i=>({x0:i.u-pad,y0:i.v-pad,x1:i.u+i.w+pad,y1:i.v+i.h+pad}));
let overlaps=0;for(let i=0;i<boxes.length;i++)for(let j=i+1;j<boxes.length;j++){let a=boxes[i],b=boxes[j];if(Math.min(a.x1,b.x1)>Math.max(a.x0,b.x0)&&Math.min(a.y1,b.y1)>Math.max(a.y0,b.y0))overlaps++}
let inside=boxes.every(b=>b.x0>=0&&b.y0>=0&&b.x1<=16&&b.y1<=16),painted=islands.reduce((s,i)=>s+i.w*i.h,0),padded=boxes.reduce((s,b)=>s+(b.x1-b.x0)*(b.y1-b.y0),0);
const result={contrast:{cases:contrast,pass:contrast[0].ratio<1.1&&contrast[1].ratio>11&&contrast[2].ratio<2.1},packing:{islands,atlas:16,pad,inside,overlaps,painted,padded,paintedFraction:painted/256,paddedFraction:padded/256,pass:inside&&overlaps===0&&painted===128&&padded===236}};
console.log(JSON.stringify(result,null,2));if(!Object.values(result).every(v=>v.pass))throw Error('FAIL');
