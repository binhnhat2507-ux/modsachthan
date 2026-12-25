# Rà soát giao diện OmniBook 0.10.2

## Phạm vi mã nguồn
- `src/client/java/vn/omnibook/client/OmniBookScreen.java`
- `src/client/java/vn/omnibook/client/SkillConfigScreen.java`
- `src/client/java/vn/omnibook/client/OmniBookInfoScreen.java`

## Những thay đổi
- Panel được giới hạn theo `width`/`height` GUI và căn giữa với lề tối thiểu 6 px khi không gian cho phép.
- Menu chính tự chọn bố cục đầy đủ, compact hai cột, ultra-compact theo chiều cao hoặc micro một cột cho GUI hẹp/thấp.
- Ở bố cục micro thấp, hàng năng lực rút xuống 14 px và nút điều hướng xuống 12 px để không chồng lấn.
- Trang kỹ năng thu tỷ lệ vị trí và chiều cao nút theo panel; nhãn kỹ năng ngắn lại trên panel hẹp.
- Cẩm nang ngắt dòng theo bề rộng, giới hạn tiêu đề và cho phép cuộn bằng con lăn chuột.
- Khi thay đổi kích thước cửa sổ hoặc GUI Scale, `init()` được chạy lại để tính lại vị trí widget.

## Kiểm tra tọa độ tĩnh mẫu

### GUI 320 × 240
- Panel menu: 308 × 228 px, tại (6, 6).
- Menu chính dùng layout compact; 2 hàng điều hướng nằm ở y=186 và y=209, cao 19 px, không vượt panel.
- Trang kỹ năng: panel 308 × 228 px; hàng nút cuối và nút quay lại kết thúc trong panel.
- Cẩm nang: panel 308 × 228 px; các nút dưới cùng nằm trong panel.

### GUI 320 × 180
- Panel menu: 308 × 168 px, tại (6, 6); layout ultra-compact.
- Các thẻ năng lực kết thúc ở offset y=117; hàng điều hướng bắt đầu ở offset y=126, có khoảng cách 9 px.
- Trang kỹ năng: tỷ lệ compact khoảng 0.73; nút quay lại nằm ở offset y=156 với chiều cao 10 px, kết thúc trước cạnh panel ở offset y=166 (panel kết thúc ở y=168).
- Cẩm nang có 4 dòng nội dung hiển thị mỗi lần; phần còn lại cuộn bằng con lăn.

### GUI 320 × 160
- Panel menu: 308 × 148 px, tại (6, 6); dùng layout micro thấp.
- Các hàng năng lực nằm trong khoảng offset y=38–97; điều hướng bắt đầu ở offset y=108 và y=128, không đè lên hàng năng lực và không vượt cạnh panel.
- Trang kỹ năng giữ nút quay lại trong panel nhờ tỷ lệ co theo chiều cao.

## Giới hạn xác minh
Đây là kiểm tra mã nguồn và tính toán tọa độ, không phải ảnh chụp/kiểm thử trực tiếp trong Minecraft. Font, rendering widget và input thực tế cần được xác nhận trong client. Môi trường tạo source không có JDK 25/Gradle/dependency cache nên chưa xác nhận Gradle build; project yêu cầu JDK 25.
