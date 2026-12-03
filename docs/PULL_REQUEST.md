# TH-01–TH-06: Battle, Practice, Community và Ranked demo

Base đề xuất: integration. Compare: challenge-thai. Người duyệt: Bằng.

## Thay đổi
- UI Battle/Practice/Community, điều hướng, kết quả và leaderboard.
- Practice từ Room, lọc deck và kiểm tra quyền sở hữu theo Firebase UID.
- Spring Boot backend riêng, tìm player, public decks, leaderboard, matchmaking, chấm Ranked, cancel/leave/retry.
- Tích hợp integration tại 366a76e, xử lý 19 conflict; bổ sung tài liệu bàn giao.

## Kiểm thử
Build, login, Practice, Community và queue sau tích hợp đã kiểm tra cơ bản. Ranked kết quả và API đã thử ở phiên bản trước tích hợp. Hai Android, retry mất mạng thật, hai UID và persistence RP chưa xác nhận. Xem TH06_TEST_REPORT.md.

## Lưu ý reviewer
Backend demo chưa xác thực, trận đấu trong RAM, dữ liệu seed, UI chưa hoàn toàn giống Figma. Xem KNOWN_LIMITATIONS.md. Kiểm tra diff với integration mới nhất trước khi merge; không force push.
