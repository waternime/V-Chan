chrome.runtime.onMessage.addListener((request,sender,respond)=>{
  if(request!=='vchan-active' || !sender.tab) return;
  chrome.proxy.settings.get({incognito:sender.tab.incognito}).then(state=>{
    respond(state.levelOfControl==='controlled_by_this_extension');
  }).catch(()=>respond(false));
  return true;
});
