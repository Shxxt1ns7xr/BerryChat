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
const two = n => String(n).padStart(2, '0');
async function loadList() {
  const chats = await authed('/conversations');
  chats.sort((a, b) => (b.lastAt || '').localeCompare(a.lastAt || ''));
  const row = c => item(c.username, () => openChat(c).catch(fail), c.avatar, c.lastAt, c.unread);
  $('list').replaceChildren(...chats.map(row));
  const friends = chats.filter(c => !c.group);
  $('fcount').textContent = two(friends.length);
  $('myfriends').replaceChildren(...friends.map(f => item('@' + f.username, () => openChat(f).catch(fail), f.avatar)));
  const unread = chats.reduce((sum, c) => sum + c.unread, 0);
  document.title = unread ? '(' + unread + ') BerryChat' : 'BerryChat';
  authed('/members').then(n => { $('mcount').textContent = two(n); }).catch(fail);
  return chats;
}
let openGroup, replying, audio, editing, typedAt = 0, typingTimer;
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

function ticks(label, status) {
  label.textContent = status === 'sent' ? '✓' : '✓✓';
  label.className = 'tick ' + status;
  label.title = status;
}
document.addEventListener('pointerdown', () => { audio ||= new AudioContext(); audio.resume(); });
function ring() {
  if (!audio) return;
  [880, 1320].forEach((pitch, i) => {
    const tone = audio.createOscillator(), volume = audio.createGain(), at = audio.currentTime + i * 0.13;
    tone.frequency.value = pitch;
    volume.gain.setValueAtTime(0.15, at);
    volume.gain.exponentialRampToValueAtTime(0.001, at + 0.25);
    tone.connect(volume).connect(audio.destination);
    tone.start(at);
    tone.stop(at + 0.25);
  });
}
function setBar(label) {
  $('editbar').firstChild.textContent = label + ' ';
  $('editbar').hidden = false;
  $('text').focus();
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
  name.textContent = mine ? me.username : m.senderName;
  text.textContent = m.text;
  time.textContent = new Date(m.createdAt).toLocaleTimeString('en-IN', { hour: '2-digit', minute: '2-digit' }) + (m.edited ? ' · edited' : '');
  body.append(name, text, time);
  if (m.replyTo) body.insertBefore(Object.assign(document.createElement('div'), { className: 'quote', textContent: m.replyText,
    onclick: () => document.getElementById('m' + m.replyTo)?.scrollIntoView({ block: 'center' }) }), text);
  const reacted = Object.values(m.reactions || {});
  if (reacted.length) body.append(Object.assign(document.createElement('span'), { className: 'reactions', textContent: reacted.join(' ') }));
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
    const tick = document.createElement('small');
    ticks(tick, m.status);
    body.append(tick);
  }
  div.append(pic(mine ? me.avatar : m.senderAvatar), body);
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
  if (current && openGroup.group) { $('state').textContent = openGroup.mood; return; }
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
  editing = replying = null;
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
    stopEdit();
    editing = m.id;
    $('text').value = m.text;
    setBar('Editing message');
  }));
  menu.append(option('Delete for me', () => authed('/messages/' + m.id + '/me', { method: 'DELETE' }).catch(fail)));
  if (mine) menu.append(option('Delete for everyone', () => authed('/messages/' + m.id, { method: 'DELETE' }).catch(fail)));
  const emojis = document.createElement('div');
  emojis.append(...['❤️', '😂', '😮', '😢', '👍'].map(emoji => option(emoji, () =>
    authed('/messages/' + m.id + '/reaction', { method: 'PUT', body: JSON.stringify({ emoji }) }).catch(fail))));
  menu.prepend(emojis, option('Reply', () => {
    stopEdit();
    replying = m.id;
    setBar('Replying to: ' + m.text.slice(0, 40));
  }));
  menu.hidden = false;
  menu.style.left = Math.min(x, innerWidth - 200) + 'px';
  menu.style.top = Math.max(8, Math.min(y, innerHeight - 330)) + 'px';
}
document.addEventListener('click', e => { if (!e.target.closest('#menu')) document.getElementById('menu').hidden = true; });

async function openChat(c) {
  view('chat');
  $('home').classList.add('talking');
  stopEdit();
  current = c.id;
  partnerId = c.userId;
  $('groupInfo').hidden = !c.group;
  openGroup = c;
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
        const fresh = !m.deleted && m.senderId !== me.id && m.status === 'sent' && !m.edited && !Object.keys(m.reactions || {}).length;
        addMessage(m);
        if (!m.deleted && m.senderId !== me.id) seen(m.conversationId);
        if (fresh) { ring(); notify(m); }
        loadList().catch(fail);
      });
      client.subscribe('/user/queue/receipts', frame => {
        const r = JSON.parse(frame.body);
        Object.entries(r.statuses).forEach(([id, status]) => {
          const label = document.querySelector('#m' + id + ' .tick');
          if (label && !label.classList.contains('read')) ticks(label, status);
        });
      });
      authed('/conversations').then(chats => chats.forEach(c => seen(c.id))).catch(fail);
      client.subscribe('/user/queue/typing', frame => {
        if (JSON.parse(frame.body).conversationId !== current) return;
        $('typing').textContent = (openGroup.group ? 'Someone' : partner) + ' is typing...';
        clearTimeout(typingTimer);
        typingTimer = setTimeout(() => { $('typing').textContent = ''; }, 2500);
      });
      client.subscribe('/user/queue/events', async () => {
        const chats = await loadList();
        if (current && !chats.some(c => c.id === current)) {
          current = null;
          $('send').hidden = true;
          $('messages').replaceChildren();
          $('with').textContent = 'Pick a chat to start';
        }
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
    } else client.publish({ destination: '/app/chat.send', body: JSON.stringify({ conversationId: current, text, replyTo: replying }) });
    stopEdit();
    $('text').value = '';
  };
}
