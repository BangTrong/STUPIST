# Hạn chế và hướng phát triển

- Ranked dùng playerId demo do client gửi, chưa xác thực Firebase token ở backend; API score cũ cho phép client gửi điểm. Không dùng production.
- 5 câu Ranked cố định, chưa có timer Ranked, điểm đối thủ realtime hoặc bảng xếp hạng theo tuần.
- Hàng đợi/trận trong RAM; restart mất trận; chưa tự timeout khi app bị kill. Retry không khôi phục trận đã mất.
- RP lưu H2 file qua JPA nhưng cập nhật hai player chưa atomic; cần kiểm thử persistence và transaction.
- Friends chỉ tìm player, chưa có quan hệ bạn bè; Public Decks là dữ liệu seed.
- Practice đọc Room trực tiếp để tránh tác động review state; cần thống nhất interface repository với nhóm. Có dữ liệu mẫu battery trong CardRepositoryImpl; từng thấy deck mới có card mẫu, cần nhóm xác nhận hành vi mong muốn.
- UI bám Figma cơ bản, không hoàn toàn giống thiết kế. Còn kiểm thử dark mode, bàn phím khi điều hướng.
- Chưa kiểm thử hai Android và cách ly hai UID đầy đủ. Xem báo cáo test.
- File ZIP và cấu hình Firebase có sẵn trong lịch sử nhóm; rà soát trước khi công khai repo. Không đưa credentials hoặc database cá nhân vào Git.
