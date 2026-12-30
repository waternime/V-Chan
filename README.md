<div align="center">
<img src="V-Chan-Chrome/icon128.png" width="80" alt="Ikon V-Chan">

# V-Chan

Google Search dan Images lewat Tor, langsung dari Chrome yang kamu pakai sehari-hari.

**Gratis · Tanpa langganan · Android 10+ dan Windows x64**

[Unduh untuk Android](https://github.com/waternime/V-Chan/releases/download/v0.3.2/V-Chan-0.3.2.apk) · [Unduh untuk Windows](https://github.com/waternime/V-Chan/releases/download/v0.3.2/V-Chan-Windows-x64.zip) · [Semua rilis](https://github.com/waternime/V-Chan/releases)
</div>

| Tampilan Android 0.3.1 | Tampilan Chrome 0.2.2 |
| :---: | :---: |
| <img src="docs/android.jpg" width="210" alt="Tombol ON di aplikasi Android"> | <img src="docs/chrome.png" width="295" alt="Panel V-Chan di toolbar Chrome"> |

### Hasil uji di Android

<img src="docs/safesearch.png" width="558" alt="Tab Gambar di Google dengan tanda centang pada SafeSearch Nonaktif">

Pada pengujian di REDMAGIC 8S Pro, Google Images menampilkan **SafeSearch Nonaktif**. Potongan layar ini menunjukkan pengaturan pada saat uji. Hasil bisa berbeda menurut akun, jaringan, atau lokasi koneksi Tor.

## Android 0.3.2

**Pembaruan dari 0.3.1** — matikan V-Chan, lalu instal APK 0.3.2 di atas versi lama. Tidak perlu menghapus aplikasi. Versi ini mencoba alamat IP lain saat koneksi gagal dan menghitung waktu diam dari kedua arah koneksi agar unduhan yang masih berjalan tidak dianggap menganggur.

1. Unduh APK dari tautan di atas. Jika diminta, izinkan instalasi dari sumber ini untuk memasang APK. Izin itu bisa dicabut lagi setelah instalasi.
2. Buka V-Chan, ketuk **OFF**, lalu setujui permintaan VPN Android. Ini menggantikan VPN yang sedang dipakai.
3. Tunggu sampai tombol berubah menjadi **ON**. Ketuk **Buka Chrome** atau buka Chrome seperti biasa.
4. Selesai mencari? Ketuk **ON** untuk memutus koneksi. Kamu juga bisa memilih **Matikan** dari notifikasi bila tersedia.

Tor sudah disertakan. Tidak perlu root, PC, atau debugging USB. Aplikasi ditujukan untuk Chrome stabil (com.android.chrome). Versi 0.3.1 sudah diuji di REDMAGIC 8S Pro dengan Android 15. Untuk 0.3.2, relay Java diuji di PC dengan Chrome biasa dan Incognito. Pengujian langsung APK 0.3.2 di HP masih diperlukan, khususnya untuk situs yang sebelumnya mengalami timeout.

## Windows x64 · ekstensi 0.2.5

1. Unduh **V-Chan-Windows-x64.zip** dari Releases dan ekstrak seluruh isinya. Paket Source code tidak menyertakan Tor.
2. Jalankan **Start-Selective.cmd** sekali per sesi Windows. Tunggu sampai Tor siap. Tidak ada layanan yang dipasang saat Windows masuk.
3. Buka chrome://extensions di Chrome, aktifkan **Developer mode**, pilih **Load unpacked**, lalu pilih folder **V-Chan-Chrome**.
4. Sematkan ikon V-Chan di toolbar dan klik **Aktifkan**. Untuk menggunakan tombol di jendela samaran, izinkan ekstensi di menu Detail.
5. **Nonaktifkan** melepas aturan proxy di Chrome. Jalankan **Stop-Selective.cmd** setelah itu jika ingin menghentikan Tor sekaligus pemantaunya.

**Pembaruan dari versi lama** — klik Nonaktifkan lalu jalankan Stop-Selective.cmd lama. Ekstrak seluruh ZIP baru ke folder terpisah. Jalankan Start-Selective.cmd baru. Di chrome://extensions, hapus ekstensi versi lama dan muat folder V-Chan-Chrome baru. Jangan menjalankan dua salinan sekaligus.

| Ikon toolbar | Arti dan tindakan |
| --- | --- |
| ON | Proxy SOCKS di PC merespons. Ini tidak menjamin Google dapat dijangkau. |
| ... | Tor sedang dimulai ulang. Tunggu ON, lalu muat ulang tab yang gagal. |
| ! | Terjadi kegagalan proxy atau pemantau tidak terdeteksi. Buka popup untuk mengecek lagi. Jika perlu, jalankan Start-Selective.cmd. |

Pemantau memeriksa port SOCKS lokal 19050 sekitar setiap 2,5 detik. Jika proses Tor keluar atau port tidak merespons empat kali berturut-turut, pemantau mencoba memulai ulang Tor. Status dikirim ke ekstensi lewat 127.0.0.1:19051. Chrome memeriksa status sekitar setiap 30 detik saat aktif dan lebih sering ketika popup dibuka. Pemeriksaan ini tidak mengirim pencarian ke Google.

Jika ERR_PROXY_CONNECTION_FAILED tetap muncul, klik **Nonaktifkan** untuk kembali ke koneksi biasa. V-Chan tidak otomatis memindahkan pencarian ke koneksi langsung saat Tor terputus.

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

Untuk Windows, ekstrak [Tor Expert Bundle Windows x64 16.0.4](https://dist.torproject.org/torbrowser/16.0.4/tor-expert-bundle-windows-x86_64-16.0.4.tar.gz) ke TrialTor agar tor/tor.exe dan data/geoip tersedia di sebelah trial.conf. Pertahankan trial.conf dan Guard.cs dari repo. Start-Selective.cmd menggunakan compiler .NET Framework 64-bit untuk membuat VChanGuard.exe jika belum tersedia.

Uji relay tanpa HP dari folder repo dengan JDK 17 di PATH.

~~~powershell
javac -d AndroidTools/tests Android/Relay.java tests/RelayTest.java tests/IdleTransferTest.java
java -cp AndroidTools/tests id.vchan.search.RelayTest
# Uji transfer satu arah selama sekitar 195 detik
java -cp AndroidTools/tests id.vchan.search.IdleTransferTest
~~~

## Lisensi

Kode asli V-Chan memakai [MIT](LICENSE). Kamu boleh memakai, memodifikasi, dan membagikannya dengan menyertakan pemberitahuan lisensi. Lihat [komponen pihak ketiga](NOTICE.md) untuk lisensi masing-masing.
