// Orthographic orbit camera. All uploaded vertex positions remain in Minecraft block coordinates.
const neighbors = {
  north: [0, 0, -1], south: [0, 0, 1], west: [-1, 0, 0],
  east: [1, 0, 0], down: [0, -1, 0], up: [0, 1, 0],
};
const vs = `
  attribute vec3 point;
  attribute vec2 uv;
  attribute vec3 color;
  uniform vec3 center, right, up, back;
  uniform vec2 scale, offset;
  uniform float depth;
  varying vec2 tex;
  varying vec3 light;
  void main() {
    vec3 p = point - center;
    gl_Position = vec4(vec2(dot(p,right), dot(p,up))*scale+offset, -dot(p,back)/depth, 1.);
    tex=uv; light=color;
  }`;
const fs = `
  precision mediump float;
  uniform sampler2D atlas;
  varying vec2 tex;
  varying vec3 light;
  void main() {
    vec4 pixel = texture2D(atlas, tex);
    // Screen-door transparency preserves depth when layers expose glass or water.
    vec2 cell = mod(floor(gl_FragCoord.xy), 2.);
    float coverage = (2.*cell.x + 3.*cell.y - 4.*cell.x*cell.y + .5) * .25;
    if (pixel.a <= coverage) discard;
    gl_FragColor = vec4(pixel.rgb*light,1.);
  }`;

function program(gl) {
  const p = gl.createProgram();
  for (const [type, source] of [[gl.VERTEX_SHADER, vs], [gl.FRAGMENT_SHADER, fs]]) {
    const shader = gl.createShader(type);
    gl.shaderSource(shader, source);
    gl.compileShader(shader);
    if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS)) throw Error(gl.getShaderInfoLog(shader));
    gl.attachShader(p, shader);
  }
  gl.linkProgram(p);
  if (!gl.getProgramParameter(p, gl.LINK_STATUS)) throw Error(gl.getProgramInfoLog(p));
  return p;
}

async function makeAtlas(models, gl) {
  const names = [...new Set(models.flatMap(m => m.faces.map(face => face.texture)))];
  const side = Math.max(1, Math.ceil(Math.sqrt(names.length)));
  const tile = Math.min(64, Math.floor(gl.getParameter(gl.MAX_TEXTURE_SIZE) / side));
  if (tile < 2) throw Error('此设备的纹理容量不足，请缩小导出范围');
  const canvas = document.createElement('canvas');
  canvas.width = canvas.height = side * tile;
  const ctx = canvas.getContext('2d');
  ctx.imageSmoothingEnabled = false;
  const cells = new Map();
  await Promise.all(names.map(async (name, i) => {
    const img = new Image();
    img.src = '/texture/' + name + '.png';
    await img.decode();
    const x = i % side, y = Math.floor(i / side);
    const frame = Math.min(img.width, img.height);
    ctx.drawImage(img, 0, 0, frame, frame, x * tile, y * tile, tile, tile);
    cells.set(name, [x, y]);
  }));
  return {canvas, cells, side, tile};
}

export class Scene {
  constructor(canvas) {
    this.canvas = canvas;
    const gl = canvas.getContext('webgl', {alpha:true, antialias:true});
    if (!gl) throw Error('此浏览器未启用 WebGL，无法显示三维视图');
    this.gl = gl;
    this.program = program(gl);
    gl.useProgram(this.program);
    this.buffer = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, this.buffer);
    for (const [key, size, offset] of [['point',3,0], ['uv',2,12], ['color',3,20]]) {
      const loc = gl.getAttribLocation(this.program, key);
      gl.enableVertexAttribArray(loc);
      gl.vertexAttribPointer(loc, size, gl.FLOAT, false, 32, offset);
    }
    this.uniforms = Object.fromEntries(['right','up','back','center','depth','offset','scale'].map(
      k => [k, gl.getUniformLocation(this.program,k)]));
    this.texture = gl.createTexture();
    gl.bindTexture(gl.TEXTURE_2D, this.texture);
    for (const p of [gl.TEXTURE_MIN_FILTER, gl.TEXTURE_MAG_FILTER]) gl.texParameteri(gl.TEXTURE_2D,p,gl.NEAREST);
    for (const p of [gl.TEXTURE_WRAP_S, gl.TEXTURE_WRAP_T]) gl.texParameteri(gl.TEXTURE_2D,p,gl.CLAMP_TO_EDGE);
    gl.enable(gl.DEPTH_TEST);
    gl.clearColor(0,0,0,0);
    this.count = 0;
    this.size = [1,1,1];
    this.reset();
    this.controls();
    new ResizeObserver(() => this.draw()).observe(canvas);
  }

  reset() {
    this.yaw = 0.68;
    this.pitch = 0.48;
    this.zoom = 1;
    this.pan = [0,0];
    this.draw();
  }

  controls() {
    const el = this.canvas;
    let drag;
    el.oncontextmenu = e => e.preventDefault();
    el.onpointerdown = e => {
      if (drag) return;
      drag = {x:e.clientX, y:e.clientY, pan:e.button !== 0 || e.shiftKey, id:e.pointerId};
      el.setPointerCapture(e.pointerId);
    };
    el.onpointermove = e => {
      if (!drag || drag.id !== e.pointerId) return;
      const dx = e.clientX-drag.x, dy=e.clientY-drag.y;
      if (drag.pan) {
        this.pan[0] += 2*dx/el.clientWidth;
        this.pan[1] -= 2*dy/el.clientHeight;
      } else {
        this.yaw -= dx*.009;
        this.pitch = Math.max(-1.54,Math.min(1.54,this.pitch+dy*.009));
      }
      drag.x=e.clientX;
      drag.y=e.clientY;
      this.draw();
    };
    el.onlostpointercapture = () => { drag = null; };
    el.addEventListener('wheel', e => {
      e.preventDefault();
      this.magnify(Math.exp(-e.deltaY*.0015));
    },{passive:false});
  }

  magnify(factor) {
    this.zoom = Math.min(18,Math.max(.2,this.zoom*factor));
    this.draw();
  }

  async load(data, current) {
    const atlas = await makeAtlas(data.models,this.gl);
    if (!current()) return;
    this.data = data;
    this.size = data.size;
    this.atlas = atlas;
    this.solids = new Set();
    for (const [x,y,z,state] of data.blocks) {
      if (data.models[state].solid) this.solids.add(this.key(x,y,z));
    }
    this.gl.texImage2D(this.gl.TEXTURE_2D,0,this.gl.RGBA,this.gl.RGBA,this.gl.UNSIGNED_BYTE,atlas.canvas);
    this.layer(data.size[1]-1);
    this.reset();
  }

  key(x,y,z) {
    return (y*this.size[2]+z)*this.size[0]+x;
  }

  layer(limit) {
    if (!this.data) return;
    const {models, blocks} = this.data;
    const {cells, side, tile} = this.atlas;
    // Upload in two passes to keep large solid structures compact in browser memory.
    const visible = (face,x,y,z) => {
      const dir = neighbors[face.cull];
      if (!dir) return true;
      const nx=x+dir[0], ny=y+dir[1], nz=z+dir[2];
      return nx<0 || nx>=this.size[0] || ny<0 || ny>limit || nz<0 || nz>=this.size[2]
        || !this.solids.has(this.key(nx,ny,nz));
    };
    let faces = 0;
    for (const [x,y,z,s] of blocks) {
      if (y<=limit) for (const f of models[s].faces) if (visible(f,x,y,z)) faces++;
    }
    if (faces>700000) throw Error('此切片的可见面过多，请按楼层或建筑分片导出');
    const vertices = new Float32Array(faces*6*8);
    let index = 0;
    for (const [x,y,z,s] of blocks) {
      if (y>limit) continue;
      for (const f of models[s].faces) {
        if (!visible(f,x,y,z)) continue;
        const [cx,cy] = cells.get(f.texture);
        const p = f.xyz;
        const a=[p[3]-p[0],p[4]-p[1],p[5]-p[2]], b=[p[6]-p[0],p[7]-p[1],p[8]-p[2]];
        const nx=a[1]*b[2]-a[2]*b[1], ny=a[2]*b[0]-a[0]*b[2], nz=a[0]*b[1]-a[1]*b[0];
        const shade=.8+.2*(ny+.4*nz-.32*nx)/(Math.hypot(nx,ny,nz)||1);
        const tint=parseInt((f.tint||'#ffffff').slice(1),16);
        const color=[tint>>16,(tint>>8)&255,tint&255].map(c=>c/255*shade);
        for (const i of [0,1,2,0,2,3]) {
          vertices[index++]=x+p[i*3]; vertices[index++]=y+p[i*3+1]; vertices[index++]=z+p[i*3+2];
          const clamp = n => Math.max(.5/tile,Math.min(1-.5/tile,n));
          vertices[index++]=(cx+clamp(f.uv[i*2]))/side;
          vertices[index++]=(cy+clamp(f.uv[i*2+1]))/side;
          vertices.set(color,index); index+=3;
        }
      }
    }
    this.gl.bufferData(this.gl.ARRAY_BUFFER,vertices,this.gl.STATIC_DRAW);
    this.count=vertices.length/8;
    this.draw();
  }

  draw() {
    const gl=this.gl, u=this.uniforms, el=this.canvas;
    const dpr=Math.min(2,window.devicePixelRatio||1);
    const w=Math.round(el.clientWidth*dpr), h=Math.round(el.clientHeight*dpr);
    if (!w || !h) return;
    if (el.width!==w || el.height!==h) {el.width=w; el.height=h;}
    gl.viewport(0,0,w,h);
    gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);
    if (!this.count) return;
    const c=Math.cos(this.yaw), s=Math.sin(this.yaw), v=Math.cos(this.pitch), t=Math.sin(this.pitch);
    const span=Math.hypot(...this.size);
    const scale=2.05*this.zoom/span*Math.min(1,w/h);
    gl.uniform3f(u.right,c,0,-s); gl.uniform3f(u.up,-s*t,v,-c*t); gl.uniform3f(u.back,s*v,t,c*v);
    gl.uniform3fv(u.center,this.size.map(n=>n/2)); gl.uniform1f(u.depth,span);
    gl.uniform2f(u.scale,scale*h/w,scale); gl.uniform2fv(u.offset,this.pan);
    gl.drawArrays(gl.TRIANGLES,0,this.count);
  }
}
