# OmniBook Fabric 26.2 — Big Fix 0.9.1

Mod Minecraft Java Fabric phát triển từ source 0.8.4. Bản 0.9.1 sửa lõi Ngưng Đọng Thời Gian, đồng thời giữ toàn bộ giao diện và tính năng đã có ở 0.9.0.

## Tính năng chính

### Giao diện
- Giao diện chính được bố trí lại thành hai khu vực rõ ràng: hồ sơ nhân vật và năng lực.
- Dùng nền tối, chữ sáng, viền màu theo từng nhóm kỹ năng để tăng độ tương phản.
- Nút tăng/giảm cấp nằm ngay trong thẻ kỹ năng; nút kích hoạt được đặt riêng bên dưới.
- Các nút Kho 1–3, Trạng thái, Hướng dẫn và Tu luyện có tên đầy đủ, không còn dãy nút số khó nhớ.
- Trang Tu luyện hiển thị giá trị bán kính/khoảng cách rõ ràng và có nút chỉnh nhanh ±1, ±10.

### Năng lực cơ bản
- **Sát thương:** chọn x1–x30, kéo dài 500 giây, hồi chiêu 60 giây.
- **Thân pháp:** chọn x1–x5, kéo dài 500 giây, hồi chiêu 60 giây.
- **Khai thác:** chọn x1–x20, kéo dài 500 giây, hồi chiêu 60 giây.
- **Bảo hộ:** miễn sát thương trong 200 giây, hồi chiêu 100 giây.
- Hồi chiêu của từng năng lực độc lập và được lưu theo dữ liệu người chơi.

### Kỹ năng đặc biệt
- **G — Ngưng Đọng Thời Gian:** dùng tick gate gốc của Minecraft để bỏ qua toàn bộ tick của quái thù địch, projectile và TNT trong vùng tròn bán kính 10–50 block. AI, vật lý, vận tốc, fuse TNT, hiệu ứng và bộ đếm nội bộ đều dừng. Động vật, vật phẩm rơi, khung tranh, giá áo giáp và phương tiện thông thường không bị ảnh hưởng; người chơi và mọi entity đang chở người chơi được miễn nhiễm. Hiệu lực 20 giây; hồi chiêu 30 giây sau khi kết thúc, được lưu bền theo dữ liệu người chơi.
- **H — Xé Rách Không Gian:** mở cổng trong 15 giây. Block đích cấu hình 1–100, mặc định 10. Ô block chứa tâm cổng được tính là block số 1; chọn 10 sẽ đến đúng block thứ 10 theo hướng nhìn ngang, kể cả khi nhìn chéo. Không dò mặt đất, va chạm, chất lỏng hay world border.
- **Đạp Không Mà Đi / bay đã được gỡ hoàn toàn**, bao gồm phím tắt và lệnh cũ.

> Lưu ý cổng không gian: theo yêu cầu, điểm đến không được kiểm tra độ an toàn. Cổng có thể đưa người chơi vào khối, chất lỏng, khu vực ngoài ranh giới hoặc vị trí nguy hiểm. Hãy chọn khoảng cách/hướng phù hợp.

### Nội tại khi cầm sách ở tay trái
- Tự nhặt vật phẩm trong phạm vi 6 block (không hút lại vật phẩm do chính người chơi ném).
- Cuốc chim đào nhanh x3.
- Quặng kim cương và quặng vàng cho x10 vật phẩm (không nhân bản block khi dùng Silk Touch).
- Rìu đánh cận chiến nhân sát thương x3.
- **Kiếm đánh cận chiến nhân sát thương x10.**
- Khi mang giày, nhận hiệu ứng Slow Falling.
- Các hệ số sát thương được nhân với nhau. Ví dụ Sát thương x30 + kiếm x10 = x300 sát thương cận chiến trước các cơ chế giảm sát thương khác của Minecraft.

### Kho và sinh tồn
- Kho sách 128 ô trên 3 trang, lưu riêng theo người chơi và không mất khi chết.
- Cận tử: khi sách ở tay trái và nhận đòn chí mạng, người chơi được cứu với nửa tim và bất tử 30 giây. Hồi chiêu 15 phút tính từ khi hiệu ứng kết thúc. Không cứu khỏi hư không hoặc `/kill`.
- Quyển Sách Toàn Năng được cấp khi người chơi vào thế giới lần đầu.

## Phím tắt và lệnh

| Phím/lệnh | Chức năng |
|---|---|
| G | Kích hoạt Ngưng Đọng Thời Gian |
| H | Mở Xé Rách Không Gian |
| Nhấp phải sách | Mở giao diện |
| `/omnibook set damage 1..30` | Chọn hệ số sát thương |
| `/omnibook set speed 1..5` | Chọn cấp thân pháp |
| `/omnibook set mining 1..20` | Chọn cấp khai thác |
| `/omnibook cast damage` | Kích hoạt sát thương |
| `/omnibook cast speed` | Kích hoạt thân pháp |
| `/omnibook cast mining` | Kích hoạt khai thác |
| `/omnibook cast shield` | Kích hoạt bảo hộ |
| `/omnibook cast timestop` | Kích hoạt ngưng đọng thời gian |
| `/omnibook cast rift` | Mở cổng không gian |
| `/omnibook skill timestop 10..50` | Chỉnh bán kính ngưng đọng |
| `/omnibook skill rift 1..100` | Chỉnh khoảng dịch chuyển |
| `/omnibook storage 1..3` | Mở trang kho |
| `/omnibook status` | Xem trạng thái năng lực |

Các năng lực đặc biệt yêu cầu cầm Quyển Sách Toàn Năng ở tay trái.

## Môi trường
- Minecraft Java **26.2**.
- **JDK 25**.
- Fabric Loader **0.20.1**.
- Fabric API **0.161.2+26.2**.
- Fabric Loom **1.17-SNAPSHOT** và Gradle **9.9.4**.

## Build bằng GitHub Actions

Dự án đã cấu hình workflow tại `.github/workflows/build.yml`.

1. Tạo repository GitHub và upload/push toàn bộ thư mục dự án lên repository.
2. Mở tab **Actions**.
3. Chọn workflow **Build OmniBook**.
4. Nhấn **Run workflow** hoặc push commit mới lên repository.
5. Khi job xanh, mở phần **Artifacts** của lần chạy và tải `omni-book-time-stop-bigfix`.
6. Giải nén artifact và dùng file `omni-book-0.9.1.jar` (không dùng file `-sources.jar` nếu có).

Workflow tự cài JDK 25 và Gradle 9.9.4, sau đó chạy `clean build`.

## Cài vào Minecraft

1. Cài Fabric Loader cho Minecraft 26.2.
2. Cài Fabric API `0.161.2+26.2` vào thư mục `.minecraft/mods`.
3. Chép `omni-book-0.9.1.jar` vào cùng thư mục.
4. Khởi chạy profile Fabric 26.2.

## Ghi chú kỹ thuật và kiểm thử 0.9.1

- Đóng băng bằng `TickManager.isEntityFrozen`, không sửa `NoAI`, vị trí hoặc vận tốc nên trạng thái không bị ghi vào NBT của quái.
- Chỉ chọn `Enemy`, `Projectile` và `PrimedTnt`; loại trừ người chơi và toàn bộ cây phương tiện/hành khách có chở người chơi.
- Vùng đang hoạt động được sync tạm thời tới client bằng attachment không persistent; khi hết hiệu lực, đổi dimension, bỏ sách, chết, disconnect hoặc dừng server, trạng thái được xóa.
- Hồi chiêu được lưu trong `OmniBookState.timeStopReadyAt` bằng codec có trường tùy chọn mặc định `0`, tương thích dữ liệu người chơi từ các bản cũ.
- Kiểm tra tĩnh và kiểm tra cấu trúc đã chạy trong môi trường tạo source. Máy chỉnh sửa không có JDK 25, Gradle hoặc kết nối tải dependency nên chưa thể xác nhận Gradle build tại đây. Workflow GitHub Actions tự cài JDK 25/Gradle 9.9.4 để thực hiện compile thật.
- Bản 0.9.1 ngăn phát sinh NoAI bị kẹt mới. Nếu thế giới đã có quái bị lưu `NoAI=true` từ lúc dùng 0.9.0, mod không tự động đổi chúng vì không thể phân biệt an toàn với entity vốn được tạo có chủ đích ở trạng thái không AI.
- Trước khi dùng trong thế giới chính, hãy chạy thử bản JAR trên bản sao thế giới: quái, projectile, TNT, entity đang chở người chơi, unload/reload chunk, disconnect, chết và cooldown sau khi relog.

Cổng không gian vẫn cố ý bỏ kiểm tra an toàn điểm đến theo yêu cầu trước đó.
