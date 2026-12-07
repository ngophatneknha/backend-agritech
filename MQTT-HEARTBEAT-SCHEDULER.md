# MQTT Heartbeat Scheduler - Tai lieu ban giao

Tai lieu nay tong hop logic heartbeat cho DEVICE STATUS de nguoi vao sau co the nam nhanh.

## 1. Muc tieu

- Server dinh ky kiem tra device/gateway con online hay khong.
- Gui request theo topic:
  - `account/{accountCode}/device/{deviceCode}/req-device-status`
- Cho phan hoi theo topic:
  - `account/{accountCode}/device/{deviceCode}/device-status`
- Neu qua timeout khong co phan hoi:
  - Retry `n` lan
  - Het retry thi publish offline event len:
  - `account/{accountCode}/device/{deviceCode}/pub-device-status`

## 2. Cac file chinh

- Scheduler: `src/main/java/com/iot/iotland/mqtt/MqttDeviceStatusScheduler.java`
- Dong bo cho response: `src/main/java/com/iot/iotland/mqtt/service/DeviceStatusSyncService.java`
- Mapping cap account/device tu DB: `src/main/java/com/iot/iotland/mqtt/mapper/DomainHeartbeatMapper.java`
- Noi signal khi nhan `device-status`: `src/main/java/com/iot/iotland/mqtt/MqttMessageHandler.java`
- Cau hinh runtime: `src/main/resources/application.yml`
- Mapper luu/cap nhat mqtt command: `src/main/resources/mybatis/mapper/mqtt/MqttCommandMapper.xml`

## 3. Luong xu ly tong quat

1. Scheduler chay theo chu ky `mqtt.heartbeat.interval-seconds`.
2. Lay danh sach toan bo cap `(accountCode, deviceCode)` tu DB (`u_domain` join `sys_user`).
3. Moi cap duoc dua vao worker pool de chay song song.
4. Moi task se:
   - Tao payload request:
     - `source = SERVER`
     - `requestDeviceStatus = 1`
     - kem metadata `attempt`, `maxAttempt`, `timestamp`
   - Insert log vao `mqtt_commands` voi status `SENT`.
   - Publish request va cho response trong `response-timeout-seconds`.
5. Neu co response dung topic:
   - update command -> `COMPLETED`.
6. Neu timeout:
   - update command -> `TIMEOUT`.
   - sleep `retry-delay-seconds` roi retry den khi het `retry-count`.
7. Neu het retry van khong co response:
   - publish payload offline len topic `pub-device-status` (`isOnline = 0`)
   - insert 1 command `FAILED` de danh dau da fallback offline.

## 4. Dong bo request/response

`DeviceStatusSyncService` dung `ConcurrentHashMap<responseTopic, CompletableFuture>`:

- `publishAndAwaitStatus(...)`:
  - Dang ky pending theo response topic
  - Publish request
  - `future.get(timeout)`
- `signalStatusResponse(topic, payload)`:
  - Goi tu `MqttMessageHandler.handleConnectStatus(...)`
  - Neu topic khop pending -> complete future

=> Dam bao request cua scheduler cho dung response theo tung device.

## 5. Da luong va hieu nang

Scheduler hien tai dung 2 lop thread:

- 1 scheduler thread (`ScheduledExecutorService`) de kich hoat tung chu ky
- N worker thread (`FixedThreadPool`) de xu ly nhieu cap account/device song song

Cau hinh:

- `mqtt.heartbeat.worker-threads` (mac dinh: `8`)

Khuyen nghi:

- Moi truong nho: `2-4`
- Moi truong vua: `6-10`
- Moi truong lon: can benchmark theo broker + DB + network

## 6. Cau hinh trong application.yml

```yml
mqtt:
  heartbeat:
    enabled: true
    interval-seconds: 3600 # Số giây chạy 1 lần schedule (1h: 60*60)
    response-timeout-seconds: 10 # Timeout khi device không trả lời (10s)
    retry-count: 3 # Số lần retry (3 retry)
    retry-delay-seconds: 10 # Retry cách bao nhiêu giây
    worker-threads: 4 # Luồng chạy tối đa cho các device (4 thread)
    target-account-code: # user code - FOR TEST
    target-device-code: # device code - FOR TEST
```

Y nghia:

- `target-account-code`, `target-device-code`:
  - de trong: chay tat ca cap
  - set gia tri: loc de test 1 cap cu the

## 7. Luu y DB schema quan trong

Trong qua trinh trien khai, DB hien tai KHONG co cac cot:

- `response`
- `error_message`

Vi vay `MqttCommandMapper.xml` da duoc chinh lai de KHONG SELECT/UPDATE 2 cot nay.

Neu sau nay muon luu chi tiet response/error message, can them migration cho bang `mqtt_commands` roi moi mo lai mapper.

## 8. Cac topic thuc te de debug nhanh

Request:
- `account/+/device/+/req-device-status`

Response:
- `account/+/device/+/device-status`

Publish fallback offline:
- `account/+/device/+/pub-device-status`

Log can nhin:
- `Publishing command to TOPIC: account/.../req-device-status`
- `MQTT Received DOMAIN STATUS | Topic: account/.../device-status`
- update `mqtt_commands` thanh `COMPLETED` hoac `TIMEOUT`

## 9. Van de thuong gap

1. Khong thay message tren topic dang sub
- Thuong do scheduler dang chay cap account/device khac.
- Kiem tra log publisher hoac set `target-account-code` + `target-device-code` de test.

2. SQLGrammarException khi update mqtt_commands
- Thuong do mapper dung cot khong ton tai trong DB.
- Doi chieu schema thuc te voi `MqttCommandMapper.xml`.

3. Load cao khi so device lon
- Giam `worker-threads` hoac tang `interval-seconds`.
- Theo doi CPU, pool DB, va broker throughput.

## 10. Checklist handover

- [ ] Xac nhan schema bang `mqtt_commands` dung voi mapper
- [ ] Xac nhan subscriber co lang nghe `device-status`
- [ ] Xac nhan worker thread phu hop tai nguyen server
- [ ] Xac nhan topic mapping account/device dung du lieu DB
- [ ] Xac nhan fallback `pub-device-status` duoc mobile/web consume
