let chosen = 0;
function pick(n) {
  chosen = n;
  [...$('avatars').children].forEach((b, i) => { b.className = i === n ? 'on' : ''; });
}
for (let i = 0; i < 16; i++) {
  const b = Object.assign(document.createElement('button'), { type: 'button', onclick: () => pick(i) });
  b.append(Object.assign(document.createElement('img'), { src: 'img/a' + i + '.png', alt: 'Avatar ' + (i + 1) }));
  $('avatars').append(b);
}
function showProfile(user) {
  $('hello').textContent = user.username + ' ♡';
  $('who').textContent = user.username;
  $('myav').src = 'img/a' + user.avatar + '.png';
  $('mood').textContent = user.mood;
  $('myemail').textContent = user.email;
  $('moodInput').value = user.mood;
  $('pName').value = user.username;
  $('pEmail').value = user.email;
  $('pMood').value = user.mood;
  pick(user.avatar);
}
$('profileForm').onsubmit = async e => {
  e.preventDefault();
  try {
    me = await authed('/users/me', { method: 'PUT', body: JSON.stringify(
      { username: $('pName').value, email: $('pEmail').value, mood: $('pMood').value, avatar: chosen }) });
    showProfile(me);
    $('setMsg').textContent = 'Profile saved.';
  } catch (err) { $('setMsg').textContent = err.message; }
};
$('passForm').onsubmit = async e => {
  e.preventDefault();
  try {
    const data = await authed('/users/me/password', { method: 'PUT',
      body: JSON.stringify({ current: $('curPass').value, next: $('newPass').value }) });
    sessionStorage.setItem('token', data.token);
    client.connectHeaders = { Authorization: 'Bearer ' + data.token };
    $('passForm').reset();
    $('setMsg').textContent = 'Password changed.';
  } catch (err) { $('setMsg').textContent = err.message; }
};
const themes = ['pink', 'paper', 'pastel', 'midnight', 'terminal', 'brutalist'];
let theme = 0;
try { theme = Math.max(0, themes.indexOf(localStorage.getItem('theme'))); } catch {}
const showTheme = () => {
  document.body.dataset.theme = themes[theme];
  $('theme').textContent = '🎨 ' + themes[theme];
};
showTheme();
$('theme').onclick = () => {
  theme = (theme + 1) % themes.length;
  showTheme();
  try { localStorage.setItem('theme', themes[theme]); } catch {}
};
