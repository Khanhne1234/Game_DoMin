# Ôn báo cáo đồ án Game Dò mìn

Tài liệu này tóm tắt mã nguồn hiện tại của dự án, thuật toán chính và các câu hỏi thường có thể được hỏi khi bảo vệ. Nội dung được đối chiếu với thư mục `src/`, `test/` và `sql/schema.sql`.

## 1. Tổng quan hệ thống

Đây là ứng dụng Java Swing chơi Dò mìn trên máy tính, có ba cấp độ:

| Cấp độ | Kích thước | Số mìn |
|---|---:|---:|
| Dễ | 9 × 9 | 10 |
| Trung bình | 12 × 12 | 20 |
| Khó | 16 × 16 | 40 |

Các chức năng chính là đăng ký, đăng nhập, chơi khách, mở ô, cắm/gỡ cờ, tính thời gian, thắng/thua, lưu lịch sử và xếp hạng.

Kiến trúc được chia thành các lớp:

- `model`: `Cell`, `Board`, `Difficulty`, `GameEngine`, `User`, `GameResult` — chứa dữ liệu và luật chơi.
- `data`: `DatabaseConnection`, `UserDAO`, `GameResultDAO` — giao tiếp CSDL bằng JDBC.
- `security`: `PasswordHasher` — băm và xác minh mật khẩu bằng PBKDF2-HMAC-SHA256.
- `service`: kiểm tra dữ liệu đầu vào.
- `ui`: các cửa sổ Swing, hiển thị bàn chơi và nhận thao tác chuột.

UI không tự tính luật chơi. UI gọi `GameEngine`, còn `GameEngine` điều khiển `Board`. Cách tách này giúp kiểm thử thuật toán không cần mở cửa sổ Swing.

## 2. Thuật toán tạo bàn và đặt mìn

### 2.1. Khởi tạo

Khi tạo `Board`, chương trình kiểm tra số hàng, số cột và số mìn hợp lệ. Mỗi vị trí được tạo thành một đối tượng `Cell` trong mảng hai chiều `Cell[][]`.

Mìn chưa được đặt ngay khi tạo game. Trạng thái ban đầu là `READY`; chỉ khi người chơi mở ô đầu tiên, `GameEngine` mới gọi `placeMines(row, column, random)`.

### 2.2. Bảo đảm lượt đầu an toàn

`placeMines` tạo danh sách tất cả vị trí, loại bỏ vị trí người chơi vừa nhấp, xáo trộn danh sách bằng `Collections.shuffle`, rồi lấy `mineCount` vị trí đầu để đặt mìn. Vì vị trí đầu bị loại khỏi danh sách ứng viên nên lượt mở đầu không thể trúng mìn.

Sau khi đặt mìn, `calculateNumbers` duyệt từng ô và kiểm tra 8 hướng xung quanh:

```text
for mỗi ô (r, c):
    count = 0
    for dr từ -1 đến 1:
        for dc từ -1 đến 1:
            bỏ qua (dr, dc) = (0, 0)
            nếu (r + dr, c + dc) nằm trong bàn và là mìn:
                count++
    ô(r,c).adjacentMines = count
```

Các ô ở góc/cạnh được xử lý đúng nhờ hàm `inside`, nên không truy cập ra ngoài mảng.

Độ phức tạp của việc tính số là `O(R × C × 8)`, tương đương `O(R × C)`. Đặt mìn bằng cách tạo và xáo trộn danh sách có độ phức tạp trung bình `O(R × C)`.

## 3. Thuật toán mở ô và mở lan

Khi mở một ô:

1. Nếu game đã kết thúc, ô có cờ hoặc ô đã mở thì bỏ qua.
2. Nếu ô là mìn, đánh dấu ô đã mở và trả về kết quả thua.
3. Nếu ô an toàn, dùng BFS với `ArrayDeque<Integer>` để mở vùng liên thông.
4. Mỗi ô số 0 được đưa vào hàng đợi; khi lấy ra, chương trình xét 8 ô lân cận.
5. Ô lân cận chỉ được mở nếu chưa mở, không có cờ và không phải mìn.
6. Ô có số khác 0 được mở nhưng không đưa tiếp vào hàng đợi, vì nó là biên của vùng mở lan.

Việc mã hóa vị trí bằng `row * columns + column` giúp dùng một số nguyên trong queue và khôi phục lại hàng/cột bằng phép chia và phần dư.

BFS phù hợp hơn đệ quy vì không làm tràn call stack khi vùng ô 0 lớn. Mỗi ô chỉ được mở một lần, nên độ phức tạp là `O(R × C)` và bộ nhớ phụ tối đa `O(R × C)`.

## 4. Cắm cờ và điều kiện thắng/thua

- Không thể cắm cờ vào ô đã mở.
- Không thể vượt quá tổng số mìn.
- Nhấp phải lần đầu đặt cờ, nhấp phải lần hai gỡ cờ.
- Cắm đúng toàn bộ mìn chưa đủ để thắng; người chơi phải mở hết ô an toàn.
- Thắng khi `revealedSafe == rows * columns - mineCount`.
- Thua ngay khi mở phải mìn.
- Sau `WON` hoặc `LOST`, mọi thao tác tiếp theo bị bỏ qua.

`GameEngine` dùng bốn trạng thái `READY`, `RUNNING`, `WON`, `LOST`. Đồng hồ bắt đầu sau lần mở hợp lệ đầu tiên, không chạy khi chỉ cắm cờ, và được đóng băng khi game kết thúc. Thời gian được đo bằng `System.nanoTime()` rồi đổi sang mili-giây để lưu CSDL.

## 5. Kết nối CSDL và ý nghĩa từng khối trong `DatabaseConnection`

File được chú thích trực tiếp tại [DatabaseConnection.java](../src/vn/edu/domin/data/DatabaseConnection.java). Ý nghĩa khi thuyết trình:

| Khối mã | Ý nghĩa |
|---|---|
| `configPath` | Lưu vị trí file cấu hình, tránh hard-code tài khoản và mật khẩu trong Java. |
| Constructor mặc định | Đọc `-Ddomin.config` nếu có; nếu không dùng `config/database.properties`. |
| `Properties` + `newBufferedReader` | Đọc cấu hình dạng `key=value` bằng UTF-8. |
| Bắt `IOException` | Chuyển lỗi thiếu/không đọc được file thành `SQLException` có thông báo dễ hiểu. |
| Kiểm tra tiền tố URL | Chỉ chấp nhận `jdbc:mariadb:` hoặc `jdbc:mysql:`. |
| `connectTimeout`, `socketTimeout` | Không để thao tác kết nối treo vô hạn. |
| `DriverManager.getConnection` | Tạo kết nối JDBC từ URL và thông tin xác thực. |
| `SELECT VERSION()` | Xác định máy chủ thật; cần thiết vì metadata của MySQL Connector đôi khi gọi MariaDB là MySQL. |
| `matchesServer` | Phát hiện cấu hình dùng sai driver so với máy chủ. |
| `try-with-resources` | Tự đóng `Reader`, `Statement`, `ResultSet` và connection trong `check()`. |
| `connection.close()` trong `catch` | Đóng connection nếu bước xác minh sau khi kết nối bị lỗi. |
| `check()` | Chạy `SELECT 1 FROM users LIMIT 1`, vừa kiểm tra kết nối vừa kiểm tra bảng chính tồn tại. |

Mỗi DAO mở connection riêng cho một thao tác và đóng tài nguyên sau khi dùng. Các câu lệnh có tham số dùng `PreparedStatement`, giúp tránh ghép trực tiếp dữ liệu người dùng vào SQL và giảm nguy cơ SQL injection.

## 6. Lưu tài khoản, lịch sử và xếp hạng

`UserDAO.register` kiểm tra tên/mật khẩu, băm mật khẩu rồi lưu `password_hash`; mật khẩu gốc không được lưu. `UserDAO.login` lấy hash theo username và dùng `PasswordHasher.verify` để so sánh.

`GameResultDAO.save` lưu `game_id`, tài khoản, cấp độ, kết quả, thời gian và thời điểm chơi. `game_id` là UUID có unique constraint, vì vậy thao tác thử lưu lại cùng một ván không tạo lịch sử trùng.

Truy vấn lịch sử lọc theo `user_id`, sắp xếp ván mới trước và giới hạn 200 dòng. Truy vấn xếp hạng:

1. Chỉ lấy ván thắng đang hiển thị của cấp độ đang chọn.
2. Tính `MIN(duration_ms)` theo từng người.
3. Ghép lại để lấy bản ghi đạt thời gian tốt nhất. Kiểm tra lại cấp độ, thắng và cờ ẩn trên dòng ghép.
4. Sắp xếp theo thời gian, thời điểm đạt thành tích và username.

Schema dùng khóa chính cho mỗi bảng, unique cho username và game UUID, khóa ngoại `game_results.user_id -> users.id`, cùng các index phục vụ lịch sử và xếp hạng.

### Vì sao ẩn một ván làm thứ hạng đổi?

Admin đặt `rank_hidden` thành true kèm lý do. Nếu người chơi có hai ván thắng 9,2 và 14,5 giây, ẩn ván 9,2 giây khiến phép `MIN(duration_ms)` lấy 14,5 giây. Lọc lần hai sau `JOIN` ngăn ván đã ẩn có cùng thời lượng được ghép vào để tính giờ đạt kỷ lục. Khi khôi phục, `AdminDAO` đặt cờ về false và xóa lý do. Câu lịch sử lọc theo ID người chơi nên vẫn thấy cả hai ván.

Đọc phần SQL quản trị trong [báo cáo thiết kế](BAO_CAO.md#54-sql-quản-trị) và mục cấu trúc thư mục trong [README](../README.md#cấu-trúc-dự-án) để liên hệ giữa `AdminFrame`, `AdminDAO` và CSDL.

## 7. Nhận xét review mã nguồn

Điểm tốt:

- Luật chơi nằm ngoài UI nên dễ kiểm thử.
- Lượt mở đầu an toàn và số mìn được giữ đúng.
- BFS không đệ quy, có chặn biên và tôn trọng ô cờ.
- Có trạng thái kết thúc, timer đóng băng và không cho thao tác sau ván.
- JDBC dùng prepared statement, timeout và try-with-resources.
- Mật khẩu dùng salt ngẫu nhiên riêng cho mỗi tài khoản và PBKDF2 nhiều vòng.
- Có unit test cho thuật toán, mật khẩu, validation, JDBC và một phần Swing.

Điểm cần nói rõ khi báo cáo:

- Chế độ khách chơi được nhưng không lưu lịch sử/xếp hạng.
- Nếu CSDL tắt hoặc lỗi giữa lúc lưu, ứng dụng phải báo chưa lưu và cho thử lại; không nên nói mọi thao tác CSDL luôn thành công.
- Độ an toàn lượt đầu chỉ bảo đảm ô đầu không phải mìn; các ô xung quanh vẫn có thể có mìn.
- Xếp hạng chỉ lấy thành tích thắng, không xếp ván thua.
- `Collections.shuffle` tạo bàn ngẫu nhiên; test dùng seed/fixture kiểm soát để kết quả lặp lại.

## 8. Câu hỏi có thể bị hỏi và câu trả lời ngắn

### Vì sao đặt mìn sau khi người chơi nhấp lần đầu?

Để bảo đảm lượt đầu an toàn, tránh trải nghiệm thua ngay khi bắt đầu. Vị trí đầu được loại khỏi danh sách ứng viên trước khi chọn mìn.

### Vì sao dùng BFS thay vì đệ quy?

Mở lan có thể bao phủ nhiều ô. BFS dùng queue và tránh nguy cơ tràn stack khi vùng số 0 lớn; mỗi ô chỉ xử lý một lần.

### Làm sao đếm mìn ở góc bàn mà không lỗi?

Duyệt 8 hướng và gọi `inside` trước khi truy cập `cells[nr][nc]`; các hướng vượt biên bị bỏ qua.

### Vì sao chỉ cắm đúng cờ chưa được tính là thắng?

Điều kiện thắng của game là mở hết ô an toàn. Cờ chỉ là công cụ hỗ trợ, người chơi không bắt buộc phải cắm hết cờ.

### Làm sao chương trình biết game đã kết thúc?

`GameEngine` giữ state. Khi mở mìn thì chuyển sang `LOST`; khi số ô an toàn đã mở đủ thì chuyển sang `WON`; cả hai trạng thái đều khóa thao tác.

### Vì sao dùng `System.nanoTime()` thay vì `currentTimeMillis()`?

`nanoTime()` phù hợp đo khoảng thời gian vì không phụ thuộc việc người dùng chỉnh đồng hồ hệ thống. Khi lưu, giá trị được đổi thành mili-giây.

### Vì sao dùng `PreparedStatement`?

Để truyền dữ liệu qua tham số thay vì nối chuỗi SQL, giảm SQL injection và giúp driver xử lý kiểu dữ liệu đúng.

### Tại sao phải chạy `SELECT VERSION()`?

Một số connector có thể trả metadata không chính xác về tên sản phẩm. Chuỗi phiên bản từ máy chủ giúp phát hiện MariaDB/MySQL và báo cấu hình driver sai.

### Nếu gọi lưu ván hai lần thì sao?

`game_id` là duy nhất trong CSDL. Lần sau bị lỗi duplicate key 1062 và được bỏ qua, nên không tạo bản ghi lịch sử trùng.

### Vì sao không lưu mật khẩu gốc?

Nếu CSDL bị lộ, mật khẩu gốc sẽ bị lộ ngay. PBKDF2 lưu hash kèm salt; khi đăng nhập, hệ thống băm lại rồi so sánh bằng `MessageDigest.isEqual`.

### Độ phức tạp thuật toán là bao nhiêu?

Tính số mìn lân cận và mở lan đều là `O(R × C)` với bàn `R × C`; bộ nhớ phụ của BFS tối đa `O(R × C)`. Với kích thước hiện tại, chi phí nhỏ và phản hồi nhanh.

### Có thể cải tiến gì trong tương lai?

Có thể thêm chế độ tùy chỉnh kích thước bàn, lưu bảng thành tích theo nhiều tiêu chí, hỗ trợ âm thanh/chủ đề, dùng connection pool khi số người dùng tăng và bổ sung kiểm thử giao diện end-to-end.

## 9. Kịch bản trình bày thuật toán trong 60–90 giây

“Khi tạo ván, chương trình tạo một ma trận các ô nhưng chưa đặt mìn. Ở lần mở đầu tiên, vị trí người chơi chọn bị loại khỏi danh sách đặt mìn, sau đó các vị trí còn lại được xáo trộn và chọn đủ số mìn theo cấp độ. Tiếp theo, chương trình duyệt 8 ô xung quanh mỗi ô để tính số mìn lân cận. Khi người chơi mở một ô số 0, chương trình dùng BFS với queue để mở vùng an toàn liên thông và dừng ở các ô có số. Mở mìn thì thua; mở đủ toàn bộ ô an toàn thì thắng. `GameEngine` quản lý trạng thái và đồng hồ, còn DAO chịu trách nhiệm lưu tài khoản, lịch sử và xếp hạng bằng JDBC.”

