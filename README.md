# PakKom Browser — prototype 1.0.0

Source Android Kotlin + GeckoView. Belum diuji build atau perangkat. Dependency GeckoView sementara menggunakan versi dinamis (+); setelah build pertama, jalankan `gradle :app:dependencies` dan pin versi yang berhasil sebelum distribusi. API delegate mungkin perlu penyesuaian dengan versi tersebut.

## Build
1. Buat repository GitHub, upload seluruh isi folder (termasuk .github).
2. Actions > Build Android APK > Run workflow. Unduh artifact jika build berhasil, ekstrak APK dan instal pada perangkat uji.
3. Alternatif: buka folder dengan Android Studio, JDK 17, SDK 35, Gradle 8.9; sync dan Run.

## Update
APK debug hanya untuk uji coba; runner GitHub dapat membuat debug key berbeda setiap build. Untuk distribusi, buat keystore release sendiri (Android Studio > Generate Signed Bundle/APK), simpan cadangan aman, jangan upload ke repository. Gunakan keystore yang sama setiap release, naikkan versionCode dan versionName pada app/build.gradle, buat APK release bertanda tangan dan unggah ke GitHub Releases. Menu update membuka halaman release, belum memeriksa versi secara otomatis. Instal update tanpa uninstall, dengan ID dan signature sama.

## Cakupan
Tab, navigasi, bookmark, pintasan, workspace, tema, mode desktop, link release. Data lokal. Logo vektor sementara. Layout responsif dasar, belum split-screen. Belum ada permission UI lengkap, download manager, private mode, history, backup, ad blocker, extensions, atau developer console. Jangan gunakan untuk data sensitif sebelum audit dan uji keamanan. Tab restore menyimpan URL, bukan state lengkap. Tidak ada jaminan login semua situs. UI memakai Android Views agar sederhana, bukan Compose.
