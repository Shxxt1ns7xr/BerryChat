const stickers = [["Retro","ready"],["Retro","retro-cool"],["Retro","music-time"],["Retro","retro-hello"],["Retro","retro-sorry"],["Retro","retro-flower"],["Retro","retro-smile"],["Retro","bike"],["Retro","chillin"],["Retro","retro-sweet"],["Retro","retro-besties"],["Retro","flowers"],["Retro","mix-tape"],["Retro","cassette"],["Retro","retro-sleep"],["Retro","sparkle"],["Retro","tv"],["Retro","rotary-phone"],["Retro","floppy"],["Retro","cherries"],["Golden","slowly"],["Golden","grandma-hi"],["Golden","tea-time"],["Golden","back-in-my-day"],["Golden","grandma-love"],["Golden","glasses-lost"],["Golden","grandpa-laugh"],["Golden","eh"],["Golden","my-back"],["Golden","golden-years"],["Golden","take-care"],["Golden","fighting"],["Golden","napping"],["Golden","grandma-call"],["Golden","doily"],["Golden","spectacles"],["Golden","candy"],["Golden","teapot"],["Party","thanks"],["Party","jamming"],["Party","boba"],["Party","high-five"],["Party","so-tired"],["Party","confused-huh"],["Party","surprise"],["Party","yay"],["Party","for-me"],["Party","brb"],["Party","party-go"],["Party","party-sweet"],["Party","magic-bunny"],["Party","pancakes"],["Party","omg-bubble"],["Party","thank-you-smile"],["Party","star"],["Party","miss-you"],["New","you-got-this"],["New","so-good"],["New","hello-wave"],["New","yummy"],["New","wow"],["New","paw"],["New","question"],["New","lets-go"],["New","my-bad"],["New","good-night"],["New","so-sad"],["New","teamwork"],["New","haha"],["New","good-morning"],["New","thank-you-heart"],["New","peek"],["New","love-mail"],["Bunny","ok"],["Bunny","letter"],["Bunny","sleepy"],["Bunny","cafe-time"],["Bunny","bye"],["Bunny","heart"],["Bunny","love-hug"],["Bunny","call-me"],["Bunny","cafe"],["Berry","heart-girl"],["Berry","yum"],["Berry","love-you"],["Berry","crying"],["Berry","hi-there"],["Berry","best-friends"],["Renji","sleeping"],["Renji","confused"],["Renji","ok-thumbs"],["Renji","sorry"],["Renji","photo-together"],["Sweets","smile-flower"],["Sweets","coffee"],["Sweets","cake"],["Sweets","phone"],["Sweets","daisy"],["Sweets","tea"],["Sweets","healing-heart"],["Sweets","berry-love"],["Sweets","kaomoji"],["Renji","thank-you"],["Berry","love"],["Berry","lol"],["Renji","on-my-way"],["Berry","hello"],["Renji","omg"],["Renji","wait"],["Renji","call"],["Renji","cheers"],["Berry","hi-there-wave"],["Renji","omw"],["Bunny","hello-bunny"],["Berry","yum-cookie"],["Berry","sob"],["Berry","no"],["Renji","ok-sure"],["Renji","cafe-cup"],["Berry","huh"],["Berry","lol-squint"],["Bunny","zzz"],["Berry","yeah"],["Berry","running"],["Sweets","white-flower"],["Sweets","yellow-flower"]];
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
