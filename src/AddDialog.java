import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;

public class AddDialog extends JDialog {
    private JTextField idField, unitField, wellField, amountField, personField, dateField;
    private JTextField startDateField, endDateField, companyField, contentField;
    private boolean saved = false;

    public AddDialog(JFrame parent) {
        super(parent, "新增作业项目（事务+触发器演示）", true);
        setSize(500, 550);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(11, 2, 10, 10));

        add(new JLabel("作业编号:")); idField = new JTextField(); add(idField);
        add(new JLabel("预算单位:")); unitField = new JTextField(); add(unitField);
        add(new JLabel("井号:")); wellField = new JTextField(); add(wellField);
        add(new JLabel("预算金额:")); amountField = new JTextField(); add(amountField);
        add(new JLabel("预算人:")); personField = new JTextField(); add(personField);
        add(new JLabel("预算日期(YYYY-MM-DD):")); dateField = new JTextField(); add(dateField);
        add(new JLabel("开工日期(YYYY-MM-DD):")); startDateField = new JTextField(); add(startDateField);
        add(new JLabel("完工日期(YYYY-MM-DD):")); endDateField = new JTextField(); add(endDateField);
        add(new JLabel("施工单位:")); companyField = new JTextField(); add(companyField);
        add(new JLabel("施工内容:")); contentField = new JTextField(); add(contentField);

        JPanel btnPanel = new JPanel();
        JButton saveBtn = new JButton("保存（事务）");
        JButton cancelBtn = new JButton("取消");
        btnPanel.add(saveBtn); btnPanel.add(cancelBtn);
        add(btnPanel);

        saveBtn.addActionListener(e -> saveWithTransaction());
        cancelBtn.addActionListener(e -> dispose());
    }

    private void saveWithTransaction() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            String sql = "INSERT INTO 作业项目表 (作业编号, 预算单位, 井号, 预算金额, 预算人, 预算日期, 开工日期, 完工日期, 施工单位, 施工内容, 材料费, 人工费, 设备费, 其它费用, 结算金额, 结算人, 结算日期, 入账金额, 入账人, 入账日期) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, '', GETDATE(), 0, '', GETDATE())";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, idField.getText());
            pstmt.setString(2, unitField.getText());
            pstmt.setString(3, wellField.getText());
            pstmt.setBigDecimal(4, new BigDecimal(amountField.getText()));
            pstmt.setString(5, personField.getText());
            pstmt.setDate(6, Date.valueOf(dateField.getText()));
            pstmt.setDate(7, Date.valueOf(startDateField.getText()));
            pstmt.setDate(8, Date.valueOf(endDateField.getText()));
            pstmt.setString(9, companyField.getText());
            pstmt.setString(10, contentField.getText());
            pstmt.setBigDecimal(11, new BigDecimal("1000"));
            pstmt.setBigDecimal(12, new BigDecimal("500"));
            pstmt.setBigDecimal(13, new BigDecimal("200"));
            pstmt.setBigDecimal(14, new BigDecimal("100"));
            pstmt.executeUpdate();

            conn.commit();
            saved = true;
            JOptionPane.showMessageDialog(this, "新增成功！触发器已自动计算结算金额。");
            dispose();
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            JOptionPane.showMessageDialog(this, "错误，已回滚：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }
    public boolean isSaved() { return saved; }
}