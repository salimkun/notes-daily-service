# 📓 Notes API Daily

REST API untuk mencatat, melihat, mengubah, dan menghapus catatan harian. Dibangun menggunakan **Spring Boot** dengan penyimpanan data di file **JSON** dan Docker Container.

---

## 🚀 Tech Stack

| Teknologi | Kegunaan |
|-----------|----------|
| **Spring Boot 3.2** | Framework utama |
| **Spring IoC** | Dependency Injection (AppConfig bean eksplisit) |
| **Java Streams** | Filter, map, sort, collect pada operasi data |
| **Native SQL Query** | Audit log via `EntityManager.createNativeQuery()` |
| **H2 In-Memory DB** | Penyimpanan audit log CRUD |
| **JSON File** | Database utama (`data/notes.json`) |
| **Jackson** | Serialisasi/deserialisasi JSON |
| **Docker** | Containerisasi aplikasi |
| **Lombok** | Boilerplate reduction |

---

## 📁 Struktur Proyek

```
notes-api-daily/
├── src/main/java/com/alim/notes/
│   ├── NotesApiDailyApplication.java   # Entry point
│   ├── config/
│   │   └── AppConfig.java              # Spring IoC bean config
│   ├── model/
│   │   ├── Note.java
│   │   └── AuditLog.java
│   ├── dto/
│   │   ├── NoteRequest.java
│   │   ├── NoteResponse.java
│   │   └── ApiResponse.java
│   ├── repository/
│   │   ├── NoteRepository.java         # Interface
│   │   ├── JsonNoteRepository.java     # JSON file impl (Java Streams)
│   │   └── AuditLogRepository.java    # Native SQL (H2)
│   ├── service/
│   │   └── NoteService.java
│   ├── controller/
│   │   └── NoteController.java
│   └── exception/
│       ├── NoteNotFoundException.java
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   ├── application.properties
│   └── schema.sql                      # DDL tabel audit_log
├── data/                               # Volume mount Docker
│   └── notes.json
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

---

## 🌐 API Endpoints

### Notes

| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| `GET` | `/api/notes` | Ambil semua catatan (sort by updatedAt DESC) |
| `GET` | `/api/notes/{id}` | Ambil catatan by ID |
| `GET` | `/api/notes/search?keyword=x` | Cari catatan berdasarkan keyword |
| `POST` | `/api/notes` | Buat catatan baru |
| `PUT` | `/api/notes/{id}` | Update catatan |
| `DELETE` | `/api/notes/{id}` | Hapus catatan |

### Audit Log

| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| `GET` | `/api/notes/audit` | Lihat semua audit log |
| `GET` | `/api/notes/{id}/audit` | Audit log by note ID |

---

## 📦 Request Body (POST / PUT)

```json
{
  "title": "Catatan Harian",
  "content": "Isi catatan saya hari ini...",
  "category": "Personal"
}
```

### Field Validation
| Field | Wajib | Keterangan |
|-------|-------|------------|
| `title` | ✅ | Maks 255 karakter |
| `content` | ✅ | Tidak ada batas |
| `category` | ❌ | Default: "Umum", maks 100 karakter |

---

## ▶️ Cara Menjalankan

### Option 1 — Docker (Rekomendasi)

```bash
# Build dan jalankan
docker-compose up --build

# Jalankan di background
docker-compose up -d --build

# Stop container
docker-compose down
```

> Data tersimpan di folder `./data/notes.json` (volume mount), tidak hilang meski container di-restart.

### Option 2 — Lokal (tanpa Docker)

**Prasyarat:** Java 17+, Maven 3.9+

```bash
# 1. Buat direktori data
mkdir data

# 2. Edit application.properties — ganti path storage ke lokal:
#    notes.storage.file-path=./data/notes.json

# 3. Build
mvn clean package -DskipTests

# 4. Jalankan
java -jar target/notes-api-daily-1.0.0.jar
```

Akses di: **http://localhost:8080**

---

## 🧪 Contoh Penggunaan (curl)

```bash
# 1. Buat catatan baru
curl -X POST http://localhost:8080/api/notes \
  -H "Content-Type: application/json" \
  -d '{"title":"Hari Ini","content":"Belajar Spring Boot","category":"Belajar"}'

# 2. Lihat semua catatan
curl http://localhost:8080/api/notes

# 3. Cari catatan
curl "http://localhost:8080/api/notes/search?keyword=spring"

# 4. Update catatan (ganti {id} dengan ID asli)
curl -X PUT http://localhost:8080/api/notes/{id} \
  -H "Content-Type: application/json" \
  -d '{"title":"Update","content":"Sudah diupdate","category":"Work"}'

# 5. Hapus catatan
curl -X DELETE http://localhost:8080/api/notes/{id}

# 6. Lihat audit log
curl http://localhost:8080/api/notes/audit
```

---

## 🔧 Konfigurasi

| Property | Default | Keterangan |
|----------|---------|------------|
| `server.port` | `8080` | Port server |
| `notes.storage.file-path` | `/app/data/notes.json` | Path file JSON |
| `spring.h2.console.enabled` | `true` | Akses H2 console di `/h2-console` |

---

## 🏗️ Arsitektur IoC & Design Pattern

```
HTTP Request
    │
    ▼
NoteController           ← Spring IoC inject NoteService
    │
    ▼
NoteService              ← Spring IoC inject NoteRepository + AuditLogRepository
    │
    ├── NoteRepository (interface)
    │       └── JsonNoteRepository  ← Bean dari AppConfig (Java Streams)
    │
    └── AuditLogRepository          ← @Repository, Native SQL (H2)
```

**Spring IoC Highlights:**
- `AppConfig.java` mendaftarkan `ObjectMapper` bean dengan `JavaTimeModule`
- `AppConfig.java` mendaftarkan `NoteRepository` bean yang menunjuk ke `JsonNoteRepository`
- `NoteService` tidak tahu detail implementasi storage — hanya tahu interface `NoteRepository`

**Java Streams Highlights:**
- `findAll()` → `stream().sorted(...).map(...).collect()`
- `findByKeyword()` → `stream().filter(...).sorted(...).collect()`
- `update()` → `stream().map(existing -> id.equals ? updated : existing).collect()`
- `deleteById()` → `stream().filter(not id).collect()`
- `AuditLogRepository` → mapping `Object[]` rows ke `AuditLog` via stream

---

## 📊 Format Response

```json
{
  "success": true,
  "message": "Catatan berhasil dibuat",
  "data": {
    "id": "uuid-...",
    "title": "Hari Ini",
    "content": "Belajar Spring Boot",
    "category": "Belajar",
    "createdAt": "2026-03-11 10:00:00",
    "updatedAt": "2026-03-11 10:00:00"
  }
}
```

---

## 🐳 Docker Details

- **Base image build:** `maven:3.9.6-eclipse-temurin-17-alpine`
- **Base image runtime:** `eclipse-temurin:17-jre-alpine` (slim)
- **Port:** `8080`
- **Volume:** `./data:/app/data` → persistensi `notes.json`
- **Multi-stage build** → image lebih kecil
