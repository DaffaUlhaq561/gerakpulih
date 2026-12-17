# GerakPulih

Aplikasi Android (Kotlin + Jetpack Compose) untuk latihan rehabilitasi lengan pasca stroke. Kamera HP menangkap gerakan, server pose mendeteksi 17 titik tubuh, lalu aplikasi menghitung repetisi dan memberi umpan balik.

Final project mata kuliah Mobile App Development, tim 4 orang.

- Arsitektur: MVVM, DI manual (tanpa Hilt), package `com.example.gerakpulih`
- Pembagian tugas: lihat [docs/PEMBAGIAN-TUGAS.md](docs/PEMBAGIAN-TUGAS.md)

## Struktur folder

```
app/src/main/java/com/example/gerakpulih/
├── camera/   FrameAnalyzer, FrameEncoder (CameraX ke JPEG)
├── domain/   Pose, Exercise, RepCounter, AngleCalculator, Feedback
├── data/     Room (SessionDb), DataStore, Retrofit PoseApi, repository + Fake
├── di/       AppContainer (DI manual)
└── ui/       tema, komponen, layar + ViewModel
server/       server pose FastAPI (ViTPose, 17 titik COCO)
docs/         pembagian tugas, ERD
```

## Menjalankan

1. Salin `local.properties.contoh` ke `local.properties` lalu isi (biarkan `USE_FAKE_POSE=true` kalau server belum jalan).
2. Android Studio: Sync Gradle, lalu Run ke HP/emulator.
3. Unit test: `./gradlew test`

## Aturan Git

1. Jangan kerja langsung di `main`. `main` hanya berisi kode yang sudah jalan.
2. Setiap orang kerja di branch miliknya sendiri.
3. Kode masuk ke `main` hanya lewat Pull Request yang sudah dicek minimal 1 teman.
4. Sebelum bikin PR, ambil dulu perubahan terbaru dari `main`.
5. Jangan push `local.properties`, API key, atau folder `build/`.

| Branch         | Pemilik   | Isi                                                 |
|----------------|-----------|-----------------------------------------------------|
| `main`         | semua     | Versi stabil. Tidak boleh push langsung.            |
| `fitur/kamera` | Anggota 1 | CameraX, izin kamera, kirim frame, SkeletonOverlay  |
| `fitur/logika` | Anggota 2 | domain, RepCounter, ViewModel, unit test            |
| `fitur/data`   | Anggota 3 | Retrofit, Room, DataStore, repository, server pose  |
| `fitur/ui`     | Anggota 4 | Layar Compose, navigasi, tema, dokumentasi          |

## Langkah kerja

```bash
# 1. Clone (sekali saja)
git clone https://github.com/DaffaUlhaq561/gerakpulih.git

# 2. Pindah ke branch kamu
git fetch origin
git switch fitur/logika          # ganti dengan branch kamu

# 3. Simpan perubahan
git add .
git commit -m "Tambah RepCounter untuk menghitung repetisi"

# 4. Kirim ke GitHub
git push origin fitur/logika

# 5. Sebelum bikin PR, ambil update main
git fetch origin
git merge origin/main
```

Kalau muncul konflik, Android Studio akan menandai filenya. Pilih kode yang benar, lalu `git add .`, `git commit`, dan `git push`.

Bikin PR di GitHub: **Pull requests > New pull request**, base `main` ← compare `branch-kamu`, minta review 1 teman, lalu **Merge**.

## Kalau bingung

- Tidak sengaja commit di main: jangan langsung push, tanya terlebih dahulu kepada teman kelompok untuk masalahnya.
- Push ditolak: jalankan `git pull origin <branch-kamu>`, lalu push lagi.
- Konflik terus: kerja hanya di folder bagianmu dan merge `main` sesering mungkin.
