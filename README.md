# Tatarca Dil Öğrenme Uygulaması

## 📚 Proje Hakkında

Bu proje, Tatarca-İngilizce dil öğrenme uygulaması için geliştirilmiş bir mikroservis mimarisi örneğidir. Akademik tez projesi kapsamında, modern yazılım mimarisi teknikleri ve performans optimizasyonları uygulanmıştır.

### Temel Özellikler

- **Zengin Sözlük**: Kaikki.org kaynağından 1800+ Tatarca-İngilizce kelime
- **Akıllı Quiz Sistemi**: Spaced repetition algoritması ile etkili öğrenme
- **İlerleme Takibi**: Detaylı istatistikler ve grafikler
- **Yüksek Performans**: gRPC protokolü ile düşük gecikmeli veri transferi

## 🏗️ Mimari

```
┌─────────────────────────────────────────────────────────────┐
│                        Frontend (React)                      │
│                         Port: 3000                           │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                     API Gateway                              │
│                   (Spring Cloud Gateway)                     │
│                       Port: 8080                             │
└────────────┬─────────────────────────────┬──────────────────┘
             │                             │
             ▼                             ▼
┌────────────────────────┐    ┌────────────────────────┐
│   Dictionary Service   │    │   Learning Service     │
│   (Spring Boot + gRPC) │◄───│   (Spring Boot + gRPC) │
│   REST: 8081           │    │   REST: 8082           │
│   gRPC: 9090           │    │   gRPC: 9091           │
└───────────┬────────────┘    └───────────┬────────────┘
            │                              │
            ▼                              ▼
┌────────────────────────┐    ┌────────────────────────┐
│       MongoDB          │    │       MongoDB          │
│   tatarca_dictionary   │    │   tatarca_learning     │
└────────────────────────┘    └────────────────────────┘
            │
            ▼
┌────────────────────────┐
│        MinIO           │
│   (S3-Compatible)      │
│   API: 9000            │
│   Console: 9001        │
└────────────────────────┘
```

## 🛠️ Teknoloji Yığını

### Backend
- **Spring Boot 3.2.0** - Mikroservis framework
- **gRPC** - Yüksek performanslı RPC protokolü
- **MongoDB** - NoSQL veritabanı
- **MinIO** - S3 uyumlu object storage

### Frontend
- **React 18** - UI kütüphanesi
- **Vite** - Build tool
- **TailwindCSS** - CSS framework
- **Framer Motion** - Animasyon kütüphanesi
- **React Query** - Server state yönetimi
- **Zustand** - Client state yönetimi
- **Recharts** - Grafik kütüphanesi

### DevOps
- **Docker & Docker Compose** - Konteynerizasyon
- **Nginx** - Web sunucusu

## 📁 Proje Yapısı

```
tatarca/
├── backend/
│   ├── common-proto/              # gRPC Proto tanımları
│   │   ├── src/main/proto/
│   │   │   ├── dictionary.proto   # Sözlük servisi proto
│   │   │   └── learning.proto     # Öğrenme servisi proto
│   │   └── pom.xml
│   │
│   ├── dictionary-service/        # Sözlük Mikroservisi
│   │   ├── src/main/java/com/tatarca/dictionary/
│   │   │   ├── controller/        # REST Controller
│   │   │   ├── grpc/              # gRPC Service
│   │   │   ├── service/           # Business Logic
│   │   │   ├── repository/        # Data Access
│   │   │   ├── model/             # Entity/DTO
│   │   │   └── config/            # Configuration
│   │   └── Dockerfile
│   │
│   ├── learning-service/          # Öğrenme Mikroservisi
│   │   ├── src/main/java/com/tatarca/learning/
│   │   │   ├── controller/        # REST Controller
│   │   │   ├── grpc/              # gRPC Service
│   │   │   ├── service/           # Business Logic
│   │   │   ├── client/            # gRPC Client
│   │   │   ├── repository/        # Data Access
│   │   │   └── model/             # Entity/DTO
│   │   └── Dockerfile
│   │
│   └── api-gateway/               # API Gateway
│       ├── src/main/java/com/tatarca/gateway/
│       └── Dockerfile
│
├── frontend/                      # React Frontend
│   ├── src/
│   │   ├── api/                   # API servisleri
│   │   ├── components/            # React bileşenleri
│   │   ├── pages/                 # Sayfa bileşenleri
│   │   ├── store/                 # Zustand store
│   │   └── App.jsx
│   ├── Dockerfile
│   └── nginx.conf
│
├── kaikki.org-dictionary-Tatar.jsonl  # Veri seti
├── docker-compose.yml
└── README.md
```

## 🚀 Kurulum ve Çalıştırma

### Gereksinimler
- Java 17+
- Node.js 18+
- Docker & Docker Compose
- Maven 3.8+

### 1. Yerel Geliştirme

#### Backend Servisleri

```bash
# 1. Common Proto'yu derle ve yerel Maven repo'ya yükle
cd backend/common-proto
mvn clean install

# 2. Dictionary Service'i başlat
cd ../dictionary-service
mvn spring-boot:run

# 3. Learning Service'i başlat (yeni terminal)
cd ../learning-service
mvn spring-boot:run

# 4. API Gateway'i başlat (yeni terminal)
cd ../api-gateway
mvn spring-boot:run
```

#### Frontend

```bash
cd frontend
npm install
npm run dev
```

#### MongoDB ve MinIO

```bash
# MongoDB
docker run -d -p 27017:27017 --name mongodb mongo:7.0

# MinIO
docker run -d -p 9000:9000 -p 9001:9001 --name minio \
  -e MINIO_ROOT_USER=minioadmin \
  -e MINIO_ROOT_PASSWORD=minioadmin \
  minio/minio server /data --console-address ":9001"
```

### 2. Docker Compose ile Çalıştırma

```bash
# Tüm servisleri başlat
docker-compose up -d

# Logları izle
docker-compose logs -f

# Servisleri durdur
docker-compose down
```

### 3. Veri Yükleme

Uygulama başladıktan sonra, JSONL veri dosyasını MongoDB'ye yüklemek için:

```bash
# REST API ile veri yükle
curl -X POST "http://localhost:8081/api/v1/dictionary/load?filePath=C:/Users/Asus/Desktop/tatarca/kaikki.org-dictionary-Tatar.jsonl"
```

Veya MinIO üzerinden:
1. MinIO Console'a giriş yapın: http://localhost:9001
2. `tatarca-data` bucket'ı oluşturun
3. JSONL dosyasını yükleyin
4. API ile MinIO'dan veri çekin

## 📊 API Dokümantasyonu

### Dictionary Service (REST - Port 8081)

| Method | Endpoint | Açıklama |
|--------|----------|----------|
| GET | `/api/v1/dictionary` | Tüm kelimeleri listele |
| GET | `/api/v1/dictionary/search?query=` | Kelime ara |
| GET | `/api/v1/dictionary/{id}` | ID ile kelime getir |
| GET | `/api/v1/dictionary/word/{word}` | Kelime adına göre ara |
| GET | `/api/v1/dictionary/type/{pos}` | Kelime türüne göre filtrele |
| GET | `/api/v1/dictionary/random?count=5` | Rastgele kelimeler |
| GET | `/api/v1/dictionary/stats` | İstatistikler |
| POST | `/api/v1/dictionary/load` | Veri yükle |

### Learning Service (REST - Port 8082)

| Method | Endpoint | Açıklama |
|--------|----------|----------|
| POST | `/api/v1/learning/quiz` | Quiz oluştur |
| GET | `/api/v1/learning/quiz/{id}` | Quiz getir |
| POST | `/api/v1/learning/quiz/{id}/answer` | Cevap gönder |
| POST | `/api/v1/learning/quiz/{id}/complete` | Quiz tamamla |
| GET | `/api/v1/learning/user/{id}/progress` | Kullanıcı ilerlemesi |

### gRPC Servisleri

Dictionary Service: `localhost:9090`
Learning Service: `localhost:9091`

gRPC Reflection aktif - BloomRPC veya grpcurl ile test edilebilir.

## 🔬 Performans Testi

### REST vs gRPC Karşılaştırması

API Gateway üzerinden performans testleri yapılabilir:

```bash
# REST endpoint
curl -w "@curl-format.txt" "http://localhost:8080/api/v1/dictionary/search?query=test"

# Çoklu istek testi için Apache Bench
ab -n 1000 -c 10 "http://localhost:8080/api/v1/dictionary/search?query=test"
```

### gRPC Test (BloomRPC ile)

1. BloomRPC'yi açın
2. Proto dosyalarını import edin
3. `localhost:9090` adresine bağlanın
4. Metodları test edin

## 📈 Öğrenme Algoritması

Uygulama, Spaced Repetition (Aralıklı Tekrar) algoritması kullanır:

- **Yeni Kelime**: İlk görüldüğünde
- **Öğreniliyor**: 1-2 doğru cevap sonrası
- **Tekrarda**: 3+ doğru, %70+ başarı
- **Ezberlenmiş**: 5+ doğru, %90+ başarı

Tekrar aralıkları:
- Öğreniliyor: 1 gün
- Tekrarda: 7 gün
- Ezberlenmiş: 30 gün

## 🎓 Akademik Referanslar

Bu proje aşağıdaki akademik çalışmalardan faydalanmıştır:

- Li ve ark. (2021) - gRPC Performans Analizi
- Kumar ve ark. (2020) - Mikroservis Mimarisi Optimizasyonu

## 📝 Lisans

Bu proje akademik tez çalışması kapsamında geliştirilmiştir.

## 🤝 Katkıda Bulunma

1. Fork yapın
2. Feature branch oluşturun (`git checkout -b feature/amazing-feature`)
3. Commit yapın (`git commit -m 'Add some amazing feature'`)
4. Push yapın (`git push origin feature/amazing-feature`)
5. Pull Request açın







