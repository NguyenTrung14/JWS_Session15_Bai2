# Phần 1 - Phân tích CSRF cho Web truyền thống và REST API

## 1. Khác biệt giữa CSRF trong ứng dụng web session-based và REST API token-based

### Ứng dụng web truyền thống session-based

Trong ứng dụng web truyền thống, sau khi người dùng đăng nhập, server tạo session và trình duyệt tự động gửi cookie session trong các request tiếp theo. Điểm quan trọng là cookie được gửi tự động, kể cả khi request được kích hoạt từ một website khác.

Ví dụ: người dùng đang đăng nhập vào website ngân hàng. Nếu người dùng mở một trang độc hại, trang đó có thể tạo một form ẩn và tự động submit đến website ngân hàng. Trình duyệt vẫn tự động đính kèm cookie session của ngân hàng. Nếu server chỉ kiểm tra cookie session mà không kiểm tra CSRF token, request giả mạo có thể được chấp nhận.

Vì vậy, với web session-based, CSRF token thường được gắn vào form hoặc header. Server chỉ chấp nhận các request thay đổi dữ liệu khi request có CSRF token hợp lệ, khớp với token gắn với session của người dùng.

### REST API stateless/token-based

Trong REST API cho mobile client, server thường không lưu session. Client đăng nhập và nhận access token, sau đó tự gửi token trong header, ví dụ:

```http
Authorization: Bearer <access-token>
```

Header `Authorization` không bị trình duyệt tự động đính kèm vào request chéo miền như cookie session. Mobile app cũng không vận hành theo mô hình form HTML truyền thống. Do đó, nguy cơ CSRF gốc của web session-based giảm đáng kể nếu API chỉ xác thực bằng bearer token trong header và không dựa vào cookie session.

Trong bối cảnh REST API stateless, cách cấu hình phổ biến là:

- Cho phép public các endpoint đăng ký, đăng nhập.
- Tắt form login để client API không bị redirect sang trang login HTML.
- Đặt session thành stateless.
- Tắt CSRF riêng cho API token-based, hoặc dùng cơ chế CSRF token phù hợp nếu API vẫn dựa vào cookie.

## 2. Vì sao không được vô hiệu hóa CSRF một cách mù quáng

Không nên tắt CSRF trên toàn bộ ứng dụng nếu ứng dụng vẫn có các luồng web truyền thống dựa vào cookie và session.

Nếu một website sử dụng cookie session để xác thực người dùng mà tắt CSRF, kẻ tấn công có thể lợi dụng việc trình duyệt tự động gửi cookie. Chỉ cần người dùng đang đăng nhập và truy cập một trang độc hại, trang đó có thể gửi request thay đổi dữ liệu đến website hợp lệ, chẳng hạn:

- Đổi email tài khoản.
- Đổi mật khẩu nếu endpoint thiết kế kém.
- Tạo giao dịch hoặc thao tác nghiệp vụ trái phép.
- Cập nhật thông tin khách hàng, đơn hàng, quyền hạn.

Khi đó server nhìn thấy request có cookie session hợp lệ và có thể thực thi thao tác, mặc dù người dùng không chủ động gửi request đó.

Vì vậy, việc tắt CSRF chỉ an toàn khi phạm vi được giới hạn rõ ràng cho REST API stateless/token-based, nơi client không dựa vào cookie session tự động. Nếu cùng một hệ thống có cả web MVC session-based và REST API token-based, nên cấu hình `SecurityFilterChain` tách biệt:

- Web UI session-based: giữ CSRF.
- REST API token-based: có thể tắt CSRF riêng cho `/api/**`, kết hợp session stateless và token trong header.

## 3. Hướng áp dụng trong bài

Trong bài này, API được thiết kế cho ứng dụng mobile và dùng cơ chế token không trạng thái. Vì vậy, cấu hình phù hợp là:

- `/api/auth/register` và `/api/auth/login` được truy cập công khai.
- Các endpoint còn lại trong `/api/**` yêu cầu xác thực.
- Tắt form login mặc định của Spring Security để tránh redirect HTML.
- Đặt session stateless.
- Tắt CSRF trong phạm vi `/api/**`, không tắt tràn lan cho mọi luồng web khác.
