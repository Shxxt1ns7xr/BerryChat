const make = (tag, props = {}) => Object.assign(document.createElement(tag), props);
const box = make('dialog', { id: 'groupBox' });
document.body.append(box);
const newButton = make('button', { type: 'button', textContent: '+ NEW GROUP' });
$('list').before(newButton);
const infoButton = make('button', { type: 'button', id: 'groupInfo', textContent: '👥', title: 'Group members', hidden: true });
$('find').before(infoButton);

const person = (name, extra) => {
  const row = make('p');
  row.append(make('span', { textContent: name + ' ' }), extra);
  return row;
};
const action = (label, run) => make('button', { type: 'button', textContent: label, onclick: async () => {
  try { await run(); box.close(); } catch (err) { alert(err.message); }
} });
const friends = async () => (await authed('/conversations')).filter(c => !c.group);
const close = () => make('button', { type: 'button', textContent: 'CLOSE', onclick: () => box.close() });

newButton.onclick = async () => {
  const name = make('input', { placeholder: 'Group name', maxLength: 40 });
  const rows = (await friends()).map(f => person('@' + f.username, make('input', { type: 'checkbox', value: f.userId })));
  box.replaceChildren(make('h3', { textContent: '+ NEW GROUP' }), name,
    ...(rows.length ? rows : [make('p', { textContent: 'Start a chat with someone first.' })]),
    action('CREATE', () => authed('/groups', { method: 'POST', body: JSON.stringify({ name: name.value,
      memberIds: [...box.querySelectorAll(':checked')].map(i => Number(i.value)) }) })), close());
  box.showModal();
};
infoButton.onclick = async () => {
  const group = openGroup, owner = group.ownerId === me.id, path = '/groups/' + group.id + '/members';
  const inGroup = await authed(path);
  const rows = inGroup.map(u => person('@' + u.username + (u.id === group.ownerId ? ' (owner)' : ''),
    owner && u.id !== me.id ? action('REMOVE', () => authed(path + '/' + u.id, { method: 'DELETE' })) : ''));
  const others = owner ? (await friends()).filter(f => !inGroup.some(u => u.id === f.userId)) : [];
  box.replaceChildren(make('h3', { textContent: group.username }), ...rows,
    ...others.map(f => person('@' + f.username, action('ADD', () => authed(path + '/' + f.userId, { method: 'POST' })))),
    action('LEAVE GROUP', () => authed(path + '/' + me.id, { method: 'DELETE' })), close());
  box.showModal();
};
