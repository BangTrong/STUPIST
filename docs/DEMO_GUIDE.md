# Kịch bản demo

1. Chuẩn bị server và Android theo backend/README.md; kiểm tra health.
2. Đăng nhập Firebase, tạo hoặc chọn deck có ít nhất 4 mặt sau khác nhau; chuẩn bị dữ liệu trước buổi demo.
3. Mở Battle → Practice, trả lời câu hỏi, trình bày điểm và kết quả.
4. Mở Community → Friends, tìm Minh; mở Public Decks; mở Leaderboard.
5. Ranked: chọn hai player demo khác nhau trên hai thiết bị nếu có. Ghép trận, trả lời 5 câu, xem kết quả và RP. Nếu chỉ có một thiết bị, dùng API PowerShell làm đối thủ demo (nói rõ đây không phải kiểm thử hai Android). Có thể dùng ID 2 để queue và submit answers trong API_REFERENCE.md, lấy matchId trả về.
6. Trình bày hủy tìm hoặc leave; không thử restart server giữa trận trong demo chính.
7. Kết luận: Practice dùng Room theo UID; Ranked và Community dùng backend demo, chưa phải production.

Nếu không kết nối: kiểm tra server, adb devices, adb reverse --list, backend URL, firewall nếu LAN. Không xóa H2 hoặc reset Git.
