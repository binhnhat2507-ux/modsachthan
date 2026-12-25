# OmniBook Fabric 26.2 — 0.10.1

## Sửa lỗi sau rà soát
- Truy Vết không còn đánh dấu phát sáng giá treo áo giáp; chỉ tập trung vào sinh vật/người chơi.
- Diệt Sát không còn tiêu diệt giá treo áo giáp; vẫn loại trừ toàn bộ người chơi.
- Đồng bộ phiên bản project, README và tên artifact thành 0.10.1.

## Kiểm tra
- Đã xác thực cấu trúc ZIP, JSON, đường dẫn entrypoint/mixin, và các hằng số thời gian kỹ năng bằng kiểm tra tĩnh.
- Chưa chạy được Gradle compile hoặc thử nghiệm trong Minecraft do môi trường kiểm tra chỉ có JDK 21, không có Gradle/cached dependencies và không có kết nối tải dependency. Cần chạy `build.bat` trên Windows với JDK 25 để xác nhận build thực tế.
