# ChiBi Sudoku – Bé Vui Học Tư Duy

Ứng dụng Sudoku giáo dục offline dành cho trẻ em từ **4–10 tuổi**, xây dựng bằng **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Room**, và **DataStore**.

## Tính năng chính
- **Hai chế độ chơi đồng bộ tức thì:**
  - **Thú cưng (Animal Mode):** 9 nhân vật hoạt hình chibi (Gà con, Thỏ hồng, Gấu nâu, Cáo cam, Ếch xanh, Voi xanh, Mèo trắng, Gấu trúc, Dâu tây).
  - **Số 1 2 3 (Number Mode):** Bàn phím số tích hợp trong ứng dụng, chuyển đổi tức thì ngay giữa ván chơi mà không mất dữ liệu hay ô đang chọn.
- **4 nhóm cấp độ (120 màn chơi — 30 màn mỗi chế độ + tự động sinh đề vô tận):**
  - Cấp 1 (4–5 tuổi): 30 màn bảng 2×2 & 3×3 Latin
  - Cấp 2 (5–6 tuổi): 30 màn bảng 4×4 (vùng 2×2)
  - Cấp 3 (6–8 tuổi): 30 màn bảng 6×6 (vùng 2×3)
  - Cấp 4 (8–10 tuổi): 30 màn bảng 9×9 (vùng 3×3) với độ khó Dễ, Vừa, Khó
- **Sudoku Engine thực thụ:** Sinh đề bằng thuật toán Backtracking + MRV, kiểm tra tính duy nhất của lời giải, đánh giá độ khó và gợi ý logic (Naked Single, Hidden Single, Backtracking).
- **An toàn 100% cho trẻ em:** Hoàn toàn offline, không quảng cáo, không đăng nhập, không thu thập dữ liệu, có cổng toán học cho Phụ huynh.

---

## Hướng dẫn tải APK từ GitHub Actions

1. Đẩy mã nguồn lên nhánh `main` hoặc `master` trên GitHub (hoặc vào tab **Actions** → chọn workflow **Android CI - ChiBi Sudoku Debug APK** → bấm **Run workflow**).
2. Chờ workflow chạy xong toàn bộ các bước kiểm tra (Gradle, Compile, Unit Test, Lint, Build APK) với trạng thái màu xanh (**BUILD SUCCESS**).
3. Nhấn vào lần chạy vừa hoàn thành, cuộn xuống phần **Artifacts**.
4. Tải file **ChiBi-Sudoku-debug** (giải nén sẽ được file `ChiBi-Sudoku-debug.apk`).
5. Chép file `.apk` sang điện thoại Android 8.0+ và cài đặt (bật cho phép cài đặt từ nguồn không xác định nếu máy hỏi).

## Hướng dẫn cập nhật ứng dụng khi có mã nguồn mới

1. Chỉnh sửa hoặc cập nhật mã nguồn mới trong dự án.
2. Commit và `git push` lên nhánh `main` hoặc `master`.
3. GitHub Actions sẽ tự động chạy lại toàn bộ kiểm thử, lint và tạo file `ChiBi-Sudoku-debug.apk` mới nhất trong mục **Artifacts** (lưu giữ 14 ngày).

## Hướng dẫn xử lý lỗi build thường gặp

- **Lỗi Unit Test hoặc Lint:** Kiểm tra chi tiết log tại bước *Run Unit & Robolectric Tests* hoặc *Run Android Lint* trong tab Actions; không bỏ qua lỗi kiểm thử trước khi build APK.
- **Lỗi thiếu quyền chạy `./gradlew`:** Đảm bảo file `gradlew` có quyền thực thi (`git update-index --chmod=+x gradlew`). Workflow đã có sẵn `chmod +x ./gradlew`.
- **Lỗi phiên bản JDK:** Dự án sử dụng AGP 9.1.1 & Gradle 9.3.1, cần **JDK 17 hoặc JDK 21** (workflow đã cấu hình sẵn Temurin JDK 21).
