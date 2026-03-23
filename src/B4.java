public void B4(Connection conn, List<TestResult> list)
        throws SQLException {

    conn.setAutoCommit(false);
    String sql = "INSERT INTO Results(data) VALUES(?)";

    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
        int count = 0;

        for (TestResult tr : list) {
            pstmt.setString(1, tr.getData());
            pstmt.addBatch();
            count++;

            if (count % 100 == 0) {
                pstmt.executeBatch();
                pstmt.clearBatch();
            }
        }

        pstmt.executeBatch();
        conn.commit();

    } catch (SQLException e) {
        conn.rollback();
        throw e;
    } finally {
        conn.setAutoCommit(true);
    }
}