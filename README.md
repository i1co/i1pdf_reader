# IPDF reader

Ứng dụng Android đọc PDF cá nhân, tên hiển thị **IPDF reader (Chọn chữ)** trong bản thử nghiệm có chọn/copy văn bản PDF; dùng applicationId riêng để cài song song và không ghi đè dữ liệu của các bản IPDF reader trước. Bản này dùng applicationId riêng để cài song song, không ghi đè dữ liệu của bản IPDF reader đang dùng.

## Chức năng
- Chọn văn bản PDF bằng cách nhấn giữ, kéo tay nắm để mở rộng/thu hẹp vùng chọn, sau đó chạm **Sao chép**.
- Sao chép văn bản đã chọn vào clipboard Android để dán sang Zalo, WeChat, email hoặc ứng dụng khác.
- Chọn chữ áp dụng cho PDF có lớp văn bản thực; trang chỉ chứa hình quét cần OCR và không được tự nhận dạng chữ trong tính năng này.
- Chọn và mở tệp PDF bằng bộ chọn tài liệu hệ thống Android.
- Nhận file PDF từ ứng dụng khác bằng **Open with / Mở bằng IPDF reader**.
- Hỗ trợ Intent `ACTION_VIEW`, `ACTION_SEND` và `ACTION_SEND_MULTIPLE` với MIME `application/pdf`.
- Sao chép PDF nhận từ ứng dụng ngoài vào vùng lưu trữ riêng để lịch sử có thể mở lại sau khi quyền URI tạm thời hết hạn.
- Ghi nhớ lịch sử tối đa 100 tệp đã mở.
- Ghi nhớ trang đọc gần nhất của từng tệp.
- Mở lại tài liệu từ danh sách gần đây.
- Xóa toàn bộ lịch sử.
- Không yêu cầu tài khoản, không tải PDF lên máy chủ.

## Mở PDF từ Zalo, WeChat và ứng dụng khác
1. Mở file PDF trong ứng dụng nguồn.
2. Chọn **Chia sẻ**, **Open with** hoặc **Mở bằng**.
3. Chọn **IPDF reader**.
4. IPDF reader nhập file vào vùng riêng của ứng dụng rồi mở tài liệu.
5. File đã nhập sẽ xuất hiện trong lịch sử và vẫn mở lại được sau khi đóng ứng dụng.

Tên menu có thể khác nhau tùy ứng dụng. Nếu ứng dụng nguồn không cung cấp hành động mở/chia sẻ file ra ngoài, hãy tải PDF xuống thiết bị rồi mở bằng IPDF reader.

## Tương thích
- Android 8.0+ (minSdk 26), target Android 17 / API 37.
- Thiết kế tối giản, màu xanh #0A3D7A.
- Giao diện đọc có vùng status/navigation bar riêng, toolbar trên, vùng PDF và thanh điều khiển dưới.

## Build APK
GitHub Actions tự chạy khi push lên `main` hoặc chọn **Actions → Build IPDF reader APK → Run workflow**.
Sau khi workflow thành công, tải artifact **IPDF-reader-debug** và giải nén APK.

## Thư viện
- [Infomaniak Android PDF Viewer](https://github.com/Infomaniak/android-pdfview) 3.2.18 (Apache-2.0), bổ sung text selection trên nền PDFium.
- AndroidX / Material Components / AndroidX FileProvider

## Logo
Icon IPDF reader theo hình PDF do người dùng cung cấp.
