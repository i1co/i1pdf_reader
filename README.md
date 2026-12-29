# IPDF reader

Ứng dụng Android đọc PDF cá nhân, tên hiển thị **IPDF reader**.

## Chức năng
- Chọn và mở tệp PDF bằng bộ chọn tài liệu hệ thống Android.
- Ghi nhớ lịch sử tối đa 100 tệp đã mở.
- Ghi nhớ trang đọc gần nhất của từng tệp.
- Mở lại tài liệu từ danh sách gần đây.
- Xóa toàn bộ lịch sử.
- Không yêu cầu tài khoản, không tải PDF lên máy chủ.

## Tương thích
- Android 8.0+ (minSdk 26), target Android 17 / API 37.
- Thiết kế tối giản, màu xanh #0A3D7A.

## Build APK
GitHub Actions tự chạy khi push lên `main` hoặc chọn **Actions → Build IPDF reader APK → Run workflow**.
Sau khi workflow thành công, tải artifact **IPDF-reader-debug** và giải nén APK.

## Thư viện
- [Android PdfViewer](https://github.com/mhiew/AndroidPdfViewer) (Apache-2.0)
- AndroidX / Material Components

## Logo
Hiện dùng dấu chữ PDF làm biểu tượng tạm. Có thể thay bằng logo chính thức khi thêm ảnh PNG/SVG vào dự án.
