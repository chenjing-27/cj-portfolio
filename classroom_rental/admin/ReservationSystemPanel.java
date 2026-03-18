package admin;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Vector;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.io.*;
import util.DatabaseConnection;
import util.TimeSlotMultiDropdown;

public class ReservationSystemPanel extends JPanel {
    private JTabbedPane tabbedPane;
    
    public ReservationSystemPanel() {
        setLayout(new BorderLayout());
        initComponents();
    }
    
    private void initComponents() {
        // 顶部导航标题
        JLabel titleLabel = new JLabel("预约管理", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        tabbedPane = new JTabbedPane();
        
        // 预约审核
        tabbedPane.addTab("预约审核", new ReservationReviewPanel());
        
        // 预约记录查询
        tabbedPane.addTab("预约记录查询", new ReservationQueryPanel());
        
        add(titleLabel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }
}

class ReservationReviewPanel extends JPanel {
    private JTable reservationTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;
    private JPanel paginationPanel;
    private int currentPage = 1;
    private int pageSize = 20;
    private int totalRecords = 0;
    
    public ReservationReviewPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        // 控制面板
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton = new JButton("刷新");
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadData();
            }
        });
        controlPanel.add(refreshButton);
        
        add(controlPanel, BorderLayout.NORTH);
        
        // 预约表格
        String[] columnNames = {"序号", "学号", "姓名", "预约教室", "预约日期", "预约时段", "预约用途", "申请时间", "操作"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8; // 只有操作列可编辑
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 8) {
                    return Object.class;
                }
                return String.class;
            }
        };
        
        reservationTable = new JTable(tableModel);
        reservationTable.setRowHeight(30);
        reservationTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        reservationTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        reservationTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        reservationTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        reservationTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        reservationTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        reservationTable.getColumnModel().getColumn(6).setPreferredWidth(150);
        reservationTable.getColumnModel().getColumn(7).setPreferredWidth(120);
        reservationTable.getColumnModel().getColumn(8).setPreferredWidth(100);
        
        // 设置操作列渲染器和编辑器
        reservationTable.getColumn("操作").setCellRenderer((TableCellRenderer) new ButtonRenderer());
        reservationTable.getColumn("操作").setCellEditor(new ButtonEditor(new JCheckBox()));
        
        JScrollPane scrollPane = new JScrollPane(reservationTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // 分页面板
        paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        add(paginationPanel, BorderLayout.SOUTH);
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        
        // 获取总记录数
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement countStmt = conn.prepareStatement(
                 "SELECT COUNT(*) as total " +
                 "FROM reservation_info r " +
                 "JOIN student_info s ON r.student_id = s.student_id " +
                 "JOIN classroom_info c ON r.classroom_id = c.classroom_id " +
                 "JOIN time_slot t ON r.slot_id = t.slot_id " +
                 "WHERE r.status = 2")) {
            
            ResultSet countRs = countStmt.executeQuery();
            if (countRs.next()) {
                totalRecords = countRs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // 计算分页
        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);
        if (currentPage > totalPages && totalPages > 0) {
            currentPage = totalPages;
        }
        
        // 加载当前页数据
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT r.student_id, s.student_name, c.classroom_name, " +
                 "r.date, CONCAT(t.start_time, '-', t.end_time) as time_slot, " +
                 "r.create_time " +
                 "FROM reservation_info r " +
                 "JOIN student_info s ON r.student_id = s.student_id " +
                 "JOIN classroom_info c ON r.classroom_id = c.classroom_id " +
                 "JOIN time_slot t ON r.slot_id = t.slot_id " +
                 "WHERE r.status = 2 " + // 只显示待审核的预约
                 "ORDER BY r.create_time DESC " +
                 "LIMIT ? OFFSET ?")) {
            
            pstmt.setInt(1, pageSize);
            pstmt.setInt(2, (currentPage - 1) * pageSize);
            
            ResultSet rs = pstmt.executeQuery();
            int startIndex = (currentPage - 1) * pageSize + 1;
            
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(startIndex++); // 序号
                row.add(rs.getString("student_id"));
                row.add(rs.getString("student_name"));
                row.add(rs.getString("classroom_name"));
                row.add(rs.getDate("date").toString());
                row.add(rs.getString("time_slot"));
                row.add(""); // 预约用途（空字符串）
                row.add(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(rs.getTimestamp("create_time")));
                row.add("审核"); // 操作按钮
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
        
        // 更新分页控件
        updatePagination(totalPages);
    }
    
    private void updatePagination(int totalPages) {
        paginationPanel.removeAll();
        
        if (totalPages > 0) {
            JLabel pageInfo = new JLabel("第 " + currentPage + " 页/共 " + totalPages + " 页，共 " + totalRecords + " 条记录");
            pageInfo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            paginationPanel.add(pageInfo);
            
            if (currentPage > 1) {
                JButton prevButton = new JButton("上一页");
                prevButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                prevButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        currentPage--;
                        loadData();
                    }
                });
                paginationPanel.add(prevButton);
            }
            
            if (currentPage < totalPages) {
                JButton nextButton = new JButton("下一页");
                nextButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
                nextButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        currentPage++;
                        loadData();
                    }
                });
                paginationPanel.add(nextButton);
            }
        } else {
            JLabel noDataLabel = new JLabel("暂无待审核预约");
            noDataLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            paginationPanel.add(noDataLabel);
        }
        
        paginationPanel.revalidate();
        paginationPanel.repaint();
    }
    
    // 操作按钮渲染器
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setFont(new Font("微软雅黑", Font.PLAIN, 12));
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }
    
    // 操作按钮编辑器
    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private int editingRow;
        
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                }
            });
        }
        
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            editingRow = row;
            return button;
        }
        
        public Object getCellEditorValue() {
            if (isPushed && editingRow >= 0 && editingRow < tableModel.getRowCount()) {
                // 处理审核操作
                handleReviewAction(editingRow);
            }
            isPushed = false;
            return label;
        }
        
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
        
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }
    
    private void handleReviewAction(int row) {
        String studentId = (String) tableModel.getValueAt(row, 1);
        String studentName = (String) tableModel.getValueAt(row, 2);
        String classroom = (String) tableModel.getValueAt(row, 3);
        String date = (String) tableModel.getValueAt(row, 4);
        String timeSlot = (String) tableModel.getValueAt(row, 5);
        String purpose = (String) tableModel.getValueAt(row, 6);
        
        // 创建审核对话框
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "审核预约申请", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel infoPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        infoPanel.add(new JLabel("学号:"));
        infoPanel.add(new JLabel(studentId));
        infoPanel.add(new JLabel("姓名:"));
        infoPanel.add(new JLabel(studentName));
        infoPanel.add(new JLabel("预约教室:"));
        infoPanel.add(new JLabel(classroom));
        infoPanel.add(new JLabel("预约日期:"));
        infoPanel.add(new JLabel(date));
        infoPanel.add(new JLabel("预约时段:"));
        infoPanel.add(new JLabel(timeSlot));
        infoPanel.add(new JLabel("预约用途:"));
        infoPanel.add(new JLabel(purpose));
        
        JPanel actionPanel = new JPanel(new FlowLayout());
        JButton approveButton = new JButton("通过");
        JButton rejectButton = new JButton("拒绝");
        JButton cancelButton = new JButton("取消");
        
        approveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (approveReservationInDB(studentId, classroom, date, timeSlot)) {
                    JOptionPane.showMessageDialog(dialog, "预约申请已通过", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadData();
                }
            }
        });
        
        rejectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String reason = JOptionPane.showInputDialog(dialog, "请输入驳回原因:", "驳回原因", JOptionPane.QUESTION_MESSAGE);
                if (reason != null && !reason.trim().isEmpty()) {
                    if (rejectReservationInDB(studentId, classroom, date, timeSlot, reason.trim())) {
                        JOptionPane.showMessageDialog(dialog, "预约申请已驳回", "成功", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        loadData();
                    }
                } else if (reason != null) {
                    JOptionPane.showMessageDialog(dialog, "驳回原因不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });
        
        actionPanel.add(approveButton);
        actionPanel.add(rejectButton);
        actionPanel.add(cancelButton);
        
        dialog.add(infoPanel, BorderLayout.CENTER);
        dialog.add(actionPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    

    
    private boolean approveReservationInDB(String studentId, String classroomName, String date, String timeSlot) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE reservation_info r " +
                 "JOIN classroom_info c ON r.classroom_id = c.classroom_id " +
                 "JOIN time_slot t ON r.slot_id = t.slot_id " +
                 "SET r.status = 1 " + // 设置为使用中
                 "WHERE r.student_id = ? AND c.classroom_name = ? AND r.date = ? " +
                 "AND CONCAT(t.start_time, '-', t.end_time) = ?")) {
            
            pstmt.setString(1, studentId);
            pstmt.setString(2, classroomName);
            pstmt.setString(3, date);
            pstmt.setString(4, timeSlot);
            
            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean rejectReservationInDB(String studentId, String classroomName, String date, String timeSlot, String reason) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "UPDATE reservation_info r " +
                 "JOIN classroom_info c ON r.classroom_id = c.classroom_id " +
                 "JOIN time_slot t ON r.slot_id = t.slot_id " +
                 "SET r.status = -1 " + // 设置为拒绝状态，而不是删除记录
                 "WHERE r.student_id = ? AND c.classroom_name = ? AND r.date = ? " +
                 "AND CONCAT(t.start_time, '-', t.end_time) = ?")) {
            
            pstmt.setString(1, studentId);
            pstmt.setString(2, classroomName);
            pstmt.setString(3, date);
            pstmt.setString(4, timeSlot);
            
            int result = pstmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private String getStatusText(int status) {
        switch (status) {
            case 1: return "通过";
            case -1: return "拒绝";
            default: return "未知";
        }
    }
}

class ReservationQueryPanel extends JPanel {
    private JTable queryTable;
    private DefaultTableModel tableModel;
    private JTextField studentIdField, studentNameField;
    private JComboBox<String> gradeComboBox, majorComboBox;
    private JTextField startDateField, endDateField;
    private JComboBox<String> statusComboBox;
    private TimeSlotMultiDropdown timeSlotDropdown;
    private JButton queryButton, clearButton, exportButton;
    private JLabel pageInfoLabel;
    private JButton prevPageButton, nextPageButton;
    private int currentPage = 1;
    private int pageSize = 20;
    private int totalRecords = 0;
    
    public ReservationQueryPanel() {
        setLayout(new BorderLayout());
        initComponents();
        // 初始化完成后自动加载数据
        performQuery();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 主查询面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // 查询条件面板 - 重新设计布局
        JPanel queryPanel = new JPanel(new GridLayout(4, 4, 10, 10));
        queryPanel.setBorder(BorderFactory.createTitledBorder("查询条件"));
        queryPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("查询条件"),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // 第一行：学号、姓名
        queryPanel.add(new JLabel("学号:", JLabel.RIGHT));
        studentIdField = new JTextField();
        studentIdField.setPreferredSize(new Dimension(120, 25));
        queryPanel.add(studentIdField);
        
        queryPanel.add(new JLabel("姓名:", JLabel.RIGHT));
        studentNameField = new JTextField();
        studentNameField.setPreferredSize(new Dimension(120, 25));
        queryPanel.add(studentNameField);
        
        // 第二行：年级、专业
        queryPanel.add(new JLabel("年级:", JLabel.RIGHT));
        String[] gradeOptions = {"全部", "22", "23", "24", "25"};
        gradeComboBox = new JComboBox<>(gradeOptions);
        gradeComboBox.setPreferredSize(new Dimension(120, 25));
        queryPanel.add(gradeComboBox);
        
        queryPanel.add(new JLabel("专业:", JLabel.RIGHT));
        String[] majorOptions = {"全部", "计算机科学与技术", "软件工程", "应用统计"};
        majorComboBox = new JComboBox<>(majorOptions);
        majorComboBox.setPreferredSize(new Dimension(120, 25));
        queryPanel.add(majorComboBox);
        
        // 第三行：开始日期、结束日期（手动输入）
        queryPanel.add(new JLabel("开始日期:", JLabel.RIGHT));
        startDateField = new JTextField();
        startDateField.setEditable(true);
        startDateField.setPreferredSize(new Dimension(120, 25));
        startDateField.setToolTipText("格式：YYYY-MM-DD，如：2024-09-05");
        queryPanel.add(startDateField);
        
        queryPanel.add(new JLabel("结束日期:", JLabel.RIGHT));
        endDateField = new JTextField();
        endDateField.setEditable(true);
        endDateField.setPreferredSize(new Dimension(120, 25));
        endDateField.setToolTipText("格式：YYYY-MM-DD，如：2024-09-05");
        queryPanel.add(endDateField);
        
        // 第四行：状态、时间段
        queryPanel.add(new JLabel("状态:", JLabel.RIGHT));
        String[] statusOptions = {"全部", "通过", "拒绝", "待审核"};
        statusComboBox = new JComboBox<>(statusOptions);
        statusComboBox.setPreferredSize(new Dimension(120, 25));
        queryPanel.add(statusComboBox);
        
        queryPanel.add(new JLabel("时间段:", JLabel.RIGHT));
        timeSlotDropdown = new util.TimeSlotMultiDropdown();
        timeSlotDropdown.setPreferredSize(new Dimension(220, 28));
        queryPanel.add(timeSlotDropdown);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        queryButton = new JButton("查询");
        clearButton = new JButton("清空");
        exportButton = new JButton("导出");
        
        queryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performQuery();
            }
        });
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });
        exportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportData();
            }
        });
        
        buttonPanel.add(queryButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exportButton);

        // 组合查询条件与按钮，置于顶部
        JPanel filtersPanel = new JPanel(new BorderLayout());
        filtersPanel.add(queryPanel, BorderLayout.CENTER);
        filtersPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(filtersPanel, BorderLayout.NORTH);
        
        // 查询结果表格
        String[] columnNames = {"序号", "学号", "学生姓名", "预约教室", "预约日期", "预约时段", "预约用途", "审核状态", "审核时间", "驳回原因"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        queryTable = new JTable(tableModel);
        queryTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        queryTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 12));
        JScrollPane scrollPane = new JScrollPane(queryTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // 分页控制面板
        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        prevPageButton = new JButton("上一页");
        pageInfoLabel = new JLabel("第 0 页 / 共 0 页 (0 条记录)");
        nextPageButton = new JButton("下一页");
        
        prevPageButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentPage > 1) {
                    currentPage--;
                    performQuery();
                }
            }
        });
        
        nextPageButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int totalPages = (int) Math.ceil((double) totalRecords / pageSize);
                if (currentPage < totalPages) {
                    currentPage++;
                    performQuery();
                }
            }
        });
        
        paginationPanel.add(prevPageButton);
        paginationPanel.add(pageInfoLabel);
        paginationPanel.add(nextPageButton);
        
        add(paginationPanel, BorderLayout.SOUTH);
    }
    
    private void performQuery() {
        String studentId = studentIdField.getText().trim();
        String studentName = studentNameField.getText().trim();
        String grade = gradeComboBox.getSelectedIndex() == 0 ? "" : (String) gradeComboBox.getSelectedItem();
        String major = majorComboBox.getSelectedIndex() == 0 ? "" : (String) majorComboBox.getSelectedItem();
        String startDate = startDateField.getText().trim();
        String endDate = endDateField.getText().trim();
        String selectedStatus = (String) statusComboBox.getSelectedItem();
        List<String> selectedTimeSlots = timeSlotDropdown.getSelectedTimeSlots();
        
        // 状态筛选逻辑保持不变
        
        // 获取总记录数
        totalRecords = getTotalRecords(studentId, studentName, grade, major, startDate, endDate, selectedStatus, selectedTimeSlots);
        int totalPages = (int) Math.ceil((double) totalRecords / pageSize);
        
        if (currentPage > totalPages && totalPages > 0) {
            currentPage = totalPages;
        }
        
        if (totalRecords == 0) {
            tableModel.setRowCount(0);
            pageInfoLabel.setText("第 0 页 / 共 0 页 (0 条记录)");
            prevPageButton.setEnabled(false);
            nextPageButton.setEnabled(false);
            return;
        }
        
        // 构建查询SQL（包含所有需要的字段）
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT r.student_id, s.student_name, c.classroom_name, r.date, ");
        sql.append("CONCAT(t.start_time, '-', t.end_time) as time_slot, r.status, ");
        sql.append("r.create_time ");
        sql.append("FROM reservation_info r ");
        sql.append("JOIN student_info s ON r.student_id = s.student_id ");
        sql.append("JOIN classroom_info c ON r.classroom_id = c.classroom_id ");
        sql.append("JOIN time_slot t ON r.slot_id = t.slot_id ");
        sql.append("WHERE 1=1 ");
        
        List<Object> params = new ArrayList<Object>();
        
        if (!studentId.isEmpty()) {
            sql.append("AND r.student_id LIKE ? ");
            params.add("%" + studentId + "%");
        }
        
        if (!studentName.isEmpty()) {
            sql.append("AND s.student_name LIKE ? ");
            params.add("%" + studentName + "%");
        }
        
        if (!grade.isEmpty()) {
            sql.append("AND s.grade LIKE ? ");
            params.add("%" + grade + "%");
        }
        
        if (!major.isEmpty()) {
            sql.append("AND s.major LIKE ? ");
            params.add("%" + major + "%");
        }
        
        if (!startDate.isEmpty()) {
            sql.append("AND r.date >= ? ");
            params.add(startDate);
        }
        
        if (!endDate.isEmpty()) {
            sql.append("AND r.date <= ? ");
            params.add(endDate);
        }
        
        if (!selectedStatus.equals("全部")) {
            int statusValue = getStatusValue(selectedStatus);
            sql.append("AND r.status = ? ");
            params.add(statusValue);
        }
        
        if (selectedTimeSlots != null && !selectedTimeSlots.isEmpty()) {
            String placeholders = String.join(", ", java.util.Collections.nCopies(selectedTimeSlots.size(), "?"));
            sql.append("AND CONCAT(t.start_time, '-', t.end_time) IN (" + placeholders + ") ");
            for (String ts : selectedTimeSlots) {
                params.add(ts);
            }
        }
        
        sql.append("ORDER BY r.create_time DESC ");
        sql.append("LIMIT ? OFFSET ?");
        
        int offset = (currentPage - 1) * pageSize;
        params.add(pageSize);
        params.add(offset);
        
        // 执行查询
        tableModel.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = pstmt.executeQuery();
            int rowNumber = offset + 1;
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rowNumber++);
                row.add(rs.getString("student_id"));
                row.add(rs.getString("student_name"));
                row.add(rs.getString("classroom_name"));
                row.add(rs.getDate("date"));
                row.add(rs.getString("time_slot"));
                row.add(""); // 预约用途（空字符串）
                row.add(getStatusText(rs.getInt("status")));
                
                // 审核时间（字段不存在，留空）
                row.add("");
                
                // 驳回原因（字段不存在，留空）
                row.add("");
                
                tableModel.addRow(row);
            }
            
            // 更新分页信息
            pageInfoLabel.setText(String.format("第 %d 页 / 共 %d 页 (%d 条记录)", currentPage, totalPages, totalRecords));
            prevPageButton.setEnabled(currentPage > 1);
            nextPageButton.setEnabled(currentPage < totalPages);
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearFields() {
        studentIdField.setText("");
        studentNameField.setText("");
        gradeComboBox.setSelectedIndex(0);
        majorComboBox.setSelectedIndex(0);
        startDateField.setText("");
        endDateField.setText("");
        statusComboBox.setSelectedIndex(0);
        if (timeSlotDropdown != null) {
            timeSlotDropdown.clearSelection();
        }
        currentPage = 1;
        tableModel.setRowCount(0);
        pageInfoLabel.setText("第 0 页 / 共 0 页 (0 条记录)");
        prevPageButton.setEnabled(false);
        nextPageButton.setEnabled(false);
    }
    
    private int getTotalRecords(String studentId, String studentName, String grade, String major, 
                               String startDate, String endDate, String selectedStatus, List<String> selectedTimeSlots) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) as total FROM reservation_info r ");
        sql.append("JOIN student_info s ON r.student_id = s.student_id ");
        sql.append("JOIN classroom_info c ON r.classroom_id = c.classroom_id ");
        sql.append("JOIN time_slot t ON r.slot_id = t.slot_id ");
        sql.append("WHERE 1=1 ");
        
        List<Object> params = new ArrayList<Object>();
        
        if (!studentId.isEmpty()) {
            sql.append("AND r.student_id LIKE ? ");
            params.add("%" + studentId + "%");
        }
        
        if (!studentName.isEmpty()) {
            sql.append("AND s.student_name LIKE ? ");
            params.add("%" + studentName + "%");
        }
        
        if (!grade.isEmpty()) {
            sql.append("AND s.grade LIKE ? ");
            params.add("%" + grade + "%");
        }
        
        if (!major.isEmpty()) {
            sql.append("AND s.major LIKE ? ");
            params.add("%" + major + "%");
        }
        
        if (!startDate.isEmpty()) {
            sql.append("AND r.date >= ? ");
            params.add(startDate);
        }
        
        if (!endDate.isEmpty()) {
            sql.append("AND r.date <= ? ");
            params.add(endDate);
        }
        
        if (selectedTimeSlots != null && !selectedTimeSlots.isEmpty()) {
            String placeholders = String.join(", ", java.util.Collections.nCopies(selectedTimeSlots.size(), "?"));
            sql.append("AND CONCAT(t.start_time, '-', t.end_time) IN (" + placeholders + ") ");
            for (String ts : selectedTimeSlots) {
                params.add(ts);
            }
        }
        
        if (!selectedStatus.equals("全部")) {
            int statusValue = getStatusValue(selectedStatus);
            sql.append("AND r.status = ? ");
            params.add(statusValue);
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    private int getStatusValue(String statusText) {
        switch (statusText) {
            case "通过": return 1;  // 教室状态：使用中（管理员审核通过）
            case "待审核": return 2; // 教室状态：已预约（等待管理员审核）
            case "拒绝": return -1; // 特殊标记：被拒绝的预约（需要特殊处理）
            default: return 2;
        }
    }
    
    
    private void exportData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出预约记录");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV文件 (*.csv)", "csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            
            try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
                // 写入表头
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    writer.print(tableModel.getColumnName(i));
                    if (i < tableModel.getColumnCount() - 1) {
                        writer.print(",");
                    }
                }
                writer.println();
                
                // 写入数据
                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    for (int col = 0; col < tableModel.getColumnCount(); col++) {
                        Object value = tableModel.getValueAt(row, col);
                        String cellValue = value != null ? value.toString().replace("\"", "\"\"") : "";
                        writer.print("\"" + cellValue + "\"");
                        if (col < tableModel.getColumnCount() - 1) {
                            writer.print(",");
                        }
                    }
                    writer.println();
                }
                
                JOptionPane.showMessageDialog(this, "数据导出成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "导出失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private String getStatusText(int status) {
        switch (status) {
            case 1: return "通过";  // 教室状态：使用中（管理员审核通过）
            case 2: return "待审核"; // 教室状态：已预约（等待管理员审核）
            case -1: return "拒绝"; // 特殊标记：被拒绝的预约
            default: return "待审核";
        }
    }
}

