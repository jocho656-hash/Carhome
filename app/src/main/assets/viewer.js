function carView(cv,M){
 const gl=cv.getContext('webgl2',{antialias:true,premultipliedAlpha:true});if(!gl)return null;
 const sh=(t,s)=>{const o=gl.createShader(t);gl.shaderSource(o,s);gl.compileShader(o);return o},pr=gl.createProgram();
 gl.attachShader(pr,sh(35633,`#version 300 es
 in vec3 p;in vec3 n;uniform mat3 R;uniform float A;out vec3 vn;
 void main(){vec3 q=R*p;vn=R*n;float w=1.-q.z*.22;gl_Position=vec4(q.x*0.92,q.y*0.92*A,-q.z*.5*w,w);}`));
 gl.attachShader(pr,sh(35632,`#version 300 es
 precision mediump float;in vec3 vn;uniform vec4 c;out vec4 o;
 void main(){vec3 n=normalize(vn);if(n.z<0.)n=-n;vec3 l=normalize(vec3(-.35,.75,.55));
 float d=max(dot(n,l),0.),sp=pow(max(dot(n,normalize(l+vec3(0,0,1))),0.),50.),up=n.y*.5+.5,f=pow(1.-n.z,3.);
 vec3 k=c.rgb*(.34+.3*up+.36*d)+sp*.3+f*.14+smoothstep(.05,.0,abs(reflect(vec3(0,0,-1),n).y-.12))*.06;
 float a=c.a<1.?min(1.,c.a+f*.3):1.;o=vec4(k*a,a);}`));
 gl.linkProgram(pr);gl.useProgram(pr);
 const bin=s=>Uint8Array.from(atob(s),c=>c.charCodeAt(0)).buffer;
 const parts=M.map(m=>{const v=gl.createVertexArray();gl.bindVertexArray(v);
  [['p',5122,3,0],['n',5120,3,4]].forEach(([k,t,sz,st])=>{const l=gl.getAttribLocation(pr,k);gl.bindBuffer(34962,gl.createBuffer());gl.bufferData(34962,bin(m[k]),35044);gl.enableVertexAttribArray(l);gl.vertexAttribPointer(l,sz,t,true,st,0)});
  const i=bin(m.i);gl.bindBuffer(34963,gl.createBuffer());gl.bufferData(34963,i,35044);return{v,c:m.c,len:i.byteLength/4}}).sort((a,b)=>b.c[3]-a.c[3]);
 gl.enable(gl.DEPTH_TEST);
 const uR=gl.getUniformLocation(pr,'R'),uC=gl.getUniformLocation(pr,'c'),uA=gl.getUniformLocation(pr,'A');
 return function(yaw,pitch=.2){gl.viewport(0,0,cv.width,cv.height);gl.clearColor(0,0,0,0);gl.depthMask(true);gl.clear(16640);
  const a=Math.cos(yaw),b=Math.sin(yaw),c=Math.cos(pitch),d=Math.sin(pitch);
  gl.uniformMatrix3fv(uR,false,[a,d*b,-c*b, 0,c,d, b,-d*a,c*a]);gl.uniform1f(uA,cv.width/cv.height);
  for(const p of parts){const t=p.c[3]<1;gl.depthMask(!t);t?(gl.enable(gl.BLEND),gl.blendFunc(1,771)):gl.disable(gl.BLEND);gl.uniform4fv(uC,p.c);gl.bindVertexArray(p.v);gl.drawElements(4,p.len,5125,0)}}}
