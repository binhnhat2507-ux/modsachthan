# Báo cáo rà soát OmniBook 0.10.1

Ngày kiểm tra: 2026-12-25
Nguồn kiểm tra: source ZIP 0.10.0 và bản gốc 0.9.1 được cung cấp trong cuộc trò chuyện.

## Đã kiểm tra tĩnh
- Đọc các lớp khởi tạo mod, lệnh, kỹ năng, dữ liệu người chơi, sự kiện server, mixin và màn hình kỹ năng.
- Xác thực cú pháp JSON của toàn bộ 7 tệp tài nguyên/metadata.
- Đối chiếu package Java với đường dẫn thư mục, kiểm tra cân bằng ngoặc của 19 tệp Java và rà soát tham chiếu tài nguyên.
- Đối chiếu các entrypoint và mixin trong metadata với file Java hiện có.
- Đối chiếu lệnh kỹ năng và hằng số thời gian: Truy Vết 50s + CD 20s; Diệt Sát CD 30s; Ẩn Thân 100s + CD 50s; Hồi Phục 200s + CD 50s.
- Kiểm tra đường dẫn texture/icon/model/recipe, nút giao diện, lệnh kỹ năng, codec lưu dữ liệu và cấu hình build/CI.
- Bộ kiểm tra tĩnh sau chỉnh sửa: **91/91 mục đạt, 0 mục thất bại**. Kiểm tra ZIP được chạy lại sau khi đóng gói.

## Sửa trong 0.10.1
- `ArmorStand` là một lớp con của `LivingEntity` trong Minecraft dù không phải sinh vật sống. Bản trước có thể làm phát sáng hoặc tiêu diệt giá treo áo giáp. Bộ lọc mới bỏ qua `ArmorStand` ở cả Truy Vết và Diệt Sát.

## Hành vi đã xác minh qua đọc mã
- Bán kính tìm mục tiêu của Truy Vết và Diệt Sát dùng khoảng cách bình phương 3D, không phải bán kính trụ/cylinder.
- Diệt Sát loại trừ `Player` và `ArmorStand`. Nó vẫn ảnh hưởng đến mob thù địch, động vật, dân làng, thú đã thuần hóa và boss trong vùng.
- Ẩn Thân chặn sát thương từ nguồn đánh dấu `Enemy`, gồm quái thù địch và projectile được sở hữu bởi `Enemy`; không chặn sát thương môi trường hoặc mọi nguồn sát thương ngoài nhóm này.
- Hồi Phục hồi máu ngay lúc dùng, loại hiệu ứng `HARMFUL` ngay và quét lại định kỳ trong thời gian hiệu lực.
- Ba kỹ năng có thời lượng bắt đầu hồi chiêu sau khi thời lượng kết thúc; Diệt Sát là kỹ năng tức thời nên bắt đầu hồi chiêu khi dùng.
- Trạng thái và mốc hồi chiêu mới được lưu bằng persistent player attachment, dùng trường codec mặc định để save cũ thiếu trường vẫn đọc được.

## Chưa thể xác nhận
- Đã chạy `javac` để kiểm tra parser; không thấy chẩn đoán lỗi cú pháp Java. Lệnh không thể biên dịch hoàn chỉnh vì classpath Minecraft/Fabric không có trong môi trường.
- Chưa thực hiện `gradle clean build`, vì môi trường hiện tại chỉ có OpenJDK 21, không có Gradle và không có cache dependency. Project yêu cầu JDK 25.
- Chưa khởi chạy Minecraft 26.2 để kiểm tra mixin injection, giao diện, hiệu ứng và tương tác với mod khác. Vì vậy không thể khẳng định không còn lỗi runtime. Kiểm tra parser/tĩnh không thay thế được build thật hoặc kiểm thử trong game.
- Cần test trên bản sao thế giới: kích hoạt từng kỹ năng, đứng trong Nether/End, chết/respawn, disconnect/reconnect, unload chunk, đổi dimension và kiểm tra cooldown sau khi vào lại.

## Yêu cầu build
- Minecraft 26.2, Fabric Loader 0.20.1, Fabric API 0.161.2+26.2, JDK 25.
- Dùng `build.bat` trên Windows; script tải Gradle 9.9.4 và kiểm tra SHA-256 trước khi giải nén.
