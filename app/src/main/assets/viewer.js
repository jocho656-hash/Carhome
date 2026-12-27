function carView(cv,M){
 const gl=cv.getContext('webgl2',{antialias:true,premultipliedAlpha:true});if(!gl)return null;
 const sh=(t,s)=>{const o=gl.createShader(t);gl.shaderSource(o,s);gl.compileShader(o);return o},pr=gl.createProgram();
 gl.attachShader(pr,sh(35633,`#version 300 es
 in vec3 p;in vec3 n;uniform mat3 R;uniform float A,ang,line;uniform vec3 wc;out vec3 vn;out vec3 mp;
 void main(){vec3 P=p,N=n;if(wc.x>.5){float s=sin(ang),k=cos(ang);vec2 d=p.yz-wc.yz;P.y=wc.y+d.x*k-d.y*s;P.z=wc.z+d.y*k+d.x*s;N.y=n.y*k-n.z*s;N.z=n.z*k+n.y*s;}mp=P;vec3 q=R*P;vn=R*N;float w=1.-q.z*.22;gl_Position=vec4(q.x*0.56,q.y*0.56*A,-q.z*.5*w,w);if(line>0.){vec2 e=normalize(vn.xy+1e-5);gl_Position.xy+=e*line*vec2(1.,A)*w;gl_Position.z+=.04*w;}}`));
 gl.attachShader(pr,sh(35632,`#version 300 es
 precision mediump float;in vec3 vn;in vec3 mp;uniform vec4 c;uniform int plate;uniform sampler2D T;uniform vec4 bf,bb;uniform highp float line;out vec4 o;
 void main(){vec3 n=normalize(vn);if(n.z<0.)n=-n;vec3 l=normalize(vec3(-.35,.75,.55));
 if(line>0.){o=vec4(.09,.07,.14,1.);return;}
 float f=pow(1.-n.z,3.),d=dot(n,l),band=d>.5?1.08:d>.1?.9:.68;vec3 k=c.rgb*band+step(.965,dot(n,normalize(l+vec3(0,0,1))))*.25+vec3(.02,.02,.05);
 float a=c.a<1.?min(1.,c.a+f*.3):1.;if(plate==1){float s=mp.z>0.?1.:-1.;vec4 b=s>0.?bf:bb;vec2 uv=vec2((mp.x-b.x)/b.z,1.-(mp.y-b.y)/b.w);if(s<0.)uv.x=1.-uv.x;k*=texture(T,uv).rgb;}o=vec4(k*a,a);}`));
 gl.linkProgram(pr);gl.useProgram(pr);
 const bin=s=>Uint8Array.from(atob(s),c=>c.charCodeAt(0)).buffer;
 const parts=M.map(m=>{const v=gl.createVertexArray();gl.bindVertexArray(v);
  [['p',5122,3,0],['n',5120,3,4]].forEach(([k,t,sz,st])=>{const l=gl.getAttribLocation(pr,k);gl.bindBuffer(34962,gl.createBuffer());gl.bufferData(34962,bin(m[k]),35044);gl.enableVertexAttribArray(l);gl.vertexAttribPointer(l,sz,t,true,st,0)});
  const i=bin(m.i);gl.bindBuffer(34963,gl.createBuffer());gl.bufferData(34963,i,35044);return{v,c:m.c,plate:m.plate?1:0,pos:m.plate?new Int16Array(bin(m.p)):null,len:i.byteLength/4}}).sort((a,b)=>b.c[3]-a.c[3]);
 const t=document.createElement('canvas');t.width=512;t.height=200;const x=t.getContext('2d');x.fillStyle='#fff';x.fillRect(0,0,512,200);x.strokeStyle='#111';x.lineWidth=10;x.strokeRect(14,14,484,172);x.fillStyle='#111';x.font='bold 100px sans-serif';x.textAlign='center';x.textBaseline='middle';x.fillText('6ขท 2103',256,104,450);
 gl.bindTexture(3553,gl.createTexture());gl.texImage2D(3553,0,6408,6408,5121,t);gl.generateMipmap(3553);gl.texParameteri(3553,10242,33071);gl.texParameteri(3553,10243,33071);
 const pos=parts.find(p=>p.plate).pos;['bf','bb'].forEach((u,side)=>{let a=1,b=1,c=-1,d=-1;for(let i=0;i<pos.length;i+=3){if((pos[i+2]>0)!==(side===0))continue;const X=pos[i]/32767,Y=pos[i+1]/32767;a=Math.min(a,X);c=Math.max(c,X);b=Math.min(b,Y);d=Math.max(d,Y)}gl.uniform4f(gl.getUniformLocation(pr,u),a,b,c-a,d-b)});
 const uP=gl.getUniformLocation(pr,'plate');
 gl.enable(gl.DEPTH_TEST);
 const uR=gl.getUniformLocation(pr,'R'),uC=gl.getUniformLocation(pr,'c'),uA=gl.getUniformLocation(pr,'A');
 const G=[[0,0,0],[1,-.217,-.649],[1,-.217,.607]],src=[...M.keys()].sort((a,b)=>M[b].c[3]-M[a].c[3]);
 parts.forEach((p,j)=>{const m=M[src[j]],I=new Uint32Array(bin(m.i)),P=new Int16Array(bin(m.p)),out=[[],[],[]],can=[7,9,11,12,13,14,15].includes(src[j]);
  for(let t=0;t<I.length;t+=3){let x=0,y=0,z=0;for(let q=0;q<3;q++){const i=I[t+q]*3;x+=P[i]/98301;y+=P[i+1]/98301;z+=P[i+2]/98301}let g=0;if(can&&Math.abs(x)>.27)for(let w=1;w<3;w++)if(Math.hypot(y-G[w][1],z-G[w][2])<.153)g=w;out[g].push(I[t],I[t+1],I[t+2])}
  gl.bindVertexArray(p.v);p.g=out.map(o=>{const b=gl.createBuffer();gl.bindBuffer(34963,b);gl.bufferData(34963,new Uint32Array(o),35044);return[b,o.length]})});
 const U=n=>gl.getUniformLocation(pr,n),uW=U('wc'),uG=U('ang'),uL=U('line');
 const draw=function(yaw,pitch=.2,mode=0){const ang=0;gl.viewport(0,0,cv.width,cv.height);gl.clearColor(0,0,0,0);gl.depthMask(true);gl.clear(16640);
  const a=Math.cos(yaw),b=Math.sin(yaw),c=Math.cos(pitch),d=Math.sin(pitch);
  gl.uniformMatrix3fv(uR,false,[a,d*b,-c*b, 0,c,d, b,-d*a,c*a]);gl.uniform1f(uA,cv.width/cv.height);
  gl.uniform1f(uG,ang);
  for(const line of [.0045,0])for(const p of parts){const t=p.c[3]<1;if(line&&t)continue;gl.depthMask(!t);t?(gl.enable(gl.BLEND),gl.blendFunc(1,771)):gl.disable(gl.BLEND);gl.uniform1f(uL,line);gl.uniform4fv(uC,p.c);gl.uniform1i(uP,p.plate);gl.bindVertexArray(p.v);
   p.g.forEach(([b,len],w)=>{if(!len||(mode===1&&w>0)||(mode>1&&w!==mode-1))return;gl.uniform3fv(uW,G[w]);gl.bindBuffer(34963,b);gl.drawElements(4,len,5125,0)})}}
 // screen position (0..1) of the near-side wheel centre when the car is seen from the side
 draw.center=(w,pitch)=>{const c=Math.cos(pitch),d=Math.sin(pitch),X=-.42,Y=G[w][1],Z=G[w][2],qx=Z,qy=d*X+c*Y,qz=-c*X+d*Y,k=1-qz*.22;return[.5+qx*.56/k/2,.5-qy*.56*(cv.width/cv.height)/k/2]};
 return draw}
