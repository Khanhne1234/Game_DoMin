
# Game Dò mìn — Java Project

## Mở và chạy bằng Eclipse

Yêu cầu JDK 17 trở lên. Chọn **File → Import → General → Existing Projects into Workspace**, trỏ tới thư mục dự án `D:/DoMin`, rồi chọn `do-min`. Đây là Java Project thông thường: `src/` chứa mã ứng dụng, `test/` chứa JUnit, `lib/` chứa các JAR. Eclipse tự đọc `.project` và `.classpath`; không cần Maven.

Chạy cấu hình `DoMin.launch` bằng **Run As → Java Application**, hoặc chạy trực tiếp `vn.edu.domin.App`. Giữ **Working directory** là thư mục dự án để ứng dụng đọc `config/database.properties`. Nếu Eclipse từng chạy bản Maven, chọn `DoMin.launch` thay cho cấu hình App cũ và dùng **Project → Clean** để biên dịch lại. Có thể chạy `run.bat` để biên dịch và mở ứng dụng, `build.bat` để chỉ biên dịch, hoặc `test.bat` để chạy toàn bộ JUnit. Cần cấu hình CSDL theo `config/database.properties.example` nếu dùng tài khoản; chế độ khách không cần CSDL.

## Điều hướng một màn hình

Khi vào menu, form đăng nhập được đóng trước khi menu hiện ra. Mở bàn chơi, lịch sử hoặc bảng xếp hạng sẽ đóng cửa sổ menu; khi trở về, menu được khôi phục cùng tài khoản và cấp độ đã chọn. Đăng xuất đóng menu và mở form đăng nhập mới. Trong Eclipse, dừng bản game đang chạy, nhấn F5 rồi chạy lại App.java để dùng thay đổi.

