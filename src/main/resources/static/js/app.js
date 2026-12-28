let registering = false;

function mode(reg) {
  registering = reg;
  $('userRow').hidden = !reg;
  $('username').required = reg;
  $('tabReg').className = reg ? 'on' : '';
  $('tabLogin').className = reg ? '' : 'on';
  $('title').textContent = reg ? 'Create your account' : 'Welcome back';
  $('msg').textContent = '';
}
function show(user) {
  $('auth').hidden = !!user;
  $('home').hidden = !user;
  document.querySelector('.card').classList.toggle('chatting', !!user);
  if (user) startChat(user);
}
async function api(path, options = {}) {
  const res = await fetch('/api' + path, options);
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || 'Request failed (' + res.status + ')');
  return data;
}
$('forgot').onclick = e => {
  e.preventDefault();
  $('forgotForm').reset();
  $('resetForm').reset();
  $('resetForm').hidden = true;
  $('fMsg').textContent = '';
  $('fEmail').value = $('email').value;
  $('forgotBox').showModal();
};
$('fClose').onclick = () => $('forgotBox').close();
const post = (path, body) => api(path, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
$('forgotForm').onsubmit = async e => {
  e.preventDefault();
  try {
    $('fMsg').textContent = (await post('/auth/forgot', { email: $('fEmail').value })).message;
    $('resetForm').hidden = false;
  } catch (err) { $('fMsg').textContent = err.message; }
};
$('resetForm').onsubmit = async e => {
  e.preventDefault();
  try {
    $('fMsg').textContent = (await post('/auth/reset',
      { email: $('fEmail').value, code: $('fCode').value, password: $('fPass').value })).message;
    $('resetForm').hidden = true;
  } catch (err) { $('fMsg').textContent = err.message; }
};
$('tabLogin').onclick = () => mode(false);
$('tabReg').onclick = () => mode(true);
$('form').onsubmit = async e => {
  e.preventDefault();
  const body = { email: $('email').value, password: $('password').value };
  if (registering) body.username = $('username').value;
  try {
    const data = await api(registering ? '/auth/register' : '/auth/login',
      { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });
    sessionStorage.setItem('token', data.token);
    $('form').reset();
    show(data.user);
  } catch (err) { $('msg').textContent = err.message; }
};
$('logout').onclick = () => { sessionStorage.clear(); location.reload(); };

if (sessionStorage.getItem('deleted')) {
  $('msg').textContent = 'Your account was deleted.';
  sessionStorage.removeItem('deleted');
}
const token = sessionStorage.getItem('token');
if (token) api('/users/me', { headers: { Authorization: 'Bearer ' + token } })
  .then(show).catch(() => sessionStorage.clear());
