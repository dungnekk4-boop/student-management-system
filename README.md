# Quản Lý Sinh Viên (Student Management System)

## 1. Mô tả
Dự án Quản Lý Sinh Viên là một ứng dụng Web (Web Application) cho phép quản lý thông tin học tập của sinh viên. Hệ thống được chia thành 2 phân quyền chính: **Admin** (Quản trị viên) và **User** (Sinh viên). 
Dự án giúp nhà trường và sinh viên dễ dàng theo dõi thông tin, tạo lớp học, giới hạn sĩ số và đăng ký môn học một cách trực quan, hiệu quả.

## 2. Công Nghệ
- **Backend:** Java, Spring Boot, Spring Data JPA, Spring Security.
- **Frontend:** HTML, CSS, Thymeleaf.
- **Cơ sở dữ liệu:** Microsoft SQL Server.
- **Công cụ hỗ trợ:** Maven, Lombok.

## 3. Chức năng
### Dành cho Admin (Quản trị viên)
- **Quản lý Sinh viên (Thêm, Sửa, Xóa):** Khi thêm sinh viên, tự động tạo tài khoản đăng nhập (username/password) cho sinh viên đó.
- **Quản lý Lớp học (Thêm, Sửa, Xóa):** Có chức năng thiết lập giới hạn sĩ số (capacity) cho từng lớp và hiển thị số lượng sinh viên đã tham gia.
- **Quản lý Môn học (Thêm, Sửa, Xóa):** Quản lý tín chỉ, gán môn học vào các lớp.
- **Phân quyền UI:** Admin có giao diện quản lý riêng và ẩn các chức năng dành cho sinh viên (như Đăng ký lớp).

### Dành cho User (Sinh viên)
- **Đăng nhập:** Truy cập vào hệ thống bằng tài khoản do Admin cấp.
- **Đăng ký Lớp học chính thức:** Hệ thống kiểm tra sĩ số, tự động báo lỗi nếu lớp đã đầy.
- **Đăng ký Môn học:** Cho phép sinh viên đăng ký các môn học (kể cả những môn học thuộc về lớp khác). Hệ thống hiển thị rõ môn học đó đang thuộc về lớp nào.

## 4. Hướng dẫn chạy
1. **Yêu cầu cài đặt:** Java 17+, Maven, SQL Server.
2. Clone hoặc tải dự án về máy.
3. Tạo cơ sở dữ liệu trên SQL Server có tên `student_management`.
4. Mở file `src/main/resources/application.properties` và cấu hình lại thông tin `spring.datasource.username` và `spring.datasource.password` cho phù hợp với SQL Server của bạn. 
   *(Chuỗi kết nối mặc định: `spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=student_management;encrypt=true;trustServerCertificate=true;sendStringParametersAsUnicode=true;characterEncoding=UTF-8;useUnicode=true;`)*
5. Chạy dự án:
   - Dùng IDE (IntelliJ IDEA, Eclipse...) chạy file `StudentManagementApplication.java`.
   - Hoặc dùng terminal ở thư mục gốc chứa `pom.xml`: `mvn spring-boot:run`
6. Truy cập vào ứng dụng tại trình duyệt: `http://localhost:8080/`

## 5. Hình ảnh
*(Ghi chú: Bạn hãy chụp ảnh màn hình ứng dụng của mình, lưu vào thư mục `images` và thay thế hoặc bỏ comment các đường dẫn bên dưới)*
- **Giao diện Quản lý (Admin Dashboard):**
  <img width="1919" height="927" alt="image" src="https://github.com/user-attachments/assets/e585cb9f-6264-4088-8e72-e254d1b0dd4a" />
- **Giao diện Đăng ký lớp học (Student):**
  <img width="888" height="918" alt="image" src="https://github.com/user-attachments/assets/95017276-c3df-482b-886b-7071a78da449" />


## 6. Database Design
Cơ sở dữ liệu bao gồm các bảng (Tables) chính sau:

- **`users`**: Lưu trữ thông tin tài khoản đăng nhập.
  - Cột: `id`, `username`, `password`, `role`.
- **`classes`**: Thông tin lớp học.
  - Cột: `id`, `class_code`, `class_name`, `capacity`.
- **`subjects`**: Thông tin môn học.
  - Cột: `id`, `subject_code`, `subject_name`, `credits`, `class_id` (khóa ngoại liên kết tới lớp mà môn học thuộc về).
- **`students`**: Thông tin cá nhân của sinh viên.
  - Cột: `id`, `student_code`, `full_name`, `email`, `phone`, `dob`, `class_id` (lớp chính thức), `user_id` (tài khoản đăng nhập).
- **`student_subjects`**: Bảng trung gian (Many-to-Many) lưu thông tin đăng ký môn học của sinh viên.
  - Cột: `student_id`, `subject_id`.

**Mối quan hệ (Relationships):**
- **1-N:** Một Lớp (`classes`) có thể có nhiều Sinh viên (`students`).
- **1-N:** Một Lớp (`classes`) có thể có nhiều Môn học (`subjects`).
- **1-1:** Một Sinh viên (`students`) sẽ được gán với một Tài khoản (`users`).
- **N-N:** Một Sinh viên có thể đăng ký nhiều Môn học và một Môn học có thể có nhiều Sinh viên đăng ký. Được thể hiện qua bảng trung gian `student_subjects`.
