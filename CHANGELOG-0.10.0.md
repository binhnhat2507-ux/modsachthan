# OmniBook 0.10.0

## Kỹ năng đặc biệt mới
- **Truy Vết:** phát sáng sinh vật sống trong hình cầu 3D bán kính 50 block quanh người dùng trong 50 giây; hồi chiêu 20 giây sau khi hiệu lực kết thúc.
- **Diệt Sát:** tiêu diệt sinh vật sống trong hình cầu 3D bán kính 50 block; loại trừ tất cả người chơi; hồi chiêu 30 giây.
- **Ẩn Thân:** tàng hình và miễn sát thương từ quái thù địch (kể cả projectile do quái thù địch sở hữu) trong 100 giây; hồi chiêu 50 giây sau khi hiệu lực kết thúc.
- **Hồi Phục:** hồi đầy máu khi kích hoạt, loại bỏ hiệu ứng bất lợi và tiếp tục thanh tẩy hiệu ứng bất lợi trong 200 giây; hồi chiêu 50 giây sau khi hiệu lực kết thúc.

## Kỹ thuật
- Thời gian hiệu lực và hồi chiêu của bốn kỹ năng mới được lưu bằng attachment riêng có codec persistent/sync, giữ tương thích dữ liệu người chơi từ bản cũ.
- Thêm lệnh `/omnibook cast tracking|execution|stealth|restore` và alias tiếng Việt không dấu.
- Mở rộng màn hình Kỹ năng Đặc biệt với nút kích hoạt và trạng thái thời gian còn lại.
