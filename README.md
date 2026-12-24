# GALAPUNG KANGKUNG — Android starter project

Project Android native menggunakan Kotlin + Jetpack Compose dan SQLite lokal.

## Fitur yang sudah dibuat
- Pilihan masuk Admin atau Pengelola (prototipe; belum memakai autentikasi/kata sandi).
- Input peserta: nama wajib; sesi pertama; nomor lapak, tiket, dan pembayaran boleh kosong.
- Daftar peserta hari ini.
- Riwayat bulanan dengan filter `YYYY-MM`.
- Rekap peserta, status pembayaran, dan estimasi pemasukan dari tiket yang terisi serta berstatus Lunas.
- Data disimpan lokal di perangkat dan tidak dihapus saat berganti bulan.

## Cara membuka dan membuat APK
1. Ekstrak ZIP.
2. Buka folder `GalapungKangkungAndroid` melalui Android Studio.
3. Tunggu Gradle Sync selesai.
4. Pilih Build > Build Bundle(s) / APK(s) > Build APK(s).
5. APK debug biasanya berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan penting sebelum dipakai operasional
Ini adalah versi awal yang bisa dikembangkan, bukan APK yang sudah dibangun atau diuji pada perangkat. Penyimpanan saat ini hanya lokal pada satu HP; belum sinkron antar-HP. Login Admin/Pengelola masih pemilih peran tanpa kata sandi. Perlu pengamanan akun, backup/ekspor data, sinkronisasi online, dan pengujian sebelum digunakan untuk transaksi nyata.


## Membuat APK hanya dengan HP Android (melalui GitHub Actions)
Proyek ini sudah disertai alur build cloud. Kamu tidak perlu memasang Android Studio di HP.

1. Masuk atau buat akun GitHub melalui browser HP di https://github.com.
2. Buat repository baru, misalnya `galapung-kangkung-android`.
3. Ekstrak ZIP proyek, lalu unggah seluruh isi folder proyek ke repository (termasuk folder `.github/workflows`).
4. Buka tab **Actions**, pilih workflow **Build APK**, lalu tekan **Run workflow**.
5. Tunggu sampai proses selesai dengan status hijau.
6. Buka hasil run tersebut, cari bagian **Artifacts**, lalu unduh `galapung-kangkung-debug-apk`.
7. Ekstrak hasil unduhan dan pasang `app-debug.apk` di HP. Android mungkin meminta izin memasang aplikasi dari sumber tersebut.

Jika build gagal, kirim tangkapan layar atau teks error-nya agar bisa diperbaiki.

Catatan: workflow ini menyiapkan kompilasi APK debug melalui GitHub Actions. APK belum dibuat sampai workflow dijalankan di repository GitHub. Versi ini tetap prototipe: pemilihan Admin/Pengelola belum dilindungi kata sandi dan data masih tersimpan hanya di satu perangkat.
