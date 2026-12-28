const stickers = [["Bunny","ok"],["Bunny","letter"],["Bunny","sleepy"],["Bunny","cafe-time"],["Bunny","bye"],["Bunny","heart"],["Bunny","love-hug"],["Bunny","call-me"],["Bunny","cafe"],["Berry","heart-girl"],["Berry","yum"],["Berry","love-you"],["Berry","crying"],["Berry","hi-there"],["Berry","best-friends"],["Renji","sleeping"],["Renji","confused"],["Renji","ok-thumbs"],["Renji","sorry"],["Renji","photo-together"],["Sweets","smile-flower"],["Sweets","coffee"],["Sweets","cake"],["Sweets","phone"],["Sweets","daisy"],["Sweets","tea"],["Sweets","healing-heart"],["Sweets","berry-love"],["Sweets","kaomoji"],["Renji","thank-you"],["Berry","hi"],["Berry","love"],["Berry","lol"],["Renji","on-my-way"],["Berry","hello"],["Renji","omg"],["Renji","wait"],["Renji","call"],["Renji","cheers"],["Berry","hi-there-wave"],["Renji","omw"],["Bunny","hello-bunny"],["Berry","yum-cookie"],["Berry","sob"],["Berry","no"],["Renji","ok-sure"],["Renji","cafe-cup"],["Berry","huh"],["Berry","lol-squint"],["Bunny","zzz"],["Renji","ok"],["Berry","yeah"],["Berry","running"],["Sweets","happy-flower"],["Sweets","white-flower"],["Sweets","yellow-flower"]];
let pack = 'All';
function showStickers() {
  const q = $('stickerSearch').value.trim().toLowerCase();
  $('stickers').replaceChildren(...stickers
    .filter(([group, name]) => (pack === 'All' || group === pack) && name.replaceAll('-', ' ').includes(q))
    .map(([, name]) => {
      const button = Object.assign(document.createElement('button'), { type: 'button', title: name.replaceAll('-', ' '), onclick: () => sendSticker(name) });
      button.append(Object.assign(document.createElement('img'), { src: 'img/stickers/' + name + '.png', alt: name, loading: 'lazy' }));
      return button;
    }));
}
async function sendSticker(name) {
  if (!current) { $('stickerNote').textContent = 'Open a chat first, then pick a sticker.'; return; }
  try {
    const image = await (await fetch('img/stickers/' + name + '.png')).blob();
    await upload(new File([image], 'sticker.png', { type: 'image/png' }));
    view('chat');
  } catch (err) { $('stickerNote').textContent = err.message; }
}
['All', ...new Set(stickers.map(s => s[0]))].forEach(group => {
  const tab = Object.assign(document.createElement('button'), { type: 'button', textContent: group, className: group === 'All' ? 'on' : '' });
  tab.onclick = () => {
    pack = group;
    [...$('packs').children].forEach(b => { b.className = b === tab ? 'on' : ''; });
    showStickers();
  };
  $('packs').append(tab);
});
$('stickerSearch').oninput = showStickers;
$('openStickers').onclick = () => {
  $('stickerNote').textContent = current ? 'Click a sticker to send it.' : 'Open a chat first, then pick a sticker.';
  view('stickers');
  showStickers();
};
$('closeStickers').onclick = () => view('chat');
$('choosePic').onclick = () => $('changeAvatar').click();
