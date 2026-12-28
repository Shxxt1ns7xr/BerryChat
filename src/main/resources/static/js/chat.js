const $ = id => document.getElementById(id);
let me, client, current, partner, partnerId, partnerAvatar, partnerMood;
const avatar = n => 'img/a' + n + '.png';
const pic = id => Object.assign(document.createElement('img'), { src: avatar(id), alt: '', className: 'av' });

function authed(path, options = {}) {
  return api(path, { ...options, headers: { 'Content-Type': 'application/json',
    Authorization: 'Bearer ' + sessionStorage.getItem('token') } });
}
const fail = err => { $('state').textContent = err.message; };

function item(label, onClick, face, at, unread) {
  const li = document.createElement('li'), button = document.createElement('button');
  button.textContent = label;
  button.onclick = onClick;
  button.prepend(pic(face));
  if (at) button.append(Object.assign(document.createElement('time'), { textContent: new Date(at).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' }) }));
  if (unread) button.append(Object.assign(document.createElement('b'), { className: 'badge', textContent: unread }));
  li.append(button);
  return li;
}
async function loadList() {
  const chats = await authed('/conversations');
  const two = n => String(n).padStart(2, '0');
  $('fcount').textContent = two(chats.length);
  $('myfriends').replaceChildren(...chats.map(f => item('@' + f.username, () => openChat(f).catch(fail), f.avatar)));
  authed('/members').then(n => { $('mcount').textContent = two(n); }).catch(fail);
  chats.sort((a, b) => (b.lastAt || '').localeCompare(a.lastAt || ''));
  $('list').replaceChildren(...chats.map(c => item(c.username, () => openChat(c).catch(fail), c.avatar, c.lastAt, c.unread)));
}
let editing, typedAt = 0, typingTimer;
async function fileBlob(id) {
  const res = await fetch('/api/messages/' + id + '/file', { headers: { Authorization: 'Bearer ' + sessionStorage.getItem('token') } });
  if (!res.ok) throw new Error('Could not load the file');
  return URL.createObjectURL(await res.blob());
}
const link = (label, onClick) => Object.assign(document.createElement('button'), { type: 'button', className: 'mini', textContent: label, onclick: onClick });

const mark = (id, read) => authed('/conversations/' + id + '/receipts?read=' + read, { method: 'POST' }).then(loadList).catch(fail);
const seen = id => mark(id, id === current && !document.hidden && !$('chatPanel').hidden);
document.addEventListener('visibilitychange', () => { if (current && !document.hidden) mark(current, true); });

async function loadOlder(button) {
  const id = current, first = button.nextElementSibling;
  if (!first) return;
  const older = await authed('/conversations/' + id + '/messages?before=' + first.id.slice(1));
  if (id !== current) return;
  const height = $('messages').scrollHeight;
  older.reverse().forEach(m => addMessage(m, true));
  $('messages').scrollTop += $('messages').scrollHeight - height;
  if (older.length < 50) button.remove();
}

function addMessage(m, prepend) {
  if (m.conversationId !== current) return;
  const old = document.getElementById('m' + m.id);
  if (m.deleted) { old?.remove(); return; }
  const mine = m.senderId === me.id;
  const div = document.createElement('div'), body = document.createElement('div');
  const name = document.createElement('small'), text = document.createElement('p'), time = document.createElement('time');
  div.id = 'm' + m.id;
  div.className = 'row' + (mine ? ' mine' : '');
  name.textContent = mine ? me.username : partner;
  text.textContent = m.text;
  time.textContent = new Date(m.createdAt).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' }) + (m.edited ? ' · edited' : '');
  body.append(name, text, time);
  if (m.file) {
    if (m.fileType.startsWith('image/')) {
      const img = Object.assign(document.createElement('img'), { className: 'shared', alt: m.text });
      fileBlob(m.id).then(url => { img.src = url; }).catch(fail);
      body.insertBefore(img, text);
      if (m.text === 'sticker.png') {
        div.classList.add('sticker');
        img.onclick = img.oncontextmenu = e => { e.preventDefault(); e.stopPropagation(); openMenu(m, e.clientX, e.clientY); };
      }
    }
    body.append(link('Download', () => fileBlob(m.id)
      .then(url => Object.assign(document.createElement('a'), { href: url, download: m.text }).click()).catch(fail)));
  }
  text.oncontextmenu = e => { e.preventDefault(); openMenu(m, e.clientX, e.clientY); };
  text.onclick = e => { e.stopPropagation(); openMenu(m, e.clientX, e.clientY); };
  const more = link('⋯', e => { e.stopPropagation(); openMenu(m, e.clientX, e.clientY); });
  more.classList.add('more');
  text.after(more);
  if (mine) {
    body.append(Object.assign(document.createElement('small'), { className: 'status', textContent: m.status }));
  }
  div.append(pic(mine ? me.avatar : partnerAvatar), body);
  if (old) old.replaceWith(div);
  else if (prepend) {
    const top = $('messages').querySelector('.row');
    $('messages').insertBefore(div, top);
  } else {
    $('messages').append(div);
    $('messages').scrollTop = $('messages').scrollHeight;
  }
}
async function presence() {
  const ids = await authed('/presence');
  const open = current && partnerId;
  $('state').textContent = open ? (ids.includes(partnerId) ? '● ' + partner + ' is online · ' + partnerMood : partner + ' is offline') : 'Connected';
}
async function upload(file) {
  if (!file) return;
  if (file.size > 5 * 1024 * 1024) throw new Error('Files must be 5 MB or smaller');
  const data = new FormData();
  data.append('file', file);
  await api('/conversations/' + current + '/files', { method: 'POST', body: data,
    headers: { Authorization: 'Bearer ' + sessionStorage.getItem('token') } });
}
function stopEdit() {
  editing = null;
  $('editbar').hidden = true;
  $('text').value = '';
}
function openMenu(m, x, y) {
  const mine = m.senderId === me.id, menu = $('menu');
  const option = (label, run) => link(label, () => { menu.hidden = true; run(); });
  menu.replaceChildren(Object.assign(document.createElement('small'), { textContent: new Date(m.createdAt).toLocaleString('en-IN') }),
);
  if (!(m.file && m.text === 'sticker.png')) menu.append(option('Copy', () => navigator.clipboard.writeText(m.text).catch(fail)));
  if (mine && !m.file && Date.now() - new Date(m.createdAt) < 15 * 60 * 1000) menu.append(option('Edit', () => {
    editing = m.id;
    $('editbar').hidden = false;
    $('text').value = m.text;
    $('text').focus();
  }));
  if (mine) menu.append(option('Delete for everyone', () => authed('/messages/' + m.id, { method: 'DELETE' }).catch(fail)));
  menu.hidden = false;
  menu.style.left = Math.min(x, innerWidth - 200) + 'px';
  menu.style.top = Math.min(y, innerHeight - 180) + 'px';
}
document.addEventListener('click', e => { if (!e.target.closest('#menu')) document.getElementById('menu').hidden = true; });

async function openChat(c) {
  view('chat');
  stopEdit();
  current = c.id;
  partnerId = c.userId;
  partnerAvatar = c.avatar;
  partnerMood = c.mood;
  editing = null;
  $('text').value = '';
  presence().catch(fail);
  partner = c.username;
  $('with').textContent = c.username;
  $('send').hidden = false;
  $('messages').replaceChildren();
  const latest = await authed('/conversations/' + c.id + '/messages');
  if (current !== c.id) return;
  $('messages').replaceChildren();
  latest.forEach(m => addMessage(m));
  if (latest.length === 50) {
    const button = link('Load older messages', () => loadOlder(button).catch(fail));
    $('messages').prepend(button);
  }
  await mark(c.id, true);
}
function startChat(user) {
  me = user;
    showProfile(user);
    $('cancel').onclick = () => $('confirm').close();
  client = new StompJs.Client({
    brokerURL: (location.protocol === 'https:' ? 'wss://' : 'ws://') + location.host + '/ws',
    connectHeaders: { Authorization: 'Bearer ' + sessionStorage.getItem('token') },
    reconnectDelay: 3000,
    onConnect: () => {
      $('state').textContent = 'Connected';
      $('conn').textContent = 'CONNECTED';
      client.subscribe('/user/queue/messages', frame => {
        const m = JSON.parse(frame.body);
        addMessage(m);
        if (!m.deleted && m.senderId !== me.id) { seen(m.conversationId); notify(m); }
        loadList().catch(fail);
      });
      client.subscribe('/user/queue/receipts', frame => {
        const r = JSON.parse(frame.body);
        r.ids.forEach(id => {
          const label = document.querySelector('#m' + id + ' .status');
          if (label && label.textContent !== 'read') label.textContent = r.status;
        });
      });
      authed('/conversations').then(chats => chats.forEach(c => seen(c.id))).catch(fail);
      client.subscribe('/user/queue/typing', frame => {
        if (JSON.parse(frame.body).conversationId !== current) return;
        $('typing').textContent = partner + ' is typing...';
        clearTimeout(typingTimer);
        typingTimer = setTimeout(() => { $('typing').textContent = ''; }, 2500);
      });
      client.subscribe('/user/queue/events', () => {
        current = null;
        $('send').hidden = true;
        $('messages').replaceChildren();
        $('with').textContent = 'Pick a chat to start';
        loadList().catch(fail);
      });
      loadList().catch(fail);
    },
    onWebSocketClose: () => { $('state').textContent = 'Reconnecting...'; $('conn').textContent = 'RECONNECTING'; }
  });
  client.activate();
  setInterval(() => { if (client.connected) presence().catch(fail); }, 10000);
  $('attach').onclick = () => { $('file').accept = ''; $('file').click(); };
  $('photo').onclick = () => { $('file').accept = 'image/*'; $('file').click(); };
  $('file').onchange = () => { upload($('file').files[0]).catch(fail); $('file').value = ''; };
  $('text').oninput = () => {
    if (!client.connected || Date.now() - typedAt < 1500) return;
    typedAt = Date.now();
    client.publish({ destination: '/app/chat.typing', body: JSON.stringify({ conversationId: current }) });
  };

  $('search').oninput = async () => {
    const q = $('search').value;
    try {
      const found = await authed('/users?q=' + encodeURIComponent(q));
      if (q !== $('search').value) return;
      $('results').replaceChildren(...found.map(u => item('+ ' + u.username, async () => {
        try {
          const c = await authed('/conversations', { method: 'POST', body: JSON.stringify({ userId: u.id }) });
          $('search').value = '';
          $('results').replaceChildren();
          await openChat(c);
          await loadList();
        } catch (err) { fail(err); }
      }, u.avatar)));
    } catch (err) { fail(err); }
  };
  $('send').onsubmit = e => {
    e.preventDefault();
    const text = $('text').value.trim();
    if (!text || !client.connected) return;
    if (editing) {
      authed('/messages/' + editing, { method: 'PUT', body: JSON.stringify({ text }) }).catch(fail);
      stopEdit();
    } else client.publish({ destination: '/app/chat.send', body: JSON.stringify({ conversationId: current, text }) });
    $('text').value = '';
  };
}
