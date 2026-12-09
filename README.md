# Caopify

Trình nghe nhạc offline tự làm cho chiếc Xperia 5 V, kèm một con capybara đội mũ xanh sống trong app.

## Cài APK

Vào mục **Releases** của repo, tải file `Caopify-x.y.z.apk` về điện thoại rồi mở ra cài. Máy sẽ hỏi cho phép cài app ngoài Play Store, bấm cho phép là được. Cần Android 10 trở lên.

App nghe nhạc offline cho Xperia 1 V: quét FLAC/MP3 trong máy và thẻ microSD, phát nền, có điều khiển ở màn hình khóa và thông báo, giao diện đen cho màn OLED.

## Cách build

1. Cài Android Studio (bản mới nhất), chọn Open rồi trỏ vào thư mục CaoDAP này.
2. Đợi Gradle sync xong (lần đầu tải khá nhiều thứ, cần mạng).
3. Trên Xperia: bật Developer options, bật USB debugging, cắm cáp vào máy tính, bấm nút Run màu xanh.
   Hoặc Build > Build APK(s), lấy file ở `app/build/outputs/apk/debug/app-debug.apk`, copy vào máy rồi cài tay.

## Tính năng

- Tab Bài hát và Album, ô tìm kiếm theo tên bài, nghệ sĩ, album.
- Phát nền, gapless, trộn bài, lặp (tắt, tất cả, một bài).
- Tự dừng khi rút tai nghe, nhận nút tai nghe và Bluetooth.
- Ảnh bìa lấy từ tag nhúng trong file.
- Equalizer: bấm biểu tượng EQ góc phải màn hình đang phát. Có preset, chỉnh từng dải tần, bass boost, tự lưu cài đặt.

## Nhạc không hiện?

App đọc qua MediaStore của Android. Nếu mới copy nhạc vào mà chưa thấy, mở app Files, hoặc khởi động lại máy để hệ thống quét lại. Thẻ nhớ phải được máy nhận là bộ nhớ ngoài.

## Muốn mở rộng sau này

- Tab theo thư mục: dùng thêm cột `RELATIVE_PATH` của MediaStore.
- Hiện định dạng và bitrate (FLAC 44.1kHz/16bit): đọc `Format` của ExoPlayer qua `onTracksChanged`.
- Playlist và nhớ vị trí phát: lưu vào DataStore hoặc Room.

## Lịch sử phiên bản

- **1.0** Bản concept.
- **1.1** Bản sơ khai: quét nhạc, phát nền, Equalizer.
- **1.2** Sửa lỗi tai nghe và âm lượng, báo phiên nhạc cho app EQ ngoài.
- **1.3** Giao diện kiểu Spotify, đổi tên Caopify, logo capybara, hẹn giờ ngủ.
- **1.3.2** Đổi logo sang capybara dáng nghiêng đội mũ lưỡi trai, hiện version trong app.
- **1.4** EQ 10 dải (31Hz–16kHz) với preset mới, hiện định dạng file đang phát, nối với Cao Launcher.
- **1.5** Gắn sao bài hát, playlist Bài hát yêu thích tự cập nhật, thông báo khi đồng bộ nhạc mới.
- **1.6** Câu nói chạy ngang ở Trang chủ, lấy từ ZenQuotes và tự làm mới.
- **1.6.2** Câu nói hiện từng câu, tự đổi sau 15 giây, vuốt để lướt nhanh, chạm để xem nguyên câu.
- **1.7** Màn hình chào theo buổi và thời tiết, cùng vài easter egg cho ai tò mò.
- **1.7.1** Sửa màn chào, icon trời, chữ chạy và easter egg bị chạy tức thì trên máy đã tắt animation.
- **2.0.0** Đĩa than quay theo nhạc và thú ảo capybara: ăn khi nghe nhạc, xoa bụng khi no, ngủ, đói, mệt, xỉu và tỉnh lại khi bro quay về.
- **2.0.1** Vuốt ngang ở đĩa than hoặc mini player để chuyển bài.
- **2.0.2** Capybara nằm bẹp ngủ khi pause, đồ ăn bày quanh và chồng trên lưng.
- **2.0.3** Capybara có 52 món ăn và gần 400 câu thoại theo giờ, thời tiết, ngày trong tuần và tâm trạng.
- **2.1.0** Thêm rái cá móng vuốt nhỏ cài hoa hướng dương, có cục đá ghiền: ngửa mặt ăn hải sản, đứng dậy hóng, tung hứng đá khi no, cuộn tròn ngủ trên tảng đá. Màn Cài đặt (bánh răng ở Thư viện) để chọn Capybara, Rái cá hoặc Cả hai, icon ngoài màn hình chính đổi theo. Chọn Cả hai thì pause nhạc sẽ thấy hai đứa ngủ chung.
