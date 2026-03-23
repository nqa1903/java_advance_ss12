import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class PharmacyService {

    // BƯỚC 1: Cập nhật số lượng tồn kho

    public void updateMedicineStock(int id, int addedQuantity) throws SQLException {
        String sql = "UPDATE medicines SET stock = stock + ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, addedQuantity); // tham số 1: số lượng thêm
            pstmt.setInt(2, id);            // tham số 2: ID thuốc

            int rows = pstmt.executeUpdate();
            if (rows == 0) {
                System.out.println("Không tìm thấy thuốc có ID: " + id);
            } else {
                System.out.println("Cập nhật tồn kho thành công. Thêm " + addedQuantity
                        + " đơn vị cho thuốc ID " + id + ".");
            }
        }
    }

    // BƯỚC 2: Tìm kiếm thuốc theo khoảng giá

    public void findMedicinesByPriceRange(double minPrice, double maxPrice) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE price BETWEEN ? AND ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, minPrice);
            pstmt.setDouble(2, maxPrice);

            ResultSet rs = pstmt.executeQuery();

            System.out.println("\n--- Danh sách thuốc trong khoảng giá ["
                    + minPrice + " - " + maxPrice + "] ---");
            System.out.printf("%-5s %-25s %15s %10s%n", "ID", "Tên thuốc", "Giá (VNĐ)", "Tồn kho");
            System.out.println("-".repeat(60));

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-5d %-25s %,15.2f %10d%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("stock"));
            }

            if (!found) {
                System.out.println("Không có thuốc nào trong khoảng giá này.");
            }
        }
    }

    // BƯỚC 3: Tính tổng tiền một đơn thuốc (Callable - OUT)

    public void calculatePrescriptionTotal(int prescriptionId) throws SQLException {
        String sql = "{call CalculatePrescriptionTotal(?, ?)}";

        try (Connection conn = DBConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {

            cstmt.setInt(1, prescriptionId);
            cstmt.registerOutParameter(2, Types.DECIMAL);

            cstmt.execute();

            BigDecimal total = cstmt.getBigDecimal(2);

            if (cstmt.wasNull()) {
                System.out.println("Không tìm thấy đơn thuốc có ID: " + prescriptionId);
            } else {
                System.out.printf("Tổng tiền đơn thuốc #%d: %,.2f VNĐ%n",
                        prescriptionId, total);
            }
        }
    }

    // ================================================================
    // BƯỚC 4: Thống kê doanh thu theo ngày (Callable - IN/OUT)
    // ================================================================

    public void getDailyRevenue(String date) throws SQLException {
        String sql = "{call GetDailyRevenue(?, ?)}";

        try (Connection conn = DBConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {

            cstmt.setDate(1, java.sql.Date.valueOf(date));
            cstmt.registerOutParameter(2, Types.DECIMAL);

            cstmt.execute();

            BigDecimal revenue = cstmt.getBigDecimal(2);

            System.out.printf("Doanh thu ngày %s: %,.2f VNĐ%n", date, revenue);
        }
    }

    // MAIN — chạy toàn bộ 4 bước

    public static void main(String[] args) {
        PharmacyService service = new PharmacyService();
        Scanner scanner = new Scanner(System.in);

        try {
            // --- Bước 1 ---
            System.out.print("\nNhập ID thuốc cần cập nhật kho: ");
            int medicineId = scanner.nextInt();
            System.out.print("Nhập số lượng muốn thêm: ");
            int quantity = scanner.nextInt();
            service.updateMedicineStock(medicineId, quantity);

            // --- Bước 2 ---
            System.out.print("\nNhập giá tối thiểu: ");
            double minPrice = scanner.nextDouble();
            System.out.print("Nhập giá tối đa: ");
            double maxPrice = scanner.nextDouble();
            service.findMedicinesByPriceRange(minPrice, maxPrice);

            // --- Bước 3 ---
            System.out.print("\nNhập ID đơn thuốc cần tính tiền: ");
            int prescriptionId = scanner.nextInt();
            service.calculatePrescriptionTotal(prescriptionId);

            // --- Bước 4 ---
            System.out.print("\nNhập ngày thống kê doanh thu (yyyy-MM-dd): ");
            String date = scanner.next();
            service.getDailyRevenue(date);

        } catch (SQLException e) {
            System.err.println("Lỗi database: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Định dạng ngày không hợp lệ. Vui lòng dùng yyyy-MM-dd.");
        } finally {
            scanner.close();
        }
    }
}