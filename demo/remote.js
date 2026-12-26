'use strict';
const get = id => document.getElementById(id);
const paintings = ['The Starry Night','The Great Wave','Padmapani','Water Lilies','Travelers Among Mountains and Streams','The Ninth Wave','Sierra Nevada','Café Terrace at Night'];
const apps = [
  ['Cinema','#c74232','M11 8h26v22H11z M11 16h26 M16 9l-4 7m13-7-5 7m14-7-5 7 M21 20l6 3-6 3z'],
  ['Gallery','#10695e','M8 10h24v23H8z M8 29l9-10 6 7 4-4 5 5 M24 16a2 2 0 1 0 4 0a2 2 0 1 0-4 0'],
  ['Games','#275abe','M14 12h12q5 0 6 7l2 9q-1 7-9-2H15q-8 9-9 2l2-9q1-7 6-7z M12 19h6m-3-3v6 M25 21h1m2-4h1'],
  ['Live TV','#c26319','M7 10h26v18H7z M15 33h10 M20 28v5 M17 15l7 4-7 4z'],
  ['Music','#b6255b','M15 28V13l15-4v16 M15 18l15-4 M15 28a4 3 0 1 1-8 0a4 3 0 1 1 8 0 M30 25a4 3 0 1 1-8 0a4 3 0 1 1 8 0'],
  ['Radio','#087884','M7 14h26v17H7z M9 14l20-8 M11 19h17 M11 25h6 M23 25a3 3 0 1 0 6 0a3 3 0 1 0-6 0'],
  ['Sports','#237d39','M6 20a14 14 0 1 0 28 0a14 14 0 1 0-28 0 M6 20h28 M20 6v28 M10 10q11 10 0 20 M30 10q-11 10 0 20'],
  ['Weather','#3962ac','M21 18a7 7 0 1 0-8 7 M14 31q-7-3 0-9q4-12 13-3q8 0 6 8q0 4-6 4z']
];
const screenPanel = get('screen'), row = get('row'), dialog = document.querySelector('dialog');
let selected = 0, idle = false, artwork = 0, pending = 0, timer, rotation;
let paused = matchMedia('(prefers-reduced-motion: reduce)').matches;
function resetIdle(){
  clearTimeout(timer);
  if(!idle && !dialog.open) timer = setTimeout(() => setIdle(true),20000);
}
function schedule(){
  clearTimeout(rotation);
  if(!localPhoto && !paused && !dialog.open) rotation = setTimeout(() => paint(1),idle ? 125000 : 60000);
}
function setIdle(next){
  const inside = screenPanel.contains(document.activeElement);
  idle = next;
  screenPanel.classList.toggle('art-only',idle);
  get('overlay').inert = idle;
  get('wake').hidden = !idle;
  get('toggle').textContent = idle ? 'Show the dock' : 'View art only';
  get('toggle').setAttribute('aria-pressed',String(idle));
  if(inside) (idle ? get('wake') : row.children[selected]).focus({preventScroll:true});
  resetIdle();
  schedule();
}
let localPhoto = null;
const privacy = get('privacy').textContent;
get('pick').onclick = () => {
  if(localPhoto){
    URL.revokeObjectURL(localPhoto);
    localPhoto = null;
    get('pick').textContent = 'Try your photo';
    get('privacy').textContent = privacy;
    document.querySelectorAll('.switch button').forEach(button => button.disabled = false);
    pending = artwork;
    paint(0);
  }else get('file').click();
};
get('file').onchange = () => {
  const file = get('file').files[0];
  if(!file) return;
  get('file').value = '';
  if(!['image/jpeg','image/png','image/webp'].includes(file.type) || file.size > 10000000){
    get('privacy').textContent = 'Choose a JPEG, PNG or WebP under 10 MB.';
    return;
  }
  localPhoto = URL.createObjectURL(file);
  get('pick').textContent = 'Remove photo';
  document.querySelectorAll('.switch button').forEach(button => button.disabled = true);
  paint(0);
};
let generation = 0;
function paint(direction){
  const token = ++generation;
  pending = (pending + direction + paintings.length) % paintings.length;
  const index = pending;
  const img = new Image();
  img.alt = localPhoto ? 'Local photo' : paintings[index] + ', a gallery interpretation';
  img.onload = () => {
    if(token !== generation) return;
    const old = get('art');
    old.removeAttribute('id');
    img.id = 'art';
    img.className = 'enter';
    old.after(img);
    setTimeout(() => old.remove(),1000);
    get('count').textContent = localPhoto ? 'Local' : '0' + (index+1) + ' / 08';
    get('caption').textContent = localPhoto ? 'Your photo' : paintings[index];
    get('privacy').textContent = localPhoto ? 'This image stays in this tab. Remove it to resume the gallery.' : privacy;
    artwork = index;
  };
  img.onerror = () => {
    if(token !== generation) return;
    pending = artwork;
    if(localPhoto){
      URL.revokeObjectURL(localPhoto);
      localPhoto = null;
      get('pick').textContent = 'Try your photo';
      get('privacy').textContent = 'Unable to read that image. Try another photo.';
      document.querySelectorAll('.switch button').forEach(button => button.disabled = false);
      schedule();
    }
  };
  img.src = localPhoto || 'art/0' + (index+1) + '.jpg';
  clearTimeout(rotation);
  if(!localPhoto && !paused && !dialog.open) rotation = setTimeout(() => paint(1),60000);
}
function move(index, focus=false){
  if(idle){ setIdle(false); return; }
  selected = Math.max(0,Math.min(apps.length-1,index));
  for(const tile of row.children){
    tile.tabIndex = (tile === row.children[selected]) ? 0 : -1;
    tile.removeAttribute('aria-current');
  }
  const current = row.children[selected];
  current.setAttribute('aria-current','true');
  get('title').textContent = apps[selected][0];
  row.style.transform = 'translateX(-'+Math.max(0, Math.min(selected-3,apps.length-6))*100/6+'%)';
  if(focus) current.focus({preventScroll:true});
  resetIdle();
}
function select(){
  if(idle){ setIdle(false); return; }
  get('sample').textContent = apps[selected][0];
  dialog.showModal();
  resetIdle();
  schedule();
}
apps.forEach(([name,color,path],i) => {
  const button = document.createElement('button');
  button.className = 'tile';
  button.innerHTML = '<svg aria-hidden="true" viewBox="0 0 40 40"><rect width="40" height="40" rx="9" fill="'+color+'"/><path d="'+path+'" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/></svg>';
  button.append(name);
  button.onclick = () => { move(i); select(); };
  row.append(button);
});
dialog.onclose = () => { resetIdle(); schedule(); };
get('left').onclick = () => move(selected-1);
get('right').onclick = () => move(selected+1);
get('ok').onclick = select;
get('toggle').onclick = () => setIdle(!idle);
get('wake').onclick = () => setIdle(false);
get('previous').onclick = () => paint(-1);
get('next').onclick = () => paint(1);
function updatePause(){
  get('pause').setAttribute('aria-pressed',String(paused));
  get('pause').textContent = paused ? '▶' : 'Ⅱ';
  get('pause').setAttribute('aria-label',paused ? 'Resume automatic artwork changes' : 'Pause automatic artwork changes');
  schedule();
}
get('pause').onclick = () => { paused = !paused; updatePause(); };
document.addEventListener('keydown', e => {
  if(dialog.open || e.altKey || e.metaKey || e.ctrlKey) return;
  if(e.key === 'ArrowRight' || e.key === 'ArrowLeft'){
    e.preventDefault();
    if(!idle || !e.repeat) move(selected + (e.key === 'ArrowRight' ? 1 : -1),true);
  }else if(e.key === 'Enter' && e.target === document.body){
    e.preventDefault();
    if(!e.repeat) select();
  }else if(e.key === 'Escape' && idle) setIdle(false);
});
function clock(){
  const now = new Date();
  get('clock').textContent = now.toLocaleTimeString(undefined,{hour:'numeric',minute:'2-digit'});
  get('day').textContent = now.toLocaleDateString(undefined,{weekday:'short',month:'short',day:'numeric'});
}
clock();
setInterval(clock,1000);
move(0);
updatePause();
