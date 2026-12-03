# API Reference

Base URL server: `http://localhost:8080`; Android mặc định `http://127.0.0.1:8080` qua ADB reverse. JSON; POST dùng Content-Type application/json. Không có token xác thực trong API demo.

| Method | Endpoint | Tham số / body | Kết quả |
|---|---|---|---|
| GET | /api/health | Không | status: ok |
| GET | /api/players | query (tùy chọn) | Danh sách player: id, name, level, rp |
| GET | /api/decks/public | Không | id, name, ownerName, cardCount |
| GET | /api/leaderboard | Không | Tối đa 20 player theo RP giảm dần |
| POST | /api/ranked/queue | playerId | waiting hoặc matched |
| GET | /api/ranked/status | playerId | idle, waiting hoặc matched; matchId, opponentId, opponentName khi matched |
| POST | /api/ranked/cancel | playerId | idle nếu hủy hàng đợi; không hủy trận đang diễn ra |
| GET | /api/ranked/questions | matchId, playerId | questions: prompt, options; không gửi đáp án đúng |
| POST | /api/ranked/answers | matchId, playerId, answers | Chấm 5 đáp án (index 0–3), 100 điểm/câu đúng |
| GET | /api/ranked/result | matchId, playerId | waiting_for_opponent, finished hoặc cancelled |
| POST | /api/ranked/result | matchId, playerId, score | API cũ cho demo; không dùng để xác thực điểm thật |
| POST | /api/ranked/leave | matchId, playerId | cancelled nếu chưa kết thúc; không đổi RP |

Khi finished: scoreA, scoreB, yourScore, opponentScore, yourRpChange. Thắng +24, thua -12, hòa 0; RP không âm. Gửi lại cùng điểm không cộng RP lần nữa; điểm khác trả 409. Player sai: 400; trận không tồn tại: 404; không tham gia trận: 403. Kiểm tra số lượng và index đáp án: 400.

## Thử bằng PowerShell (server demo riêng)

```powershell
$b = 'http://localhost:8080'
function PostApi($path, $body) {
    Invoke-RestMethod -Method Post -Uri "$b$path" -ContentType 'application/json' -Body ($body | ConvertTo-Json -Compress)
}
Invoke-RestMethod "$b/api/health"
Invoke-RestMethod "$b/api/players"
PostApi '/api/ranked/queue' @{playerId=1}
$m = PostApi '/api/ranked/queue' @{playerId=2}
$id = $m.matchId
Invoke-RestMethod "$b/api/ranked/questions?matchId=$id&playerId=1"
PostApi '/api/ranked/answers' @{matchId=$id;playerId=1;answers=@(0,1,2,3,0)}
PostApi '/api/ranked/answers' @{matchId=$id;playerId=2;answers=@(1,1,2,3,0)}
Invoke-RestMethod "$b/api/ranked/result?matchId=$id&playerId=1"
```

Chỉ chạy khi hai ID demo tồn tại và đang rảnh, không có người khác dùng chung. Ví dụ làm thay đổi RP thật trong database demo. Không dùng matchId cố định.
