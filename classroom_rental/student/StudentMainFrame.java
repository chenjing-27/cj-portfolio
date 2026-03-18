package student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;
import util.DatabaseConnection;
import util.TimeSlotMultiDropdown;
import util.CalendarDatePicker;

public class StudentMainFrame extends JFrame {
    private String studentId;
    private JTabbedPane tabbedPane;
    private JTable reservationTable;
    private JTable classroomTable;
    private DefaultListModel<String> notificationList;
    
    // 个人中心：信息与查询组件
    private JTextField infoNameField;
    private JTextField infoIdField;
    private JTextField infoMajorField;
    private JTextField infoGradeField;
    private JTextField infoClassField;
    private JTextField infoPhoneField;
    private JButton infoSaveBtn;
    
    private JComboBox<String> histTimeRangeCombo;
    private JComboBox<String> histStatusCombo;
    private JTextField histKeywordField;
    private JButton histQueryBtn;
    private JTable historyTable;
    private DefaultListModel<String> rightNotifyListModel;
    
    // 密码修改
    private JPasswordField oldPwdField;
    private JPasswordField newPwdField;
    private JPasswordField confirmPwdField;
    private JButton changePwdBtn;
    
    // 筛选控件与分页
    private JComboBox<String> campusCombo;
    private JComboBox<String> buildingCombo;
    private JTextField capacityMinField;
    private CalendarDatePicker datePicker;
    private TimeSlotMultiDropdown timeSlotDropdown;
    private JButton filterBtn;
    private JButton resetBtn;
    private int currentPage = 1;
    private int pageSize = 10;
    private JButton prevPageBtn;
    private JButton nextPageBtn;
    private JLabel pageInfoLabel;
    
    public StudentMainFrame(String studentId) {
        this.studentId = studentId;
        initComponents();
        loadStudentInfo();
        loadCampuses();
        loadBuildings(null);
        // 时间段由下拉复选框动态加载
        setTodayDate();
        loadReservations();
        loadClassrooms();
        loadNotifications();
        
        // 设置窗口可见
        setVisible(true);
    }
    
    private void initComponents() {
        setTitle("教室预约管理系统 - 学生端");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // 初始化通知列表
        notificationList = new DefaultListModel<>();
        
        tabbedPane = new JTabbedPane();
        
        // 预约系统标签页
        tabbedPane.addTab("预约系统", createReservationPanel());
        
        // 个人中心标签页
        tabbedPane.addTab("个人中心", createPersonalPanel());
        
        add(tabbedPane);
    }
    
    private JPanel createReservationPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 筛选条件面板
        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.add(new JLabel("校区:"));
        campusCombo = new JComboBox<>();
        filterPanel.add(campusCombo);
        
        filterPanel.add(new JLabel("楼宇:"));
        buildingCombo = new JComboBox<>();
        filterPanel.add(buildingCombo);
        
        filterPanel.add(new JLabel("最小容量:"));
        capacityMinField = new JTextField(6);
        capacityMinField.setToolTipText("正整数，例如：30/60/90/120/150/300/450");
        filterPanel.add(capacityMinField);
        
        filterPanel.add(new JLabel("日期:"));
        datePicker = new CalendarDatePicker();
        filterPanel.add(datePicker);
        
        filterPanel.add(new JLabel("时间段:"));
        timeSlotDropdown = new TimeSlotMultiDropdown();
        timeSlotDropdown.setPreferredSize(new Dimension(220, 28));
        filterPanel.add(timeSlotDropdown);
        
        filterBtn = new JButton("查询");
        resetBtn = new JButton("重置");
        filterPanel.add(filterBtn);
        filterPanel.add(resetBtn);
        
        panel.add(filterPanel, BorderLayout.NORTH);
        
        // 教室列表
        String[] columnNames = {"教室编号", "教室名称", "所属校区", "所在楼宇", "楼层", "容量", "状态", "操作"};
        classroomTable = new JTable(new javax.swing.table.DefaultTableModel(new Object[0][8], columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        });
        classroomTable.setRowHeight(28);
        JScrollPane scrollPane = new JScrollPane(classroomTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 分页条
        JPanel pager = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        prevPageBtn = new JButton("上一页");
        nextPageBtn = new JButton("下一页");
        pageInfoLabel = new JLabel("第 1 页");
        pager.add(prevPageBtn);
        pager.add(nextPageBtn);
        pager.add(pageInfoLabel);
        panel.add(pager, BorderLayout.SOUTH);
        
        // 事件绑定
        campusCombo.addActionListener(e -> loadBuildings(getSelectedCampusOrNull()));
        filterBtn.addActionListener(e -> { currentPage = 1; loadClassrooms(); });
        resetBtn.addActionListener(e -> resetFilters());
        prevPageBtn.addActionListener(e -> { if (currentPage > 1) { currentPage--; loadClassrooms(); } });
        nextPageBtn.addActionListener(e -> { currentPage++; loadClassrooms(); });
        
        // 定时刷新状态（5分钟）
        new javax.swing.Timer(1 * 60 * 1000, e -> loadClassrooms()).start();
        
        return panel;
    }
    
    private JPanel createPersonalPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 左侧：信息与查询
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        
        // 基本信息区
        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("个人信息"));
        GridBagConstraints ig = new GridBagConstraints();
        ig.insets = new Insets(4, 4, 4, 4);
        ig.anchor = GridBagConstraints.WEST;
        int r = 0;
        ig.gridx = 0; ig.gridy = r; infoPanel.add(new JLabel("姓名:"), ig);
        ig.gridx = 1; infoNameField = new JTextField(12); infoNameField.setEditable(false); infoPanel.add(infoNameField, ig);
        r++;
        ig.gridx = 0; ig.gridy = r; infoPanel.add(new JLabel("学号:"), ig);
        ig.gridx = 1; infoIdField = new JTextField(12); infoIdField.setEditable(false); infoPanel.add(infoIdField, ig);
        r++;
        ig.gridx = 0; ig.gridy = r; infoPanel.add(new JLabel("专业:"), ig);
        ig.gridx = 1; infoMajorField = new JTextField(12); infoMajorField.setEditable(false); infoPanel.add(infoMajorField, ig);
        r++;
        ig.gridx = 0; ig.gridy = r; infoPanel.add(new JLabel("年段:"), ig);
        ig.gridx = 1; infoGradeField = new JTextField(12); infoGradeField.setEditable(false); infoPanel.add(infoGradeField, ig);
        r++;
        ig.gridx = 0; ig.gridy = r; infoPanel.add(new JLabel("班级:"), ig);
        ig.gridx = 1; infoClassField = new JTextField(12); infoClassField.setEditable(false); infoPanel.add(infoClassField, ig);
        r++;
        ig.gridx = 0; ig.gridy = r; infoPanel.add(new JLabel("联系方式:"), ig);
        ig.gridx = 1; infoPhoneField = new JTextField(12); infoPanel.add(infoPhoneField, ig);
        r++;
        ig.gridx = 1; ig.gridy = r; infoSaveBtn = new JButton("保存联系方式"); infoPanel.add(infoSaveBtn, ig);
        left.add(infoPanel);
        
        // 历史查询区
        JPanel queryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        queryPanel.setBorder(BorderFactory.createTitledBorder("预约记录查询"));
        queryPanel.add(new JLabel("时间:"));
        histTimeRangeCombo = new JComboBox<>(new String[]{"当天", "一周", "一月", "全部"});
        queryPanel.add(histTimeRangeCombo);
        queryPanel.add(new JLabel("状态:"));
        histStatusCombo = new JComboBox<>(new String[]{"全部", "待审核", "已通过", "已拒绝", "已取消","已使用"});
        queryPanel.add(histStatusCombo);
        queryPanel.add(new JLabel("关键字:"));
        histKeywordField = new JTextField(10);
        histKeywordField.setToolTipText("可搜索教室名称、教室编号、时间段、日期");
        queryPanel.add(histKeywordField);
        histQueryBtn = new JButton("查询");
        JButton histResetBtn = new JButton("重置");
        queryPanel.add(histQueryBtn);
        queryPanel.add(histResetBtn);
        left.add(queryPanel);
        
        // 历史表格
        String[] cols = new String[]{"预约编号", "教室", "日期", "时段", "用途", "申请时间", "当前状态", "审核时间", "驳回原因", "操作"};
        historyTable = new JTable(new javax.swing.table.DefaultTableModel(new Object[0][10], cols) {
            @Override public boolean isCellEditable(int row, int col) { return col == 9; }
        });
        historyTable.setRowHeight(26);
        JScrollPane histScroll = new JScrollPane(historyTable);
        left.add(histScroll);
        
        // 密码修改表单
        JPanel pwdPanel = new JPanel(new GridBagLayout());
        pwdPanel.setBorder(BorderFactory.createTitledBorder("密码修改"));
        GridBagConstraints pg = new GridBagConstraints();
        pg.insets = new Insets(4, 4, 4, 4);
        pg.anchor = GridBagConstraints.WEST;
        int pr = 0;
        pg.gridx = 0; pg.gridy = pr; pwdPanel.add(new JLabel("原密码:"), pg);
        pg.gridx = 1; oldPwdField = new JPasswordField(12); pwdPanel.add(oldPwdField, pg);
        pr++;
        pg.gridx = 0; pg.gridy = pr; pwdPanel.add(new JLabel("新密码:"), pg);
        pg.gridx = 1; newPwdField = new JPasswordField(12); pwdPanel.add(newPwdField, pg);
        pr++;
        pg.gridx = 0; pg.gridy = pr; pwdPanel.add(new JLabel("确认新密码:"), pg);
        pg.gridx = 1; confirmPwdField = new JPasswordField(12); pwdPanel.add(confirmPwdField, pg);
        pr++;
        pg.gridx = 1; pg.gridy = pr; changePwdBtn = new JButton("修改密码"); pwdPanel.add(changePwdBtn, pg);
        left.add(pwdPanel);
        
        panel.add(left, BorderLayout.CENTER);
        
        // 右侧通知栏
        JPanel right = new JPanel(new BorderLayout());
        right.setPreferredSize(new Dimension(260, 0));
        right.setBorder(BorderFactory.createTitledBorder("系统通知"));
        rightNotifyListModel = new DefaultListModel<>();
        JList<String> notifyList = new JList<>(rightNotifyListModel);
        right.add(new JScrollPane(notifyList), BorderLayout.CENTER);
        panel.add(right, BorderLayout.EAST);
        
        // 事件
        infoSaveBtn.addActionListener(e -> savePhone());
        histQueryBtn.addActionListener(e -> loadHistory());
        histResetBtn.addActionListener(e -> resetHistoryFilters());
        changePwdBtn.addActionListener(e -> changePassword());
        
        // 初始化加载
        loadPersonalInfo();
        loadHistory();
        loadRightNotifications();
        installHistoryActionColumn();
        colorHistoryStatus();
        
        return panel;
    }
    
    private void loadStudentInfo() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT student_name, major, grade, student_class FROM student_info WHERE student_id = ?")) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                // 更新学生信息显示
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadReservations() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT c.classroom_name, r.date, CONCAT(t.start_time, '-', t.end_time), r.status " +
                 "FROM reservation_info r " +
                 "JOIN classroom_info c ON r.classroom_id = c.classroom_id " +
                 "JOIN time_slot t ON r.slot_id = t.slot_id " +
                 "WHERE r.student_id = ? ORDER BY r.date DESC")) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getString(1)); // 教室名称
                row.add(rs.getDate(2)); // 日期
                row.add(rs.getString(3)); // 时段
                row.add(getStatusText(rs.getInt(4))); // 状态
                row.add("取消"); // 操作按钮
                data.add(row);
            }
            
            // 更新表格数据
            // 这里需要实现表格数据更新逻辑
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadNotifications() {
        // 加载系统通知
        notificationList.addElement("预约申请已通过 - 2024-01-15");
        notificationList.addElement("预约申请被驳回 - 原因：时间冲突 - 2024-01-14");
    }
    
    private String getStatusText(int status) {
        switch (status) {
            case 0: return "空闲";
            case 1: return "使用中";
            case 2: return "已预约";
            case -1: return "缺席";
            default: return "未知";
        }
    }
    
    private String getClassroomStatusText(int status) {
        switch (status) {
            case 0: return "空闲";
            case 1: return "使用中";
            case 2: return "已预约";
            case -1: return "空闲"; // 拒绝的申请显示为空闲
            default: return "空闲";
        }
    }
    
    private String getSelectedCampusOrNull() {
        Object v = campusCombo.getSelectedItem();
        if (v == null) return null;
        String s = v.toString();
        return "全部".equals(s) ? null : s;
    }
    
    private void setTodayDate() {
        datePicker.setToday();
    }
    
    private boolean validateDateField() {
        try {
            java.time.LocalDate d = datePicker.getDate();
            java.time.LocalDate today = java.time.LocalDate.now();
            if (d.isBefore(today)) return false;
            if (d.isAfter(today.plusDays(30))) return false;
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
    
    private Integer validateCapacityMin() {
        String s = capacityMinField.getText().trim();
        if (s.isEmpty()) return null;
        try {
            int v = Integer.parseInt(s);
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private void resetFilters() {
        campusCombo.setSelectedItem("全部");
        buildingCombo.removeAllItems();
        buildingCombo.addItem("全部");
        capacityMinField.setText("");
        if (timeSlotDropdown != null) timeSlotDropdown.clearSelection();
        setTodayDate();
        currentPage = 1;
        loadClassrooms();
    }
    
    private void resetHistoryFilters() {
        histTimeRangeCombo.setSelectedItem("全部");
        histStatusCombo.setSelectedItem("全部");
        histKeywordField.setText("");
        loadHistory();
    }
    
    private void loadCampuses() {
        campusCombo.removeAllItems();
        campusCombo.addItem("全部");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT DISTINCT campus FROM building_info ORDER BY campus")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                campusCombo.addItem(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadBuildings(String campus) {
        buildingCombo.removeAllItems();
        buildingCombo.addItem("全部");
        String sql = "SELECT building_name FROM building_info" + (campus == null ? " ORDER BY building_id" : " WHERE campus = ? ORDER BY building_id");
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (campus != null) ps.setString(1, campus);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                buildingCombo.addItem(rs.getString(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // 旧：单选时间段加载方法，已由 TimeSlotMultiDropdown 自行加载替代
    
    private void updatePageLabel(int total) {
        int start = (currentPage - 1) * pageSize + 1;
        int end = Math.min(currentPage * pageSize, total);
        pageInfoLabel.setText("第 " + currentPage + " 页 （" + start + "-" + end + "/" + total + ")");
    }
    
    private void installActionColumn() {
        // 按钮渲染/编辑器
        classroomTable.getColumnModel().getColumn(7).setCellRenderer(new javax.swing.table.TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JButton btn = new JButton("预约");
                return btn;
            }
        });
        classroomTable.getColumnModel().getColumn(7).setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                JButton btn = new JButton("预约");
                btn.addActionListener(ev -> {
                    String classroomId = table.getValueAt(row, 0).toString();
                    String date = datePicker.getDateString();
                    int capacity = Integer.parseInt(table.getValueAt(row, 5).toString());
                    ReservationDialog dialog = new ReservationDialog(StudentMainFrame.this, studentId, classroomId);
                    dialog.setModal(true);
                    dialog.setVisible(true);
                    if (dialog.isConfirmed()) {
                        loadClassrooms();
                        loadReservations();
                    }
                    fireEditingStopped();
                });
                return btn;
            }
        });
    }
    
    private void colorStatusColumn() {
        classroomTable.getColumnModel().getColumn(6).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = String.valueOf(value);
                Color bg = table.getBackground();
                if ("空闲".equals(status)) bg = new Color(0xE8F5E9); // 绿
                else if ("使用中".equals(status)) bg = new Color(0xFFEBEE); // 红
                else if ("已预约".equals(status)) bg = new Color(0xFFF8E1); // 黄
                else if ("缺席".equals(status)) bg = new Color(0xF5F5F5); // 灰
                c.setBackground(isSelected ? table.getSelectionBackground() : bg);
                return c;
            }
        });
    }
    
    private void loadClassrooms() {
        if (!validateDateField()) {
            JOptionPane.showMessageDialog(this, "日期不合法（需为今天到未来30天内的 YYYY-MM-DD）", "日期错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer capMin = validateCapacityMin();
        if (!capacityMinField.getText().trim().isEmpty() && capMin == null) {
            JOptionPane.showMessageDialog(this, "最小容量需为正整数", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String campus = campusCombo.getSelectedItem() == null ? "全部" : campusCombo.getSelectedItem().toString();
        String building = buildingCombo.getSelectedItem() == null ? "全部" : buildingCombo.getSelectedItem().toString();
        String date = datePicker.getDateString();
        java.util.List<String> selectedTimeSlots = timeSlotDropdown.getSelectedTimeSlots();
        
        StringBuilder base = new StringBuilder();
        base.append("FROM classroom_info c JOIN building_info b ON c.building_id = b.building_id WHERE 1=1");
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (!"全部".equals(campus)) { base.append(" AND b.campus = ?"); params.add(campus); }
        if (!"全部".equals(building)) { base.append(" AND b.building_name = ?"); params.add(building); }
        if (capMin != null) { base.append(" AND c.capacity >= ?"); params.add(capMin); }
        
        // 如果选择了时间段，则加入可用性筛选：所选时段不存在状态为1或2的预约
        if (selectedTimeSlots != null && !selectedTimeSlots.isEmpty()) {
            String placeholders = String.join(", ", java.util.Collections.nCopies(selectedTimeSlots.size(), "?"));
            base.append(" AND NOT EXISTS (SELECT 1 FROM reservation_info r INNER JOIN time_slot t ON r.slot_id = t.slot_id " +
                        "WHERE r.classroom_id = c.classroom_id AND r.date = ? AND r.status IN (1, 2) " +
                        "AND CONCAT(DATE_FORMAT(t.start_time, '%H:%i'), '-', DATE_FORMAT(t.end_time, '%H:%i')) IN (" + placeholders + "))");
            // 记录稍后绑定参数的位置顺序：先已有params，再日期，再各时间段
        }

        // 总数
        int total = 0;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psCount = conn.prepareStatement("SELECT COUNT(*) " + base.toString())) {
            int idxCount = 1;
            for (int i = 0; i < params.size(); i++) psCount.setObject(idxCount++, params.get(i));
            if (selectedTimeSlots != null && !selectedTimeSlots.isEmpty()) {
                psCount.setString(idxCount++, date);
                for (String ts : selectedTimeSlots) psCount.setString(idxCount++, ts);
            }
            ResultSet rs = psCount.executeQuery();
            if (rs.next()) total = rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        if (total == 0) {
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) classroomTable.getModel();
            model.setRowCount(0);
            updatePageLabel(0);
            return;
        }
        
        int offset = Math.max(0, (currentPage - 1) * pageSize);
        if (offset >= total) { currentPage = 1; offset = 0; }
        
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT c.classroom_id, c.classroom_name, b.campus, b.building_name, c.floor, c.capacity, ");
        if (selectedTimeSlots != null && !selectedTimeSlots.isEmpty()) {
            // 选择具体时间段时，只显示该时间段的状态
            sql.append("CASE ");
            String placeholders = String.join(", ", java.util.Collections.nCopies(selectedTimeSlots.size(), "?"));
            sql.append("  WHEN EXISTS(SELECT 1 FROM reservation_info r JOIN time_slot t ON r.slot_id = t.slot_id WHERE r.classroom_id = c.classroom_id AND r.date = ? AND CONCAT(DATE_FORMAT(t.start_time, '%H:%i'), '-', DATE_FORMAT(t.end_time, '%H:%i')) IN (" + placeholders + ") AND r.status = 1) THEN 1 ");
            sql.append("  WHEN EXISTS(SELECT 1 FROM reservation_info r JOIN time_slot t ON r.slot_id = t.slot_id WHERE r.classroom_id = c.classroom_id AND r.date = ? AND CONCAT(DATE_FORMAT(t.start_time, '%H:%i'), '-', DATE_FORMAT(t.end_time, '%H:%i')) IN (" + placeholders + ") AND r.status = 2) THEN 2 ");
            sql.append("  WHEN EXISTS(SELECT 1 FROM reservation_info r JOIN time_slot t ON r.slot_id = t.slot_id WHERE r.classroom_id = c.classroom_id AND r.date = ? AND CONCAT(DATE_FORMAT(t.start_time, '%H:%i'), '-', DATE_FORMAT(t.end_time, '%H:%i')) IN (" + placeholders + ") AND r.status = -1) THEN -1 ");
            sql.append("  ELSE 0 ");
            sql.append("END AS status_val ");
        } else {
            // 选择"全部"时，显示综合状态（优先显示使用中状态）
            sql.append("CASE ");
            sql.append("  WHEN EXISTS(SELECT 1 FROM reservation_info r WHERE r.classroom_id = c.classroom_id AND r.date = ? AND r.status = 1) THEN 1 ");
            sql.append("  WHEN EXISTS(SELECT 1 FROM reservation_info r WHERE r.classroom_id = c.classroom_id AND r.date = ? AND r.status = 2) THEN 2 ");
            sql.append("  WHEN EXISTS(SELECT 1 FROM reservation_info r WHERE r.classroom_id = c.classroom_id AND r.date = ? AND r.status = -1) THEN -1 ");
            sql.append("  ELSE 0 ");
            sql.append("END AS status_val ");
        }
        sql.append(base);
        sql.append(" ORDER BY c.classroom_id LIMIT ? OFFSET ?");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (selectedTimeSlots != null && !selectedTimeSlots.isEmpty()) {
                // 多选：每个状态分支一个日期 + N个时间段列表，重复三次
                ps.setString(idx++, date);
                for (String ts : selectedTimeSlots) ps.setString(idx++, ts);
                ps.setString(idx++, date);
                for (String ts : selectedTimeSlots) ps.setString(idx++, ts);
                ps.setString(idx++, date);
                for (String ts : selectedTimeSlots) ps.setString(idx++, ts);
            } else {
                // 全部时间段：只需要3个日期参数
                ps.setString(idx++, date);
                ps.setString(idx++, date);
                ps.setString(idx++, date);
            }
            for (Object p : params) ps.setObject(idx++, p);
            // 如果添加了可用性筛选的 NOT EXISTS，则追加日期与时间段参数
            if (selectedTimeSlots != null && !selectedTimeSlots.isEmpty()) {
                ps.setString(idx++, date);
                for (String ts : selectedTimeSlots) ps.setString(idx++, ts);
            }
            ps.setInt(idx++, pageSize);
            ps.setInt(idx++, offset);
            // 调试信息
            System.out.println("SQL: " + sql.toString());
            System.out.println("Date: " + date + ", TimeSlots: " + (selectedTimeSlots == null ? "[]" : selectedTimeSlots.toString()));
            System.out.println("查询模式: " + ((selectedTimeSlots == null || selectedTimeSlots.isEmpty()) ? "综合状态" : "多选时间段状态"));
            
            ResultSet rs = ps.executeQuery();
            java.util.Vector<java.util.Vector<Object>> data = new java.util.Vector<>();
            int rowCount = 0;
            while (rs.next()) {
                java.util.Vector<Object> row = new java.util.Vector<>();
                row.add(rs.getString(1));
                row.add(rs.getString(2));
                row.add(rs.getString(3));
                row.add(rs.getString(4));
                row.add(rs.getInt(5));
                row.add(rs.getInt(6));
                row.add(getClassroomStatusText(rs.getInt(7)));
                row.add("预约");
                data.add(row);
                rowCount++;
            }
            System.out.println("Found " + rowCount + " classrooms");
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) classroomTable.getModel();
            model.setRowCount(0);
            for (java.util.Vector<Object> r : data) model.addRow(r);
            colorStatusColumn();
            installActionColumn();
            updatePageLabel(total);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadPersonalInfo() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT student_name, major, grade, student_class, student_phone FROM student_info WHERE student_id = ?")) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                infoNameField.setText(rs.getString(1));
                infoIdField.setText(studentId);
                infoMajorField.setText(rs.getString(2));
                infoGradeField.setText(rs.getString(3));
                infoClassField.setText(rs.getString(4));
                infoPhoneField.setText(rs.getString(5));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private void savePhone() {
        String phone = infoPhoneField.getText().trim();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE student_info SET student_phone = ? WHERE student_id = ?")) {
            ps.setString(1, phone);
            ps.setString(2, studentId);
            int r = ps.executeUpdate();
            if (r > 0) JOptionPane.showMessageDialog(this, "联系方式已保存", "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "保存失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadHistory() {
        String timeRange = (String) histTimeRangeCombo.getSelectedItem();
        String statusText = (String) histStatusCombo.getSelectedItem();
        String keyword = histKeywordField.getText().trim();
        
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT CONCAT(r.student_id,'-',r.classroom_id,'-',DATE_FORMAT(r.date,'%Y%m%d'),'-',r.slot_id) AS rid, ");
        sql.append("CONCAT(c.classroom_name,'(',r.classroom_id,')') AS cname, r.date, CONCAT(t.start_time,'-',t.end_time) AS tr, '' AS purpose, r.create_time, r.status, NULL AS review_time, NULL AS reject_reason ");
        sql.append("FROM reservation_info r JOIN classroom_info c ON r.classroom_id = c.classroom_id JOIN time_slot t ON r.slot_id = t.slot_id WHERE r.student_id = ?");
        java.util.List<Object> params = new java.util.ArrayList<>();
        params.add(studentId);
        
        // 修复时间范围筛选逻辑
        java.time.LocalDate today = java.time.LocalDate.now();
        if ("当天".equals(timeRange)) { 
            sql.append(" AND r.date = ?"); 
            params.add(today.toString()); 
        }
        else if ("一周".equals(timeRange)) { 
            sql.append(" AND r.date >= ? AND r.date <= ?"); 
            params.add(today.minusDays(7).toString());
            params.add(today.toString());
        }
        else if ("一月".equals(timeRange)) { 
            sql.append(" AND r.date >= ? AND r.date <= ?"); 
            params.add(today.minusDays(30).toString());
            params.add(today.toString());
        }
        // "全部" 不添加时间限制
        
        // 修复状态筛选逻辑
        if (!"全部".equals(statusText)) {
            Integer s = mapStatusText(statusText);
            if (s != null) { 
                sql.append(" AND r.status = ?"); 
                params.add(s); 
            }
        }
        
        // 扩展关键字搜索范围
        if (!keyword.isEmpty()) {
            sql.append(" AND (c.classroom_name LIKE ? OR r.classroom_id LIKE ? OR CONCAT(t.start_time,'-',t.end_time) LIKE ? OR DATE_FORMAT(r.date,'%Y-%m-%d') LIKE ?)");
            String keywordPattern = "%" + keyword + "%";
            params.add(keywordPattern);
            params.add(keywordPattern);
            params.add(keywordPattern);
            params.add(keywordPattern);
        }
        sql.append(" ORDER BY r.date DESC, r.create_time DESC");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) historyTable.getModel();
            model.setRowCount(0);
            int rowCount = 0;
            while (rs.next()) {
                java.util.Vector<Object> row = new java.util.Vector<>();
                row.add(rs.getString(1)); // 预约编号（合成）
                row.add(rs.getString(2)); // 教室
                row.add(rs.getDate(3));   // 日期
                row.add(rs.getString(4)); // 时段
                row.add(rs.getString(5)); // 用途（无字段，保留列）
                row.add(rs.getTimestamp(6)); // 申请时间
                row.add(mapStatusDisplay(rs.getInt(7))); // 当前状态
                row.add(rs.getTimestamp(8)); // 审核时间（暂无）
                row.add(rs.getString(9));    // 驳回原因（暂无）
                row.add("取消");
                model.addRow(row);
                rowCount++;
            }
            
            // 显示查询结果数量
            String resultMessage = "查询完成，共找到 " + rowCount + " 条预约记录";
            if (rowCount == 0) {
                resultMessage = "未找到符合条件的预约记录";
            }
            System.out.println(resultMessage);
            
        } catch (SQLException e) { 
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "查询预约记录失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private Integer mapStatusText(String s) {
        if ("待审核".equals(s)) return 2; // 待审核状态
        if ("已通过".equals(s)) return 1; // 已通过状态
        if ("已使用".equals(s)) return 3; // 已使用状态
        if ("已拒绝".equals(s)) return -1; // 已拒绝状态
        if ("已取消".equals(s)) return 0; // 已取消状态
        return null;
    }
    
    private String mapStatusDisplay(int status) {
        switch (status) {
            case 2: return "待审核";
            case 1: return "已通过";
            case 3: return "已使用";
            case -1: return "已拒绝";
            case 0: return "已取消";
            default: return "未知";
        }
    }
    
    private void installHistoryActionColumn() {
        historyTable.getColumnModel().getColumn(9).setCellRenderer(new javax.swing.table.TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                return new JButton("取消");
            }
        });
        historyTable.getColumnModel().getColumn(9).setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
                JButton btn = new JButton("取消");
                btn.addActionListener(ev -> {
                    String status = String.valueOf(table.getValueAt(row, 6));
                    if (!"待审核".equals(status)) {
                        JOptionPane.showMessageDialog(StudentMainFrame.this, "仅可取消待审核预约", "限制", JOptionPane.WARNING_MESSAGE);
                        fireEditingStopped();
                        return;
                    }
                    String rid = String.valueOf(table.getValueAt(row, 0));
                    String classroomInfo = String.valueOf(table.getValueAt(row, 1));
                    String date = String.valueOf(table.getValueAt(row, 2));
                    String tr = String.valueOf(table.getValueAt(row, 3));
                    int confirm = JOptionPane.showConfirmDialog(StudentMainFrame.this, "确定取消？\n" + classroomInfo + "\n" + date + " " + tr, "确认取消", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        cancelReservationByCompositeId(rid, date, tr);
                        loadHistory();
                    }
                    fireEditingStopped();
                });
                return btn;
            }
        });
    }
    
    private void colorHistoryStatus() {
        historyTable.getColumnModel().getColumn(6).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = String.valueOf(value);
                Color bg = table.getBackground();
                if ("待审核".equals(status)) bg = new Color(0xE3F2FD); // 浅蓝色
                else if ("已通过".equals(status)) bg = new Color(0xE8F5E9); // 浅绿色
                else if ("已使用".equals(status)) bg = new Color(0xFFF3E0); // 浅橙色
                else if ("已拒绝".equals(status)) bg = new Color(0xFFEBEE); // 浅红色
                else if ("已取消".equals(status)) bg = new Color(0xF5F5F5); // 浅灰色
                c.setBackground(isSelected ? table.getSelectionBackground() : bg);
                return c;
            }
        });
    }
    
    private boolean slotAlreadyStarted(String date, String timeRangeStr) {
        try {
            java.time.LocalDate d = java.time.LocalDate.parse(date);
            String start = timeRangeStr.split("-")[0];
            java.time.LocalTime slotStart = java.time.LocalTime.parse(start + ":00");
            java.time.LocalDateTime slotStartDateTime = java.time.LocalDateTime.of(d, slotStart);
            return java.time.LocalDateTime.now().isAfter(slotStartDateTime);
        } catch (Exception ex) { return false; }
    }
    
    private void cancelReservationByCompositeId(String compositeId, String date, String tr) {
        if (slotAlreadyStarted(date, tr)) {
            JOptionPane.showMessageDialog(this, "已开始或过期的预约不可取消", "限制", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "DELETE r FROM reservation_info r JOIN time_slot t ON r.slot_id = t.slot_id WHERE r.student_id = ? AND r.classroom_id = ? AND r.date = ? AND CONCAT(t.start_time, '-', t.end_time) = ? AND r.status = 2")) {
            String[] parts = compositeId.split("-");
            String sid = parts[0];
            String cid = parts[1];
            ps.setString(1, sid);
            ps.setString(2, cid);
            ps.setString(3, date);
            ps.setString(4, tr);
            int r = ps.executeUpdate();
            if (r > 0) JOptionPane.showMessageDialog(this, "已取消预约", "成功", JOptionPane.INFORMATION_MESSAGE);
            else JOptionPane.showMessageDialog(this, "取消失败：状态或时限不满足", "提示", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "取消失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadRightNotifications() {
        rightNotifyListModel.clear();
        // 黑名单
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT start_date, end_date FROM blacklist WHERE student_id = ? AND status = 1 ORDER BY create_time DESC LIMIT 5")) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rightNotifyListModel.addElement("黑名单：" + rs.getDate(1) + " 至 " + rs.getDate(2));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        // 最近预约
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT r.date, CONCAT(t.start_time, '-', t.end_time), r.status FROM reservation_info r JOIN time_slot t ON r.slot_id = t.slot_id WHERE r.student_id = ? ORDER BY r.create_time DESC LIMIT 10")) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rightNotifyListModel.addElement("预约：" + rs.getDate(1) + " " + rs.getString(2) + " - " + mapStatusDisplay(rs.getInt(3)));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
    
    private void changePassword() {
        String oldPwd = new String(oldPwdField.getPassword());
        String newPwd = new String(newPwdField.getPassword());
        String confirmPwd = new String(confirmPwdField.getPassword());
        if (oldPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有密码字段", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPwd.equals(confirmPwd)) {
            JOptionPane.showMessageDialog(this, "两次新密码不一致", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!isPasswordComplex(newPwd)) {
            JOptionPane.showMessageDialog(this, "新密码至少6位且包含数字，不含特殊字符", "复杂度不足", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT student_password FROM student_info WHERE student_id = ?")) {
                ps.setString(1, studentId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next() || !oldPwd.equals(rs.getString(1))) {
                    JOptionPane.showMessageDialog(this, "原密码错误", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE student_info SET student_password = ? WHERE student_id = ?")) {
                ps.setString(1, newPwd);
                ps.setString(2, studentId);
                int r = ps.executeUpdate();
                if (r > 0) JOptionPane.showMessageDialog(this, "密码修改成功，请重新登录", "成功", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "修改失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean isPasswordComplex(String pwd) {
        if (pwd.length() < 6) return false;
        boolean hasDigit = false;
        for (char ch : pwd.toCharArray()) {
            if (Character.isDigit(ch)) hasDigit = true;
            if (!Character.isLetterOrDigit(ch)) return false;
        }
        return hasDigit;
    }
}
