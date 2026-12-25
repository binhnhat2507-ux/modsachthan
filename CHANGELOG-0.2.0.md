# Omni Book 0.2.0 — sửa lỗi và ổn định hóa

- Chuyển xử lý bất tử sang `LivingEntity.hurtServer` tại HEAD; bỏ mixin Entity cũ.
- Nhân các item entity loot thực tế x10 thay vì gọi lại loot table; giữ nguyên roll Fortune và không nhân khối quặng Silk Touch.
- Chỉ nhân diamond, raw gold và gold nugget để không nhân nhầm item rơi gần khu vực đào.
- Cập nhật Fabric Loom 1.17-SNAPSHOT, Gradle 9.5.1 và dùng `modImplementation` cho Fabric Loader/API.
- Cập nhật build script và tên artifact thành `omni-book-0.2.0.jar`.

## Giới hạn xác minh

Đã kiểm tra JSON, tham chiếu mixin, cấu hình build và cấu trúc mã nguồn. Chưa chạy được Gradle build hoặc Minecraft integration test trong môi trường tạo gói vì chỉ có Java 21, không có Gradle và không có mạng để tải JDK 25/toolchain.
