# Pembagian Tugas Tim GerakPulih

Berikut adalah pembagian peran dan tanggung jawab dalam pengerjaan project **GerakPulih**:

| Branch | Pemilik | Responsibility / Deskripsi Tugas |
|--------|---------|----------------------------------|
| `fitur/kamera` | Anggota 1 | Integrasi CameraX, handling perizinan kamera, pengiriman frame kamera, dan pembentukan `SkeletonOverlay`. |
| `fitur/logika` | Anggota 2 | Implementasi layer `domain/`, kalkulator sudut (`AngleCalculator`), `RepCounter` (hitung repetisi), `ViewModel`, dan Unit Test. |
| `fitur/data` | Anggota 3 | Integrasi Retrofit (`PoseApi`), Room (`SessionDb`), DataStore, Repository pattern, dan penyiapan backend server pose. |
| `fitur/ui` | Anggota 4 | Pengembangan layar Jetpack Compose (Home, Exercise, History, Settings, Onboarding), komponen UI, styling tema, dan dokumentasi. |

## Alur Kerja PR (Pull Request)

1. Kerja selalu di branch fitur masing-masing.
2. Buat Pull Request (PR) ke `main` setelah fitur diuji secara lokal.
3. PR memerlukan minimal 1 approval dari anggota tim sebelum dapat di-merge.
