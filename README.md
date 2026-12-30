<div align="center">
<img src="V-Chan-Chrome/icon128.png" width="80" alt="Ikon V-Chan">

# V-Chan

Google Search dan Images lewat Tor, langsung dari Chrome yang kamu pakai sehari-hari.

**Gratis · Tanpa langganan · Android 10+ dan Windows x64**

[Unduh untuk Android](https://github.com/waternime/V-Chan/releases/download/v0.3.1/V-Chan-0.3.1.apk) · [Unduh untuk Windows](https://github.com/waternime/V-Chan/releases/download/chrome-v0.2.3/V-Chan-Windows-x64.zip) · [Semua rilis](https://github.com/waternime/V-Chan/releases)
</div>

| Android 0.3.1 | Ekstensi Chrome 0.2.2 |
| :---: | :---: |
| <img src="docs/android.jpg" width="210" alt="Tombol ON di aplikasi Android"> | <img src="docs/chrome.png" width="295" alt="Panel V-Chan di toolbar Chrome"> |

### Hasil uji di Android

<img src="docs/safesearch.png" width="558" alt="Tab Gambar di Google dengan tanda centang pada SafeSearch Nonaktif">

Pada pengujian di REDMAGIC 8S Pro, Google Images menampilkan **SafeSearch Nonaktif**. Potongan layar ini menunjukkan pengaturan pada saat uji. Hasil bisa berbeda menurut akun, jaringan, atau lokasi koneksi Tor.

## Android

1. Unduh APK dari tautan di atas. Jika diminta, izinkan instalasi dari sumber ini untuk memasang APK. Izin itu bisa dicabut lagi setelah instalasi.
2. Buka V-Chan, ketuk **OFF**, lalu setujui permintaan VPN Android. Ini menggantikan VPN yang sedang dipakai.
3. Tunggu sampai tombol berubah menjadi **ON**. Ketuk **Buka Chrome** atau buka Chrome seperti biasa.
4. Selesai mencari? Ketuk **ON** untuk memutus koneksi. Kamu juga bisa memilih **Matikan** dari notifikasi bila tersedia.

Tor sudah disertakan. Tidak perlu root, PC, atau debugging USB. Aplikasi ditujukan untuk Chrome stabil (com.android.chrome). Tombol ON dan OFF sudah diuji di REDMAGIC 8S Pro dengan Android 15.

## Windows x64 · ekstensi 0.2.3

Jika muncul **ERR_PROXY_CONNECTION_FAILED**, jalankan ulang **Start-Selective.cmd**, tunggu sampai siap, lalu muat ulang Google. Buka ulang popup untuk mengecek port lokal. Jika perlu koneksi biasa, klik **Nonaktifkan**. V-Chan tidak otomatis mengirim pencarian secara langsung saat Tor berhenti.

Untuk memperbarui ekstensi, matikan aturan lama, salin isi folder V-Chan-Chrome yang baru ke folder ekstensi sebelumnya, lalu klik **Reload** di chrome://extensions. Izinkan akses 127.0.0.1 untuk pemeriksaan lokal.

1. Unduh **V-Chan-Windows-x64.zip** dari Releases dan ekstrak seluruh isinya. Arsip otomatis Source code tidak menyertakan program Tor.
2. Jalankan **Start-Selective.cmd** dan tunggu Tor siap.
3. Di Chrome, buka `chrome://extensions`, aktifkan **Developer mode**, pilih **Load unpacked**, lalu pilih folder **V-Chan-Chrome** hasil ekstraksi.
4. Sematkan ikon V-Chan di toolbar dan klik **Aktifkan**. Untuk menggunakan tombol di jendela samaran, izinkan ekstensi di menu Detail.
5. Setelah selesai, klik **Nonaktifkan** sebelum menjalankan **Stop-Selective.cmd**. Jalankan Start lagi setelah PC dimulai ulang.

## Apa yang lewat Tor?

Aturan mencakup koneksi HTTPS ke tiga host berikut, termasuk halaman lain yang memakai host yang sama.

- google.com
- www.google.com
- images.google.com

Di Windows, situs lain terhubung langsung dan dapat melewati proxy sistem. Hindari penggunaan jika jaringanmu mewajibkan proxy. Ekstensi dapat membaca dan mengubah tautan di halaman Google untuk membuka alamat tujuan langsung ketika tersedia.

Di Android, V-Chan memasang proxy lokal untuk Chrome melalui VpnService. Koneksi lain yang memakai proxy diteruskan langsung dari HP. Proxy lokal hanya mendukung port 80, 443, 8080, dan 8443. Sebagian situs atau koneksi lokal bisa gagal. Matikan V-Chan bila terjadi masalah.

## Hal yang perlu diketahui

- Tor dapat memperlambat pencarian, mengubah bahasa hasil, atau memicu CAPTCHA. Pengaturan [SafeSearch](https://www.google.com/safesearch?hl=id) bergantung pada Google, akun, dan jaringan. Hasil dapat berbeda.
- V-Chan tidak memberikan anonimitas penuh. Akun, lokasi perangkat, dan cookie masih dapat mengidentifikasi pengguna. Situs tujuan bisa melihat IP asli. Proxy lokal dapat diakses aplikasi lain di perangkat yang sama.
- Jika Chrome kehilangan koneksi setelah Tor berhenti, matikan aturan atau layanan V-Chan. Periksa apakah ada VPN atau ekstensi proxy lain yang aktif.
- Ini rilis awal yang belum diaudit. Jangan gunakan untuk kebutuhan anonimitas berisiko tinggi.

## Membangun dari sumber

Di Windows x64 dengan JDK 17, PowerShell, dan tar.exe, arahkan JAVA_HOME ke JDK. Tinjau dan setujui [ketentuan Android SDK](https://developer.android.com/studio#terms) sebelum mengunduh alat Android. Jalankan dari folder repo.

~~~powershell
.\Android\prepare.ps1
.\Android\build.ps1
~~~

Skrip memeriksa SHA-256 unduhan dan membuat V-Chan.apk dengan kunci lokal baru. Simpan folder AndroidTools/work secara privat. APK dengan tanda tangan berbeda tidak bisa dipasang sebagai pembaruan langsung.

Untuk Windows, ekstrak [Tor Expert Bundle Windows x64 16.0.4](https://dist.torproject.org/torbrowser/16.0.4/tor-expert-bundle-windows-x86_64-16.0.4.tar.gz) ke TrialTor agar tor/tor.exe dan data/geoip tersedia di sebelah trial.conf. Pertahankan trial.conf dari repo.

## Lisensi

Kode asli V-Chan memakai [MIT](LICENSE). Kamu boleh memakai, memodifikasi, dan membagikannya dengan menyertakan pemberitahuan lisensi. Lihat [komponen pihak ketiga](NOTICE.md) untuk lisensi masing-masing.
