
# Game Dò mìn — Java Project

## Mở và chạy bằng Eclipse

Yêu cầu JDK 17 trở lên. Chọn **File → Import → General → Existing Projects into Workspace**, trỏ tới thư mục dự án `D:/DoMin`, rồi chọn `do-min`. Đây là Java Project thông thường: `src/` chứa mã ứng dụng, `test/` chứa JUnit, `lib/` chứa các JAR. Eclipse tự đọc `.project` và `.classpath`; không cần Maven.

Chạy cấu hình `DoMin.launch` bằng **Run As → Java Application**, hoặc chạy trực tiếp `vn.edu.domin.App`. Giữ **Working directory** là thư mục dự án để ứng dụng đọc `config/database.properties`. Nếu Eclipse từng chạy bản Maven, chọn `DoMin.launch` thay cho cấu hình App cũ và dùng **Project → Clean** để biên dịch lại. Có thể chạy `run.bat` để biên dịch và mở ứng dụng, `build.bat` để chỉ biên dịch, hoặc `test.bat` để chạy toàn bộ JUnit. Cần cấu hình CSDL theo `config/database.properties.example` nếu dùng tài khoản; chế độ khách không cần CSDL.

## Điều hướng một màn hình

Khi vào menu, form đăng nhập được đóng trước khi menu hiện ra. Mở bàn chơi, lịch sử hoặc bảng xếp hạng sẽ đóng cửa sổ menu; khi trở về, menu được khôi phục cùng tài khoản và cấp độ đã chọn. Đăng xuất đóng menu và mở form đăng nhập mới. Trong Eclipse, dừng bản game đang chạy, nhấn F5 rồi chạy lại App.java để dùng thay đổi.

## Bật quản trị trên MariaDB hoặc MySQL

1. **Cài mới** bằng cách nhập [schema.sql](sql/schema.sql). Với **CSDL do_min đang dùng**, sao lưu rồi nhập [upgrade-admin.sql](sql/upgrade-admin.sql). Script nâng cấp giữ tài khoản và kết quả, đồng thời chuyển cột thử nghiệm `locked` sang `is_locked` nếu cần. Có thể chạy lại script.
2. Dùng [create-app-user.sql.example](sql/create-app-user.sql.example) cho tài khoản JDBC của game. Khi nâng cấp, kiểm tra bằng `SHOW GRANTS` trên từng tài khoản `domin_app` thực tế. Nếu còn quyền `INSERT` ở cấp database hoặc cấp bảng, thu hồi quyền rộng đó trước khi cấp lại `INSERT` theo cột. Giữ quyền đọc để đăng nhập, xem lịch sử và xếp hạng.
3. Dùng [create-admin-user.sql.example](sql/create-admin-user.sql.example) để tạo tài khoản JDBC quản trị. Sao chép [mẫu cấu hình admin](config/database-admin.properties.example) thành `config/database-admin.properties` trên máy admin. Điền mật khẩu đã chọn. Có thể chỉ định đường dẫn khác bằng `-Ddomin.admin.config=...`.
4. Đăng ký tài khoản trong game. Bằng tài khoản quản trị CSDL, kiểm tra tên rồi chạy câu `UPDATE` mẫu ở cuối tệp cấp quyền admin. Đăng nhập lại bằng mật khẩu game của tài khoản đó để mở quản trị.

Game dùng chung form tài khoản. `PLAYER` đi vào menu, còn `ADMIN` mở cửa sổ ba tab **Tổng quan**, **Người chơi** và **Kết quả ván chơi**. Admin có thể khóa đăng nhập của người chơi và ẩn hoặc khôi phục thành tích. Ván ẩn vẫn được giữ trong lịch sử. Dự án có 9 giao diện khi tính theo chức năng và 5 lớp cửa sổ Swing.

Giữ hai tệp cấu hình thật ngoài Git. Cài cấu hình JDBC quản trị trên máy dành cho admin. Cả hai lớp cửa sổ Swing kết nối trực tiếp tới CSDL qua JDBC, nên quyền của tài khoản JDBC gắn với nơi giữ thông tin kết nối.

## Cấu trúc dự án

```text
src/vn/edu/domin/
├── App.java       Điểm khởi động Swing
├── model/         Bàn, ô, độ khó, luật chơi, tài khoản và vai trò
├── ui/            Form đăng nhập, menu, bàn chơi, kết quả và quản trị
├── data/          Kết nối JDBC và các truy vấn tài khoản, kết quả, quản trị
├── security/      Băm và xác minh mật khẩu PBKDF2
└── service/       Kiểm tra dữ liệu nhập
test/             JUnit cho luật chơi, Swing và tích hợp JDBC
sql/              Tạo bảng, nâng cấp dữ liệu cũ và cấp quyền JDBC
config/           Mẫu cấu hình kết nối game và quản trị
lib/              Thư viện Swing, JDBC và JUnit
docs/             Báo cáo, sơ đồ, kiểm thử và sổ tay ôn bảo vệ
output/pdf/       Bản in sổ tay
```

- `AuthFrame` xác thực qua `UserDAO` và mở màn hình theo vai trò trong `User`. `AdminFrame` dùng SwingWorker thông qua `UiTasks` để giữ giao diện phản hồi khi tải.
- `AdminDAO` kiểm tra quyền, đọc thống kê và danh sách có phân trang, cập nhật trạng thái theo ID. `GameResultDAO` lọc ván ẩn ở cả hai phần của truy vấn xếp hạng.
- Xem [báo cáo thiết kế](docs/BAO_CAO.md), [biên bản kiểm thử](docs/KIEM_THU.md) và [sổ tay ôn bảo vệ](docs/ON_BAO_VE_DO_MIN.html) để đọc sơ đồ và ví dụ SQL.

