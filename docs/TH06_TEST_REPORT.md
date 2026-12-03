# Báo cáo kiểm thử TH-06

Mốc source tích hợp: 366a76e. Báo cáo tổng hợp từ log và ảnh người thực hiện cung cấp trước đây, không phải kết quả chạy test mới khi tạo tài liệu.

| Kiểm thử | Kết quả | Bằng chứng / giới hạn |
|---|---|---|
| Merge integration | PASS | 19 conflict đã xử lý, merge commit có hai cha, push thành công |
| assembleDebug | PASS | Build bản worktree tích hợp thành công |
| Firebase Login | PASS | Đăng nhập và mở giao diện chính |
| Practice với Room | PASS cơ bản | Deck Test Integration, 5 câu, 1 đúng, 150 điểm |
| Leaderboard | PASS | Hiển thị player/RP từ server |
| Friends | PASS | Tìm Mi/Minh trả kết quả |
| Public Decks | PASS | Ba deck demo hiển thị |
| Ranked queue sau tích hợp | PASS cơ bản | Player 1 chờ đối thủ |
| Ranked kết quả trước tích hợp | PASS demo | Victory +24, Defeat -12; hòa 0 qua API |
| Submit trùng / đổi điểm | PASS API trước tích hợp | Không cộng lại RP; đổi điểm 409 |
| Cancel / leave | PASS API trước tích hợp | Hủy hàng đợi, rời trận không đổi RP |
| Ranked hai Android | CHƯA TEST | Máy không đủ tài nguyên chạy hai emulator |
| Ngắt mạng thật rồi Retry | CHƯA XÁC NHẬN | Có UI retry và kết quả sau đó, chưa đủ bằng chứng tái hiện |
| Cách ly hai Firebase UID | CHƯA TEST | Source có kiểm tra UID; cần test hai tài khoản |
| RP qua restart cùng H2 file | CHƯA TEST | Source dùng H2 file; từng thấy RP về giá trị seed, chưa rõ đường dẫn DB |
| Tạo card thủ công, More/Profile, theme, review toàn luồng | CHƯA TEST ĐẦY ĐỦ | Cần phối hợp thành viên phụ trách |

Không đánh dấu PASS cho kiểm thử chưa chạy. Kiểm thử bổ sung trước khi phát hành: hai client, mất mạng/retry, restart cùng database, hai UID, kiểm tra dark mode và regression.
