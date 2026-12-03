# StudyPulse Backend — TH-05 / TH-06

Spring Boot 3.3.5, Java 17+, Maven 3.9+; H2 file database. Chạy từ thư mục backend để giữ đúng đường dẫn dữ liệu.

```powershell
cd C:\Users\STUPIST\backend
mvn -v
mvn spring-boot:run
```

Terminal khác:
```powershell
Invoke-RestMethod http://localhost:8080/api/health
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices
& $adb reverse tcp:8080 tcp:8080
cd C:\Users\STUPIST
.\gradlew.bat installDebug
```

Android mặc định dùng http://127.0.0.1:8080 qua ADB reverse. Với nhiều thiết bị, dùng `adb -s SERIAL reverse tcp:8080 tcp:8080` cho từng thiết bị. Với LAN tin cậy, có thể build ` .\gradlew.bat installDebug -PbackendUrl=http://192.168.1.10:8080` (thay IP ví dụ bằng IP máy server; kiểm tra firewall và HTTP debug). Không commit IP cá nhân. Không mở server demo ra Internet.

H2: `backend/data/studypulse.mv.db` khi chạy từ backend. RP được ghi qua JPA; hàng đợi và trận đấu chỉ nằm trong RAM. Không xóa database để xử lý lỗi kết nối. API chi tiết: [API_REFERENCE](../docs/API_REFERENCE.md). Kiểm thử: [TH06_TEST_REPORT](../docs/TH06_TEST_REPORT.md).

## Ghi chú lịch sử triển khai

# StudyPulse backend (Spring Boot) - TH-05

Server rieng cho Battle Ranked va Community online. KHONG nam trong `app/`.

## Yeu cau
- JDK 17 tro len
- Maven 3.9+ (hoac mo thu muc `backend` bang IntelliJ IDEA / chay `mvn`)

## Chay server
```
cd backend
mvn spring-boot:run
```
Server chay tai http://localhost:8080 . Du lieu luu o `backend/data/` (H2, tu tao).

## API
| Method | Duong dan | Mo ta |
|---|---|---|
| GET | /api/health | Kiem tra server song |
| GET | /api/players?query=al | Tim nguoi choi theo ten |
| GET | /api/decks/public | Danh sach deck cong khai |
| GET | /api/leaderboard | Top 20 theo RP |
| POST | /api/ranked/queue | Body `{"playerId":1}`: vao hang doi, tra `waiting` hoac `matched` |
| GET | /api/ranked/status?playerId=1 | Hoi trang thai ghep tran |
| POST | /api/ranked/result | Body `{"matchId":1,"playerId":1,"score":320}`: gui diem; du 2 nguoi se tinh RP |

## Thu nhanh
```
curl http://localhost:8080/api/health
curl "http://localhost:8080/api/players?query=al"
```

## Android goi server
- Current Android demo uses `http://127.0.0.1:8080` with `adb reverse tcp:8080 tcp:8080`. Keep Spring Boot running.
- Physical device: use USB debugging and ADB reverse, or explicitly configure the base URL for LAN testing.
- Can them quyen INTERNET va cho phep HTTP (xem phan Android trong huong dan).

## Han che hien tai (ghi chu lich su)
- Hang doi ghep tran luu trong bo nho: khoi dong lai server la mat.
- Chua co dang nhap/xac thuc (playerId do app gui len).
- Chua tinh dieu kien thang bang phan tran/thoi gian; RP co dinh +24/-12.

## Ranked stage 2
- POST /api/ranked/cancel: body {"playerId":1}; only cancels waiting, not active matches.
- GET /api/ranked/result?matchId=1&playerId=1: poll result.
- Repeated identical scores return existing result; changed scores return HTTP 409.
- Demo IDs are not authenticated. Match state is in memory; RP updates are not atomic across both players.
- Android debug via ADB reverse: adb reverse tcp:8080 tcp:8080; use http://127.0.0.1:8080.


## Stage 4 demo quiz
- GET /api/ranked/questions?matchId=1&playerId=1
- POST /api/ranked/answers with {"matchId":1,"playerId":1,"answers":[0,1,2,3,0]}
- GET /api/ranked/result?matchId=1&playerId=1
- Fixed shared demo questions; 100 points per correct answer. Legacy result POST remains for demo testing only; no authentication.


## Stage 6
- POST /api/ranked/leave: {"matchId":123,"playerId":1}. Cancels unfinished match without RP change.
- Retry answers after temporary network loss; server restart loses in-memory matches.
- No automatic timeout, Firebase authentication, or crash recovery. Demo only.

## TH-06 handover
- Verify health, matchmaking, quiz, result, leave, retry, Practice and Community before PR.
- Match IDs are server-generated; use the returned ID, not a fixed example.
- Demo accounts and fixed questions only; no Firebase identity validation, no crash timeout, no recovery after server restart.
