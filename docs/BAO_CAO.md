# BÁO CÁO ĐỒ ÁN: XÂY DỰNG GAME DÒ MÌN BẰNG JAVA

**Nhóm:** 2 sinh viên  
**Thành viên 1:** [Họ tên, MSSV, lớp]  
**Thành viên 2:** [Họ tên, MSSV, lớp]  
**Giảng viên hướng dẫn:** [Điền thông tin]  
**Học phần / học kỳ:** [Điền thông tin]

> Đây là nội dung báo cáo dựa trên mã nguồn bàn giao. Nhóm cần bổ sung thông tin thật, ảnh chụp giao diện thật, biên bản kiểm thử Windows/XAMPP và định dạng theo mẫu của khoa. Không trình bày kiểm thử chưa chạy như một kết quả đã đạt.

## 1. Giới thiệu đề tài

### 1.1. Lý do chọn đề tài

Dò mìn là trò chơi logic trên một lưới ô chứa các mìn được giấu ngẫu nhiên. Người chơi dựa vào số mìn lân cận để xác định ô an toàn. Đề tài phù hợp với nhóm hai sinh viên vì kết hợp lập trình hướng đối tượng, xử lý sự kiện, thuật toán duyệt lưới, kiểm thử tự động và truy cập cơ sở dữ liệu trong một phạm vi có thể hoàn thành trong năm tuần.

### 1.2. Mục tiêu

Xây dựng ứng dụng Java Swing chạy độc lập trên Windows, mở được trong Eclipse như Java Project, bảo đảm luật chơi chính xác và phản hồi giao diện tốt. Người dùng có thể đăng ký, đăng nhập, chơi ba cấp độ, xem lịch sử cá nhân và so sánh thời gian thắng qua bảng xếp hạng. Admin xem thống kê, quản lý trạng thái tài khoản và kiểm duyệt thành tích. Dữ liệu lưu trong MariaDB hoặc MySQL thông qua JDBC.

### 1.3. Phạm vi và công nghệ

- Java 17 trở lên; Java Swing cho giao diện; thư viện JAR trong lib/ và biên dịch bằng javac.
- MariaDB 10.4+ (XAMPP phổ biến) hoặc MySQL 8.0.16+; chọn Connector/J theo loại máy chủ thực tế.
- JUnit Jupiter cho kiểm thử luật chơi, mật khẩu, dữ liệu nhập và cấu hình.
- Chơi offline trên một máy; không có chơi online, AI hay tiếp tục ván đã đóng.
- Chế độ khách hoạt động không cần CSDL và thông báo rõ không lưu kết quả.

## 2. Khảo sát và yêu cầu

### 2.1. Đối tượng sử dụng

Người chơi dùng tài khoản để lưu ván và theo dõi thành tích. Khách có thể chơi và xem xếp hạng khi có kết nối. Admin của game dùng ba tab quản trị. Người quản trị CSDL chuẩn bị schema, tài khoản JDBC và nâng vai trò của tài khoản game được chọn.

### 2.2. Yêu cầu chức năng

| Mã | Chức năng | Tiêu chí nghiệm thu |
|---|---|---|
| CN01 | Đăng ký | Tên hợp lệ, không trùng, mật khẩu xác nhận đúng; lưu chuỗi băm có muối |
| CN02 | Đăng nhập / đăng xuất | Người chơi vào menu, admin vào quản trị. Tài khoản bị khóa không đăng nhập được. Đăng xuất về màn hình đầu. |
| CN03 | Chọn cấp độ | Dễ 9×9/10; Trung bình 12×12/20; Khó 16×16/40 |
| CN04 | Mở ô và cờ | Trái mở, phải đặt/gỡ; ô có cờ không mở, ô đã mở không đặt cờ |
| CN05 | Bảo vệ lượt đầu | Chỉ đặt mìn sau lần mở hợp lệ, loại trừ đúng ô được mở |
| CN06 | Mở lan và số lân cận | Đếm tối đa 8 hàng xóm; mở lan vùng 0 và biên số, không mở cờ |
| CN07 | Thắng / thua | Mở mìn thua; mở đủ ô an toàn thắng, không phụ thuộc cờ |
| CN08 | Hiển thị và chơi lại | Đồng hồ, số cờ, trạng thái; ván mới độc lập, hỏi trước khi bỏ dở |
| CN09 | Lưu ván | Lưu người, cấp độ, kết quả, mili giây, thời điểm kết thúc, UUID |
| CN10 | Lịch sử | Hiển thị 200 ván gần nhất của người đang đăng nhập |
| CN11 | Xếp hạng | Từng cấp độ, 100 người tốt nhất, mỗi người một thời gian thắng thấp nhất |
| CN12 | Khách / lỗi CSDL | Chơi được khi CSDL lỗi; không lưu khách; có thể thử lưu lại ván của tài khoản |
| CN13 | Quản trị tổng quan | Xem số tài khoản và số ván thắng/thua. Lọc thống kê ván theo ngày và cấp độ. |
| CN14 | Quản lý tài khoản | Tìm người chơi, xem lịch sử, khóa hoặc mở khóa tài khoản người chơi |
| CN15 | Kiểm duyệt thành tích | Ẩn ván thắng có lý do, khôi phục ván và cập nhật thứ hạng |

### 2.3. Yêu cầu phi chức năng

Kiến trúc tách giao diện, luật chơi và truy cập dữ liệu. Không đưa mật khẩu JDBC vào mã nguồn hoặc JAR. Mật khẩu game dùng PBKDF2-HMAC-SHA256, 600.000 vòng, muối 16 byte ngẫu nhiên, khóa dẫn xuất 256 bit; so sánh bằng `MessageDigest.isEqual`. Truy vấn dùng `PreparedStatement`, tự đóng tài nguyên bằng try-with-resources. Đọc/ghi CSDL và băm mật khẩu chạy trong `SwingWorker`; cập nhật Swing trong EDT. Kết nối có connect timeout 4 giây, socket timeout 8 giây, query timeout 8 giây. Các timeout của từng giai đoạn không có nghĩa toàn bộ tác vụ luôn kết thúc trong đúng 8 giây.

Tài khoản JDBC của game có quyền đọc và thêm theo cột. Tài khoản JDBC của admin có quyền đọc các cột phục vụ quản trị và chỉ sửa trạng thái khóa hoặc kiểm duyệt. Hai tệp mật khẩu JDBC nằm ngoài Git. Màn hình công khai hiển thị tên và thành tích. Kết quả vẫn được gửi từ ứng dụng trên máy người chơi.

## 3. Phân tích Use Case

Sơ đồ chỉnh sửa: [use-case.puml](diagrams/use-case.puml). Có thể dùng PlantUML trong Eclipse/VS Code hoặc render bằng công cụ PlantUML; không cần render để chạy game. Chỉ đưa sơ đồ không có bí mật lên dịch vụ render bên ngoài.

### UC01 — Đăng ký tài khoản

**Tác nhân:** người chơi chưa đăng nhập. **Tiền điều kiện:** schema đã có, kết nối CSDL hoạt động.  
**Luồng chính:** mở tab Đăng ký → nhập tên/mật khẩu/xác nhận → kiểm tra đầu vào → băm mật khẩu → INSERT → nhận mã tài khoản → vào menu.  
**Ngoại lệ:** tên sai định dạng, mật khẩu sai độ dài hoặc xác nhận không khớp: báo tại giao diện; tên trùng: báo chọn tên khác; lỗi CSDL: giữ màn hình đăng ký và cho phép chuyển chơi khách.  
**Hậu điều kiện:** có tài khoản với mã băm có muối, không lưu mật khẩu gốc.

### UC02 — Đăng nhập

Người có tài khoản nhập thông tin. `UserDAO` tìm theo tên, kiểm tra PBKDF2 và trạng thái khóa, rồi tạo `User` chứa ID, tên và vai trò. `AuthFrame` mở menu cho người chơi hoặc kiểm tra kết nối quản trị trước khi mở `AdminFrame`.
**Ngoại lệ:** sai tên hoặc mật khẩu được báo chung, không trả mã băm ra giao diện. Khi mất CSDL có thể chọn chơi khách. Tên không phân biệt chữ hoa/thường theo collation `ascii_general_ci`.

### UC03 — Chơi một ván

**Tác nhân:** tài khoản hoặc khách. **Tiền điều kiện:** ở menu.  
**Luồng chính:** chọn cấp độ → tạo bàn READY → tùy chọn cắm cờ → mở ô đầu tiên để đặt mìn và chạy thời gian → lặp mở ô/cắm cờ → kết luận WON/LOST → cố định thời gian → tài khoản tự lưu hoặc khách nhận nhắc không lưu.  
**Ngoại lệ:** mở ô có cờ không làm gì; đặt cờ quá số mìn bị bỏ qua, chỉ số cờ vẫn hiển thị giới hạn; khi rời ván RUNNING hỏi xác nhận bỏ dở.  
**Hậu điều kiện:** trạng thái kết thúc không nhận thêm thay đổi; ván khách không ghi CSDL.

### UC04 — Lưu kết quả và thử lại

**Tác nhân:** tài khoản. **Tiền điều kiện:** ván vừa kết thúc.  
**Luồng chính:** chụp kết quả, thời gian, thời điểm kết thúc và UUID → SwingWorker INSERT → báo “Đã lưu”.  
**Ngoại lệ:** timeout/mất kết nối → báo CHƯA LƯU và hiện Thử lưu lại. Kết quả giữ trong RAM của bàn chơi hiện tại. Khi gửi lại, cùng UUID nên không phát sinh bản ghi thứ hai, kể cả máy chủ đã ghi trước lúc mất phản hồi. Rời bàn khi chưa lưu phải xác nhận mất kết quả. Không tự động lưu khách khi người chơi đăng nhập ở lần sau.

### UC05 — Xem lịch sử

**Tác nhân:** tài khoản. **Luồng chính:** chọn Lịch sử → truy vấn theo `user_id` → hiển thị thời điểm mới nhất trước. Không có dữ liệu thì hiển thị thông báo rỗng, không báo lỗi. Tải lại đọc lại dữ liệu; lỗi CSDL có thể thử lại.

### UC06 — Xem bảng xếp hạng

**Tác nhân:** tài khoản hoặc khách có kết nối CSDL. **Luồng chính:** mở bảng → chọn cấp độ → lấy thời gian thắng nhỏ nhất từng người → sắp tăng dần → hiện tối đa 100 người. Hòa thời gian xét thời điểm đạt thành tích sớm nhất, sau đó tên. Ván thua và ván khách không được xếp hạng.

### UC07 — Quản trị game

Admin xem số tài khoản và thống kê ván theo ngày hoặc cấp độ. Trong tab Người chơi, admin tìm theo tên, lọc trạng thái, mở lịch sử và khóa hoặc mở khóa tài khoản người chơi. Khóa có hiệu lực ở lần đăng nhập sau. Trong tab Kết quả ván chơi, admin chọn một ván thắng rồi nhập lý do để ẩn hoặc xác nhận khôi phục. Ván đã ẩn vẫn có trong lịch sử tài khoản.

## 4. Thiết kế hệ thống và lớp

Sơ đồ: [classes.puml](diagrams/classes.puml), [sequence-save.puml](diagrams/sequence-save.puml).

### 4.1. Kiến trúc

Giao diện `ui` tiếp nhận sự kiện, gọi `model` để xử lý game. `model` không import Swing hoặc JDBC. DAO thuộc `data` chuyển dữ liệu giữa các record miền nghiệp vụ và SQL; cấu hình kết nối thuộc `DatabaseConnection`. Băm mật khẩu thuộc `security`, kiểm tra đầu vào thuộc `service`. Đây là kiến trúc phân lớp gọn phù hợp nhóm hai người, không áp dụng đầy đủ framework MVC.

| Lớp / nhóm | Trách nhiệm |
|---|---|
| `Difficulty` | Ba cấu hình bất biến về hàng, cột, mìn |
| `Cell` | Cờ mìn, đã mở, cắm cờ, số mìn lân cận; bên ngoài chỉ được đọc |
| `Board` | Lưới ô, đặt mìn, tính số, mở lan BFS, đếm ô an toàn/cờ |
| `GameEngine` | Máy trạng thái, thời gian đơn điệu, điều kiện thắng/thua, chặn sự kiện sau kết thúc |
| `User`, `GameResult` | Dữ liệu tài khoản/hiển thị kết quả; `User` không chứa mật khẩu |
| `DatabaseConnection` | Đọc cấu hình UTF-8 ngoài JAR, chọn JDBC và kiểm tra hệ CSDL bằng SELECT VERSION(), tránh nhầm metadata của driver |
| `UserDAO` | Đăng ký người chơi, xác minh mật khẩu, đọc vai trò và trạng thái khóa |
| `GameResultDAO` | Lưu ván không trùng UUID, lịch sử cá nhân, xếp hạng từng cấp độ |
| `PasswordHasher` | PBKDF2, sinh muối bằng SecureRandom, kiểm tra chuỗi băm |
| `AuthFrame`, `MainFrame` | Tài khoản/khách, chọn cấp độ, điều hướng |
| `GameFrame` | Bàn chơi, chuột, đồng hồ, hiển thị kết quả, lưu/thử lại |
| `ResultsDialog` | Bảng lịch sử hoặc xếp hạng, tải nền |
| `AdminFrame` | Tổng quan, tìm người chơi, lọc kết quả, khóa và kiểm duyệt qua các tác vụ nền |
| `AdminDAO` | Kiểm tra tài khoản quản trị, tổng hợp thống kê, phân trang và cập nhật theo ID |
| `UiTasks` | SwingWorker và thông báo lỗi tiếng Việt |

### 4.2. Máy trạng thái

`READY → RUNNING → WON/LOST`. Có thể chuyển READY → WON ngay trong lần mở đầu nếu mở lan đủ ô. Đặt/gỡ cờ ở READY không thay đổi trạng thái. `open` không có tác dụng với ô đã mở/đã cắm cờ. Khi WON hoặc LOST, mọi thao tác lên bàn bị bỏ qua. Chơi lại tạo `GameEngine`, UUID và trạng thái lưu hoàn toàn mới.

### 4.3. Đồng thời và vòng đời

Toàn bộ thay đổi Board/GameEngine do EDT thực hiện nên không cần khóa mô hình. Swing Timer 100 ms chỉ cập nhật nhãn, không là nguồn đo thời gian. JDBC và PBKDF2 chạy nền; `done()` của SwingWorker quay về EDT. Mỗi DAO mở và đóng kết nối riêng, không chia sẻ Connection giữa các worker. Bàn chơi là hộp thoại modal nên không thể đổi tài khoản giữa một ván; lúc lưu vô hiệu hóa chơi lại/về menu và bảo vệ thao tác đóng. Chỉ các ván kết thúc mới được lưu.

## 5. Thiết kế cơ sở dữ liệu

Sơ đồ ER: [database.puml](diagrams/database.puml). Mã DDL: [schema.sql](../sql/schema.sql).

### 5.1. Bảng users

| Cột | Kiểu | Ràng buộc / ý nghĩa |
|---|---|---|
| id | BIGINT | PK, tự tăng |
| username | VARCHAR(30), ASCII | NOT NULL, UNIQUE, không phân biệt hoa/thường |
| password_hash | VARCHAR(255), ASCII | NOT NULL, chuỗi `pbkdf2-sha256$iterations$salt$hash` |
| created_at | DATETIME(3) | Mặc định thời gian máy chủ lúc tạo |
| role | ENUM | `PLAYER` mặc định hoặc `ADMIN` |
| is_locked | BOOLEAN | Mặc định mở khóa. Nếu khóa thì từ chối đăng nhập sau khi xác minh mật khẩu. |

Muối và số vòng được lưu kèm hash để kiểm tra mật khẩu. Mật khẩu gốc không thể khôi phục từ chức năng ứng dụng. Không cung cấp chức năng quên mật khẩu trong phạm vi đồ án.

### 5.2. Bảng game_results

| Cột | Kiểu | Ràng buộc / ý nghĩa |
|---|---|---|
| id | BIGINT | PK, tự tăng |
| game_id | CHAR(36) | NOT NULL, UNIQUE, UUID của ván |
| user_id | BIGINT | NOT NULL, FK → users.id |
| difficulty | ENUM | EASY / MEDIUM / HARD |
| won | BOOLEAN | 0 thua, 1 thắng; CHECK chỉ nhận 0/1 |
| duration_ms | BIGINT | NOT NULL, CHECK >= 0, thời gian chơi thực tế |
| played_at | DATETIME(3) | Thời điểm kết thúc ở máy chơi |
| rank_hidden | BOOLEAN | Mặc định hiển thị. Ván thắng bị ẩn được loại khỏi truy vấn xếp hạng. |
| rank_hidden_reason | VARCHAR(255) | Lý do admin nhập khi ẩn. Trở về NULL khi khôi phục. |

Quan hệ một tài khoản — nhiều kết quả. FK dùng RESTRICT khi xóa/cập nhật để bảo vệ lịch sử. Không lưu bảng xếp hạng riêng vì tính được từ kết quả, tránh dữ liệu dư thừa. Chỉ mục `(user_id, played_at, id)` phục vụ lịch sử; `(difficulty, won, user_id, duration_ms, played_at)` phục vụ chọn thành tích. UNIQUE `game_id` hỗ trợ lưu lại sau lỗi mạng mà không tạo ván trùng.

### 5.3. Truy vấn và an toàn dữ liệu

Mọi tham số người dùng đều được bind bằng PreparedStatement. Không nối tên người chơi hay cấp độ vào SQL. Lịch sử giới hạn 200 bản ghi mới nhất; xếp hạng dùng bảng dẫn xuất MIN(duration_ms) từng người trong một cấp độ với điều kiện won=TRUE, nối về kết quả để lấy lần đạt sớm nhất, giới hạn 100. `game_id` do ứng dụng sinh, không nhập từ ô giao diện. INSERT trùng khóa mã ván được xem là lần gửi lại thành công; các lỗi SQL khác được báo để thử lại.

Xếp hạng áp dụng `rank_hidden=FALSE` ở cả truy vấn con lấy thời gian tốt nhất và truy vấn ngoài ghép ván với thời điểm. Ví dụ An có hai ván Dễ thắng trong 9,2 và 14,5 giây. Khi ẩn ván 9,2 giây, bảng lấy 14,5 giây cho An. Khi khôi phục, bảng lấy lại 9,2 giây. Truy vấn lịch sử vẫn lấy cả hai ván.

### 5.4. SQL quản trị

| Phương thức | Cách đọc câu SQL |
|---|---|
| `verifyAccess` và `requireAdmin` | Tìm ID phiên hiện tại với vai trò `ADMIN` và trạng thái mở khóa. |
| `overview` | `COUNT(id)` đếm tài khoản. Hai `COUNT(CASE WHEN …)` đếm thắng và thua sau bộ lọc. Ngày kết thúc được tính đến trước đầu ngày kế tiếp. |
| `players` | `LOCATE(LOWER(?), LOWER(username))` tìm chuỗi con. Truy vấn con đếm số ván theo ID người. Lọc trạng thái qua tham số, sắp theo tên và ID. |
| `results` | `JOIN users` lấy tên cho từng ván. Điều kiện có thể lọc theo tên, ID người, cấp độ, kết quả và cờ ẩn. Sắp theo thời điểm và ID giảm dần. |
| `setPlayerLocked` | `UPDATE … JOIN users actor` xác nhận admin đang có quyền. `WHERE` giới hạn vào ID người chơi, vai trò `PLAYER` và dòng cần thay đổi. |
| `setRankHidden` | Kiểm tra admin trong cùng câu `UPDATE`. Ghi cờ và lý do vào đúng ID ván thắng. Khôi phục đặt cờ về false và lý do về NULL. |

Hai truy vấn liệt kê dùng `LIMIT` và `OFFSET` để hiển thị 100 dòng mỗi trang. Truy vấn lấy thêm một dòng để biết có trang sau. Cách nâng cấp từng cột và cấp quyền theo cột được giải thích trong [README](../README.md).

Không có cấu hình chứa bí mật trong Git/JAR. Có thể chỉnh file cấu hình rồi thử lại mà không biên dịch lại. Khi dùng CSDL qua mạng ngoài máy local cần cấu hình TLS và chính sách tài khoản của quản trị viên; bản đồ án mặc định chạy local XAMPP.

## 6. Thuật toán

Sơ đồ hoạt động: [open-cell.puml](diagrams/open-cell.puml).

### 6.1. Đặt mìn sau lần mở đầu

1. Kiểm tra ván chưa kết thúc, tọa độ hợp lệ, ô chưa mở và chưa có cờ.
2. Khi READY, tạo danh sách mọi chỉ số ô `r * columns + c`, trừ ô vừa chọn.
3. Trộn bằng `Collections.shuffle` với `Random`, lấy đúng M chỉ số đầu làm mìn. Danh sách không lặp nên không có hai mìn cùng ô.
4. Với mỗi ô, duyệt `dr, dc` từ -1 đến 1, bỏ (0,0), chỉ tính hàng xóm trong lưới và có mìn.
5. Ghi `startNanos`, chuyển RUNNING rồi xử lý mở ô.

Trên giả định bộ sinh ngẫu nhiên phân phối đều, mọi tập M ô trong N−1 ứng viên có cơ hội như nhau. Game dùng `Random` phù hợp trò chơi local; `SecureRandom` được dùng riêng cho muối mật khẩu. Chỉ loại ô đầu tiên, không loại cả vùng 3×3; điều này đúng yêu cầu “ô đầu an toàn” và giữ đủ chỗ đặt mìn cho các kích thước được hỗ trợ. Cắm cờ trước không ảnh hưởng tập ứng viên, ngoại trừ không thể mở ô có cờ.

### 6.2. Mở lan bằng BFS

```text
Nếu ô là mìn: mở ô đó, kết luận LOST.
Nếu ô an toàn: đánh dấu đã mở và tăng revealedSafe.
Nếu số lân cận = 0: đưa chỉ số ô vào hàng đợi.
Trong khi hàng đợi không rỗng:
    lấy một ô 0 ra khỏi đầu hàng đợi;
    xét tối đa 8 hàng xóm trong lưới;
    với ô chưa mở, không cờ, không mìn:
        đánh dấu mở ngay, tăng revealedSafe;
        nếu số = 0 thì đưa vào cuối hàng đợi.
Nếu revealedSafe = rows * columns - mineCount: kết luận WON.
```

Đánh dấu ngay lúc thêm hàng đợi bảo đảm một ô không được thêm nhiều lần. BFS mở vùng số 0 liên thông theo 8 hướng cùng các ô số ở biên, không vượt qua ô số để mở vùng không liên thông, không tự gỡ cờ. Dùng hàng đợi tránh tràn stack của giải pháp đệ quy. Thắng chỉ dựa vào ô an toàn đã mở; cắm đúng mọi cờ mà còn ô an toàn đóng vẫn chưa thắng.

### 6.3. Độ phức tạp và thời gian

Đặt mìn và đếm số: O(N), N = số ô; mỗi ô xét tối đa 8 hàng xóm. Mở lan trong trường hợp xấu nhất O(N) thời gian và O(N) bộ nhớ cho hàng đợi. Cắm/gỡ cờ O(1). Giao diện vẽ lại tối đa 256 nút, đủ nhỏ cho EDT. Đồng hồ lấy hiệu `System.nanoTime()` đơn điệu và chụp cố định khi kết thúc; không dùng số lần Timer tick vì tick có thể trễ khi EDT bận. Lưu mili giây và chỉ định dạng khi hiển thị.

## 7. Thiết kế giao diện

### 7.1. Tài khoản

Giao diện sử dụng FlatLaf 3.7 với nền trắng/xám trung tính, điểm nhấn xanh lam, font Segoe UI và viền mảnh. Các màn hình dùng cùng thanh tiêu đề và điều hướng. Biểu mẫu tài khoản căn giữa chứa hai tab Đăng nhập/Đăng ký, gợi ý tên hợp lệ, hiện/ẩn mật khẩu, kiểm tra kết nối và chơi khách. Nút gửi được ghim dưới vùng nhập liệu, vùng nhập có thanh cuộn khi cửa sổ thấp. Các nút tác vụ bị khóa trong lúc xử lý, có dòng “Đang xử lý”. Thông báo phân biệt nhập sai, tên trùng, cấu hình thiếu, thiếu schema và mất kết nối.

**[CHÈN ẢNH 01: màn hình đăng nhập thật; che thông tin bí mật nếu có.]**  
**[CHÈN ẢNH 02: màn hình đăng ký và thông báo tạo thành công/menu sau đăng ký.]**

Ảnh render trực tiếp từ bản giao diện mới: [Đăng nhập](screenshots/ui-login.png), [Đăng ký](screenshots/ui-register.png). Đây là hình component Swing thật, không phải mockup; nhóm có thể bổ sung ảnh chụp cửa sổ trên máy khi bảo vệ.

### 7.2. Menu và bàn chơi

Menu hiện người chơi/khách, bảng ba cấp độ với nút chọn và thông số hàng/cột/mìn, nút chơi, lịch sử, xếp hạng và đăng xuất. Chế độ khách có dòng cảnh báo không lưu; lịch sử bị vô hiệu hóa.

Bàn chơi đặt ở trung tâm. Thanh sát trên bàn gồm cấp độ, số mìn còn lại (tổng mìn trừ số cờ), đồng hồ và nút Chơi lại. Ô chưa mở vuông, màu xám, có viền nổi cổ điển; ô đã mở phẳng, số 1–8 có màu riêng. Cờ và mìn dùng biểu tượng Java2D; cờ sai có dấu X, mìn nổ có nền đỏ. Ô Dễ 36×36 px, Trung bình/Khó 30×30 px. Cửa sổ nhỏ xuất hiện thanh cuộn thay vì co hoặc làm méo ô. Bên dưới hiển thị trạng thái, số ô an toàn đã mở, số cờ, hướng dẫn và tình trạng lưu; kết quả thắng nền xanh nhạt, thua nền đỏ nhạt. Chơi lại và về menu hỏi xác nhận nếu bỏ dở/chưa lưu. Cuối ván khóa ô nhưng vẫn giữ màu số và biểu tượng rõ ràng nhờ lớp CellButton tự vẽ.

Ảnh bản nâng cấp: [Menu khách](screenshots/ui-menu.png), [Bàn Dễ](screenshots/ui-game-easy.png), [Bàn Khó](screenshots/ui-game-hard.png), [Trạng thái thua](screenshots/ui-game-loss.png). Các ván minh họa chạy ở chế độ khách và không ghi lịch sử.

**[CHÈN ẢNH 03: menu tài khoản và menu khách.]**  
**[CHÈN ẢNH 04: bàn Dễ đang chơi, thể hiện vùng trống và cờ.]**  
**[CHÈN ẢNH 05: bàn Trung bình và bàn Khó, thể hiện đúng kích thước.]**  
**[CHÈN ẢNH 06: một ván thắng, thời gian và thông báo Đã lưu.]**  
**[CHÈN ẢNH 07: một ván thua, ô mìn mở và trạng thái.]**

### 7.3. Lịch sử, xếp hạng và lỗi

JTable chỉ đọc có STT/hạng, người, cấp độ, thắng/thua, thời gian giây, thời điểm kết thúc. Dòng xen kẽ màu nhạt; kết quả có nhãn xanh/đỏ; thời gian căn phải với ba số lẻ. Xếp hạng có bộ lọc cấp độ. Tải lại chạy nền và hiển thị trạng thái đang tải. Bảng rỗng hoặc lỗi có thông điệp ở giữa, vẫn cho tải lại.

Ảnh trạng thái dữ liệu thật lúc render: [Lịch sử](screenshots/ui-history.png), [Xếp hạng](screenshots/ui-ranking.png). Nếu chưa có ván tương ứng, ảnh thể hiện trạng thái rỗng; nhóm cần bổ sung ảnh có kết quả sau khi chơi thật.

**[CHÈN ẢNH 08: lịch sử có cả ván thắng và thua của tài khoản.]**  
**[CHÈN ẢNH 09: bảng xếp hạng từng cấp độ, ít nhất hai tài khoản.]**  
**[CHÈN ẢNH 10: thông báo CSDL không chạy và chế độ khách.]**  
**[CHÈN ẢNH 11: lưu lỗi, nút Thử lưu lại, sau đó lưu thành công.]**

Nhóm tạo thư mục ảnh và sửa liên kết Markdown sau khi chụp thực tế. Có thể dùng Snipping Tool trên Windows. Không dùng hình thiết kế minh họa thay ảnh xác nhận chạy thật.

## 8. Kiểm thử và đánh giá

Chi tiết ca kiểm thử và bằng chứng chạy: [KIEM_THU.md](KIEM_THU.md). Bộ tự động chạy với test.bat và JUnit không cần CSDL. Ca luật chơi dùng bàn mìn cố định để xác định đúng kết quả, và seed cố định để kiểm tra lặp lại việc đặt mìn trên mọi vị trí đầu tiên. `LongSupplier` thay đồng hồ trong test giúp kiểm tra thời gian chính xác mà không dùng sleep.

Ngoài unit test phải nghiệm thu trên Windows: import Eclipse, tạo SQL, đối chiếu loại server, đăng ký/đăng nhập, hoàn tất ván, xem dữ liệu thật, dừng XAMPP giữa lúc chơi và thử lưu lại. Chỉ ghi “Đạt” sau khi thực hiện và có người kiểm thử/ngày kiểm thử. Thời gian băm mật khẩu và lưu dữ liệu có thể khác theo máy; đánh giá phản hồi bằng việc cửa sổ vẫn repaint/di chuyển được khi đang chờ.

Các kiểm thử tự động không thay thế kiểm chứng driver với máy chủ XAMPP thật, collation, chỉ mục, ngoại khóa, hiển thị Swing với DPI/font Windows và quy trình import Eclipse. Phân biệt rõ trong biên bản.

## 9. Phân công, tiến độ và quản lý rủi ro

Xem [PHAN_CONG_KE_HOACH.md](PHAN_CONG_KE_HOACH.md). Thành viên 1 phụ trách chính mô hình, thuật toán, kiểm thử luật chơi và bàn chơi; thành viên 2 phụ trách dữ liệu, tài khoản, lịch sử/xếp hạng và triển khai. Hai thành viên cùng tích hợp, review chéo và hoàn thiện báo cáo, tránh chia một người chỉ viết tài liệu.

Rủi ro chính: khác loại MySQL/MariaDB, sai JDK, cổng XAMPP bị chiếm, thao tác CSDL trên EDT, lỗi BFS ở cạnh/góc, mất phản hồi khi lưu. Biện pháp tương ứng: xác nhận VERSION(), Java 17 trong cấu hình Eclipse, hướng dẫn đổi cổng, SwingWorker, test bàn cố định, UUID và nút thử lưu lại.

## 10. Kết luận

Mã nguồn thực hiện các màn hình và luật chơi trong phạm vi đề tài, tách lớp để hai sinh viên có thể giải thích và chỉnh sửa. Kiểm thử tự động tập trung vào an toàn lượt đầu, số lân cận, mở lan, cờ, điều kiện kết thúc và đồng hồ; tài liệu hướng dẫn triển khai và nghiệm thu trên máy Windows với CSDL thật.

Phạm vi quản trị tài khoản hiện gồm tra cứu, xem lịch sử và khóa hoặc mở khóa. Đổi mật khẩu và khôi phục ván chưa lưu nằm ngoài phạm vi. Kiểm duyệt giúp xử lý thành tích đã ghi khi cần. Ứng dụng vẫn nhận thời lượng từ máy người chơi.

## 11. Tài liệu tham khảo

1. Oracle Java API: Swing, SwingWorker, Timer, JDBC, PreparedStatement, System.nanoTime — https://docs.oracle.com/en/java/javase/17/docs/api/
3. MariaDB Connector/J: https://mariadb.com/docs/connectors/mariadb-connector-j/
4. MySQL Connector/J: https://dev.mysql.com/doc/connector-j/en/
5. JUnit 5 User Guide: https://junit.org/junit5/docs/current/user-guide/
6. OWASP Password Storage Cheat Sheet (PBKDF2): https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html

Ngày truy cập: nhóm điền ngày tra cứu thực tế khi hoàn thiện báo cáo. Phiên bản thư viện cụ thể được cố định bằng tên các JAR trong [lib/](../lib/).
