# UPIN ExamBro — Aplikasi Android Ujian Aman

Project Android (Kotlin) khusus untuk **UPIN CBT SMK Banjar Asri** yang mengarah ke `https://upin.smkba.sch.id`.

## Fitur Pengamanan Native
- **`FLAG_SECURE`**: Memblokir screenshot, screen recording, dan pratinjau kartu Recent Apps.
- **`startLockTask()`**: Mengaktifkan mode sematkan layar otomatis (*Screen Pinning / Kiosk*) saat aplikasi dibuka untuk memblokir *Floating Window* (seperti ChatGPT/WA), *Smart Sidebar*, dan *Recent Apps*.
- **`android:resizeableActivity="false"`**: Mencegah aplikasi dibuka dalam mode *Split-Screen*.
- **Whitelist Domain**: Hanya mengizinkan `upin.smkba.sch.id` dan IP LAN lokal (`192.168.x.x` / `10.x.x.x`), serta memblokir akses ke situs eksternal.
- **Custom User-Agent**: Menyertakan `UPINExamBro/1.0` untuk identifikasi di server.

---

## Cara Mengompilasi Menjadi File `.apk`

### Opsi A: Menggunakan Android Studio (Laptop Windows / Mac)
1. Salin folder `/home/kami/upin-exambro` ke laptop Anda.
2. Buka **Android Studio** → **Open** → pilih folder `upin-exambro`.
3. Tunggu proses *Gradle Sync* selesai.
4. Klik menu **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. File `.apk` tersedia di `app/build/outputs/apk/debug/app-debug.apk` (atau gunakan **Generate Signed Bundle / APK** untuk versi release).

### Opsi B: Menggunakan GitHub Actions (Tanpa Install Android Studio)
1. Buat repository baru di GitHub (boleh *Private*).
2. Push seluruh isi folder `upin-exambro` ke branch `main`.
3. Buka tab **Actions** di GitHub → tunggu workflow **Build UPIN ExamBro APK** selesai (±2 menit).
4. Unduh artifact **UPIN-ExamBro-APK** untuk mendapatkan file `.apk` siap share ke siswa.
