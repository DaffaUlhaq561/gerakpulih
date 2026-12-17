# GerakPulih Pose Detection Server

Backend API berbasis **FastAPI** untuk estimasi pose tubuh (17 titik COCO keypoints) yang digunakan oleh aplikasi Android **GerakPulih**.

## Deskripsi

Server ini menerima gambar frame kamera melalui endpoint `POST /pose` (multipart/form-data) dan mengembalikan respons JSON berisi 17 titik keypoints tubuh (hidung, bahu, siku, pergelangan tangan, pinggul, lutut, engkel) beserta keyakinan skornya.

## Struktur Berkas

```
server/
├── main.py            # Entry point aplikasi FastAPI & REST endpoints
├── model.py           # Logika deteksi pose (17 titik COCO keypoints)
├── requirements.txt   # Daftar dependensi Python
├── test_server.py     # Unit test FastAPI (pytest)
├── Dockerfile         # Konfigurasi kontainer Docker
└── README.md          # Dokumentasi penggunaan server
```

## Cara Menjalankan

### 1. Buat Virtual Environment
```bash
python3 -m venv venv
source venv/bin/activate  # macOS / Linux
# venv\Scripts\activate   # Windows
```

### 2. Install Dependensi
```bash
pip install -r requirements.txt
```

### 3. Jalankan Server
```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```
Server akan berjalan di `http://localhost:8000`.

### 4. Pengujian Endpoints

- **Status Service:** `GET http://localhost:8000/`
- **Swagger Documentation:** `http://localhost:8000/docs`
- **Pose Detection Endpoint:** `POST http://localhost:8000/pose`

## Menjalankan dengan Docker

```bash
docker build -t gerakpulih-pose-server .
docker run -p 8000:8000 gerakpulih-pose-server
```

## Pengujian Unit Test

```bash
pytest test_server.py
```
