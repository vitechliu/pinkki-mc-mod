import {Scene} from './scene.js';

const el = id => document.getElementById(id);
const status = el('status'), library = el('library'), layer = el('layer');
let scene, request = 0, localFile, active = 'demo';
function message(text) {status.textContent = text; status.hidden = !text;}
async function json(url, options) {
  const response = await fetch(url, options);
  if (!response.ok) {
    const body = await response.json().catch(() => ({}));
    throw Error(body.error || '读取失败，请刷新目录或重新选择文件');
  }
  return response.json();
}

async function refresh() {
  const files = await json('/library');
  library.replaceChildren(new Option('原版示例 · 平原村庄小屋','demo'));
  for (const {group,name,id} of files) {
    const option = new Option(group+' · '+name,id);
    option.dataset.group = group;
    option.dataset.name = name;
    library.add(option);
  }
  if (localFile) library.add(new Option('手动打开 · '+localFile.name,'local'));
  library.value = [...library.options].some(o=>o.value===active) ? active : 'demo';
  el('libraryStatus').textContent = '目录中有 '+files.length+' 个结构，也可拖入 .nbt 文件。';
}

function info(data) {
  el('size').textContent = data.size.join(' × ');
  el('blocks').textContent = data.blocks.length.toLocaleString();
  el('entities').textContent = data.entities;
  el('version').textContent = data.version ?? '未记录';
  const notes = [];
  if (data.version > 3465) notes.push('来源版本高于 1.20.1，请检查方块兼容性。');
  if (data.paletteCount > 1) notes.push('当前展示第一个调色板。');
  if (data.entities) notes.push('三维视图仅绘制方块。');
  const used = new Set(data.blocks.map(b=>b[3]));
  const approx = data.palette.filter((p,i)=>data.models[i].fallback && used.has(i));
  if (approx.length) notes.push('近似显示：'+[...new Set(approx.map(p=>p.Name.split(':').pop()))].join('、')+'。');
  el('limits').textContent = notes.join(' ');
  const list = el('containers');
  list.replaceChildren();
  if (!data.containers.length) {
    const li=document.createElement('li');
    li.textContent='未发现容器或战利品表。'; list.append(li);
  }
  for (const {name,pos,table,slots} of data.containers) {
    const item=document.createElement('li'), title=document.createElement('b');
    title.textContent=name.split(':').pop()+' · '+pos.join(', ');
    item.append(title,document.createTextNode(table || (slots ? '已预装物品 · '+slots+' 格' : '空容器 · 未设战利品表')));
    list.append(item);
  }
}

async function load(id) {
  const token=++request;
  active=id;
  const file=id==='local' ? localFile : null;
  const selected=library.selectedOptions[0];
  const group = file ? '手动打开' : selected?.dataset.group || '原版示例';
  const name = file?.name || selected?.dataset.name || '平原村庄小屋';
  message('正在读取结构…');
  layer.disabled=true;
  try {
    const data = file
      ? await json('/inspect',{method:'POST',headers:{'Content-Type':'application/octet-stream'},body:file})
      : await json('/structure/'+id);
    if (token!==request) return;
    await scene.load(data,()=>token===request);
    if (token!==request) return;
    info(data);
    el('name').textContent=name;
    el('group').textContent=group;
    layer.max=data.size[1]-1;
    layer.value=layer.max;
    el('height').textContent='Y ≤ '+layer.value;
    layer.disabled=false;
    message(data.blocks.length ? '' : '这个结构只包含空气或结构空位。');
  } catch (err) {
    if (token===request) message(name+' · '+err.message);
  }
}

async function openFile(file) {
  if (!file) return;
  if (!file.name.toLowerCase().endsWith('.nbt')) {message('请选择 Java 版结构方块的 .nbt 文件。'); return;}
  localFile=file;
  library.querySelector('option[value="local"]')?.remove();
  library.add(new Option('手动打开 · '+file.name,'local'));
  library.value='local';
  await load('local');
}

try {
  scene=new Scene(document.querySelector('canvas'));
  await refresh();
  if (library.options.length>1) library.selectedIndex=1;
  await load(library.value);
} catch(err) {message(err.message);}

el('open').onclick=()=>el('file').click();
el('file').onchange=e=>{ openFile(e.target.files[0]); e.target.value=''; };
el('refresh').onclick=async()=>{
  try {await refresh(); await load(library.value);} catch(err) {message(err.message);}
};
library.onchange=()=>load(library.value);
el('reset').onclick=()=>scene?.reset();
el('minus').onclick=()=>scene?.magnify(.8);
el('plus').onclick=()=>scene?.magnify(1.25);
layer.oninput=()=>{
  try {scene.layer(Number(layer.value)); el('height').textContent='Y ≤ '+layer.value; message('');}
  catch(err) {message(err.message);}
};
window.ondragover=e=>{e.preventDefault(); document.body.classList.add('drag');};
window.ondragleave=e=>{if (!e.relatedTarget) document.body.classList.remove('drag');};
window.ondrop=e=>{e.preventDefault(); document.body.classList.remove('drag'); openFile(e.dataTransfer.files[0]);};
