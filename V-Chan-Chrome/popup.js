const settings = chrome.proxy.settings;
const button = document.querySelector("button");
const statusText = document.querySelector("#status");
const privateText = document.querySelector("#private");
const owns = state => state.levelOfControl === "controlled_by_this_extension";

async function update(toggle = false) {
  button.disabled = true;
  try {
    const state = await settings.get({incognito:false});
    const active = owns(state);
    const blocked = !active && (state.levelOfControl !== "controllable_by_this_extension" ||
      !["system","direct"].includes(state.value.mode));
    const health = toggle ? "" : await chrome.runtime.sendMessage("status");
    const failed = active && health !== "ready";
    if (toggle && !blocked) {
      if (active) {
        await settings.clear({scope:"regular"});
      } else {
        const response = await fetch(chrome.runtime.getURL("google.pac"));
        if (!response.ok) throw Error("google.pac tidak tersedia");
        const data = await response.text();
        await settings.set({scope:"regular",value:{mode:"pac_script",pacScript:{data,mandatory:true}}});
      }
      await chrome.action.setBadgeText({text:""});
      return update();
    }
    document.body.classList.toggle("on",active && !failed);
    document.querySelector("output").textContent = active ? (failed ? (health === "starting" ? "..." : "ERROR") : "ON") : "OFF";
    button.textContent = blocked ? "Proxy lain aktif" : active ? "Nonaktifkan" : "Aktifkan";
    statusText.textContent = blocked ? "Periksa kebijakan Chrome atau ekstensi proxy lain." :
      health === "starting" ? "Tor sedang dipulihkan. Tunggu ON lalu muat ulang tab yang gagal." :
      failed ? "Pemantau tidak terdeteksi. Jalankan Start-Selective.cmd. Tidak perlu mengubah sakelar Chrome." :
      active ? "Proxy lokal siap. Jika tab sebelumnya gagal, muat ulang. Koneksi ke Google belum diuji." :
      "Jalankan Start-Selective.cmd sekali per sesi Windows. OFF hanya melepas aturan Chrome.";
    button.disabled = blocked;
    const allowed = await chrome.extension.isAllowedIncognitoAccess();
    privateText.textContent = allowed ? "Akses penyamaran diizinkan." :
      "Untuk memakai tombol di Incognito, buka Detail ekstensi → Izinkan dalam mode samaran.";
    if (allowed && active) {
      const inc = await settings.get({incognito:true});
      privateText.textContent = owns(inc) && inc.value.pacScript?.data === state.value.pacScript?.data ?
        "Incognito memakai aturan yang sama." : "Aturan Incognito berbeda. Periksa ekstensi proxy lain.";
    }
  } catch (error) {
    statusText.textContent = error.message;
    button.textContent = "Periksa lagi";
    button.disabled = false;
  }
}
button.onclick = () => update(["Aktifkan","Nonaktifkan"].includes(button.textContent));
setInterval(()=>{if(!button.disabled && document.querySelector("output").textContent!=="OFF")update();},4000);
update();
