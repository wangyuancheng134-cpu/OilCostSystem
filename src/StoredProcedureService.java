import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class StoredProcedureService {
    public static Map<String, Object> getSummaryByUnit(String unitCode) {
        Map<String, Object> result = new HashMap<>();
        Connection conn = null;
        CallableStatement cstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            cstmt = conn.prepareCall("{call usp_GetProjectSummaryByUnit(?)}");
            cstmt.setString(1, unitCode);
            boolean hasResult = cstmt.execute();
            if (hasResult) {
                rs = cstmt.getResultSet();
                if (rs.next()) {
                    result.put("unitCode", rs.getString("单位代码"));
                    result.put("projectCount", rs.getInt("项目数量"));
                    result.put("totalBudget", rs.getBigDecimal("总预算金额"));
                    result.put("totalSettle", rs.getBigDecimal("总结算金额"));
                    result.put("unsettled", rs.getBigDecimal("未结算金额"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, cstmt, rs);
        }
        return result;
    }
}