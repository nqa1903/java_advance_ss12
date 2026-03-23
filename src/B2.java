import java.sql.*;

public class B2 {

    /**
     * Cập nhật chỉ số sinh tồn cho bệnh nhân tại phòng hồi sức cấp cứu.
     *
     * @param conn        Connection đến database
     * @param patientId   ID bệnh nhân
     * @param temperature Nhiệt độ — kiểu double, ví dụ: 37.5
     * @param heartRate   Nhịp tim — kiểu int,    ví dụ: 82
     */
    public boolean updateVitals(Connection conn, int patientId,
                                double temperature, int heartRate)
            throws SQLException {

        // Bước 1: SQL với placeholder — cấu trúc được biên dịch trước
        String sql = "UPDATE Vitals SET temperature = ?, heart_rate = ? "
                + "WHERE p_id = ?";

        // Bước 2: try-with-resources — tự động đóng, tránh memory leak
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Bước 3: Bind kiểu số — KHÔNG qua toString(), KHÔNG phụ thuộc Locale
            pstmt.setDouble(1, temperature); // ? thứ 1 <- 37.5 (nhị phân, không phải "37,5")
            pstmt.setInt   (2, heartRate);   // ? thứ 2 <- 82   (integer thuần túy)
            pstmt.setInt   (3, patientId);   // ? thứ 3 <- WHERE p_id = ?

            // Bước 4: Thực thi và kiểm tra có cập nhật được không
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                // Không tìm thấy bệnh nhân với p_id này
                System.out.println("⚠Không tìm thấy bệnh nhân ID: " + patientId);
                return false;
            }

            System.out.println("ập nhật thành công cho bệnh nhân ID: " + patientId);
            return true;
        }
        // PreparedStatement tự đóng tại đây nhờ try-with-resources
    }

    public static void main(String[] args) {
        // Giả lập Connection (thực tế lấy từ ConnectionPool)
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hospital", "user", "pass")) {

            VitalsService service = new VitalsService();

            // Y tá nhập: nhiệt độ 38.7, nhịp tim 95 bpm cho bệnh nhân #1042
            service.updateVitals(conn, 1042, 38.7, 95);

            // Kể cả máy cài Locale Pháp → 38,7 trong màn hình
            // → setDouble() vẫn truyền đúng 38.7 xuống database

        } catch (SQLException e) {
            System.err.println("Lỗi database: " + e.getMessage());
        }
    }
}