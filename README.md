# AgriConnect Backend

Backend quản lý hệ thống nông nghiệp thông minh IoT: vùng trồng, lô đất, cảm biến, điều khiển máy bơm, lưu trữ dữ liệu lịch sử và giao tiếp thiết bị qua MQTT.

## Công nghệ sử dụng

- Java 21
- Spring Boot 3.5.5 (Web, Security, JWT)
- MyBatis
- MariaDB
- MQTT (Eclipse Paho / Mosquitto)
- Thymeleaf, Bootstrap 5, ApexCharts

## Cấu trúc chính

```
src/main/java/com/iot/iotland/
├── app/             # API dành cho ứng dụng di động (/api/v1/app/**)
├── auth/            # Xác thực, phân quyền, JWT, cấu hình Security
├── common/          # Base entity, enum, exception, response handler, utils
├── dashboard/       # Thống kê tổng quan
├── domain/          # Quản lý vùng trồng (gateway)
├── landplot/        # Quản lý lô đất
├── mqtt/            # Xử lý kết nối, lắng nghe và gửi lệnh MQTT
├── pump/            # Quản lý và điều khiển máy bơm
├── sensor/          # Quản lý cảm biến và ngưỡng cảnh báo
├── sensor_history/  # Lưu trữ và truy vấn lịch sử đo đạc
└── user/            # Quản lý tài khoản người dùng

src/main/resources/
├── mybatis/mapper/  # File XML truy vấn SQL cho từng module
├── static/          # CSS, JS, fonts, images cho giao diện quản trị
└── templates/       # Giao diện quản trị (Thymeleaf)
```

## Chạy dự án

1. Cài đặt JDK 21 và MariaDB.
2. Tạo file cấu hình `src/main/resources/application.yml` (thông tin kết nối database, JWT secret, MQTT broker).
3. Chạy ứng dụng:

```bash
./mvnw spring-boot:run
```

Hoặc build file JAR:

```bash
./mvnw clean package -DskipTests
java -jar target/iot-land-0.0.1-SNAPSHOT.jar
```
