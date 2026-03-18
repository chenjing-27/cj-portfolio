package admin;

// 信息维护标签页

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;
import util.DatabaseConnection;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class BlacklistSystemPanel extends JPanel {
private JTabbedPane tabbedPane;
private String adminId;
    
    public BlacklistSystemPanel(String adminId) {
        this.adminId = adminId;
        setLayout(new BorderLayout());
        initComponents();
    }
    
    private void initComponents() {
        tabbedPane = new JTabbedPane();
        
        // 黑名单管理
        tabbedPane.addTab("黑名单管理", new BlacklistManagementPanel(adminId));
        
        // 操作记录
        tabbedPane.addTab("操作记录", new OperationLogPanel(adminId));
        
        add(tabbedPane, BorderLayout.CENTER);
    }
}

class BlacklistManagementPanel extends JPanel {
    private JTable blacklistTable;
    private DefaultTableModel tableModel;
    private JTextField studentIdField, studentNameField, reasonField;
    private JComboBox<String> durationCombo;
    private JButton addButton, removeButton, modifyButton, clearButton;
    private String adminId;
    
    public BlacklistManagementPanel(String adminId) {
        this.adminId = adminId;
        setLayout(new BorderLayout());
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        // 输入面板
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("黑名单信息"));
        
        inputPanel.add(new JLabel("学号:"));
        studentIdField = new JTextField();
        inputPanel.add(studentIdField);
        
        inputPanel.add(new JLabel("学生姓名:"));
        studentNameField = new JTextField();
        inputPanel.add(studentNameField);
        
        inputPanel.add(new JLabel("加入原因:"));
        reasonField = new JTextField();
        inputPanel.add(reasonField);
        
        inputPanel.add(new JLabel("有效期:"));
        durationCombo = new JComboBox<>(new String[]{"一周", "两周", "一个月"});
        inputPanel.add(durationCombo);
        
        add(inputPanel, BorderLayout.NORTH);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("加入黑名单");
        removeButton = new JButton("移除黑名单");
        JButton clearAllButton = new JButton("清空黑名单");
        
        addButton.addActionListener(e -> addToBlacklist());
        removeButton.addActionListener(e -> removeFromBlacklist());
        clearAllButton.addActionListener(e -> clearAllBlacklist());
        
        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(clearAllButton);
        
        add(buttonPanel, BorderLayout.CENTER);
        
        // 黑名单表格
        String[] columnNames = {"学号", "学生姓名", "开始时间", "结束时间", "状态", "加入原因", "操作管理员"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        blacklistTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(blacklistTable);
        add(scrollPane, BorderLayout.SOUTH);
        
        // 表格选择事件
        blacklistTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedBlacklist();
            }
        });
        
        // 学号输入框事件
        studentIdField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                loadStudentName();
            }
        });
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT b.student_id, s.student_name, b.start_date, b.end_date, b.status, " +
                 "b.admin_id, a.admin_name, b.reason " +
                 "FROM blacklist b " +
                 "JOIN student_info s ON b.student_id = s.student_id " +
                 "LEFT JOIN admin_info a ON b.admin_id = a.admin_id " +
                 "ORDER BY b.create_time DESC")) {
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("student_id"));
                row.add(rs.getString("student_name"));
                row.add(rs.getDate("start_date"));
                row.add(rs.getDate("end_date"));
                row.add(getStatusText(rs.getInt("status"), rs.getDate("end_date")));
                row.add(rs.getString("reason")); // 显示实际的原因
                row.add(rs.getString("admin_name"));
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadStudentName() {
        String studentId = studentIdField.getText().trim();
        if (!studentId.isEmpty()) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT student_name FROM student_info WHERE student_id = ?")) {
                pstmt.setString(1, studentId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    studentNameField.setText(rs.getString("student_name"));
                } else {
                    studentNameField.setText("");
                    JOptionPane.showMessageDialog(this, "未找到该学号的学生", "提示", JOptionPane.WARNING_MESSAGE);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void addToBlacklist() {
        String studentId = studentIdField.getText().trim();
        String studentName = studentNameField.getText().trim();
        String reason = reasonField.getText().trim();
        String duration = (String) durationCombo.getSelectedItem();
        
        if (studentId.isEmpty() || studentName.isEmpty() || reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写学号、学生姓名和加入原因", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 检查学生是否已在黑名单中
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT COUNT(*) FROM blacklist WHERE student_id = ? AND status = 1 AND end_date >= CURDATE()")) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(this, "该学生已在黑名单中", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
        
        // 计算结束日期
        Calendar startDate = Calendar.getInstance();
        Calendar endDate;
        
        switch (duration) {
            case "一周":
                endDate = (Calendar) startDate.clone();
                endDate.add(Calendar.WEEK_OF_YEAR, 1);
                break;
            case "两周":
                endDate = (Calendar) startDate.clone();
                endDate.add(Calendar.WEEK_OF_YEAR, 2);
                break;
            case "一个月":
                endDate = (Calendar) startDate.clone();
                endDate.add(Calendar.MONTH, 1);
                break;

            default:
                endDate = (Calendar) startDate.clone();
                endDate.add(Calendar.WEEK_OF_YEAR, 1);
        }
        
        // 添加到黑名单
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO blacklist (student_id, start_date, end_date, status, admin_id, reason) VALUES (?, ?, ?, 1, ?, ?)")) {
            pstmt.setString(1, studentId);
            pstmt.setDate(2, new java.sql.Date(startDate.getTimeInMillis()));
            pstmt.setDate(3, new java.sql.Date(endDate.getTimeInMillis()));
            pstmt.setString(4, adminId); // 使用当前登录的管理员ID
            pstmt.setString(5, reason); // 添加原因字段
            
            int result = pstmt.executeUpdate();
            if (result > 0) {
                // 记录操作日志
                try (PreparedStatement logStmt = conn.prepareStatement(
                    "INSERT INTO operation_log (admin_id, operation_type, operation_content, student_id) VALUES (?, ?, ?, ?)")) {
                    logStmt.setString(1, adminId);
                    logStmt.setString(2, "加入黑名单");
                    logStmt.setString(3, "将学生 " + studentName + " (" + studentId + ") 加入黑名单，原因: " + reason);
                    logStmt.setString(4, studentId);
                    logStmt.executeUpdate();
                }
                
                JOptionPane.showMessageDialog(this, "学生已加入黑名单", "成功", JOptionPane.INFORMATION_MESSAGE);
                studentIdField.setText("");
                studentNameField.setText("");
                reasonField.setText("");
                blacklistTable.clearSelection();
                loadData();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "添加失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void removeFromBlacklist() {
        int selectedRow = blacklistTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请选择要移除的黑名单记录", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        String studentName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要将学生 " + studentName + " (" + studentId + ") 从黑名单中移除吗？", 
            "确认移除", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "UPDATE blacklist SET status = -1 WHERE student_id = ? AND status = 1")) {
                pstmt.setString(1, studentId);
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    // 记录操作日志
                    try (PreparedStatement logStmt = conn.prepareStatement(
                        "INSERT INTO operation_log (admin_id, operation_type, operation_content, student_id) VALUES (?, ?, ?, ?)")) {
                        logStmt.setString(1, adminId);
                        logStmt.setString(2, "移除黑名单");
                        logStmt.setString(3, "将学生 " + studentName + " (" + studentId + ") 从黑名单中移除");
                        logStmt.setString(4, studentId);
                        logStmt.executeUpdate();
                    }
                    
                    JOptionPane.showMessageDialog(this, "学生已从黑名单中移除", "成功", JOptionPane.INFORMATION_MESSAGE);
                    studentIdField.setText("");
                    studentNameField.setText("");
                    reasonField.setText("");
                    blacklistTable.clearSelection();
                    loadData();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "移除失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    

    
    private void loadSelectedBlacklist() {
        int selectedRow = blacklistTable.getSelectedRow();
        if (selectedRow != -1) {
            studentIdField.setText((String) tableModel.getValueAt(selectedRow, 0));
            studentNameField.setText((String) tableModel.getValueAt(selectedRow, 1));
            reasonField.setText("违规行为"); // 简化显示
        }
    }
    

    
    // 清空所有黑名单记录
    private void clearAllBlacklist() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确定要清空所有黑名单记录吗？此操作不可恢复！", 
            "确认清空", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "UPDATE blacklist SET status = -1 WHERE status = 1")) {
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    // 记录操作日志
                    try (PreparedStatement logStmt = conn.prepareStatement(
                        "INSERT INTO operation_log (admin_id, operation_type, operation_content) VALUES (?, ?, ?)")) {
                        logStmt.setString(1, adminId);
                        logStmt.setString(2, "清空黑名单");
                        logStmt.setString(3, "清空了所有黑名单记录，共影响 " + result + " 条记录");
                        logStmt.executeUpdate();
                    }
                    
                    JOptionPane.showMessageDialog(this, "已清空所有黑名单记录", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, "没有可清空的黑名单记录", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "清空失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private String getStatusText(int status, Date endDate) {
        if (status == -1) {
            return "已移除";
        }
        
        // 根据结束日期判断是否过期
        if (endDate != null) {
            Calendar currentDate = Calendar.getInstance();
            Calendar endCalendar = Calendar.getInstance();
            endCalendar.setTime(endDate);
            
            if (currentDate.after(endCalendar)) {
                return "已过期";
            } else {
                return "黑名单";
            }
        }
        
        return "未知";
    }
}

class OperationLogPanel extends JPanel {
    private JTable logTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private String adminId;
    
    public OperationLogPanel(String adminId) {
        this.adminId = adminId;
        setLayout(new BorderLayout());
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 控制面板 - 使用更好的布局
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        controlPanel.setBorder(BorderFactory.createTitledBorder("操作控制"));
        refreshButton = new JButton("刷新日志");
        refreshButton.addActionListener(e -> loadData());
        controlPanel.add(refreshButton);
        
        add(controlPanel, BorderLayout.NORTH);
        
        // 日志表格 - 添加更好的表格配置
        String[] columnNames = {"操作人", "操作时间", "操作类型", "操作内容", "影响学生"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        logTable = new JTable(tableModel);
        logTable.setRowHeight(25);
        logTable.getTableHeader().setReorderingAllowed(false);
        
        // 设置列宽
        logTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // 操作人
        logTable.getColumnModel().getColumn(1).setPreferredWidth(120); // 操作时间
        logTable.getColumnModel().getColumn(2).setPreferredWidth(100); // 操作类型
        logTable.getColumnModel().getColumn(3).setPreferredWidth(150); // 操作内容
        logTable.getColumnModel().getColumn(4).setPreferredWidth(120); // 影响学生
        
        JScrollPane scrollPane = new JScrollPane(logTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("操作记录"));
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        
        // 从数据库加载真实操作日志记录
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT o.operation_time, o.operation_type, o.operation_content, " +
                 "o.student_id, s.student_name, o.admin_id, a.admin_name " +
                 "FROM operation_log o " +
                 "LEFT JOIN student_info s ON o.student_id = s.student_id " +
                 "LEFT JOIN admin_info a ON o.admin_id = a.admin_id " +
                 "ORDER BY o.operation_time DESC")) {
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString("admin_name")); // 显示实际执行操作的管理员
                row.add(rs.getTimestamp("operation_time"));
                row.add(rs.getString("operation_type"));
                row.add(rs.getString("operation_content"));
                row.add(rs.getString("student_id") + " (" + rs.getString("student_name") + ")");
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载操作日志失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // 根据管理员ID获取管理员名称
    private String getAdminName(String adminId) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT admin_name FROM admin_info WHERE admin_id = ?")) {
            pstmt.setString(1, adminId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("admin_name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "管理员" + adminId; // 如果查询失败，返回默认名称
    }
}
