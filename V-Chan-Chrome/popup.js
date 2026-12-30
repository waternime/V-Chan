const settings = chrome.proxy.settings;
const button = document.querySelector("button");
const statusText = document.querySelector("#status");
const privateText = document.querySelector("#private");
const owns = state => state.levelOfControl === "controlled_by_this_extension";

// Tor answers a plain HTTP request on its SOCKS listener with a distinctive 501.
// This only checks the local process, never a search or a remote site.
async function torListening() {
  try {
    const response = await fetch("http://127.0.0.1:19050/", {
      cache:"no-store", credentials:"omit", redirect:"error",
      signal:AbortSignal.timeout(1800)
    });
    return response.status === 501 && /This is a SOCKS proxy/i.test(await response.text());
  } catch { return false; }
}

async function update(toggle = false) {
  button.disabled = true;
  try {
    const state = await settings.get({incognito:false});
    const active = owns(state);
    const blocked = !active && (state.levelOfControl !== "controllable_by_this_extension" ||
      !["system","direct"].includes(state.value.mode));
    const ready = !blocked && !(toggle && active) && await torListening();
    if (toggle && !blocked && (active || ready)) {
      if (active) {
        await settings.clear({scope:"regular"});
      } else {
        const response = await fetch(chrome.runtime.getURL("google.pac"));
        if (!response.ok) throw Error("google.pac tidak tersedia");
        const data = await response.text();
        await settings.set({scope:"regular",value:{mode:"pac_script",pacScript:{data,mandatory:true}}});
      }
      return update();
    }
    document.body.classList.toggle("on",active && ready);
    document.querySelector("output").textContent = active ? (ready ? "ON" : "ERROR") : "OFF";
    button.textContent = blocked ? "Proxy lain aktif" : active ? "Nonaktifkan" : ready ? "Aktifkan" : "Cek lagi";
    statusText.textContent = blocked ? "Periksa kebijakan Chrome atau ekstensi proxy lain." :
      !ready ? (active ? "Tor tidak terdeteksi. Nonaktifkan untuk koneksi biasa, atau jalankan Start-Selective.cmd lalu muat ulang Google." : "Jalankan Start-Selective.cmd, tunggu Tor siap, lalu klik Cek lagi.") :
      active ? "Proxy lokal merespons. Koneksi ke Google belum diuji." :
      "Proxy lokal terdeteksi. Klik Aktifkan untuk memakai Tor.";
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
update();
