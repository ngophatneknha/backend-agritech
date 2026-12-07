# 🐋 Docker Mosquitto MQTT - Command Reference

> **Project:** IoT Land  
> **Broker:** Eclipse Mosquitto 2  
> **Path:** `A:\iot-land\mosquitto`  
> **Credentials:** `server_user` / `server_pass_123`

---

## ⚡ QUICK START

```powershell
cd A:\iot-land\mosquitto

docker-compose up -d                  # Start
docker-compose down                   # Stop
docker-compose restart mosquitto      # Restart
docker-compose logs -f mosquitto      # Logs
docker ps                             # Status
```

---

## 1. BASIC MANAGEMENT

| Lệnh                                       | Mục đích                 |
|--------------------------------------------|--------------------------|
| `docker-compose up -d`                     | Start broker             |
| `docker-compose down`                      | Stop broker              |
| `docker-compose down -v`                   | Stop + xóa data ⚠️       |
| `docker-compose restart mosquitto`         | Restart                  |
| `docker-compose logs -f mosquitto`         | Logs real-time           |
| `docker-compose logs --tail=100 mosquitto` | 100 dòng log cuối        |
| `docker ps`                                | Xem containers đang chạy |
| `docker ps -a`                             | Xem tất cả containers    |
| `docker ps \| findstr mosquitto`           | Filter Mosquitto         |

---

## 2. CONTAINER MANAGEMENT

```powershell
docker stop mqtt-broker               # Stop container
docker start mqtt-broker              # Start container
docker restart mqtt-broker            # Restart container
docker rm mqtt-broker                 # Xóa container (phải stop trước)
docker inspect mqtt-broker            # Xem chi tiết
docker stats mqtt-broker              # Resource usage (Ctrl+C để dừng)
docker top mqtt-broker                # Xem processes
docker exec -it mqtt-broker sh        # Truy cập shell (exit để thoát)
```

---

## 3. TEST MQTT

### Subscribe (nhận message)

```powershell
# Basic subscribe
docker run --rm -it eclipse-mosquitto:2 mosquitto_sub -h host.docker.internal -t "test/topic" -u server_user -P server_pass_123 -v

# Subscribe với QoS 1
docker run --rm -it eclipse-mosquitto:2 mosquitto_sub -h host.docker.internal -t "iot/gw/+/telemetry" -u server_user -P server_pass_123 -q 1 -v

# Subscribe broker stats
docker run --rm -it eclipse-mosquitto:2 mosquitto_sub -h host.docker.internal -t '$SYS/#' -u server_user -P server_pass_123 -v
```

### Chuẩn hóa dữ liệu - Publish (Gửi dữ liệu)

```powershell
docker run --rm --network mosquitto_iot-network eclipse-mosquitto:2 `
mosquitto_pub `
-h mqtt-broker `
-t "iot/gw/GW_TEST_001/telemetry" `
-m '{"temp":25}' `
-u gw_test_001 `
-P gw_test_pass `
-i pub_gw_test
```

### Chuẩn hóa dữ liệu - Sub (Lắng nghe dữ liệu)

```powershell
docker run --rm -it --network mosquitto_iot-network eclipse-mosquitto:2 `
mosquitto_sub `
-h mqtt-broker `
-t "iot/gw/GW_TEST_001/telemetry" `
-u server_user `
-P server_pass_123 `
-v `
-i sub_server_telemetry
```

### Publish (gửi message)

```powershell
# Basic publish
docker run --rm -it eclipse-mosquitto:2 mosquitto_pub -h host.docker.internal -t "test/topic" -m "Hello MQTT" -u server_user -P server_pass_123

# Publish với Retained flag
docker run --rm -it eclipse-mosquitto:2 mosquitto_pub -h host.docker.internal -t "iot/gw/GW_001/status" -m '{"status":"ONLINE"}' -u server_user -P server_pass_123 -q 1 -r

# Publish JSON payload
docker run --rm -it eclipse-mosquitto:2 mosquitto_pub -h host.docker.internal -t "iot/gw/GW_TEST_001/telemetry" -m '{"soilMoisture":42.5,"soilTemperature":28.3}' -u server_user -P server_pass_123
```

### Subscribe Flags

| Flag      | Mô tả                          |
|-----------|--------------------------------|
| `-v`      | Verbose (hiện topic + message) |
| `-q 1`    | QoS 1                          |
| `-C 1`    | Nhận 1 message rồi disconnect  |
| `-k 3600` | Keepalive 3600s                |

### Publish Flags

| Flag       | Mô tả                |
|------------|----------------------|
| `-q 1`     | QoS 1                |
| `-r`       | Retained message     |
| `-m "msg"` | Message payload      |
| `-f file`  | Read payload từ file |

---

## 4. USER MANAGEMENT

```powershell
# Tạo user mới (append)
docker run --rm -v A:/iot-land/mosquitto/config:/mosquitto/config eclipse-mosquitto:2 mosquitto_passwd -b /mosquitto/config/passwd new_user new_password

# Tạo file passwd mới (overwrite) - dùng -c
docker run --rm -v A:/iot-land/mosquitto/config:/mosquitto/config eclipse-mosquitto:2 mosquitto_passwd -c -b /mosquitto/config/passwd first_user password

# Xóa user
docker run --rm -v A:/iot-land/mosquitto/config:/mosquitto/config eclipse-mosquitto:2 mosquitto_passwd -D /mosquitto/config/passwd username

# Xem danh sách users
type A:\iot-land\mosquitto\config\passwd
```

### Flags

| Flag | Mô tả                                    |
|------|------------------------------------------|
| `-c` | Create file mới (overwrite)              |
| `-b` | Batch mode (truyền password qua command) |
| `-D` | Delete user                              |

---

## 5. FILES & LOGS

```powershell
# Xem config
docker exec mqtt-broker cat /mosquitto/config/mosquitto.conf

# Xem ACL
docker exec mqtt-broker cat /mosquitto/config/acl.conf

# Xem files trong container
docker exec mqtt-broker ls -la /mosquitto/config
docker exec mqtt-broker ls -la /mosquitto/log

# Tail log file
docker exec mqtt-broker tail -f /mosquitto/log/mosquitto.log
```

---

## 6. NETWORK

```powershell
docker network ls                                    # List networks
docker network inspect mosquitto_iot-network         # Inspect network
docker exec mqtt-broker ping google.com              # Test connectivity
```

---

## 7. VOLUMES

```powershell
docker volume ls                                     # List volumes
docker volume inspect mosquitto_mosquitto_data       # Inspect
docker volume prune                                  # Remove unused
```

---

## 8. BACKUP & RESTORE

```powershell
# Backup config
mkdir A:\iot-land\mosquitto\backup
copy A:\iot-land\mosquitto\config\* A:\iot-land\mosquitto\backup\

# Restore config
copy A:\iot-land\mosquitto\backup\* A:\iot-land\mosquitto\config\
docker-compose restart mosquitto

# Backup persistence data
docker run --rm -v mosquitto_data:/data -v A:/iot-land/mosquitto/backup:/backup alpine tar czf /backup/mosquitto_data.tar.gz -C /data .
```

---

## 9. CLEANUP

```powershell
docker-compose down                   # Stop containers + networks
docker-compose down -v                # + Remove volumes ⚠️
docker container prune                # Remove stopped containers
docker image prune -a                 # Remove unused images
docker system prune -a                # Clean everything ⚠️
```

---

## 10. POWERSHELL HELPERS

Save file `A:\iot-land\mosquitto\mqtt-commands.ps1` rồi load bằng `. .\mqtt-commands.ps1`

```powershell
function mqtt-start {
    cd A:\iot-land\mosquitto
    docker-compose up -d
}

function mqtt-stop {
    cd A:\iot-land\mosquitto
    docker-compose down
}

function mqtt-restart {
    cd A:\iot-land\mosquitto
    docker-compose restart mosquitto
}

function mqtt-logs {
    cd A:\iot-land\mosquitto
    docker-compose logs -f mosquitto
}

function mqtt-status {
    docker ps | findstr mosquitto
}

function mqtt-sub {
    param([string]$topic = "test/topic")
    docker run --rm -it eclipse-mosquitto:2 mosquitto_sub `
        -h host.docker.internal `
        -t $topic `
        -u server_user `
        -P server_pass_123 -v
}

function mqtt-pub {
    param(
        [string]$topic = "test/topic",
        [string]$message = "test"
    )
    docker run --rm -it eclipse-mosquitto:2 mosquitto_pub `
        -h host.docker.internal `
        -t $topic `
        -m $message `
        -u server_user `
        -P server_pass_123
}
```

### Usage

```powershell
# Load
. A:\iot-land\mosquitto\mqtt-commands.ps1

# Dùng
mqtt-start
mqtt-stop
mqtt-restart
mqtt-logs
mqtt-status
mqtt-sub "iot/gw/+/telemetry"
mqtt-pub "test/topic" "Hello World"
```

---

## 📌 TOPICS REFERENCE

| Topic                              | Direction        | Purpose             |
|------------------------------------|------------------|---------------------|
| `app/user/{userId}/command`        | App → Server     | App gửi lệnh        |
| `app/user/{userId}/response`       | Server → App     | Server trả kết quả  |
| `app/user/{userId}/telemetry`      | Server → App     | Push sensor data    |
| `app/user/{userId}/gateway/status` | Server → App     | Gateway status      |
| `iot/gw/{gwId}/cmd`                | Server → Gateway | Điều khiển Gateway  |
| `iot/gw/{gwId}/response`           | Gateway → Server | Gateway ACK         |
| `iot/gw/{gwId}/telemetry`          | Gateway → Server | Sensor data         |
| `iot/gw/{gwId}/status`             | Gateway → Server | Heartbeat           |
| `iot/gw/{gwId}/lwt`                | Broker → Server  | Last Will Testament |

---

## 📌 USERS REFERENCE

| Username        | Password          | Role               |
|-----------------|-------------------|--------------------|
| `server_user`   | `server_pass_123` | Spring Boot Server |
| `gw_test_001`   | `gw_test_pass`    | Gateway Test       |
| `app_test_user` | `app_test_pass`   | App Test           |
