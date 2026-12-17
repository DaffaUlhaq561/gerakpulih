# Panduan Deploy Server Pose GerakPulih

Ada tiga pilihan. Semuanya memakai model `usyd-community/vitpose-base` dari Hugging Face dan mengembalikan JSON yang sama (17 titik tubuh).

| Pilihan | Biaya | Kelebihan | Kekurangan |
|---|---|---|---|
| **A. Laptop + tunnel** (disarankan) | Gratis | Tanpa kuota, tanpa akun, paling mudah di-debug | Laptop harus menyala, URL berganti tiap kali tunnel dijalankan |
| B. Space Docker | PRO (~$9/bulan) | URL tetap, tidak perlu laptop | Berbayar, CPU 2 core jadi lebih lambat, Space bisa tidur |
| C. Space Gradio ZeroGPU | Gratis | URL tetap, pakai GPU | Kuota GPU harian kecil (bisa habis saat demo), akun harus >30 hari & email terverifikasi, cara panggil dari Android lebih rumit |

---

## A. Laptop + Cloudflare Quick Tunnel (disarankan)

### 1. Siapkan Python
Butuh Python 3.10–3.12. Cek: `python --version` (Windows) atau `python3 --version` (macOS/Linux).

### 2. Ambil kode dan buat virtual environment
Salin folder `gerakpulih-pose-server` ke laptop, lalu di terminal:

```bash
cd gerakpulih-pose-server
python -m venv .venv
# Windows:
.venv\Scripts\activate
# macOS/Linux:
source .venv/bin/activate

pip install -r requirements.txt
```
`requirements.txt` memasang PyTorch versi CPU (~200 MB). Kalau laptop punya GPU NVIDIA, server tetap jalan di CPU; itu sudah cukup untuk 2–4 frame per detik.

### 3. Jalankan server
```bash
uvicorn app:app --host 0.0.0.0 --port 7860
```
Pertama kali, model (~360 MB) diunduh otomatis dari Hugging Face, tunggu sampai muncul `Application startup complete`.

Tes di browser: buka `http://localhost:7860/` (harus muncul `{"status":"ok", ...}`), lalu `http://localhost:7860/docs` → **POST /pose** → *Try it out* → upload foto → *Execute*. Lihat `latency_ms` untuk tahu seberapa cepat laptopmu.

### 4. Buka tunnel agar HP bisa mengakses
Install `cloudflared` (tidak perlu akun Cloudflare):
- Windows: `winget install --id Cloudflare.cloudflared`
- macOS: `brew install cloudflared`
- Linux: unduh dari halaman *Downloads* di dokumentasi Cloudflare Tunnel

Di terminal **kedua** (server tetap jalan di terminal pertama):
```bash
cloudflared tunnel --url http://localhost:7860
```
Akan muncul URL seperti `https://kata-acak-acak.trycloudflare.com`. Itu alamat publik server-mu. Tes dari HP: buka URL itu di browser HP.

Catatan:
- URL **berganti setiap kali** `cloudflared` dijalankan ulang, dan mati kalau terminal ditutup.
- Karena URL publik, isi `API_KEY` agar orang lain tidak bisa memakai server-mu:
  ```bash
  # Windows (PowerShell):  $env:API_KEY="rahasia-kelompok"
  # macOS/Linux:           export API_KEY=rahasia-kelompok
  uvicorn app:app --host 0.0.0.0 --port 7860
  ```
  Lalu aplikasi mengirim header `X-Api-Key: rahasia-kelompok`.

### 5. Arahkan aplikasi Android ke URL tunnel
Supaya tidak perlu ubah kode tiap URL berganti, simpan URL di `local.properties` (jangan di-commit):
```properties
POSE_BASE_URL=https://kata-acak-acak.trycloudflare.com/
POSE_API_KEY=rahasia-kelompok
```
`app/build.gradle.kts`:
```kotlin
import java.util.Properties
val localProps = Properties().apply { load(rootProject.file("local.properties").inputStream()) }
android {
    buildFeatures { buildConfig = true }
    defaultConfig {
        buildConfigField("String", "POSE_BASE_URL", "\"${localProps["POSE_BASE_URL"]}\"")
        buildConfigField("String", "POSE_API_KEY", "\"${localProps["POSE_API_KEY"] ?: ""}\"")
    }
}
```
Retrofit:
```kotlin
val client = OkHttpClient.Builder()
    .addInterceptor { chain ->
        chain.proceed(chain.request().newBuilder().header("X-Api-Key", BuildConfig.POSE_API_KEY).build())
    }
    .callTimeout(30, TimeUnit.SECONDS)
    .build()
val poseApi = Retrofit.Builder()
    .baseUrl(BuildConfig.POSE_BASE_URL)
    .client(client)
    .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
    .build()
    .create(PoseApi::class.java)
```
Alternatif tanpa tunnel: kalau HP dan laptop di Wi-Fi yang sama, pakai `http://<IP-laptop>:7860/` (cek IP dengan `ipconfig` / `ifconfig`). Karena ini `http`, tambahkan `android:usesCleartextTraffic="true"` di `AndroidManifest.xml` (hanya untuk debug). Wi-Fi kampus sering memblokir ini, jadi tunnel lebih aman untuk demo.

### Checklist hari demo
1. Nyalakan laptop + charger, matikan sleep.
2. Terminal 1: `uvicorn ...` → tunggu startup complete.
3. Terminal 2: `cloudflared tunnel ...` → salin URL baru ke `local.properties` → build ulang APK.
4. Buka URL di browser HP untuk tes.
5. Cadangan: build dengan `FakePoseRepository` kalau internet bermasalah.

---

## B. Hugging Face Space Docker (butuh PRO)

1. Daftar/masuk di huggingface.co dan aktifkan **PRO** (Settings → Billing).
2. **New Space** → beri nama misalnya `gerakpulih-pose` → SDK **Docker** → template **Blank** → hardware **CPU basic** → visibility **Public** (Private juga bisa, tapi aplikasi harus mengirim token HF).
3. Tab **Files** → **Add file → Upload files** → upload `README.md`, `Dockerfile`, `app.py`, `requirements.txt` dari folder ini (bukan folder `zerogpu`). Commit.
   - Atau pakai git: `git clone https://huggingface.co/spaces/<username>/gerakpulih-pose`, salin keempat file, `git add . && git commit -m "Pose API" && git push`. Saat diminta password, pakai **access token** jenis *Write* dari huggingface.co/settings/tokens.
4. Tab **Settings → Variables and secrets → New secret**: `API_KEY` = rahasia-kelompok.
5. Tunggu build selesai (tab **Logs**), status jadi **Running**.
6. URL API: `https://<username>-gerakpulih-pose.hf.space/`. Tes: `curl https://<username>-gerakpulih-pose.hf.space/` lalu
   `curl -H "X-Api-Key: rahasia-kelompok" -F image=@foto.jpg https://<username>-gerakpulih-pose.hf.space/pose`.
7. Isi `POSE_BASE_URL` di `local.properties` dengan URL itu. Kode Android sama dengan pilihan A.

Space di CPU basic tertidur kalau lama tidak dipakai; buka URL-nya beberapa menit sebelum demo supaya bangun.

---

## C. Hugging Face Space Gradio ZeroGPU (gratis, terbatas)

Syarat: akun gratis berumur >30 hari dengan email terverifikasi; maksimal 2 Space ZeroGPU.

1. **New Space** → nama `gerakpulih-pose-zero` → SDK **Gradio** → hardware **ZeroGPU**.
2. Upload ketiga file di folder `zerogpu/` (`README.md`, `app.py`, `requirements.txt`).
3. Tunggu **Running**, lalu coba di halaman Space: tempel string base64 sebuah JPEG.
4. Dari Android, pemanggilan terdiri dari 2 langkah (Gradio API):
   ```bash
   # 1) kirim gambar (base64) → dapat event_id
   curl -X POST https://<username>-gerakpulih-pose-zero.hf.space/gradio_api/call/pose \
        -H "Content-Type: application/json" -d '{"data": ["<base64-jpeg>"]}'
   # 2) ambil hasil
   curl -N https://<username>-gerakpulih-pose-zero.hf.space/gradio_api/call/pose/<event_id>
   ```
   Respons langkah 2 berupa stream teks; cari baris `event: complete` lalu baris `data: [ {...JSON pose...} ]`.
   Di Retrofit buat dua fungsi: `@POST("gradio_api/call/pose")` yang mengembalikan `{event_id}`, dan `@GET("gradio_api/call/pose/{id}") @Streaming` yang mengembalikan `ResponseBody` lalu di-parse baris per baris.
5. Kuota ZeroGPU harian akun gratis kecil (beberapa menit GPU). Dengan 2–4 frame per detik, kuota bisa habis dalam satu sesi. Pakai untuk demo singkat saja dan siapkan pilihan A sebagai cadangan.

Versi ZeroGPU belum diuji jalan.
