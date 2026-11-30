# Jamaah-Absensi

Aplikasi pencatatan absensi jamaah shalat 5 waktu dengan penyimpanan realtime Firebase Firestore.

## Download APK
Siapa pun bisa langsung mengunduh APK terbaru tanpa perlu login:

[Download APK Terbaru](https://github.com/khafidzamrdn/Jamaah-Absensi/releases/latest/download/app-release.apk)

## Fitur
- Manajemen Data Jamaah (Tambah, Hapus, Lihat).
- Pencatatan Absensi 5 Waktu Shalat (Mengikuti, Ijin, Tidak Mengikuti, Telat).
- Tiga metode absensi: manual, scan QR code, dan **tap kartu RFID/NFC 13,56 MHz**.
- Pendaftaran UID kartu NFC per jamaah lewat menu **Jamaah → Edit → Daftarkan Kartu Baru**.
- Pencegahan Absensi Ganda.
- **Absen offline + sinkron otomatis** — tap tetap tersimpan di HP saat internet mati, lalu dikirim ke Firestore saat koneksi kembali.
- Dashboard Statistik Harian.
- Pengaturan (Reset Data).

## Teknologi
- Kotlin
- Jetpack Compose
- Firebase Firestore (Database realtime)
- NFC (ISO14443A/B, Mifare, Felica, ISO15693)
- GitHub Actions (CI/CD)

## Cara Build APK via GitHub (Lewat HP)
1. Buka repositori ini di browser HP Anda.
2. Klik tab **Actions**.
3. Pilih workflow **Build Android APK** di sebelah kiri.
4. Klik tombol **Run workflow** -> Pilih branch `main` -> Klik **Run workflow**.
5. Tunggu sekitar 2-3 menit hingga proses build selesai (muncul centang hijau).
6. Klik pada hasil build tersebut, gulir ke bawah ke bagian **Artifacts**.
7. Klik file `app-release.apk` untuk mendownloadnya.
8. Buka file `.zip` yang terdownload, ekstrak, lalu install APK di HP Android Anda.

## Update Tanpa Uninstall
APK release ditandatangani dengan keystore tetap (`app/keystore/release.keystore`), sehingga versi baru bisa langsung **ditimpa** di atas versi lama tanpa uninstall.

Catatan: karena APK lama mungkin ditandatangani dengan debug key acak dari CI, lakukan **uninstall satu kali** saat pertama kali beralih ke `app-release.apk`. Setelah itu semua update berikutnya cukup install langsung tanpa uninstall.
