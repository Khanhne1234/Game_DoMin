# Phân công 2 thành viên và kế hoạch 5 tuần

Thay “TV1/TV2” bằng họ tên, MSSV thật khi nộp. Đây là kế hoạch đề xuất, không phải nhật ký khẳng định nhóm đã làm các việc vào ngày cụ thể.

## 1. Phân công

| Hạng mục | Phụ trách chính | Review / hỗ trợ | Đầu ra |
|---|---|---|---|
| Phân tích yêu cầu, quy ước thắng/thua, Use Case | Cả hai | Cả hai | Yêu cầu có tiêu chí nghiệm thu |
| Cell, Board, Difficulty, GameEngine | TV1 | TV2 | Luật chơi độc lập Swing/JDBC |
| Đặt mìn, số lân cận, BFS, đồng hồ | TV1 | TV2 | Thuật toán và test xác định được kết quả |
| GameFrame và thao tác chuột | TV1 | TV2 | Ba cấp độ, trạng thái, cờ, chơi lại |
| Schema, DatabaseConnection, DAO | TV2 | TV1 | SQL có PK/FK/index, JDBC chuẩn bị tham số |
| PBKDF2, kiểm tra dữ liệu tài khoản | TV2 | TV1 | Không lưu mật khẩu gốc, muối riêng |
| Đăng ký/đăng nhập/menu, lịch sử/xếp hạng | TV2 | TV1 | Màn hình chạy nền khi gọi CSDL |
| Lưu ván, thử lại, chế độ khách, tích hợp | Cả hai | Cả hai | Luồng đầu-cuối ổn định |
| Unit test luật chơi và thời gian | TV1 | TV2 | JUnit và biên bản kiểm thử |
| Test mật khẩu/cấu hình, test thủ công XAMPP | TV2 | TV1 | Bảo mật dữ liệu, lỗi CSDL được xử lý |
| Báo cáo thuật toán/lớp/giao diện game | TV1 | TV2 | Chương 4, 6 và ảnh bàn chơi |
| Báo cáo CSDL/Use Case/triển khai | TV2 | TV1 | Chương 2, 3, 5; README và ảnh dữ liệu |
| Tổng hợp báo cáo, demo, đóng gói và bảo vệ | Cả hai | Cả hai | Bản nộp và kịch bản demo |

Khối lượng dự kiến mỗi người khoảng 8–10 giờ/tuần (40–50 giờ trong 5 tuần), có thể điều chỉnh theo lịch học. Cả hai phải chạy được project và giải thích luồng từ nhấp chuột đến lưu CSDL.

## 2. Kế hoạch 5 tuần

| Tuần | TV1 | TV2 | Mốc bàn giao / tiêu chí |
|---|---|---|---|
| 1 — Phân tích, nền tảng | Chốt luật, phác Board/Cell, sơ đồ lớp | Chốt Use Case, lược đồ CSDL, cấu hình JDBC | Java Project import được Eclipse, cả hai dùng JDK đúng; thống nhất API và dữ liệu |
| 2 — Luật và dữ liệu | Hoàn thiện đặt mìn/BFS/cờ/thắng/thua/thời gian, test | Tạo SQL/DAO/PBKDF2, thử tài khoản trên XAMPP | Test luật chạy độc lập; đăng ký/đăng nhập và FK xác nhận trên DB thật |
| 3 — Giao diện và tích hợp | GameFrame ba cấp độ, thao tác chuột, chơi lại | AuthFrame/MainFrame/ResultsDialog, SwingWorker | Demo một ván từ đăng nhập đến lưu, xem lịch sử/xếp hạng |
| 4 — Kiểm thử và sửa lỗi | Kiểm tra cạnh/góc, đồng hồ, trạng thái cuối, màn hình nhỏ | Kiểm tra trùng tên, sai mật khẩu, mất DB, thử lưu lại, xếp hạng | Chạy clean verify; toàn bộ ca thủ công có kết quả và ghi lỗi còn lại |
| 5 — Báo cáo và bàn giao | Viết phần thuật toán/lớp, ảnh game, chuẩn bị demo luật | Viết phần CSDL/triển khai, ảnh DB/bảng, soát README | Import ở môi trường sạch, chạy JAR, báo cáo/sơ đồ/ảnh thật và bản nộp đầy đủ |

## 3. Cách phối hợp

1. Chốt interface trước khi làm song song: Engine nhận tọa độ và cung cấp trạng thái; DAO nhận dữ liệu thuần, không gọi Swing.
2. Mỗi thay đổi luật phải kèm kiểm thử chứng minh yêu cầu; người còn lại review, không chỉ tự xác nhận.
3. Không commit cấu hình thật, mật khẩu hay ảnh có bí mật. Dùng file mẫu và hướng dẫn tái tạo.
4. Cuối mỗi tuần ghi việc đã xong, còn lại, lỗi đang mở và người chịu trách nhiệm. Không đổi kế hoạch hồi tố thành nhật ký giả.
5. Mỗi người giữ bản sao SQL, biết import Java Project và chạy test. Đồng bộ thay đổi cấu trúc bảng trước khi sửa DAO.

## 4. Kịch bản bảo vệ 8–10 phút

| Thời lượng | Người trình bày | Nội dung |
|---|---|---|
| 1 phút | TV1 | Mục tiêu, phạm vi và các cấp độ |
| 2 phút | TV2 | XAMPP/JDBC, đăng ký/đăng nhập, mật khẩu có muối |
| 2 phút | TV1 | Chơi thực tế, cờ, mở lan, thắng/thua; mô tả BFS |
| 2 phút | TV2 | Lịch sử, xếp hạng, lỗi CSDL và thử lưu lại |
| 1–2 phút | Cả hai | Kết quả test, phân công, giới hạn và trả lời câu hỏi |

Trước demo chuẩn bị CSDL riêng với ít nhất hai tài khoản và ván đã lưu ở từng cấp độ, dùng thao tác chơi thật. Không sửa thời gian trực tiếp trên DB để trình bày thành tích như kết quả chơi thật. Có thể dùng bàn cố định trong JUnit để giải thích thuật toán thay vì thay luật trong ứng dụng.
