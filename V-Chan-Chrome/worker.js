chrome.runtime.onMessage.addListener((request,sender,respond)=>{
  if(request!=='vchan-active' || !sender.tab) return;
  chrome.proxy.settings.get({incognito:sender.tab.incognito}).then(state=>{
    respond(state.levelOfControl==='controlled_by_this_extension');
  }).catch(()=>respond(false));
  return true;
});


async function health(){
  try{
    const res=await fetch("http://127.0.0.1:19051/status",{
      credentials:"omit",cache:"no-store",redirect:"error",signal:AbortSignal.timeout(2000)
    });
    const data=await res.text();
    if(data==="vchan:ready")return "ready";
    if(data==="vchan:starting")return "starting";
  }catch{}
  return "missing";
}
async function indicator(text,color,title){
  await chrome.action.setBadgeBackgroundColor({color});
  await chrome.action.setBadgeText({text});
  await chrome.action.setTitle({title:"V-Chan · "+title});
}
async function refresh(){
  const state=await chrome.proxy.settings.get({incognito:false});
  if(state.levelOfControl!=="controlled_by_this_extension"){
    await indicator("","#555566","OFF");
    return "off";
  }
  const value=await health();
  if(value==="ready")await indicator("ON","#087568","Proxy lokal siap");
  else if(value==="starting")await indicator("...","#a35800","Memulihkan Tor");
  else await indicator("!","#ba2842","Jalankan Start-Selective.cmd");
  return value;
}
chrome.runtime.onMessage.addListener((msg,sender,respond)=>{
  if(msg!=="status")return;
  refresh().then(respond).catch(()=>respond("missing"));
  return true;
});
chrome.proxy.onProxyError.addListener(async event=>{
  if(!event.fatal && !event.error.includes("PROXY_CONNECTION_FAILED"))return;
  const state=await chrome.proxy.settings.get({incognito:false});
  if(state.levelOfControl==="controlled_by_this_extension")
    await indicator("!","#ba2842","Koneksi proxy gagal. Periksa V-Chan.");
});
chrome.proxy.settings.onChange.addListener(()=>refresh());
chrome.alarms.onAlarm.addListener(a=>{if(a.name==="health")refresh();});
async function init(){
  if(!await chrome.alarms.get("health"))await chrome.alarms.create("health",{periodInMinutes:0.5});
  await refresh();
}
chrome.runtime.onStartup.addListener(init);
chrome.runtime.onInstalled.addListener(init);
init();
