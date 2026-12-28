// Eight speedometer styles drawn as SVG on a 200x200 face. gaugeSVG(style, kmh) returns markup.
const GAUGES=['คลาสสิก','นีออน','สปอร์ตเข็ม','อนาคต EV','หน้าแมว','แถบไล่สี','วินเทจ','รถแข่ง'];
function gaugeSVG(st,v){
 const c=Math.max(0,Math.min(180,v)),A=x=>-135+270*x/180;
 const pt=(a,r)=>{const t=a*Math.PI/180;return[+(100+r*Math.sin(t)).toFixed(1),+(100-r*Math.cos(t)).toFixed(1)]};
 const arc=(a,b,r,col,w,x='')=>b-a<.1?'':`<path d="M${pt(a,r)} A${r},${r} 0 ${b-a>180?1:0} 1 ${pt(b,r)}" fill="none" stroke="${col}" stroke-width="${w}" stroke-linecap="round" ${x}/>`;
 const tx=(x,y,s,t,col='#fff',w=600,e='')=>`<text x="${x}" y="${y}" font-size="${s}" fill="${col}" font-weight="${w}" text-anchor="middle" ${e}>${t}</text>`;
 const line=(a,r1,r2,col,w)=>{const p=pt(a,r1),q=pt(a,r2);return`<line x1="${p[0]}" y1="${p[1]}" x2="${q[0]}" y2="${q[1]}" stroke="${col}" stroke-width="${w}" stroke-linecap="round"/>`};
 const bg='<circle cx="100" cy="100" r="96" fill="#151a22e8"/>';
 let s='';
 if(st===1){s='<circle cx="100" cy="100" r="96" fill="#080b18"/>'+arc(-135,135,80,'#1d2a4a',8)+[[22,.18],[14,.35],[7,1]].map(([w,o])=>arc(-135,A(c),80,'#21e6ff',w,`opacity="${o}"`)).join('')+'<circle cx="100" cy="100" r="62" fill="none" stroke="#ff3fd0" stroke-width="2"/>'+tx(100,116,60,v,'#eaffff',800)+tx(100,142,16,'KM/H','#ff3fd0')}
 else if(st===2){s=bg;for(let x=0;x<=180;x+=10){const big=x%30===0;s+=line(A(x),90,big?76:83,x>=120?'#ff4d4d':'#fff',big?3:1.5);if(big){const p=pt(A(x),62);s+=tx(p[0],p[1]+5,14,x,'#dde')}}
  s+=line(A(c),0,78,'#ff3b30',5)+'<circle cx="100" cy="100" r="10" fill="#ddd"/>'+tx(100,160,26,v)+tx(100,178,11,'km/h','#aab')}
 else if(st===3){const d='M26 96 Q100 22 174 96';s=`<rect x="4" y="22" width="192" height="156" rx="46" fill="#111a48" stroke="#6f8cff" stroke-width="3"/><path d="${d}" fill="none" stroke="#ffffff22" stroke-width="9" stroke-linecap="round"/>`+(c?`<path d="${d}" fill="none" stroke="#31d8ff" stroke-width="9" stroke-linecap="round" pathLength="180" stroke-dasharray="${c} 999"/>`:'')+tx(96,132,68,v,'#fff',800,'font-style="italic"')+tx(100,150,13,'km/h','#9fc4ff')+'<path d="M70 176 L90 158 M130 176 L110 158" stroke="#8b7bff" stroke-width="2.5"/><path d="M100 160 v5 M100 170 v7" stroke="#31d8ff" stroke-width="3.5"/>'}
 else if(st===4){s='<path d="M22 70 L28 6 L80 30Z M178 70 L172 6 L120 30Z" fill="#fff" stroke="#f5b37a" stroke-width="4" stroke-linejoin="round"/><path d="M36 50 L38 22 L62 33Z M164 50 L162 22 L138 33Z" fill="#ffb3c1"/><circle cx="100" cy="108" r="86" fill="#fff" stroke="#f5b37a" stroke-width="4"/>'+arc(-120,120,70,'#eee',9)+arc(-120,-120+240*c/180,70,'#ff9d3c',9)+tx(100,112,56,v,'#2b2233',800)+tx(100,132,14,'km/h','#776')+'<path d="M93 148 h14 l-7 8z" fill="#ff7c96"/><path d="M93 164 q7 6 7 -6 q0 12 7 6" fill="none" stroke="#2b2233" stroke-width="2"/><path d="M70 152 L26 144 M70 162 L28 168 M130 152 L174 144 M130 162 L172 168" stroke="#999" stroke-width="2"/>'}
 else if(st===5){s=bg;for(let i=0;i<27;i++){const a=-135+i*270/26;s+=arc(a,a+1.5,80,c>0&&a<=A(c)?`hsl(${140-i*5.5},90%,58%)`:'#2b313d',18)}s+=tx(100,114,62,v,'#fff',800)+tx(100,150,17,'km/h','#aab')}
 else if(st===6){s='<circle cx="100" cy="100" r="97" fill="#aab0b8" stroke="#eef1f4" stroke-width="4"/><circle cx="100" cy="100" r="86" fill="#f4e7c6" stroke="#6b4a2a" stroke-width="2"/>';const f='font-family="serif"';for(let x=0;x<=180;x+=10){const big=x%30===0;s+=line(A(x),80,big?70:75,'#4a3320',big?3:1.2);if(big){const p=pt(A(x),57);s+=tx(p[0],p[1]+5,14,x,'#4a3320',700,f)}}
  s+=tx(100,82,11,'MY GOOD CAT','#9a7448',700,f)+line(A(c),0,72,'#c0392b',4)+'<circle cx="100" cy="100" r="9" fill="#aab0b8" stroke="#6b4a2a"/><rect x="74" y="128" width="52" height="30" rx="6" fill="#2b2118"/>'+tx(100,151,23,v,'#fff3d0',700,f)+tx(100,173,11,'km/h','#4a3320',600,f)}
 else if(st===7){ // racing: yellow tach ring, red zone, chequered strip
  s='<circle cx="100" cy="100" r="96" fill="#111" stroke="#ffd500" stroke-width="6"/>'+arc(A(120),135,81,'#e1141e',12);
  for(let x=0;x<=180;x+=10)s+=line(A(x),87,x%30?80:74,'#fff',x%30?2:3.5);
  s+=arc(-135,A(c),67,'#ffd500',7)+line(A(c),52,88,'#ff2a1f',6);
  for(let i=0;i<8;i++)for(let j=0;j<2;j++)s+=`<rect x="${68+i*8}" y="${152+j*8}" width="8" height="8" fill="${(i+j)%2?'#fff':'#333'}"/>`;
  s+=tx(96,117,58,v,'#fff',900,'font-style="italic"')+tx(100,138,13,'KM/H','#ffd500',800,'font-style="italic"')+tx(100,62,13,'RACING','#e1141e',900,'font-style="italic" letter-spacing="3"')}
 else s=bg+arc(-135,135,82,'#3a4250',11)+arc(-135,A(c),82,'#ff9d3c',11)+tx(100,112,62,v,'#fff',400)+tx(100,150,20,'km/h','#aab',400);
 return`<svg viewBox="-15 -10 230 210">${s}</svg>`}
