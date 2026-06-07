# BÁO CÁO TÍCH HỢP - Employee Management System

## 1. Phân tích sự khác biệt giữa Access Token và Refresh Token

| Tiêu chí | Access Token | Refresh Token |
|----------|-------------|---------------|
| **Mục đích** | Xác thực và cấp quyền truy cập trực tiếp vào các API nghiệp vụ. Mỗi request gửi lên server đều đính kèm Access Token trong header `Authorization` để chứng minh danh tính người dùng | Dùng để xin cấp lại Access Token mới khi Access Token cũ hết hạn, giúp duy trì phiên làm việc liên tục mà không cần đăng nhập lại |
| **Vòng đời** | Ngắn (15 phút). Thời gian sống ngắn giúp giảm thiểu thiệt hại nếu token bị lộ, vì kẻ tấn công chỉ có thể khai thác trong khoảng thời gian rất ngắn | Dài (7 ngày). Thời gian sống dài hơn vì Refresh Token chỉ được gửi đến đúng một endpoint `/api/auth/refresh`, giảm tần suất phơi nhiễm trên đường truyền |
| **Lưu trữ phía Client** | Lưu trong bộ nhớ ứng dụng (biến JavaScript/state) hoặc `sessionStorage`. Không nên lưu vào `localStorage` vì dễ bị tấn công XSS đọc được | Lưu trong `HttpOnly Cookie` (nếu có giao diện web) hoặc secure storage (nếu mobile). `HttpOnly` ngăn JavaScript truy cập, kết hợp flag `Secure` và `SameSite=Strict` để chống CSRF |

## 2. Rủi ro khi bị lộ token và cơ chế phòng ngự bằng cờ `revoked`

### 2.1. Khi Access Token bị lộ

Kẻ tấn công có thể mạo danh người dùng gọi các API nghiệp vụ trong thời gian token còn hiệu lực (tối đa 15 phút).

**Cách hệ thống xử lý:** Quản trị viên hoặc chính người dùng thực hiện đăng xuất (`POST /api/auth/logout`). Hệ thống sử dụng Stream API duyệt qua toàn bộ token đang còn hiệu lực của nhân viên đó và cập nhật `revoked = true`, `expired = true`. Tại bộ lọc `JwtAuthenticationFilter`, mỗi request đều truy vấn bảng `Token` để kiểm tra cờ `revoked` — nếu token đã bị thu hồi thì trả về `401 Unauthorized`, dù chuỗi JWT trên kỹ thuật vẫn chưa hết hạn. Điều này giúp Access Token bị vô hiệu hóa **ngay lập tức** thay vì phải đợi hết thời gian sống.

### 2.2. Khi Refresh Token bị lộ

Rủi ro nghiêm trọng hơn: kẻ tấn công có thể liên tục xin cấp Access Token mới, duy trì quyền truy cập trái phép trong thời gian dài (tối đa 7 ngày).

**Cách hệ thống xử lý:** Khi phát hiện bất thường, hệ thống thu hồi Refresh Token bằng cách đặt `revoked = true`. Tại endpoint `/api/auth/refresh`, trước khi cấp Access Token mới, hệ thống kiểm tra Refresh Token trong cơ sở dữ liệu: nếu `revoked = true` hoặc `expired = true` thì từ chối yêu cầu. Ngoài ra, việc **không xóa cứng** (hard delete) token khỏi database giúp lưu lại lịch sử phát hành token, phục vụ cho việc audit log và truy vết sự cố bảo mật sau này.

### 2.3. Tổng kết

Thiết kế bảng `Token` với cờ `revoked` và `expired` cho phép hệ thống chuyển từ mô hình stateless thuần túy (chỉ dựa vào chữ ký JWT) sang mô hình **kiểm soát trạng thái token phía server**. Mỗi request đều được đối soát với database, đảm bảo bất kỳ token nào cũng có thể bị thu hồi tức thời khi cần, bất kể thời hạn ghi trên chính chuỗi JWT.
