(() => {
  const google = host => /^(www\.|images\.)?google\.com$/.test(host);
  if (!google(location.hostname)) return;
  function prepare(event) {
    const link = event.target.closest?.('a[href]');
    if (!link || link.hasAttribute('download')) return;
    let target;
    try {
      target = new URL(link.href);
      if (google(target.hostname)) {
        if (target.pathname !== '/url') return;
        const raw = target.searchParams.get('url') || target.searchParams.get('q');
        if (!raw || !/^https?:\/\//i.test(raw)) return;
        target = new URL(raw);
      }
    } catch { return; }
    if (!/^https?:$/.test(target.protocol) || google(target.hostname) ||
        target.username || target.password) return;
    link.href = target.href;
    link.removeAttribute('ping');
    link.removeAttribute('attributionsrc');
    link.relList.add('noopener','noreferrer');
    // Keep native link actions, including Ctrl+click and the context menu.
    event.stopImmediatePropagation();
  }
  function start() {
    if (!['/', '/search', '/webhp', '/imghp', '/safesearch'].includes(location.pathname)) return;
    for (const type of ['pointerdown','mousedown','click','auxclick','contextmenu']) {
      window.addEventListener(type,prepare,true);
    }
    function language() {
      const url = new URL(location.href);
      if (url.searchParams.has('hl') || !/^de(-|$)/i.test(document.documentElement.lang)) return;
      url.searchParams.set('hl','id');
      location.replace(url.href);
    }
    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded',language,{once:true});
    else language();
  }
  if (typeof chrome !== 'undefined' && chrome.runtime?.id) {
    chrome.runtime.sendMessage('vchan-active').then(enabled => {if(enabled) start();}).catch(()=>{});
  } else start();
})();
