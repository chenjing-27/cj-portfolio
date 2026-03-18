package admin;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import util.DatabaseConnection;

public class UserManagementPanel extends JPanel {
    private JTabbedPane tabbedPane;
    
    public UserManagementPanel() {
        setLayout(new BorderLayout());
        initComponents();
    }
    
    private void initComponents() {
        // 顶部标题
        JLabel titleLabel = new JLabel("用户管理", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);
        
        // 标签页
        tabbedPane = new JTabbedPane();
        
        // 学生账户管理
        tabbedPane.addTab("学生账户管理", new StudentManagementPanel());
        
        // 管理员账户管理
        tabbedPane.addTab("管理员账户管理", new AdminManagementPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
}

class StudentManagementPanel extends JPanel {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JButton detailButton;
    // 新增学生表单字段
    private JTextField addIdField;
    private JTextField addNameField;
    private JPasswordField addPasswordField;
    private JComboBox<String> addMajorCombo;
    private JComboBox<String> addGradeCombo;
    private JComboBox<String> addClassCombo;
    private JTextField addPhoneField;
    
    public StudentManagementPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        // 筛选面板
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        // 专业筛选
        JLabel majorLabel = new JLabel("专业:");
        JComboBox<String> majorComboBox = new JComboBox<>(new String[]{"全部", "软件工程", "计算机科学与技术", "应用统计"});
        
        // 年段筛选
        JLabel gradeLabel = new JLabel("年段:");
        JComboBox<String> gradeComboBox = new JComboBox<>(new String[]{"全部", "22", "23", "24", "25"});
        
        // 班级筛选
        JLabel classLabel = new JLabel("班级:");
        JComboBox<String> classComboBox = new JComboBox<>(new String[]{"全部", "01", "02", "03", "04"});
        
        // 筛选按钮
        JButton filterButton = new JButton("筛选");
        filterButton.addActionListener(e -> applyFilters(
            (String) majorComboBox.getSelectedItem(),
            (String) gradeComboBox.getSelectedItem(),
            (String) classComboBox.getSelectedItem()
        ));
        
        filterPanel.add(majorLabel);
        filterPanel.add(majorComboBox);
        filterPanel.add(gradeLabel);
        filterPanel.add(gradeComboBox);
        filterPanel.add(classLabel);
        filterPanel.add(classComboBox);
        filterPanel.add(filterButton);
        
        add(filterPanel, BorderLayout.NORTH);
        
        // 表格模型（新增“删除”列）
        String[] columnNames = {"序号", "学号", "姓名", "年段", "班级", "操作", "删除"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5 || column == 6; // 操作与删除列可编辑
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5 || columnIndex == 6) {
                    return JButton.class;
                }
                return String.class;
            }
        };
        
        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(30);
        
        // 操作与删除列渲染器和编辑器
        studentTable.getColumn("操作").setCellRenderer(new ButtonRenderer());
        studentTable.getColumn("操作").setCellEditor(new ButtonEditor(new JCheckBox()));
        studentTable.getColumn("删除").setCellRenderer(new ButtonRenderer());
        studentTable.getColumn("删除").setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        add(scrollPane, BorderLayout.CENTER);

        // 新增学生 - 表单面板
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBorder(BorderFactory.createTitledBorder("新增学生账号"));
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(6, 8, 6, 8);
        gbc2.anchor = GridBagConstraints.WEST;
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        // 学号
        gbc2.gridx = 0; gbc2.gridy = row;
        addPanel.add(new JLabel("学号:"), gbc2);
        gbc2.gridx = 1;
        addIdField = new JTextField(10);
        addPanel.add(addIdField, gbc2);

        // 姓名
        gbc2.gridx = 2; gbc2.gridy = row;
        addPanel.add(new JLabel("姓名:"), gbc2);
        gbc2.gridx = 3;
        addNameField = new JTextField(8);
        addPanel.add(addNameField, gbc2);
        row++;

        // 密码
        gbc2.gridx = 0; gbc2.gridy = row;
        addPanel.add(new JLabel("密码:"), gbc2);
        gbc2.gridx = 1;
        addPasswordField = new JPasswordField(10);
        addPasswordField.setToolTipText("不填默认为123456");
        addPanel.add(addPasswordField, gbc2);

        // 手机
        gbc2.gridx = 2; gbc2.gridy = row;
        addPanel.add(new JLabel("手机号:"), gbc2);
        gbc2.gridx = 3;
        addPhoneField = new JTextField(11);
        addPanel.add(addPhoneField, gbc2);
        row++;

        // 专业
        gbc2.gridx = 0; gbc2.gridy = row;
        addPanel.add(new JLabel("专业:"), gbc2);
        gbc2.gridx = 1;
        addMajorCombo = new JComboBox<>(new String[]{"软件工程", "计算机科学与技术", "应用统计"});
        addPanel.add(addMajorCombo, gbc2);

        // 年段
        gbc2.gridx = 2; gbc2.gridy = row;
        addPanel.add(new JLabel("年段:"), gbc2);
        gbc2.gridx = 3;
        addGradeCombo = new JComboBox<>(new String[]{"22", "23", "24", "25"});
        addPanel.add(addGradeCombo, gbc2);
        row++;

        // 班级
        gbc2.gridx = 0; gbc2.gridy = row;
        addPanel.add(new JLabel("班级:"), gbc2);
        gbc2.gridx = 1;
        addClassCombo = new JComboBox<>(new String[]{"01", "02", "03", "04"});
        addPanel.add(addClassCombo, gbc2);

        // 提交按钮
        gbc2.gridx = 2; gbc2.gridy = row; gbc2.gridwidth = 2;
        JButton addButton = new JButton("新增学生");
        addButton.addActionListener(e -> addStudent());
        addPanel.add(addButton, gbc2);

        add(addPanel, BorderLayout.SOUTH);
    }
    
    private void applyFilters(String major, String grade, String studentClass) {
        loadData(major, grade, studentClass);
    }

    // 新增学生账号
    private void addStudent() {
        String studentId = addIdField.getText().trim();
        String studentName = addNameField.getText().trim();
        String password = new String(addPasswordField.getPassword()).trim();
        String phone = addPhoneField.getText().trim();
        String major = (String) addMajorCombo.getSelectedItem();
        String grade = (String) addGradeCombo.getSelectedItem();
        String studentClass = (String) addClassCombo.getSelectedItem();

        // 基本校验
        if (studentId.isEmpty() || studentName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "学号与姓名不能为空", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!studentId.matches("[0-9A-Za-z_-]{4,20}")) {
            JOptionPane.showMessageDialog(this, "学号应为8位数字", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!phone.isEmpty() && !phone.matches("[0-9-+]{6,20}")) {
            JOptionPane.showMessageDialog(this, "手机号格式不正确", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password.isEmpty()) {
            password = "123456"; // 默认密码
        }

        // 检查是否已存在
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement checkStmt = conn.prepareStatement(
                "SELECT COUNT(*) FROM student_info WHERE student_id = ?")) {
                checkStmt.setString(1, studentId);
                ResultSet crs = checkStmt.executeQuery();
                if (crs.next() && crs.getInt(1) > 0) {
                    JOptionPane.showMessageDialog(this, "该学号已存在", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            // 插入新学生
            try (PreparedStatement insertStmt = conn.prepareStatement(
                "INSERT INTO student_info (student_id, student_name, student_password, major, grade, student_class, student_phone) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                insertStmt.setString(1, studentId);
                insertStmt.setString(2, studentName);
                insertStmt.setString(3, password);
                insertStmt.setString(4, major);
                insertStmt.setString(5, grade);
                insertStmt.setString(6, studentClass);
                insertStmt.setString(7, phone.isEmpty() ? null : phone);

                int result = insertStmt.executeUpdate();
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "新增学生成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    // 刷新表格并清空表单
                    loadData();
                    clearAddForm();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "新增失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearAddForm() {
        addIdField.setText("");
        addNameField.setText("");
        addPasswordField.setText("");
        addPhoneField.setText("");
        addMajorCombo.setSelectedIndex(0);
        addGradeCombo.setSelectedIndex(0);
        addClassCombo.setSelectedIndex(0);
    }
    
    private void loadData() {
        loadData("", "", "");
    }
    
    private void loadData(String major, String grade, String studentClass) {
        tableModel.setRowCount(0);
        
        StringBuilder sql = new StringBuilder(
            "SELECT student_id, student_name, grade, student_class, major FROM student_info");
        
        List<String> conditions = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        
        if (major != null && !major.isEmpty() && !major.equals("全部")) {
            conditions.add("major = ?");
            params.add(major);
        }
        
        if (grade != null && !grade.isEmpty() && !grade.equals("全部")) {
            conditions.add("grade = ?");
            params.add(grade);
        }
        
        if (studentClass != null && !studentClass.isEmpty() && !studentClass.equals("全部")) {
            conditions.add("student_class = ?");
            params.add(studentClass);
        }
        
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        
        sql.append(" ORDER BY student_id");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            // 设置参数
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
            
                int index = 1;
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(index++); // 序号
                    row.add(rs.getString("student_id"));
                    row.add(rs.getString("student_name"));
                    row.add(rs.getString("grade"));
                    row.add(rs.getString("student_class") + " (" + rs.getString("major") + ")");
                    
                    // 操作按钮：详情
                    JButton detailBtn = new JButton("详情");
                    detailBtn.addActionListener(e -> {
                        int rowIndex = studentTable.getSelectedRow();
                        if (rowIndex != -1) {
                            String sid = (String) tableModel.getValueAt(rowIndex, 1);
                            showStudentDetail(sid);
                        }
                    });
                    row.add(detailBtn);

                    // 删除按钮：列表页直接删除（含有效预约校验）
                    JButton delBtn = new JButton("删除");
                    delBtn.addActionListener(e -> {
                        int rowIndex = studentTable.getSelectedRow();
                        if (rowIndex == -1) return;
                        String sid = (String) tableModel.getValueAt(rowIndex, 1);
                        int confirm = JOptionPane.showConfirmDialog(this,
                            "确认要删除学生 " + sid + " 吗？此操作不可恢复！", "确认删除", JOptionPane.YES_NO_OPTION);
                        if (confirm != JOptionPane.YES_OPTION) return;
                        try (Connection delConn = DatabaseConnection.getConnection()) {
                            if (hasActiveReservations(delConn, sid)) {
                                JOptionPane.showMessageDialog(this,
                                    "无法删除该学生账号，该学生尚有未完成的预约记录。请先取消相关预约或等待预约结束后再尝试删除。",
                                    "删除受阻", JOptionPane.WARNING_MESSAGE);
                                return;
                            }
                            try (PreparedStatement del = delConn.prepareStatement("DELETE FROM student_info WHERE student_id = ?")) {
                                del.setString(1, sid);
                                int res = del.executeUpdate();
                                if (res > 0) {
                                    JOptionPane.showMessageDialog(this, "删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                                    loadData();
                                }
                            }
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(this, "删除失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                    row.add(delBtn);
                    
                    tableModel.addRow(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void showStudentDetail(String studentId) {
        JDialog detailDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "学生详情", true);
        detailDialog.setSize(620, 520);
        detailDialog.setLayout(new BorderLayout(10, 10));
        detailDialog.getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 主内容面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("学生详细信息");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titlePanel.add(titleLabel);

        // 可编辑信息面板
        JPanel detailPanel = new JPanel(new GridBagLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "基本信息",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 12)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 字段组件
        JTextField idField = new JTextField();
        idField.setEditable(false); // 学号不允许修改，避免外键兼容问题
        JTextField nameField = new JTextField();
        JComboBox<String> gradeCombo = new JComboBox<>(new String[]{"22", "23", "24", "25"});
        JComboBox<String> majorCombo = new JComboBox<>(new String[]{"软件工程", "计算机科学与技术", "应用统计"});
        JComboBox<String> classCombo = new JComboBox<>(new String[]{"01", "02", "03", "04"});
        JTextField phoneField = new JTextField();

        // 从数据库加载数据
        try (Connection detailConn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = detailConn.prepareStatement(
                 "SELECT * FROM student_info WHERE student_id = ?")) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                idField.setText(rs.getString("student_id"));
                nameField.setText(rs.getString("student_name"));
                gradeCombo.setSelectedItem(rs.getString("grade"));
                majorCombo.setSelectedItem(rs.getString("major"));
                classCombo.setSelectedItem(rs.getString("student_class"));
                phoneField.setText(rs.getString("student_phone"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        int row = 0;
        // 学号
        gbc.gridx = 0; gbc.gridy = row; detailPanel.add(createBoldLabel("学号:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; detailPanel.add(idField, gbc); gbc.gridwidth = 1; row++;
        // 姓名
        gbc.gridx = 0; gbc.gridy = row; detailPanel.add(createBoldLabel("姓名:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; detailPanel.add(nameField, gbc); gbc.gridwidth = 1; row++;
        // 年级
        gbc.gridx = 0; gbc.gridy = row; detailPanel.add(createBoldLabel("年级:"), gbc);
        gbc.gridx = 1; detailPanel.add(gradeCombo, gbc);
        // 专业
        gbc.gridx = 2; detailPanel.add(createBoldLabel("专业:"), gbc);
        gbc.gridx = 3; detailPanel.add(majorCombo, gbc); row++;
        // 班级
        gbc.gridx = 0; gbc.gridy = row; detailPanel.add(createBoldLabel("班级:"), gbc);
        gbc.gridx = 1; detailPanel.add(classCombo, gbc);
        // 手机号
        gbc.gridx = 2; detailPanel.add(createBoldLabel("手机号:"), gbc);
        gbc.gridx = 3; detailPanel.add(phoneField, gbc); row++;

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));

        JButton resetPasswordBtn = new JButton("重置密码");
        resetPasswordBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        resetPasswordBtn.setPreferredSize(new Dimension(100, 30));
        resetPasswordBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(detailDialog,
                "确认要将该学生的密码重置为默认密码吗？", "确认重置", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection resetConn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = resetConn.prepareStatement(
                         "UPDATE student_info SET student_password = ? WHERE student_id = ?")) {
                    pstmt.setString(1, "123456");
                    pstmt.setString(2, studentId);
                    int result = pstmt.executeUpdate();
                    if (result > 0) {
                        JOptionPane.showMessageDialog(detailDialog, "密码已重置为 123456", "成功", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(detailDialog, "密码重置失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton saveButton = new JButton("保存修改");
        saveButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        saveButton.setPreferredSize(new Dimension(100, 30));
        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(detailDialog, "姓名不能为空", "输入错误", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!phone.isEmpty() && !phone.matches("[0-9-+]{6,20}")) {
                JOptionPane.showMessageDialog(detailDialog, "手机号格式不正确", "输入错误", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (Connection updateConn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = updateConn.prepareStatement(
                     "UPDATE student_info SET student_name = ?, major = ?, grade = ?, student_class = ?, student_phone = ? WHERE student_id = ?")) {
                pstmt.setString(1, name);
                pstmt.setString(2, (String) majorCombo.getSelectedItem());
                pstmt.setString(3, (String) gradeCombo.getSelectedItem());
                pstmt.setString(4, (String) classCombo.getSelectedItem());
                pstmt.setString(5, phone.isEmpty() ? null : phone);
                pstmt.setString(6, studentId);
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    JOptionPane.showMessageDialog(detailDialog, "保存成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                    detailDialog.dispose();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(detailDialog, "保存失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });


        JButton closeButton = new JButton("关闭");
        closeButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        closeButton.setPreferredSize(new Dimension(100, 30));
        closeButton.addActionListener(e -> detailDialog.dispose());

        buttonPanel.add(resetPasswordBtn);
        buttonPanel.add(saveButton);
        buttonPanel.add(closeButton);

        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(detailPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        detailDialog.add(mainPanel, BorderLayout.CENTER);
        detailDialog.setLocationRelativeTo(this);
        detailDialog.setVisible(true);
    }

    // 复用方法：检查是否存在有效预约（状态1或2，且当前时间早于预约结束）
    private boolean hasActiveReservations(Connection conn, String studentId) throws SQLException {
        String checkSql = "SELECT COUNT(*) FROM reservation_info r " +
                          "JOIN time_slot t ON r.slot_id = t.slot_id " +
                          "WHERE r.student_id = ? AND r.status IN (1, 2) " +
                          "AND TIMESTAMP(r.date, t.end_time) > NOW()";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
            return false;
        }
    }
    
    private JLabel createBoldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 12));
        label.setPreferredSize(new Dimension(60, 20));
        return label;
    }
    
    private JLabel createValueLabel(String value) {
        JLabel label = new JLabel(value != null ? value : "-");
        label.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        label.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        return label;
    }
    
    private void addDetailField(JPanel panel, String label, String value) {
        panel.add(new JLabel(label + ":"));
        panel.add(new JLabel(value != null ? value : ""));
    }
}

class AdminManagementPanel extends JPanel {
    private JTable adminTable;
    private DefaultTableModel tableModel;
    
    public AdminManagementPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        // 表格模型
        String[] columnNames = {"序号", "管理员账号", "姓名", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // 只有操作列可编辑
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) {
                    return JButton.class;
                }
                return String.class;
            }
        };
        
        adminTable = new JTable(tableModel);
        adminTable.setRowHeight(30);
        
        // 操作列渲染器和编辑器
        adminTable.getColumn("操作").setCellRenderer(new ButtonRenderer());
        adminTable.getColumn("操作").setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(adminTable);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT admin_id, admin_name FROM admin_info ORDER BY admin_id");
             ResultSet rs = pstmt.executeQuery()) {
            
            int index = 1;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(index++); // 序号
                row.add(rs.getString("admin_id"));
                row.add(rs.getString("admin_name"));
                
                // 重置密码按钮
                JButton resetBtn = new JButton("重置密码");
                resetBtn.addActionListener(e -> {
                    int rowIndex = adminTable.getSelectedRow();
                    if (rowIndex != -1) {
                        String adminId = (String) tableModel.getValueAt(rowIndex, 1);
                        String adminName = (String) tableModel.getValueAt(rowIndex, 2);
                        resetAdminPassword(adminId, adminName);
                    }
                });
                row.add(resetBtn);
                
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void resetAdminPassword(String adminId, String adminName) {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "确认要重置管理员 " + adminName + " 的密码吗？", "确认重置", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(
                     "UPDATE admin_info SET admin_password = ? WHERE admin_id = ?")) {
                pstmt.setString(1, "123456");
                pstmt.setString(2, adminId);
                
                int result = pstmt.executeUpdate();
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, 
                        "管理员 " + adminName + " 的密码已重置为 123456", "成功", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "密码重置失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

// 按钮渲染器
class ButtonRenderer extends JButton implements TableCellRenderer {
    public ButtonRenderer() {
        setOpaque(true);
    }
    
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        if (value instanceof JButton) {
            JButton button = (JButton) value;
            if (isSelected) {
                button.setForeground(table.getSelectionForeground());
                button.setBackground(table.getSelectionBackground());
            } else {
                button.setForeground(table.getForeground());
                button.setBackground(UIManager.getColor("Button.background"));
            }
            return button;
        }
        return this;
    }
}

// 按钮编辑器
class ButtonEditor extends DefaultCellEditor {
    private JButton button;
    private String label;
    private boolean isPushed;
    
    public ButtonEditor(JCheckBox checkBox) {
        super(checkBox);
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(e -> fireEditingStopped());
    }
    
    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        if (value instanceof JButton) {
            button = (JButton) value;
            isPushed = true;
            return button;
        }
        return null;
    }
    
    @Override
    public Object getCellEditorValue() {
        if (isPushed) {
            // 触发按钮的action
            JButton btn = button;
            for (ActionListener al : btn.getActionListeners()) {
                al.actionPerformed(new ActionEvent(btn, ActionEvent.ACTION_PERFORMED, ""));
            }
        }
        isPushed = false;
        return button;
    }
    
    @Override
    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }
}
