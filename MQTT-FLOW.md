# MQTT Flow Documentation

## 📡 TOPICS

| Topic | Mô tả | Publisher | Subscriber |
|-------|-------|-----------|------------|
| `account/{account_id}/device/{device_id}/sensor/{sensor_id}/data` | Sensor gửi data | DOMAIN/GATEWAY | SERVER |
| `account/{account_id}/device/{device_id}/sensor/{sensor_id}/request-status` | Yêu cầu trạng thái | MOBILE/WEB | SERVER |
| `account/{account_id}/device/{device_id}/sensor/{sensor_id}/response-status` | Trả trạng thái | SERVER/GATEWAY | SERVER/MOBILE |

---

## 📥 PAYLOAD - MOBILE/WEB GỬI

### Request Status
**Topic:** `account/{account_id}/device/{device_id}/sensor/{sensor_id}/request-status`

```json
{
  "action": "GET_STATUS"
}
```
> Payload có thể rỗng hoặc tùy ý, Server sẽ parse topic để lấy thông tin.

---

## 📥 PAYLOAD - DOMAIN/GATEWAY GỬI

### Sensor Data
**Topic:** `account/{account_id}/device/{device_id}/sensor/{sensor_id}/data`

```json
{
  "sensor_id": "DM$1765705990724$13$002",
  "data": {
    "soil_temp": 26.3,
    "soil_hum": 67,
    "ph": 6.4,
    "ec": 1.15,
    "n": 12,
    "p": 12,
    "k": 12,
    "air_temp": 30.1,
    "air_hum": 72
  },
  "battery": 82,
  "rssi": -75
}
```

### Response Status
**Topic:** `account/{account_id}/device/{device_id}/sensor/{sensor_id}/response-status`

```json
{
  "isOnline": true,
  "battery": 82,
  "status": true,
  "schedule": {
    "startTime": "2026-03-12T08:00:00",
    "endTime": "2026-03-12T18:00:00",
    "action": "TURN_ON"
  }
}
```
> `status`: `true` = đang hoạt động/schedule, `false` = không hoạt động

---

## 📤 RESPONSE - SERVER TRẢ VỀ

### Thành công
**Topic:** `account/{account_id}/device/{device_id}/sensor/{sensor_id}/request-status`

```json
{
  "source": "SERVER",
  "response": "RESPONSE_STATUS",
  "accountCode": "US$1765705990724$13",
  "deviceCode": "DM$1765705990724$13",
  "sensorCode": "DM$1765705990724$13$002",
  "data": {
    "isOnline": true,
    "battery": 82,
    "status": true
  },
  "timestamp": "2026-03-11T23:07:15.512",
  "statusGateway": "DOMAIN_WORKING"
}
```

### Lỗi
```json
{
  "source": "SERVER",
  "response": "RESPONSE_STATUS",
  "accountCode": "US$1765705990724$13",
  "deviceCode": "DM$1765705990724$13",
  "sensorCode": "DM$1765705990724$13$002",
  "data": "Sensor response is null or error",
  "timestamp": "2026-03-11T23:07:15.512",
  "error": "DOMAIN OR SERVER IS ERROR, PLEASE CHECK GATEWAY CONNECTION OR CONTACT SUPPORT",
  "statusGateway": "DOMAIN_UNDEFINED"
}
```

---

## 🔄 FLOW DIAGRAM

```
┌──────────────┐                    ┌──────────────┐                    ┌──────────────┐
│  MOBILE/WEB  │                    │    SERVER    │                    │   GATEWAY    │
└──────┬───────┘                    └──────┬───────┘                    └──────┬───────┘
       │                                   │                                   │
       │ ─── request-status ─────────────► │                                   │
       │                                   │ ─── response-status ────────────► │
       │                                   │                                   │
       │                                   │ ◄── response-status (data) ────── │
       │ ◄── request-status (response) ─── │                                   │
       │                                   │                                   │
```

---

## ⚠️ LƯU Ý

- Field `"source": "SERVER"` dùng để tránh infinite loop (Server tự skip message của chính nó)
- `statusGateway`: `DOMAIN_WORKING` | `DOMAIN_UNDEFINED`
- MOBILE/WEB subscribe topic `request-status` để nhận response từ Server
