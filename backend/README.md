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
- May ao Android: dung `http://10.0.2.2:8080` (10.0.2.2 la may tinh chay may ao).
- May that: dung IP LAN cua may chay server, ca hai cung wifi.
- Can them quyen INTERNET va cho phep HTTP (xem phan Android trong huong dan).

## Han che hien tai
- Hang doi ghep tran luu trong bo nho: khoi dong lai server la mat.
- Chua co dang nhap/xac thuc (playerId do app gui len).
- Chua tinh dieu kien thang bang phan tran/thoi gian; RP co dinh +24/-12.