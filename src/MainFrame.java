import javax.swing.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("采油厂作业成本管理系统 (事务/游标/存储过程/触发器)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);

        // 菜单栏
        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("操作");
        JMenuItem addItem = new JMenuItem("新增项目");
        addItem.addActionListener(e -> {
            AddDialog dlg = new AddDialog(this);
            dlg.setVisible(true);
            if (dlg.isSaved()) {
                ((QueryPanel) getContentPane().getComponent(0)).refreshTable();
            }
        });
        menu.add(addItem);
        bar.add(menu);
        setJMenuBar(bar);

        // 主界面（这个最关键，之前漏了）
        add(new QueryPanel());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);  // 显示窗口
        });
    }
}