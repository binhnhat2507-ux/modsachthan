# 0.9.0 — BIG UPDATE + BIG FIX

## Giao diện
- Thiết kế lại giao diện sách với nền tối, chữ sáng và độ tương phản cao.
- Nhóm các kỹ năng thành lưới 2×2, đặt điều chỉnh cấp và kích hoạt ngay trong từng thẻ.
- Đổi dãy nút số thành các nút Kho, Trạng thái, Hướng dẫn và Tu luyện có nhãn rõ ràng.
- Làm lại màn hình Tu luyện và Cẩm nang theo cùng phong cách.

## Kỹ năng
- Gỡ bỏ hoàn toàn Đạp Không Mà Đi, phím J và lệnh airwalk.
- Thay Uy Áp bằng Ngưng Đọng Thời Gian: vùng tròn 10–50 block, đóng băng AI và chuyển động của thực thể không phải người chơi trong 20 giây.
- Hồi chiêu Ngưng Đọng Thời Gian: 30 giây sau khi hiệu lực kết thúc.
- Sửa Xé Rách Không Gian: bỏ dò vị trí an toàn và duyệt từng block theo hướng nhìn ngang; block cổng là số 1, chọn 10 sẽ đến đúng block thứ 10 kể cả khi nhìn chéo (1–100).
- Cổng tồn tại 15 giây và vẫn yêu cầu người chơi bước qua.

## Chiến đấu / nội tại
- Mở cấp Sát thương từ x1–x10 lên x1–x30.
- Thêm hệ số sát thương cận chiến x10 khi cầm kiếm và sách ở tay trái.
- Giữ hệ số rìu x3 và các nội tại cũ.

## Build
- Tăng phiên bản mod lên 0.9.0.
- Cập nhật workflow GitHub Actions để build bằng JDK 25 / Gradle 9.9.4 và chỉ xuất JAR chạy game trong artifact.
