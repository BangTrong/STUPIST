# Hướng dẫn Battle / Practice / Community

Phạm vi TH-01 đến TH-06, nhánh challenge-thai, mốc tích hợp 366a76e.

- UI Android: `presentation/challenge`, `presentation/online`; điều hướng bằng Fragment và BattleNav.
- Practice: Battle → Practice → chọn deck của tài khoản đang đăng nhập. DeckPickerFragment lọc theo Firebase UID; RoomCardSource kiểm tra quyền sở hữu deck, bỏ card thiếu front/back, chỉ đọc Room và không ghi review state. QuizGenerator cần ít nhất 4 đáp án khác nhau, tối đa 10 câu. PracticeSession chấm 100 điểm/câu đúng + tối đa 50 điểm thưởng thời gian, 15 giây/câu; sai hoặc hết giờ 0.
- Ranked: Battle → chọn player demo → FindingOpponentFragment → ghép trận → RankedQuizFragment → kết quả. Hai player dùng cùng 5 câu hỏi; server chấm 100 điểm/câu. Không dùng điểm Practice cho Ranked. Có hủy tìm, rời trận và retry lỗi kết nối.
- Community: Friends tìm tên player; Public Decks hiển thị danh sách server; Leaderboard xếp theo RP. Không phải hệ thống kết bạn/chia sẻ deck thật.
- BackendRepository dùng BuildConfig.BACKEND_URL, HttpURLConnection, timeout 15 giây; gọi trên luồng nền. Backend Spring Boot tách khỏi app, JPA/H2 cho player và public deck; trận đấu trong bộ nhớ.

Tham khảo API_REFERENCE.md và KNOWN_LIMITATIONS.md.
