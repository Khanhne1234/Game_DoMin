# Kế hoạch kiểm thử và biên bản kiểm chứng

## Bản bổ sung quản trị ngày 16/12/2026

Đã chạy trên Windows và MariaDB 10.4.32 riêng, với JDK 25.0.5 và đích biên dịch Java 17. `test.bat` đạt 32 ca và bỏ qua 2 ca tích hợp khi thiếu cấu hình CSDL thử nghiệm. Khi cung cấp cấu hình thử nghiệm, đạt **34/34 ca**. Hai ca Swing trước đây tìm sai nhãn nút khách nay tìm theo tên thành phần `auth.guest`.

| Ca kiểm tra | Kết quả |
|---|---|
| Cài mới, chạy nâng cấp lần nữa, nâng cấp từ bảng có cột `locked` | Đạt. Giữ trạng thái khóa và dữ liệu có trước. |
| Đăng nhập qua form chung bằng admin thử nghiệm, mở đúng ba tab rồi đăng xuất | Đạt |
| Khóa và mở khóa tài khoản thường, từ chối khóa tài khoản admin | Đạt |
| Ẩn ván thắng 9,2 giây rồi khôi phục | Đạt. Xếp hạng đổi 9,2 → 14,5 → 9,2 giây. Lịch sử giữ đủ các dòng. |
| Kiểm tra quyền JDBC | Đạt. Kết nối game bị từ chối khi tự ghi vai trò hoặc cờ ẩn. Kết nối admin bị từ chối khi đọc mã băm mật khẩu hoặc thay vai trò. |
| Khôi phục và nâng cấp bản sao XAMPP trên MariaDB riêng | Đạt. Kiểm tra số dòng trước và sau khi nâng cấp. |
| Kiểm tra XAMPP sau nâng cấp | Đạt phần kết nối và đọc dữ liệu qua hai JDBC. Vẫn có 1 tài khoản và 2 ván. |

Để chạy các ca tích hợp, tạo database riêng tên `do_min_admin_test` từ schema. Đổi tên database trong hai script cấp quyền cho bản thử. Chuẩn bị ba file properties cho tài khoản có quyền tạo dữ liệu kiểm thử, tài khoản game và tài khoản JDBC admin. Tệp kiểm thử tự tạo và dọn dữ liệu bằng tài khoản có quyền trên CSDL riêng.

```powershell
.\test.bat
java '--enable-native-access=ALL-UNNAMED' '-Ddomin.adminTest.operator=C:/test/operator.properties' '-Ddomin.adminTest.player=C:/test/player.properties' '-Ddomin.adminTest.admin=C:/test/admin.properties' -cp 'bin;bin-test;lib\*;lib\test\*' vn.edu.domin.TestRunner
```

Bản này đã kiểm tra với MariaDB. Một lần chạy lại gặp lỗi hết thời gian chờ ở instance thử nghiệm. Lần kiểm tra cuối trên instance mới đạt 34/34. MySQL chưa được chạy nghiệm thu trong lần cập nhật này. Các mục có ngày 20 và 21/11 phía dưới là biên bản các phiên bản trước.

## Cấu trúc Java Project hiện tại (21/11/2026)

Dự án đã chuyển sang Java Project thông thường: mã nguồn ở `src/`, JUnit ở `test/`, thư viện ở `lib/`, cấu hình Eclipse trong `.project` và `.classpath`. Không cần Maven. Chạy `build.bat` để biên dịch và `test.bat` để kiểm thử; đã xác nhận **32/32 ca JUnit đạt**, không bỏ qua. Thư mục `bin/` và `bin-test/` là đầu ra sinh lại được. Các kết quả Maven/JAR trong phần dưới là lịch sử kiểm chứng trước khi chuyển cấu trúc, không còn là cách build hiện tại.

## 1. Kết quả đã chạy tại máy xây dựng

Ngày kiểm chứng: **20/11/2026**, Windows, PowerShell, Oracle JDK **19.0.1**, Maven **3.9.9** tải riêng trong `.tools`. Biên dịch với `--release 17`. Maven chưa có trong PATH; script tự dùng Maven cục bộ nếu có. Lần build ban đầu chưa chạy trên JDK 17 thật, Eclipse thật hoặc XAMPP thật; kiểm tra CSDL thật được bổ sung ở mục 1.1.

Lệnh thực tế đã chạy tại gốc project:

```powershell
.\build.bat
```

Script gọi:

```text
.tools/apache-maven-3.9.9/bin/mvn.cmd --batch-mode --no-transfer-progress "-Dmaven.repo.local=.tools/m2" clean verify
```

Kết quả cuối lần build đạt:

```text
Tests run: 30, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Đã biên dịch 20 file Java chính và 5 file kiểm thử, đóng gói JAR `do-min-1.0.0.jar` (đầu ra cũ đã dọn) có Main-Class `vn.edu.domin.App`, kèm FlatLaf 3.7, MariaDB Connector/J 3.5.3 và MySQL Connector/J 9.2.0. Surefire tạo báo cáo tại `target/surefire-reports`; thư mục `target` là đầu ra sinh lại được, không phải mã nguồn. Maven Shade báo trùng `META-INF/MANIFEST.MF` giữa các thư viện; manifest ứng dụng được thiết lập bằng transformer, build vẫn thành công.

IDE không báo lỗi trong lần gọi kiểm tra diagnostics sau khi sửa mã. Đây không thay thế chạy project trong Eclipse.

Đã chạy thêm kiểm tra trực tiếp trên JAR: manifest đúng Main-Class, class chính có major version 61 (Java 17), DriverManager tự tìm được đúng `org.mariadb.jdbc.Driver` và `com.mysql.cj.jdbc.Driver` theo URL, không đóng gói cấu hình thật hoặc class kiểm thử. Đã gọi `java -Djava.awt.headless=true -jar target/do-min-1.0.0.jar` để xác nhận entry point và thông báo cần desktop khi không có màn hình. Kiểm tra này không kết nối máy chủ dữ liệu.

Cả 5 file `.puml` trong `docs/diagrams` đã chạy qua kiểm tra cú pháp bằng PlantUML 1.2025.2 (`-checkonly`), trả exit code 0. Chưa xuất hình cho báo cáo; nhóm có thể render các mã nguồn này và chèn cạnh nội dung thiết kế.

Kiểm tra Swing đã khởi tạo **cửa sổ ẩn** trên Windows: đăng nhập, menu khách, bàn Dễ/Trung bình/Khó. Test xác nhận số nút ô, cắm/gỡ cờ bằng sự kiện chuột phải, không bắt đầu khi mở ô có cờ, mở ô đầu an toàn và dòng không lưu lịch sử cho khách. Test dọn cửa sổ và dừng Timer. Chưa đánh giá bằng mắt DPI, tương phản màu và độ vừa màn hình trên máy người dùng. Ở môi trường headless, riêng ca Swing này tự bỏ qua; các unit test khác vẫn chạy được.

Không phát hiện tiến trình `mysqld`/`mariadbd` đang chạy hoặc cổng 3306/3307 đang lắng nghe trong lần kiểm tra ban đầu. Khi đó chưa kiểm chứng CSDL thật; mục 1.1 ghi phần đã chạy sau khi người dùng khởi động XAMPP và import SQL. Những ca giao diện còn lại vẫn phải nghiệm thu theo mục 3.

Trong quá trình kiểm tra đã sửa: cú pháp truyền tham số Maven qua PowerShell (đưa vào script), xuống dòng CRLF cho batch Windows và một giá trị kỳ vọng sai trong fixture đếm hàng xóm. Đồng thời bổ sung nhận diện máy chủ theo `SELECT VERSION()` vì metadata của MySQL Connector/J có thể gọi MariaDB là MySQL. Bản nâng cấp giao diện bổ sung một ca kiểm thử bố cục/hiện mật khẩu; lần trước đạt 28/28; bản hiện tại đạt 30/30. Không thay luật chơi để làm test sai trở thành đúng.

### 1.1. Bổ sung kiểm chứng JDBC với XAMPP thật

Ngày 20/11/2026, sau khi người dùng import SQL và bật XAMPP:

- Phát hiện máy chủ thực tế **MariaDB 10.4.32**, địa chỉ `127.0.0.1:3306`, database `do_min`, có hai bảng `users`, `game_results`.
- Xác định lỗi trên giao diện là chưa có file cấu hình thật; đã tạo `config/database.properties` cục bộ, giữ ngoài Git và mã nguồn.
- Sau khi đối chiếu JVM Eclipse và thư mục workspace, xác định bản được import là `D:/eclipse-workspace/DoMin`, khác workspace tạo mã `D:/DoMin`. Đã chép cấu hình sang đúng bản Eclipse và chạy lại kiểm tra dưới đây với working directory và class `target/classes` của bản đó: **đạt**.
- Dùng JAR của project gọi `DatabaseConnection.check()` và `open()` qua driver MariaDB: **đạt**.
- Trong một giao dịch JDBC, tạo tài khoản kiểm thử với PBKDF2, nhận khóa tự tăng, INSERT kết quả có FK và đọc lại đúng thời gian: **đạt**.
- Rollback rồi SELECT xác nhận tài khoản thử không còn; không giữ tài khoản hoặc kết quả giả trong database: **đạt**.

Lỗi máy chủ còn lại: đọc bảng quyền `mysql.global_priv` trả mã **1034**, chỉ mục bị hỏng. Không thực hiện sửa bảng hệ thống. Cấu hình local tạm dùng tài khoản quản trị có sẵn trong phpMyAdmin; sau khi sao lưu/xử lý lỗi máy chủ, cần chuyển về tài khoản riêng chỉ SELECT/INSERT. Mật khẩu không được in trong log hoặc tài liệu.

Kiểm tra trên là smoke test JDBC thực tế, **không tăng số ca JUnit**. Chưa xác nhận trọn luồng đăng ký/đăng nhập/lịch sử/xếp hạng bằng thao tác giao diện Eclipse; không tự đánh dấu các ca đó đạt.

### 1.2. Nâng cấp giao diện Swing

Đã cài FlatLaf 3.7 và bố cục thống nhất cho đăng nhập, đăng ký, menu, bàn chơi, lịch sử và xếp hạng. Render trực tiếp các component Swing thành PNG ở [screenshots/](screenshots/), xem và sửa lỗi chồng lấn khi màn hình nhỏ. Ảnh bàn chơi dùng chế độ khách; bảng đọc dữ liệu thật hiện có và thể hiện trạng thái rỗng khi chưa có kết quả. Không ghi dữ liệu giả để tạo ảnh.

Ca mới chạy trên EDT trong cửa sổ 920×650 xác nhận: nút đăng ký cố định bên dưới vùng nhập liệu, có thể cuộn đến trường xác nhận, Enter gọi đúng tab, hiện/ẩn mật khẩu tác động đúng cả hai trường và khôi phục chế độ che ký tự. Ca cũ tiếp tục kiểm tra chuột phải/trái, cờ và ba kích thước bàn. Chưa thay thế việc nghiệm thu thủ công mọi mức DPI của Windows.

### 1.3. Thiết kế lại theo bố cục trang chơi Dò mìn

Bản hiện tại dùng nền trung tính, điểm nhấn xanh lam, thanh tiêu đề gọn và ô vuông viền nổi cổ điển. Đã chỉnh bảy lớp giao diện: UiTheme, BrandPanel, CellButton, AuthFrame, MainFrame, GameFrame và ResultsDialog. Không sửa lớp model, DAO, cấu trúc SQL hoặc thông tin kết nối.

Bổ sung hai kiểm thử Swing có ý nghĩa:

- Bàn Khó ở cửa sổ 660×520: đủ 256 ô, mỗi ô vẫn 30×30 px, vùng chơi có thanh cuộn; nút Chơi lại còn đủ kích thước.
- Cắm cờ cập nhật số mìn còn lại; Chơi lại đặt lại số đếm. Mở hết ô an toàn cho trạng thái thắng; mở mìn cho trạng thái thua; khóa ô cuối ván và khôi phục bàn khi chơi lại.

Các kiểm thử Swing trước đó vẫn kiểm tra chuột trái/phải, ba cấp độ, form đăng ký trong cửa sổ thấp, nút mặc định của từng tab và hiện/ẩn cả hai trường mật khẩu. Kết quả hiện tại: **30 kiểm thử, 0 thất bại, 0 lỗi, 0 bỏ qua**. Các ảnh trong [screenshots/](screenshots/) được tạo lại từ component Swing thật của bản mới; bàn minh họa dùng khách, lịch sử/xếp hạng chỉ SELECT dữ liệu đang có.

Đã thử mở và chụp cửa sổ Windows nhưng chưa lấy được đúng cửa sổ game trong phiên tự động; ảnh đó đã loại bỏ và không được tính là kiểm chứng thao tác trực tiếp. Chưa nghiệm thu trọn luồng đăng nhập/lưu ván bằng thao tác người dùng trong Eclipse hoặc mọi mức DPI Windows. Nhóm vẫn cần thực hiện các ca thủ công tương ứng ở mục 3.

## 2. Kiểm thử tự động

| Nhóm | Số ca JUnit | Nội dung đã xác nhận |
|---|---:|---|
| GameEngineTest | 17 | Lượt đầu an toàn, đủ mìn, số lân cận, mở lan, cờ, thắng/thua, đồng hồ và dữ liệu bàn không hợp lệ |
| PasswordHasherTest | 2 | Cùng mật khẩu sinh muối khác nhau, xác minh đúng/sai, từ chối hash hỏng |
| ValidationTest | 3 | Tên hợp lệ, trim, tên sai/chuỗi SQL, biên độ dài mật khẩu |
| DatabaseConnectionTest | 4 | Thiếu file, URL sai, thiếu cấu hình; chọn driver dựa trên phiên bản thực kể cả khi metadata gây nhầm lẫn |
| SwingSmokeTest | 4 | Sự kiện chuột ba cấp độ; đăng ký/hiện mật khẩu; bàn khó ở cửa sổ nhỏ; mìn còn lại, thắng/thua và chơi lại |
| **Tổng** | **30** | **0 thất bại, 0 lỗi, 0 bỏ qua tại máy xây dựng** |

### 2.1. Chi tiết luật chơi

| Ca / phương thức | Dữ liệu và kỳ vọng |
|---|---|
| firstClickIsSafeAtEveryPositionAndMineCountIsExact (3 cấp độ) | Mỗi vị trí đầu tiên × 5 seed, tổng 2.405 bàn; ô đầu mở, không mìn, không LOST và đúng số mìn |
| cornerEdgeAndCenterNumbersAreCorrect | Bàn 3×3 có mìn (0,1), (1,0), (2,2); góc (0,0)=2, cạnh (0,2)=1, tâm=3, cạnh (2,1)=2; không đếm chính ô mìn |
| allNumbersMatchIndependentNeighborCount (3 cấp độ) | So mọi ô với phép đếm độc lập bằng miền hàng/cột đã chặn biên |
| floodFillRevealsAllReachableSafeCellsAndWinsWithoutFlags | Một mìn góc bàn 5×5, mở góc đối diện → 24 ô an toàn mở, mìn đóng, WON và 0 cờ |
| floodFillDoesNotOpenFlaggedCellUntilUnflagged | Cờ sai trong vùng trống giữ ô đóng; gỡ rồi mở mới thắng |
| floodFillStopsAtNumberBoundaryAndDoesNotCrossMineBarrier | Hàng mìn chắn giữa bàn 5×5; chỉ mở vùng 0 và hàng số phía được nhấp, không lan qua |
| flagsCanBePlacedRemovedAndCannotExceedMineCount | Đặt/gỡ đúng, không vượt M cờ, không mở ô cờ và không cắm ô đã mở |
| correctFlagsAloneDoNotWin | Cắm đúng mìn mà còn ô an toàn đóng vẫn chưa WON |
| mineCausesLossAndTerminalBoardCannotBeChanged | Mở số rồi mở mìn → LOST; thao tác tiếp theo không đổi bàn |
| wonGameAlsoRejectsFurtherActions | Sau WON không thể mở mìn hay đặt thêm cờ |
| timerStartsOnlyOnValidOpenAndFreezesAfterLoss | Cờ và mở ô cờ không chạy giờ; mở hợp lệ bắt đầu; mở lại không reset; sau LOST không tăng |
| timerFreezesAfterWin | Đồng hồ giả tăng đến 2.555 ms, WON và giữ nguyên sau đó |
| invalidBoardAndCoordinatesAreRejected | Từ chối kích thước 0, mìn bằng toàn bàn/0 và tọa độ âm |

Các test không dùng sleep, không phụ thuộc ngẫu nhiên không kiểm soát và không đọc CSDL thật. Board fixture chỉ khả dụng trong package để test, không cho UI đặt lại mìn.

## 3. Ma trận kiểm thử thủ công trên Windows/XAMPP

**Trạng thái mặc định cho mọi ca dưới đây: CHƯA THỰC HIỆN tại máy xây dựng.** Nhóm điền kết quả thật, người thực hiện, ngày và bằng chứng. Dùng database riêng cho kiểm thử, không chèn dữ liệu giả vào CSDL đang sử dụng.

| Mã | Thao tác | Kết quả mong đợi | Kết quả thực tế / bằng chứng |
|---|---|---|---|
| TC01 | Import Existing Projects into Workspace trong Eclipse, JDK 17+ | Không lỗi source/build path; chạy App vào màn hình đầu | Chưa thực hiện |
| TC02 | Start Apache/MySQL XAMPP, SELECT VERSION(), import schema | Đúng MariaDB/MySQL, hai bảng và PK/FK/UNIQUE/index tồn tại | Chưa thực hiện |
| TC03 | Tạo domin_app chỉ SELECT/INSERT, cấu hình đúng URL, bấm kiểm tra CSDL | Kết nối thành công, thông báo loại server | Chưa thực hiện |
| TC04 | Đăng ký tên hợp lệ, mật khẩu 8+ ký tự, xác nhận trùng | Tự vào menu; users chứa hash có tiền tố PBKDF2, không chứa mật khẩu gốc | Chưa thực hiện |
| TC05 | Đăng ký tên đã có và tên khác hoa/thường | Báo trùng tên, không tạo tài khoản thứ hai | Chưa thực hiện |
| TC06 | Tên rỗng/2 ký tự/có dấu/chuỗi SQL, mật khẩu 7 hoặc 129 ký tự, xác nhận sai | Thông báo tiếng Việt; không tạo dữ liệu | Chưa thực hiện |
| TC07 | Đăng xuất rồi đăng nhập đúng; thử sai mật khẩu/tên không tồn tại | Đúng vào menu; sai báo chung, không làm treo giao diện | Chưa thực hiện |
| TC08 | Thử đủ ba cấp độ | Đúng 9×9/10, 12×12/20, 16×16/40, cửa sổ dùng được ở DPI máy thật | Chưa thực hiện |
| TC09 | Đặt/gỡ cờ trước lần mở, nhấp trái ô có cờ | Số cờ cập nhật, giờ vẫn 0, ô không mở | Chưa thực hiện |
| TC10 | Mở ô đầu tại góc/cạnh/tâm nhiều ván | Luôn an toàn, giờ bắt đầu khi mở hợp lệ; xung quanh có thể là mìn | Chưa thực hiện |
| TC11 | Mở vùng 0 và thử cờ trong vùng | Vùng liền kề mở, biên số hiện, ô cờ giữ nguyên | Chưa thực hiện |
| TC12 | Chơi tới thua | Hiện mìn/trạng thái thua; giờ dừng; tài khoản được lưu won=0 | Chưa thực hiện |
| TC13 | Mở hết ô an toàn, không cần cắm cờ hết | WON, giờ dừng; lưu won=1 đúng cấp độ/thời gian | Chưa thực hiện |
| TC14 | Bấm chơi lại hoặc về menu giữa ván; chọn Không rồi Có | Chọn Không: giữ nguyên bàn; chọn Có: bỏ ván và không lưu lịch sử bỏ dở | Chưa thực hiện |
| TC15 | Xem lịch sử sau vài ván thắng/thua, đăng nhập tài khoản khác | Chỉ ván của người hiện tại, mới nhất trước, tối đa 200 | Chưa thực hiện |
| TC16 | Hai tài khoản có nhiều ván thắng/thua ở từng cấp độ | Mỗi người một best time, loại ván thua, đúng cấp độ, tăng theo ms | Chưa thực hiện |
| TC17 | Dữ liệu kiểm thử có thời gian thắng bằng nhau | Đạt trước đứng trên; sau đó theo tên; không lặp người | Chưa thực hiện |
| TC18 | Tắt XAMPP trước khi mở ứng dụng | Kiểm tra/đăng nhập báo lỗi rõ; chơi khách vẫn chạy, không lịch sử | Chưa thực hiện |
| TC19 | Đăng nhập khi CSDL bật, tắt CSDL giữa ván rồi hoàn tất | Giữ bàn, báo CHƯA LƯU, hiện Thử lưu lại, không treo UI | Chưa thực hiện |
| TC20 | Bật lại CSDL rồi Thử lưu lại cùng ván | Báo đã lưu, chỉ một game_id trong DB, dùng thời điểm kết thúc ban đầu | Chưa thực hiện |
| TC21 | Sau lỗi lưu chọn chơi lại/rời bàn | Hỏi xác nhận bỏ kết quả chưa lưu; Không giữ nguyên bàn | Chưa thực hiện |
| TC22 | Sai mật khẩu JDBC/cổng/database/thiếu bảng; bỏ file cấu hình | Có thông báo; có thể sửa file rồi thử lại hoặc chơi khách | Chưa thực hiện |
| TC23 | Dùng URL MySQL cho MariaDB và ngược lại | Từ chối driver/server không khớp; hướng dẫn kiểm tra URL | Chưa thực hiện |
| TC24 | Khi đang kiểm tra CSDL/tải bảng/lưu ván, kéo cửa sổ và quan sát repaint | EDT vẫn phản hồi; thao tác gửi lặp bị khóa; tác vụ có timeout | Chưa thực hiện |
| TC25 | Khởi động JAR từ thư mục gốc và với domin.config ở đường dẫn khác | Đúng màn hình và đọc cấu hình, không cần classpath thủ công | Chưa thực hiện |
| TC26 | Chạy game khách khi tắt CSDL, hoàn tất nhiều ván | Hiện không lưu; DB không phát sinh kết quả khách | Chưa thực hiện |

Với TC17, nếu không chơi được hai ván đúng cùng mili giây, dùng CSDL thử nghiệm tách biệt và dữ liệu nhân tạo có chú thích rõ để kiểm tra thuật toán SQL. Không trình bày các bản ghi nhân tạo như ván chơi thật.

## 4. Kiểm tra CSDL bằng SQL

Chạy bằng tài khoản quản trị trong phpMyAdmin trên database thử nghiệm:

```sql
SELECT VERSION();
USE do_min;
SHOW CREATE TABLE users;
SHOW CREATE TABLE game_results;
SHOW INDEX FROM game_results;
SELECT id, username, LEFT(password_hash, 22) AS hash_prefix FROM users;
SELECT id, game_id, user_id, difficulty, won, duration_ms, played_at
FROM game_results ORDER BY id DESC LIMIT 20;
SELECT game_id, COUNT(*) FROM game_results GROUP BY game_id HAVING COUNT(*) > 1;
```

Truy vấn cuối phải rỗng. Không chụp toàn bộ hash hay thông tin JDBC chứa mật khẩu vào báo cáo. Kiểm tra FK trên database test bằng cách INSERT `user_id` không tồn tại, mong đợi lỗi FK; kiểm tra `duration_ms` âm, mong đợi lỗi CHECK. Nếu server quá cũ bỏ qua CHECK cần nâng lên phiên bản được hỗ trợ, không coi đó là bảo đảm dữ liệu tương đương.

## 5. Mẫu ghi lỗi và điều kiện bàn giao

| Mã lỗi | Môi trường | Bước tái hiện | Mong đợi | Thực tế | Người sửa | Kiểm tra lại |
|---|---|---|---|---|---|---|
| [Điền khi phát hiện] | [JDK, OS, DB version] | [Các bước] | [Kết quả] | [Ảnh/log đã che bí mật] | [TV1/TV2] | [Ngày/kết quả] |

Điều kiện bàn giao mã: `clean verify` đạt, có JAR, SQL, cấu hình mẫu, hướng dẫn và báo cáo. Điều kiện nhóm nghiệm thu triển khai: hoàn tất TC01–TC26 trên Windows/XAMPP, ghi các lỗi còn lại và chèn ảnh thật vào báo cáo. Hiện đã đạt phần build/unit/Swing ẩn và kết nối/đọc/ghi JDBC trên MariaDB thật theo mục 1.1; các ca thao tác giao diện và lỗi quyền máy chủ còn lại chưa được nghiệm thu đầy đủ.

Kiểm chứng bản cuối: clean verify tại cả D:/DoMin và D:/eclipse-workspace/DoMin đều BUILD SUCCESS, 30/30 ca JUnit, không bỏ qua. JAR bản Eclipse đã kiểm tra Main-Class, bytecode Java 17, driver JDBC và không chứa cấu hình thật; ảnh Swing đã render lại từ JAR của chính bản Eclipse. Cấu hình JDBC trước/sau đồng bộ giữ nguyên. Bàn khó mặc định đã kiểm tra trọn 16 hàng trên vùng màn hình 1536x824; cửa sổ 660x520 có thanh cuộn, ô vẫn 30x30.


## Bổ sung điều hướng đóng form cũ — 20/11/2026

Kết quả mới nhất: clean verify tại cả D:/DoMin và D:/eclipse-workspace/DoMin đều BUILD SUCCESS; 32 kiểm thử, 0 thất bại, 0 lỗi, 0 bỏ qua. NavigationTest bổ sung 2 ca trên EDT: đăng nhập khách/menu/bàn chơi/trở về/đăng xuất chỉ hiện một form, form cũ không còn displayable và giữ lựa chọn cấp độ; lịch sử/xếp hạng đóng bằng nút hoặc dấu X đều khôi phục menu. CSDL không được gọi trong hai ca mới vì dùng cấu hình không tồn tại. Cấu hình JDBC bản Eclipse được đối chiếu trước/sau và giữ nguyên. Những kết quả 30/30 ở các mục trước thuộc lần nâng cấp giao diện trước thay đổi này.

