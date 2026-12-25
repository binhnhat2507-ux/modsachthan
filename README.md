# Quyển Sách Toàn Năng — Fabric 26.2

Mod Minecraft Java sử dụng Fabric, mục tiêu Minecraft **26.2** và **Java 25**.

## Tính năng

- Người chơi được cấp một Quyển Sách Toàn Năng khi lần đầu vào thế giới. Mod ưu tiên đặt sách vào ô trống trên thanh công cụ.
- Nhấp chuột phải vào sách để mở giao diện điều khiển.
- **Sức mạnh:** chọn x1–x10, hoạt động 500 giây, hồi chiêu 60 giây.
- **Thân pháp:** chọn x1–x5, hoạt động 500 giây, hồi chiêu 60 giây.
- **Khai thác:** chọn x1–x20, hoạt động 500 giây, hồi chiêu 60 giây.
- **Bảo hộ:** bất tử trước sát thương trong game trong 200 giây, hồi chiêu 100 giây.
- Hồi chiêu của từng năng lực độc lập; thời gian được lưu theo dữ liệu người chơi.
- **Cận tử:** khi sách ở tay trái và nhận sát thương chí mạng, người chơi không chết, máu về đúng 1 (nửa tim) và bất tử 30 giây. Hồi chiêu 15 phút, tính từ khi hết 30 giây. Không có tác dụng với hư không và `/kill`.
- Nút **GIỚI THIỆU** trong sách mở các trang mô tả tính năng.
- **Kho sách 128 ô:** mở bằng nút KHO 1–3 (3 trang: 54 + 54 + 20 ô), giao diện rương. Đồ được lưu theo từng người chơi và không mất khi chết.
- **Giao diện sách 0.6.0 (giữ nguyên):** bố cục hai trang mở như cổ thư; trang trái là hồ sơ nhân vật (máu, giáp, tốc độ, kinh nghiệm và trạng thái Cận tử), trang phải là bốn thẻ kỹ năng có màu nhận diện, cấp độ, trạng thái/hồi chiêu và nút kích hoạt. Các nút trang phía dưới mở ba trang kho, trạng thái và cẩm nang.
- Khi sách ở tay trái:
  - Tự nhặt vật phẩm rơi trong phạm vi 6 ô (trừ đồ người chơi tự ném).
  - Cuốc chim đào nhanh x3.
  - Quặng kim cương và quặng vàng (bao gồm các biến thể trong tag quặng của Minecraft) cho x10 vật phẩm.
  - Rìu gây x3 sát thương cận chiến.
  - Khi mang giày, người chơi có hiệu ứng Slow Falling.
- Các hệ số sát thương nhân với nhau. Ví dụ năng lực Sức mạnh x10 + rìu x3 khi sách ở tay trái = x30 sát thương cận chiến.
- Khi chết, sách rơi tại vị trí chết. Nếu bật `keepInventory`, mod chủ động tách sách khỏi hành trang và thả xuống đất.
- Thanh action-bar HUD tự cập nhật trạng thái và đồng hồ đếm ngược khi năng lực hoạt động hoặc hồi chiêu. Có lệnh `/omnibook status` để xem chi tiết; các lệnh cấu hình cũng có sẵn bên dưới.

## Yêu cầu

- Minecraft Java **26.2**.
- Java Development Kit **25** (JDK 25), không chỉ JRE.
- Fabric Loader **0.20.1** trở lên.
- Fabric API **0.161.2+26.2**.

## Build trên Windows

1. Cài JDK 25 và đặt `JAVA_HOME` trỏ tới thư mục JDK 25. Đảm bảo `java -version` hiển thị phiên bản 25 trở lên.
2. Giải nén thư mục dự án.
3. Nhấp đúp `build.bat` hoặc chạy `build.bat` trong PowerShell/CMD.
4. Lần đầu chạy, script sẽ tự tải Gradle 9.9.4 vào thư mục `.tools` rồi biên dịch.
5. Nếu build thành công, file JAR xuất hiện trong `build\libs\`.

## Cài vào Minecraft

1. Cài Fabric Loader cho Minecraft 26.2.
2. Đặt Fabric API đúng phiên bản 26.2 vào thư mục `.minecraft\mods`.
3. Chép `omni-book-0.8.4.jar` từ `build\libs` vào `.minecraft\mods`.
4. Mở launcher bằng profile Fabric 26.2.

## Lệnh dự phòng / kiểm tra

- `/omnibook set damage 1..10`
- `/omnibook set speed 1..5`
- `/omnibook set mining 1..20`
- `/omnibook cast damage`
- `/omnibook cast speed`
- `/omnibook cast mining`
- `/omnibook cast shield`
- `/omnibook status`
- `/omnibook storage 1..3`

Thông thường có thể thao tác qua giao diện sách mà không cần nhập lệnh.

## Ghi chú bản dựng

Xem CHANGELOG-0.8.4.md. Bản 0.8.0 bổ sung ba kỹ năng tu luyện. Cần build bằng JDK 25 và thử trong Minecraft 26.2 trước khi xác nhận hoạt động thực tế.


## Kỹ năng tu luyện (0.8.0)
- Cầm Quyển Sách Toàn Năng ở tay trái để sử dụng kỹ năng.
- `G`: Uy Áp; `H`: Xé Rách Không Gian; `J`: Đạp Không Mà Đi.
- Mở sách, bấm nút `TU LUYỆN` để dùng kỹ năng và chỉnh bán kính Uy Áp và khoảng cách cổng.
- Lệnh dự phòng: `/omnibook skill uyap <10..40>` và `/omnibook skill rift <10..100>`.
