# 0.9.1 — TIME STOP ENGINE BIGFIX

## Ngưng Đọng Thời Gian
- Thay cơ chế `setNoAi(true)` + lưu vị trí/vận tốc trong RAM bằng tick gate gốc `TickManager.isEntityFrozen`.
- Không sửa NoAI, velocity, position hoặc NBT của entity; chunk unload/reload và crash không để lại trạng thái đóng băng vĩnh viễn.
- Chỉ đóng băng các mục tiêu `Enemy`, `Projectile` và `PrimedTnt`.
- Không đóng băng người chơi hoặc entity có player passenger, gồm cả phương tiện/mount đang chở người chơi.
- Đồng bộ vùng đóng băng sang mọi client bằng `TimeStopSync` attachment không persistent để chuyển động nhìn thấy cũng dừng.
- Dọn trạng thái khi hết giờ, chủ nhân chết, bỏ sách khỏi tay trái, đổi dimension, disconnect hoặc server dừng.
- Chuyển cooldown từ map RAM sang `OmniBookState.timeStopReadyAt`, lưu bằng persistent attachment và giữ tương thích file player-data cũ qua codec optional field.
- Thêm trạng thái cooldown vào `/omnibook status`.

## Tương thích và build
- Giữ nguyên giao diện, cổng không gian, rìu, kiếm, kho và các năng lực đã có ở 0.9.0.
- Nâng phiên bản mod lên 0.9.1.
- Cập nhật artifact GitHub Actions thành `omni-book-time-stop-bigfix`.

## Kiểm thử
- Đã rà soát cấu trúc Java, tham chiếu cũ và JSON mixin.
- Chưa thể chạy Gradle build trong môi trường chỉnh sửa vì không có JDK 25/Gradle và không thể tải dependency; cần xác nhận build bằng GitHub Actions.

- Bổ sung loại trừ theo root vehicle để không đóng băng nhầm entity nằm trong chuỗi phương tiện/hành khách có người chơi.
