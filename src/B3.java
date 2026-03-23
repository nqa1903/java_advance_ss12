import java.math.BigDecimal;
import java.sql.*;

public class B3 {

    /**
     * Gọi Stored Procedure GET_SURGERY_FEE để tính chi phí phẫu thuật.
     * Stored Procedure signature:
     *   GET_SURGERY_FEE(IN surgery_id INT, OUT total_cost DECIMAL(15,2))
     *
     * @param conn      Connection đến database
     * @param surgeryId ID loại phẫu thuật
     * @return          Tổng chi phí (BigDecimal để đảm bảo độ chính xác tiền tệ)
     */
    public BigDecimal getSurgeryFee(Connection conn, int surgeryId)
            throws SQLException {

        // Bước 1: Cú pháp gọi Stored Procedure — {call TÊN_SP(?, ?)}
        String sql = "{call GET_SURGERY_FEE(?, ?)}";

        try (CallableStatement cstmt = conn.prepareCall(sql)) {

            // Bước 2: Đăng ký tham số IN
            cstmt.setInt(1, surgeryId);
            //      vị trí  giá trị đầu vào

            // Bước 3: ĐĂNG KÝ THAM SỐ OUT — bước bắt buộc
            cstmt.registerOutParameter(2, Types.DECIMAL);
            //                         ↑   ↑
            //                    vị trí   kiểu SQL khớp với DECIMAL trong DB
            // Driver đã biết: "Slot số 2 là OUT, kiểu DECIMAL,
            //                  hãy chuẩn bị buffer để nhận dữ liệu!"

            // Bước 4: Thực thi Stored Procedure
            cstmt.execute();

            // Bước 5: Đọc giá trị OUT sau khi execute
            BigDecimal totalCost = cstmt.getBigDecimal(2);
            //                               cùng vị trí đã registerOutParameter

            // Bước 6: Xử lý trường hợp NULL (bảo hiểm phủ toàn bộ, cost = 0)
            if (cstmt.wasNull()) {
                System.out.println("Chi phí trả về NULL — kiểm tra lại dữ liệu.");
                return BigDecimal.ZERO;
            }

            return totalCost;
        }
    }


    // Ví dụ sử dụng
    public static void main(String[] args) {
        String url  = "jdbc:mysql://localhost:3306/hospital";

        try (Connection conn = DriverManager.getConnection(url, "user", "pass")) {

            SurgeryFeeService service = new SurgeryFeeService();

            int surgeryId = 505; // Phẫu thuật tim hở, ví dụ
            BigDecimal fee = service.getSurgeryFee(conn, surgeryId);

            // In ra với định dạng tiền tệ rõ ràng
            System.out.printf("Chi phí phẫu thuật #%d: %,.2f VNĐ%n",
                    surgeryId, fee);
            //Chi phí phẫu thuật #505: 45,500,000.00 VNĐ

        } catch (SQLException e) {
            System.err.println("Lỗi khi gọi Stored Procedure: " + e.getMessage());
        }
    }
}