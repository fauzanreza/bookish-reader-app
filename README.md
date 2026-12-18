# Bookish Reader (Android APK · 100% Offline)

Aplikasi pembaca PDF 3D dengan efek balik halaman, ketebalan & warna pinggiran buku otomatis mengikuti sampul, dan tema meja yang bisa diganti—berjalan **100% offline** dan membuka file PDF langsung dari File Manager Android.

## Cara Mendapatkan File `.apk` (Tanpa Install Android Studio)

1. Buat repository baru di **GitHub** (boleh Public atau Private).
2. Upload / push seluruh isi folder `bookish-reader-app` ini ke repository tersebut (pastikan folder `.github/workflows/build-apk.yml` ikut ter-upload).
3. Buka tab **Actions** di repository GitHub kamu → pilih workflow **Build Bookish Reader APK** → tunggu ±2–3 menit sampai centang hijau → download **Bookish-Reader-APK** di bagian **Artifacts**, ekstrak, lalu install `Bookish-Reader.apk` di HP Android kamu!

## Cara Build Lokal (Jika Punya Android Studio / JDK 17)

```bash
npm install
npx cap sync android
cd android
./gradlew assembleDebug
```
File APK hasil build ada di: `android/app/build/outputs/apk/debug/app-debug.apk`.
