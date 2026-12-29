function view(name) {
  document.querySelectorAll('[data-view]').forEach(p => { p.hidden = p.dataset.view !== name; });
  ['Home', 'Chat', 'Friends', 'Photo', 'Settings'].forEach(tab => {
    $('nav' + tab).className = tab.toLowerCase() === name ? 'on' : '';
  });
  $('menu').hidden = true;
  $('home').classList.toggle('sidebar', name !== 'chat');
}
$('editProfile').onclick = $('editMine').onclick = () => view('settings');
$('changeAvatar').onclick = () => { view('settings'); $('avatars').scrollIntoView({ block: 'center' }); };
$('findPeople').onclick = () => { $('navFriends').click(); $('people').focus(); };
$('fsearch').oninput = () => {
  const q = $('fsearch').value.toLowerCase();
  [...$('myfriends').children].forEach(li => { li.hidden = !li.textContent.toLowerCase().includes(q); });
};
$('moodForm').onsubmit = async e => {
  e.preventDefault();
  try {
    me = await authed('/users/me', { method: 'PUT', body: JSON.stringify(
      { username: me.username, email: me.email, avatar: me.avatar, mood: $('moodInput').value }) });
    showProfile(me);
  } catch (err) { fail(err); }
};
const el = (tag, props = {}) => Object.assign(document.createElement(tag), props);

$('navHome').onclick = async () => {
  view('home');
  try {
    const unread = (await authed('/conversations')).reduce((sum, c) => sum + c.unread, 0);
    $('summary').textContent = unread ? 'You have ' + unread + ' unread messages.' : 'Select a conversation or find new people in Explore.';
  } catch (err) { fail(err); }
};
$('navChat').onclick = () => { view('chat'); $('home').classList.remove('talking'); if (current) mark(current, true); };

function personCard(u, chat) {
  const card = el('div', { className: 'person' });
  const button = el('button', { className: 'primary', textContent: chat ? 'MESSAGE ♡' : 'ADD PERSON +' });
  button.onclick = async () => {
    try {
      await openChat(chat || await authed('/conversations', { method: 'POST', body: JSON.stringify({ userId: u.id }) }));
      await loadList();
    } catch (err) { fail(err); }
  };
  card.append(el('img', { src: avatar(u.avatar), alt: '' }), el('b', { textContent: '@' + u.username }), el('small', { textContent: u.mood }), button);
  return card;
}
async function explore() {
  const q = $('people').value;
  try {
    const [people, chats, total] = await Promise.all([authed('/explore?q=' + encodeURIComponent(q)), authed('/conversations'), authed('/members')]);
    if (q !== $('people').value) return;
    $('total').textContent = total + ' MEMBERS';
    $('found').replaceChildren(...people.map(u => personCard(u, chats.find(c => c.userId === u.id))));
    if (!people.length) $('found').textContent = 'Nobody found yet.';
  } catch (err) { fail(err); }
}
$('navFriends').onclick = () => { view('friends'); explore(); };
$('explore').onclick = () => $('navFriends').click();
$('people').oninput = explore;

let album = [], filter = 'all';
function showPhotos() {
  const shown = album.filter(p => filter === 'all' || (p.senderId === me.id) === (filter === 'sent'));
  $('noPhotos').hidden = shown.length > 0;
  $('gallery').replaceChildren(...shown.map(p => {
    const figure = el('figure'), img = el('img', { alt: p.text });
    const who = p.senderId === me.id ? 'You → ' + p.other : p.other;
    const caption = who + ' · ' + new Date(p.createdAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' });
    fileBlob(p.id).then(url => { img.src = url; }).catch(fail);
    img.onclick = () => {
      $('big').src = img.src;
      $('caption').textContent = caption;
      Object.assign($('save'), { href: img.src, download: p.text });
      $('viewer').showModal();
    };
    figure.append(img, el('figcaption', { textContent: caption }));
    return figure;
  }));
}
$('navPhoto').onclick = async () => {
  view('photo');
  try {
    const [photos, chats] = await Promise.all([authed('/photos'), authed('/conversations')]);
    album = photos.map(p => ({ ...p, other: chats.find(c => c.id === p.conversationId)?.username || '' }));
    showPhotos();
  } catch (err) { fail(err); }
};
document.querySelectorAll('[data-filter]').forEach(button => {
  button.onclick = () => {
    filter = button.dataset.filter;
    document.querySelectorAll('[data-filter]').forEach(b => { b.className = b === button ? 'on' : ''; });
    showPhotos();
  };
});
$('closeBig').onclick = () => $('viewer').close();
$('navSettings').onclick = () => view('settings');
$('closeSet').onclick = () => view('chat');
$('stopEdit').onclick = () => stopEdit();

let alerts = false;
$('bell').onclick = async () => {
  if (!('Notification' in window)) return;
  alerts = !alerts && await Notification.requestPermission() === 'granted';
  $('bell').textContent = alerts ? ' On' : ' Off';
};
function notify(m) {
  if (alerts && document.hidden) new Notification('BerryChat', { body: m.file && m.text === 'sticker.png' ? 'Sent a sticker' : m.text });
}
$('askLogout').onclick = () => $('confirm').showModal();
$('askDelete').onclick = () => { $('delForm').reset(); $('delMsg').textContent = ''; $('del').showModal(); };
$('delCancel').onclick = () => $('del').close();
$('delForm').onsubmit = async e => {
  e.preventDefault();
  try {
    await authed('/users/me', { method: 'DELETE', body: JSON.stringify({ password: $('delPass').value }) });
    sessionStorage.clear();
    sessionStorage.setItem('deleted', '1');
    location.reload();
  } catch (err) { $('delMsg').textContent = err.message; }
};
['😊', '😂', '🥺', '😍', '😭', '👍', '🎀', '🌸', '☕', '♡'].forEach(emoji => {
  const b = Object.assign(document.createElement('button'), { type: 'button', textContent: emoji });
  b.onclick = () => { $('text').value += emoji; $('text').focus(); };
  $('emojis').append(b);
});
$('smile').onclick = () => { $('emojis').hidden = !$('emojis').hidden; };
function filterMessages() {
  const q = $('filter').value.toLowerCase();
  document.querySelectorAll('#messages .row').forEach(row => {
    row.hidden = !row.querySelector('p').textContent.toLowerCase().includes(q);
  });
}
$('filter').oninput = filterMessages;
$('find').onclick = () => {
  $('filter').hidden = !$('filter').hidden;
  $('filter').value = '';
  filterMessages();
};
