import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;

public class EditDialog extends JDialog {
    private String id;
    private JTextField unitField, wellField, amountField, personField, dateField;
    private boolean updated = false;

    public EditDialog(JFrame parent, String id, String unit, String well, BigDecimal amount, String person, Date date) {
        super(parent, "编辑项目", true);
        this.id = id;
        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(6, 2, 10, 10));
        add(new JLabel("编号:")); add(new JLabel(id));
        add(new JLabel("预算单位:")); unitField = new JTextField(unit); add(unitField);
        add(new JLabel("井号:")); wellField = new JTextField(well); add(wellField);
        add(new JLabel("预算金额:")); amountField = new JTextField(amount.toString()); add(amountField);
        add(new JLabel("预算人:")); personField = new JTextField(person); add(personField);
        add(new JLabel("日期:")); dateField = new JTextField(date.toString()); add(dateField);

        JPanel btnPanel = new JPanel();
        JButton saveBtn = new JButton("更新");
        JButton cancelBtn = new JButton("取消");
        btnPanel.add(saveBtn); btnPanel.add(cancelBtn);
        add(btnPanel);
        saveBtn.addActionListener(e -> update());
        cancelBtn.addActionListener(e -> dispose());
    }
    private void update() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE 作业项目表 SET 预算单位=?, 井号=?, 预算金额=?, 预算人=?, 预算日期=? WHERE 作业编号=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, unitField.getText());
            pstmt.setString(2, wellField.getText());
            pstmt.setBigDecimal(3, new BigDecimal(amountField.getText()));
            pstmt.setString(4, personField.getText());
            pstmt.setDate(5, Date.valueOf(dateField.getText()));
            pstmt.setString(6, id);
            pstmt.executeUpdate();
            updated = true;
            JOptionPane.showMessageDialog(this, "更新成功");
            dispose();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "更新失败：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }
    public boolean isUpdated() { return updated; }
}