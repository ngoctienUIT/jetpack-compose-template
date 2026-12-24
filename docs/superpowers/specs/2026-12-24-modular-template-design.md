# Thiết kế: template Compose chia module thật

Trạng thái: đã duyệt (24/12/2026)

## Mục đích

Cả team lấy template ra, chạy một lệnh, và ai clone project mới về cũng build được
ngay, rồi thêm tính năng theo cùng một kiểu mà ít đụng code nhau.

## Mục tiêu

- Code dùng chung nằm trong module `core` thật; module rỗng bị xoá.
- Một lệnh sinh tính năng dùng được ngay theme, API, điều hướng, tự nối vào app, kèm test.
- Một lệnh tạo project: đổi tên, màu, icon, API. Không bao giờ dùng nhầm Firebase của template.
- Crashlytics; màn hình quên mật khẩu, đổi theme, đổi ngôn ngữ.
- `make verify` và CI xanh; CI chạy lại kịch bản "tạo project → thêm tính năng → build → test".

## Không làm

Không đổi thư viện sẵn có, không thêm analytics, remote config, screenshot test hay benchmark.
Không commit thay người dùng.

## Các cách đã cân nhắc

1. **Module thật (đã chọn).** Tính năng build và test riêng, ít xung đột khi nhiều người làm. Tốn công chuyển code một lần.
2. **Một app chia theo thư mục.** Nhẹ hơn, hợp 1–2 người; ranh giới chỉ dựa vào kỷ luật.
3. **Giữ nguyên.** Bị loại: tính năng sinh ra không dùng được phần chung.

## Cấu trúc

| Module | Chứa |
|---|---|
| `core:common` | BaseViewModel, AppLogger, AppConfig, tên kho lưu trữ, application scope |
| `core:navigation` | Navigator, back stack, mọi route, `NavEntryInstaller` |
| `core:settings` | Theme và ngôn ngữ đã lưu |
| `core:designsystem` | Theme Compose, component, toast, ảnh |
| `core:appinfo` | Thông tin máy/app và header |
| `core:network` | Retrofit, OkHttp công khai, ApiResult, paging, trạng thái mạng |
| `core:security` | DataStore mã hoá |
| `core:auth` | Token, phiên, refresh, client có xác thực, đăng nhập mạng xã hội |
| `core:database` | Room, SQLCipher, mẫu User |
| `core:notification` | FCM và hiển thị thông báo |
| `core:testing` | Tiện ích test |
| `feature:auth` | Đăng nhập, đăng ký, quên mật khẩu |
| `feature:explore` | **Tính năng mẫu**: API + paging + test |
| `feature:home` | Home, Detail, Favorite, Activity |
| `feature:profile` | Hồ sơ, cài đặt theme, cài đặt ngôn ngữ |
| `app` | Khởi động, splash, thanh tab, ghép DI, Crashlytics |

Luật phụ thuộc: `app → feature → core`. Tính năng không phụ thuộc nhau; muốn mở màn hình
của nhau thì dùng route trong `core:navigation`. Mỗi tính năng tự đăng ký màn hình qua Hilt
multibinding, nên thêm tính năng không phải sửa `AppNavHost`.

## Quyết định của mình (sửa được)

- `SessionManager` ở `core:auth` điều hướng về `LoginRoute` như hiện tại.
- Bộ chọn theme/ngôn ngữ chuyển từ màn Hồ sơ sang hai màn cài đặt riêng, vì để cả hai nơi là trùng.
- Quên mật khẩu gọi `POST auth/forgot-password {email}` và luôn báo trung tính, không lộ email có tồn tại hay không.
- Project mới nhận file Firebase giữ chỗ. Build production bị chặn khi còn file giữ chỗ hoặc Firebase của template.
- `config/brand.properties` được commit (không chứa bí mật).
- Màu thương hiệu áp vào cả XML lẫn bảng màu Compose; secondary/tertiary giữ nguyên.
- `TemplateTheme` đổi thành `AppTheme`.
