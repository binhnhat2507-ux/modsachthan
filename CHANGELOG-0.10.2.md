# OmniBook Fabric 26.2 — 0.10.2

## Sửa giao diện tràn màn hình
- Menu chính tự chuyển giữa bố cục đầy đủ, compact, ultra-compact và micro; trên GUI thấp/hẹp, các hàng năng lực và nút điều hướng được thu nhỏ để tránh đè lên nhau.
- Thẻ năng lực trong bố cục gọn thu nhỏ và giữ các nút tăng/giảm/kích hoạt bên trong thẻ.
- Trang Kỹ năng đặc biệt chuyển sang bố cục dọc gọn, co khoảng cách và chiều cao nút theo chiều cao panel; các nút điều khiển và kích hoạt vẫn nằm trong panel.
- Trang Hướng dẫn giới hạn chiều rộng dòng, tự ngắt dòng và cho phép cuộn nội dung bằng con lăn chuột.
- Các panel được căn giữa và tính lại kích thước khi Minecraft thay đổi kích thước cửa sổ/GUI Scale.

## Kiểm tra
- Kiểm tra tọa độ tĩnh ở GUI 320 × 240, 320 × 180 và 320 × 160, cùng các nhánh bố cục gọn.
- Rà cú pháp cấu trúc và cân bằng ngoặc của ba lớp màn hình đã sửa.
- Chưa chạy Gradle build hoặc thử trực tiếp trong Minecraft do môi trường hiện tại chỉ có JDK 21; project yêu cầu JDK 25 và cần tải dependency Gradle/Minecraft.
