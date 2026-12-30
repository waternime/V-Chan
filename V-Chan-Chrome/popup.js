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
    if (toggle && !blocked) {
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
    document.body.classList.toggle("on",active);
    document.querySelector("output").textContent = active ? "ON" : "OFF";
    button.textContent = blocked ? "Proxy lain aktif" : active ? "Nonaktifkan" : "Aktifkan";
    statusText.textContent = blocked ? "Periksa kebijakan Chrome atau ekstensi proxy lain." :
      active ? "Aturan aktif. Koneksi Tor dan status SafeSearch belum diuji. Matikan di sini sebelum menghentikan Tor." :
      "Jalankan Start-Selective.cmd sekali setelah menyalakan PC. Lalu aktifkan di sini.";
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
button.onclick = () => update(button.textContent !== "Periksa lagi");
update();
