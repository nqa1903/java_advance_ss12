import java.sql.*;

public class B1 {

    // Sử dụng PreparedStatement
    public Doctor loginDoctor(Connection conn, String doctorCode, String password)
            throws SQLException {

        // Bước 1: Định nghĩa cấu trúc SQL với placeholder (?)
        // Database biên dịch câu này TRƯỚC KHI biết giá trị thực
        String sql = "SELECT * FROM Doctors WHERE code = ? AND pass = ?";

        // Bước 2: Tạo PreparedStatement — kích hoạt pre-compilation
        PreparedStatement pstmt = conn.prepareStatement(sql);

        // Bước 3: Bind tham số — input được xử lý như DATA, không phải SQL
        pstmt.setString(1, doctorCode);   // ? đầu tiên  ← code
        pstmt.setString(2, password);     // ? thứ hai   ← pass

        // Bước 4: Thực thi an toàn
        ResultSet rs = pstmt.executeQuery();

        // Bước 5: Xử lý kết quả
        if (rs.next()) {
            return mapDoctor(rs); // Đăng nhập thành công
        }

        return null; // Sai thông tin — không tìm thấy bác sĩ
    }
}