import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.Map;

public class QueryPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField unitField;

    public QueryPanel() {
        setLayout(new BorderLayout(10, 10));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("单位代码前缀:"));
        unitField = new JTextField(10);
        top.add(unitField);
        JButton queryBtn = new JButton("查询");
        JButton procBtn = new JButton("调用存储过程(含游标)");
        top.add(queryBtn);
        top.add(procBtn);
        add(top, BorderLayout.NORTH);

        String[] cols = {"作业编号", "预算单位", "井号", "预算金额", "预算人", "预算日期", "结算金额", "开工日期", "完工日期", "施工单位", "施工内容"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton editBtn = new JButton("编辑");
        JButton delBtn = new JButton("删除");
        bottom.add(editBtn);
        bottom.add(delBtn);
        add(bottom, BorderLayout.SOUTH);

        // 绑定按钮事件
        queryBtn.addActionListener(e -> refreshTable());
        procBtn.addActionListener(e -> callProcedure());
        delBtn.addActionListener(e -> deleteRow());
        editBtn.addActionListener(e -> editRow());

        // 启动时自动加载数据
        refreshTable();
    }

    public void refreshTable() {
        model.setRowCount(0);
        String unit = unitField.getText().trim();

        String sql;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Connection conn = null;

        try {
            conn = DBUtil.getConnection();

            if (unit.isEmpty()) {
                sql = "SELECT 作业编号, 预算单位, 井号, 预算金额, 预算人, 预算日期, 结算金额, 开工日期, 完工日期, 施工单位, 施工内容 FROM 作业项目表";
                pstmt = conn.prepareStatement(sql);
            } else {
                sql = "SELECT 作业编号, 预算单位, 井号, 预算金额, 预算人, 预算日期, 结算金额, 开工日期, 完工日期, 施工单位, 施工内容 FROM 作业项目表 WHERE 预算单位 LIKE ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, unit + "%");
            }

            rs = pstmt.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("作业编号"),
                        rs.getString("预算单位"),
                        rs.getString("井号"),
                        rs.getBigDecimal("预算金额"),
                        rs.getString("预算人"),
                        rs.getDate("预算日期"),
                        rs.getBigDecimal("结算金额"),
                        rs.getDate("开工日期"),
                        rs.getDate("完工日期"),
                        rs.getString("施工单位"),
                        rs.getString("施工内容")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询失败：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    private void callProcedure() {
        String code = unitField.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入单位代码前缀，如 112201");
            return;
        }
        Map<String, Object> res = StoredProcedureService.getSummaryByUnit(code);
        String msg = String.format(
                "单位: %s\n项目数: %d\n总预算: %.2f\n总结算: %.2f\n未结算: %.2f",
                res.get("unitCode"), res.get("projectCount"),
                res.get("totalBudget"), res.get("totalSettle"), res.get("unsettled")
        );
        JOptionPane.showMessageDialog(this, msg, "存储过程(含游标)调用结果", JOptionPane.INFORMATION_MESSAGE);
    }

    private String getSelectedId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选中一行");
            return null;
        }
        return (String) model.getValueAt(row, 0);
    }

    private void deleteRow() {
        String id = getSelectedId();
        if (id == null) return;
        if (JOptionPane.showConfirmDialog(this, "确定删除？") != JOptionPane.YES_OPTION) return;

        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement("DELETE FROM 作业项目表 WHERE 作业编号 = ?");
            pstmt.setString(1, id);
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "删除成功！");
            refreshTable();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "删除失败：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    private void editRow() {
        String id = getSelectedId();
        if (id == null) return;
        int row = table.getSelectedRow();

        EditDialog dlg = new EditDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                id,
                (String) model.getValueAt(row, 1),
                (String) model.getValueAt(row, 2),
                (BigDecimal) model.getValueAt(row, 3),
                (String) model.getValueAt(row, 4),
                (Date) model.getValueAt(row, 5)
        );
        dlg.setVisible(true);
        if (dlg.isUpdated()) {
            refreshTable();
        }
    }
}