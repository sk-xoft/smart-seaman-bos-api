# Smart Seaman Bos API

Spring Boot 2.6.2 REST API backend for the Smart Seaman mobile application.

---

## Prerequisites

- Java 25
- Maven 3.6+ (or use included `./mvnw`)
- MySQL 8.0+ (for local DB option)
- Docker (for container deployment)

---

## Run Locally (Development)

### ตั้งค่า JWT_SECRET

หากยังไม่มี `JWT_SECRET` ให้สร้างคีย์ขนาด 32 ไบต์ (256 บิต) สำหรับ HS256 ด้วยคำสั่ง

```bash
openssl rand -base64 32
```

นำค่า Base64 ที่ได้ไปตั้งเป็น `JWT_SECRET` ในไฟล์ `.env` แล้วเริ่มแอปใหม่ หากเปลี่ยนคีย์เดิม ผู้ใช้จะต้องเข้าสู่ระบบอีกครั้ง

### Option A — ใช้ Dev DB บน DigitalOcean (แนะนำ ไม่ต้องติดตั้ง MySQL)

1. แก้ไขไฟล์ `src/main/resources/application-local.properties`
   Uncomment ส่วน Dev DB และ comment ส่วน Local MySQL:

   ```properties
   smart.seaman.datasource.url=jdbc:mysql://dev-smartseaman-db-01-do-user-7722588-0.b.db.ondigitalocean.com:25060/dev-seaman?autoReconnect=true&useSSL=false
   smart.seaman.datasource.username=dev-seaman-user
   smart.seaman.datasource.password=
   ```

2. รัน application:

   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
   ```

3. API พร้อมใช้งานที่: `http://localhost:8081`
   Swagger UI: `http://localhost:8081/smart-seaman-swagger`

---

## Build & Run with Docker

Docker ใช้ JDK 25 และ Maven Wrapper เพื่อรันเทสต์และสร้าง JAR ภายในขั้นตอน build จากนั้นคัดลอก JAR ไปยัง image ที่ใช้ JRE 25 เครื่องที่ build ต้องเปิดใช้ Docker BuildKit และไม่จำเป็นต้องติดตั้ง Java หรือ Maven

### 1. Build Docker Image

```bash
docker build -t smart-seaman/smart-seaman-bos-api:latest .
```

### 2. Run Docker with configuration

#### Docker run on local

```bash

docker run --name smart-seaman-bos-api -d \
  --env-file /Users/sarunyook/workspaces/xoftspace/smart-seaman/source_code/config/bos-api/non-prod/.env \
  -v /Users/sarunyook/workspaces/xoftspace/smart-seaman/source_code/config/bos-api/prod/smart-seaman-firebase.json:/app/firebase.json \
  -e FCM_CREDENTIAL_FILE=/app/firebase.json \
  -it -p 20000:8080/tcp \
  smart-seaman/smart-seaman-bos-api:latest

```
  
#### Docker run on non-prod

```bash

docker run --name smart-seaman-bos-api-1.0.0 -d \
  --env-file /home/ssmuser/apps/config/bos-api/non-prod/.env \
  -v /home/ssmuser/apps/config/bos-api/non-prod/smart-seaman-firebase.json:/app/firebase.json \
  -v /home/ssmuser/apps-logs-service/smart-seaman-bos-api/logs:/apps-logs-service/smart-seaman-bos-api/logs \
  -e FCM_CREDENTIAL_FILE=/app/firebase.json \
  -it -p 20000:8080/tcp \
  smart-seaman/smart-seaman-bos-api:latest

```

#### Docker run on prod
```bash

docker run --name smart-seaman-bos-api-1.0.0 -d \
  --env-file /home/ssmuser/apps/config/bos-api/prod/.env \
  -v /home/ssmuser/apps/config/bos-api/prod/smart-seaman-firebase.json:/app/firebase.json \
  -v /home/ssmuser/apps-logs-service/smart-seaman-bos-api/logs:/apps-logs-service/smart-seaman-bos-api/logs \
  -e FCM_CREDENTIAL_FILE=/app/firebase.json \
  -it -p 20000:8080/tcp \
  smart-seaman/smart-seaman-bos-api:latest

```

> **Note:** Container ใช้ config จาก `application.properties` (prod profile) โดย default
> Port mapping: host `30000` → container `8080`

### ดู Logs

```bash
docker logs -f smart-seaman-bos-api
```

### หยุด / ลบ Container

```bash
docker stop smart-seaman-bos-api
docker rm smart-seaman-bos-api
```

---

## Environment Profiles

| Profile | คำสั่ง | Database |
| ------- | ------ | -------- |
| `local` | `-Dspring-boot.run.profiles=local` | Local MySQL หรือ Dev DB |
| `prod` (default) | (ไม่ต้องระบุ) | Production DB บน DigitalOcean |

---
****
## Run Tests

```bash
# รัน tests ทั้งหมด
./mvnw test

# รัน test class เฉพาะ
./mvnw test -Dtest=ClassName
```


## Check service

```bash

curl --connect-timeout 5 -s http://localhost:20000

``` 
