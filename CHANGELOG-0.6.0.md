# OmniBook 0.6.0

## Thiết kế lại giao diện sách

- Thay bảng nút cũ bằng giao diện sách mở hai trang, phong cách giấy da và bìa da với viền vàng.
- Trang trái hiển thị hồ sơ người chơi: chữ cái đại diện, tên, trạng thái thức tỉnh, máu, giáp, tốc độ, cấp kinh nghiệm và trạng thái Cận tử.
- Trang phải hiển thị bốn thẻ kỹ năng: Sức mạnh, Thân pháp, Khai thác và Bảo hộ; mỗi thẻ có màu nhận diện, cấp độ/thời lượng, trạng thái sẵn sàng hoặc hồi chiêu và nút kích hoạt.
- Giữ các thao tác tăng/giảm cấp độ và gửi lệnh về máy chủ; không thay đổi luật chơi hoặc dữ liệu lưu.
- Thêm điều hướng sáu trang: trang chính, ba trang kho, trạng thái và cẩm nang.
- Thiết kế lại cẩm nang theo cùng phong cách giấy da.
- Cập nhật phiên bản mod và tên JAR dự kiến thành `0.6.0`.

## Kiểm thử

- Đã kiểm tra tĩnh mã giao diện và đối chiếu tên API render với mô hình `GuiGraphicsExtractor` / `Screen.extractRenderState` của Minecraft 26.2.
- Chưa thể chạy Gradle build trong môi trường tạo bản này: môi trường hiện có Java 21, trong khi dự án yêu cầu JDK 25; không có Gradle cài sẵn.
- Chưa chạy trong Minecraft 26.2. Cần kiểm tra kích thước GUI, vị trí nút, font tiếng Việt và thao tác kho/skill trong game.
