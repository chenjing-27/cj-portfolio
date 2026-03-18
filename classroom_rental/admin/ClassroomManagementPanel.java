package admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.ArrayList;
import util.DatabaseConnection;
import util.TimeSlotMultiSelector;
import util.CalendarDatePicker;
import util.TimeSlotMultiDropdown;

public class ClassroomManagementPanel extends JPanel {
    private JTabbedPane tabbedPane;
    
    public ClassroomManagementPanel() {
        setLayout(new BorderLayout());
        initComponents();
    }
    
    private void initComponents() {
        tabbedPane = new JTabbedPane();
        
        // 教室状态追踪
        tabbedPane.addTab("教室状态追踪", new ClassroomStatusPanel());
        
        // 使用情况统计
        tabbedPane.addTab("使用情况统计", new UsageStatisticsPanel());
        
        // 手动设置可用性
        tabbedPane.addTab("手动设置可用性", new ManualAvailabilityPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
}

class ClassroomStatusPanel extends JPanel {
    private JTable statusTable;
    private DefaultTableModel tableModel;
    private CalendarDatePicker datePicker;
    private TimeSlotMultiDropdown timeSlotDropdown;
    private JButton refreshButton;
    
    public ClassroomStatusPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadData();
    }
    
    private void initComponents() {
        // 控制面板 - 简洁布局
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        controlPanel.setBackground(new Color(255, 255, 255));
        
        // 日期选择区域
        JLabel dateLabel = new JLabel("选择日期:");
        dateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        dateLabel.setForeground(new Color(73, 80, 87));
        controlPanel.add(dateLabel);
        
        // 日历日期选择器
        datePicker = new CalendarDatePicker();
        controlPanel.add(datePicker);
        
        // 时间段筛选
        JLabel timeSlotLabel = new JLabel("时间段:");
        timeSlotLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        timeSlotLabel.setForeground(new Color(73, 80, 87));
        controlPanel.add(timeSlotLabel);
        
        timeSlotDropdown = new TimeSlotMultiDropdown();
        timeSlotDropdown.setPreferredSize(new Dimension(200, 28));
        controlPanel.add(timeSlotDropdown);
        
        // 查询按钮 - 简洁样式
        refreshButton = new JButton("查询");
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        refreshButton.setPreferredSize(new Dimension(60, 28));
        refreshButton.setBackground(new Color(0, 123, 255));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorderPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 12));
        
        // 按钮悬停效果
        refreshButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                refreshButton.setBackground(new Color(0, 105, 217));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                refreshButton.setBackground(new Color(0, 123, 255));
            }
        });
        
        refreshButton.addActionListener(e -> loadData());
        controlPanel.add(refreshButton);
        
        add(controlPanel, BorderLayout.NORTH);
        
        // 状态表格 - 简洁样式
        String[] columnNames = {"教室编号", "教室名称", "楼宇", "楼层", "容量", "状态", "备注"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        statusTable = new JTable(tableModel);
        statusTable.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        statusTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 11));
        statusTable.setRowHeight(24);
        statusTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        statusTable.setGridColor(new Color(230, 230, 230));
        statusTable.setShowGrid(true);
        statusTable.setIntercellSpacing(new Dimension(0, 0));
        
        // 设置表格头部样式
        statusTable.getTableHeader().setBackground(new Color(248, 249, 250));
        statusTable.getTableHeader().setForeground(new Color(73, 80, 87));
        statusTable.getTableHeader().setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        statusTable.setShowGrid(true);
        
        // 设置状态列颜色显示
        statusTable.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = String.valueOf(value);
                Color bg = table.getBackground();
                Color fg = table.getForeground();
                
                if ("空闲".equals(status)) {
                    bg = new Color(212, 237, 218); // 浅绿色
                    fg = new Color(21, 87, 36);    // 深绿色
                } else if ("使用中".equals(status)) {
                    bg = new Color(248, 215, 218); // 浅红色
                    fg = new Color(114, 28, 36);   // 深红色
                } else if ("已预约".equals(status)) {
                    bg = new Color(255, 243, 205); // 浅黄色
                    fg = new Color(133, 100, 4);   // 深黄色
                } else if ("缺席".equals(status)) {
                    bg = new Color(233, 236, 239); // 浅灰色
                    fg = new Color(73, 80, 87);    // 深灰色
                }
                
                c.setBackground(isSelected ? table.getSelectionBackground() : bg);
                c.setForeground(isSelected ? table.getSelectionForeground() : fg);
                return c;
            }
        });
        
        // 设置列宽
        statusTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // 教室编号
        statusTable.getColumnModel().getColumn(1).setPreferredWidth(120); // 教室名称
        statusTable.getColumnModel().getColumn(2).setPreferredWidth(100); // 楼宇
        statusTable.getColumnModel().getColumn(3).setPreferredWidth(60);  // 楼层
        statusTable.getColumnModel().getColumn(4).setPreferredWidth(60);  // 容量
        statusTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // 状态
        statusTable.getColumnModel().getColumn(6).setPreferredWidth(150); // 备注
        
        JScrollPane scrollPane = new JScrollPane(statusTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        scrollPane.setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private String getSelectedDate() {
        try {
            // 直接从日期选择器获取日期字符串
            return datePicker.getDateString();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "日期选择器错误: " + e.getMessage(), "输入错误", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }
    
    private void loadData() {
        String selectedDate = getSelectedDate();
        if (selectedDate == null) {
            return; // 输入验证失败，不加载数据
        }
        
        // 获取选中的时间段
        List<String> selectedTimeSlots = timeSlotDropdown.getSelectedTimeSlots();
        
        // 显示加载状态
        refreshButton.setText("加载中...");
        refreshButton.setEnabled(false);
        
        // 清空表格
        tableModel.setRowCount(0);
        
        // 在后台线程中加载数据
        final String finalSelectedDate = selectedDate;
        final List<String> finalSelectedTimeSlots = new ArrayList<>(selectedTimeSlots);
        SwingUtilities.invokeLater(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql;
                PreparedStatement pstmt;
                
                if (finalSelectedTimeSlots.isEmpty()) {
                    // 如果没有选择时间段，显示所有教室的基本信息
                    sql = "SELECT c.classroom_id, c.classroom_name, b.building_name, c.floor, c.capacity, " +
                          "0 as current_status " +
                          "FROM classroom_info c " +
                          "JOIN building_info b ON c.building_id = b.building_id " +
                          "ORDER BY c.classroom_id";
                    pstmt = conn.prepareStatement(sql);
                } else {
                    // 如果选择了时间段，需要根据时间段筛选
                    StringBuilder timeSlotCondition = new StringBuilder();
                    for (int i = 0; i < finalSelectedTimeSlots.size(); i++) {
                        if (i > 0) timeSlotCondition.append(" OR ");
                        timeSlotCondition.append("t.time_slot = ?");
                    }
                    
                    sql = "SELECT c.classroom_id, c.classroom_name, b.building_name, c.floor, c.capacity, " +
                          "COALESCE(r.status, 0) as current_status " +
                          "FROM classroom_info c " +
                          "JOIN building_info b ON c.building_id = b.building_id " +
                          "LEFT JOIN reservation_info r ON c.classroom_id = r.classroom_id AND r.date = ? " +
                          "LEFT JOIN time_slot t ON r.slot_id = t.slot_id " +
                          "WHERE (" + timeSlotCondition.toString() + ") OR r.classroom_id IS NULL " +
                          "ORDER BY c.classroom_id";
                    
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, finalSelectedDate);
                    
                    // 设置时间段参数
                    for (int i = 0; i < finalSelectedTimeSlots.size(); i++) {
                        pstmt.setString(i + 2, finalSelectedTimeSlots.get(i));
                    }
                }
                
                ResultSet rs = pstmt.executeQuery();
                
                int count = 0;
                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getString("classroom_id"));
                    row.add(rs.getString("classroom_name"));
                    row.add(rs.getString("building_name"));
                    row.add(rs.getInt("floor"));
                    row.add(rs.getInt("capacity"));
                    row.add(getStatusText(rs.getInt("current_status")));
                    row.add(""); // 备注列
                    tableModel.addRow(row);
                    count++;
                }
                
                final int finalCount = count;
                
                // 恢复按钮状态
                refreshButton.setText("查询");
                refreshButton.setEnabled(true);
                
                // 显示加载结果
                if (finalCount == 0) {
                    System.out.println("教室状态追踪: " + finalSelectedDate + " 没有找到教室数据");
                } else {
                    String timeSlotInfo = finalSelectedTimeSlots.isEmpty() ? 
                        "全部时间段" : "时间段: " + String.join(", ", finalSelectedTimeSlots);
                    System.out.println("教室状态追踪: 成功加载 " + finalCount + " 条教室状态记录 (" + finalSelectedDate + ", " + timeSlotInfo + ")");
                }
                
            } catch (SQLException e) {
                e.printStackTrace();
                String errorMsg = "加载教室状态数据失败: " + e.getMessage();
                System.err.println("教室状态追踪: " + errorMsg);
                JOptionPane.showMessageDialog(this, errorMsg, "数据库连接错误", JOptionPane.ERROR_MESSAGE);
                
                // 恢复按钮状态
                refreshButton.setText("查询");
                refreshButton.setEnabled(true);
            }
        });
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
}

class UsageStatisticsPanel extends JPanel {
    private JComboBox<String> periodCombo;
    private JComboBox<String> campusCombo;
    private JComboBox<String> buildingCombo;
    private JButton generateButton;
    private JButton exportButton;
    private JButton refreshButton;
    private JTextArea statisticsArea;
    private JPanel statsCardsPanel;
    private JLabel totalClassroomsLabel;
    private JLabel inUseLabel;
    private JLabel reservedLabel;
    private JLabel availableLabel;
    private JLabel usageRateLabel;
    
    public UsageStatisticsPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadBuildings();
    }
    
    private void initComponents() {
        // 顶部控制面板 - 优化布局
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        topPanel.setBackground(new Color(248, 249, 250));
        
        // 标题
        JLabel titleLabel = new JLabel("教室使用情况统计", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setForeground(new Color(51, 51, 51));
        topPanel.add(titleLabel, BorderLayout.NORTH);
        
        // 控制面板
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.setOpaque(false);
        
        // 统计周期
        JPanel periodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        periodPanel.setOpaque(false);
        JLabel periodLabel = new JLabel("统计周期:");
        periodLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        periodCombo = new JComboBox<>(new String[]{"今日", "本周", "本月", "本学期"});
        periodCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        periodCombo.setPreferredSize(new Dimension(100, 30));
        periodPanel.add(periodLabel);
        periodPanel.add(periodCombo);
        
        // 校区选择
        JPanel campusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        campusPanel.setOpaque(false);
        JLabel campusLabel = new JLabel("校区:");
        campusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        campusCombo = new JComboBox<>(new String[]{"全部", "南校区", "北校区"});
        campusCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        campusCombo.setPreferredSize(new Dimension(100, 30));
        campusCombo.addActionListener(e -> loadBuildings());
        campusPanel.add(campusLabel);
        campusPanel.add(campusCombo);
        
        // 楼宇选择
        JPanel buildingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        buildingPanel.setOpaque(false);
        JLabel buildingLabel = new JLabel("楼宇:");
        buildingLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        buildingCombo = new JComboBox<>();
        buildingCombo.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        buildingCombo.setPreferredSize(new Dimension(120, 30));
        buildingPanel.add(buildingLabel);
        buildingPanel.add(buildingCombo);
        
        controlPanel.add(periodPanel);
        controlPanel.add(campusPanel);
        controlPanel.add(buildingPanel);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        
        generateButton = new JButton("生成统计");
        generateButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        generateButton.setPreferredSize(new Dimension(100, 35));
        generateButton.setBackground(new Color(52, 152, 219));
        generateButton.setForeground(Color.BLACK);
        generateButton.setFocusPainted(false);
        generateButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        generateButton.addActionListener(e -> generateStatistics());
        
        refreshButton = new JButton("刷新");
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        refreshButton.setPreferredSize(new Dimension(80, 35));
        refreshButton.setBackground(new Color(46, 204, 113));
        refreshButton.setForeground(Color.BLACK);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        refreshButton.addActionListener(e -> generateStatistics());
        
        exportButton = new JButton("导出报告");
        exportButton.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        exportButton.setPreferredSize(new Dimension(100, 35));
        exportButton.setBackground(new Color(155, 89, 182));
        exportButton.setForeground(Color.BLACK);
        exportButton.setFocusPainted(false);
        exportButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        exportButton.addActionListener(e -> exportStatistics());
        
        buttonPanel.add(generateButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        
        topPanel.add(controlPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        
        // 统计卡片面板
        statsCardsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        statsCardsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        statsCardsPanel.setBackground(new Color(248, 249, 250));
        
        // 创建统计卡片
        createStatsCards();
        
        add(statsCardsPanel, BorderLayout.CENTER);
        
        // 底部详细报告区域
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("详细统计报告"));
        
        statisticsArea = new JTextArea();
        statisticsArea.setEditable(false);
        statisticsArea.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        statisticsArea.setBackground(new Color(255, 255, 255));
        statisticsArea.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JScrollPane scrollPane = new JScrollPane(statisticsArea);
        scrollPane.setPreferredSize(new Dimension(0, 200));
        bottomPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void createStatsCards() {
        statsCardsPanel.removeAll();
        
        // 总教室数卡片
        JPanel totalCard = createStatsCard("总教室数", "0", "间", new Color(52, 152, 219));
        totalClassroomsLabel = (JLabel) totalCard.getComponent(1);
        statsCardsPanel.add(totalCard);
        
        // 使用中卡片
        JPanel inUseCard = createStatsCard("使用中", "0", "间", new Color(231, 76, 60));
        inUseLabel = (JLabel) inUseCard.getComponent(1);
        statsCardsPanel.add(inUseCard);
        
        // 已预约卡片
        JPanel reservedCard = createStatsCard("已预约", "0", "间", new Color(241, 196, 15));
        reservedLabel = (JLabel) reservedCard.getComponent(1);
        statsCardsPanel.add(reservedCard);
        
        // 空闲卡片
        JPanel availableCard = createStatsCard("空闲", "0", "间", new Color(46, 204, 113));
        availableLabel = (JLabel) availableCard.getComponent(1);
        statsCardsPanel.add(availableCard);
        
        // 使用率卡片
        JPanel usageCard = createStatsCard("使用率", "0", "%", new Color(155, 89, 182));
        usageRateLabel = (JLabel) usageCard.getComponent(1);
        statsCardsPanel.add(usageCard);
        
        statsCardsPanel.revalidate();
        statsCardsPanel.repaint();
    }
    
    private JPanel createStatsCard(String title, String value, String unit, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(150, 100));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // 标题
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(100, 100, 100));
        card.add(titleLabel, BorderLayout.NORTH);
        
        // 数值
        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        valueLabel.setForeground(color);
        card.add(valueLabel, BorderLayout.CENTER);
        
        // 单位
        JLabel unitLabel = new JLabel(unit, JLabel.CENTER);
        unitLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        unitLabel.setForeground(new Color(150, 150, 150));
        card.add(unitLabel, BorderLayout.SOUTH);
        
        return card;
    }
    
    private void loadBuildings() {
        String campus = (String) campusCombo.getSelectedItem();
        buildingCombo.removeAllItems();
        buildingCombo.addItem("全部");
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT DISTINCT b.building_id, b.building_name FROM building_info b " +
                 "WHERE ? = '全部' OR b.campus = ? ORDER BY b.building_name")) {
            
            pstmt.setString(1, campus);
            pstmt.setString(2, campus);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                buildingCombo.addItem(rs.getString("building_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void generateStatistics() {
        String period = (String) periodCombo.getSelectedItem();
        String campus = (String) campusCombo.getSelectedItem();
        String building = (String) buildingCombo.getSelectedItem();
        
        // 显示加载状态
        generateButton.setText("生成中...");
        generateButton.setEnabled(false);
        
        SwingUtilities.invokeLater(() -> {
            try (Connection conn = DatabaseConnection.getConnection()) {
                // 构建查询条件
                StringBuilder whereClause = new StringBuilder();
                if (!"全部".equals(campus)) {
                    whereClause.append(" AND b.campus = ?");
                }
                if (!"全部".equals(building)) {
                    whereClause.append(" AND b.building_name = ?");
                }
                
                // 获取日期范围
                String dateCondition = getDateCondition(period);
                
                // 总体统计
                String totalSql = "SELECT COUNT(*) as total FROM classroom_info c " +
                                "JOIN building_info b ON c.building_id = b.building_id " +
                                "WHERE 1=1" + whereClause.toString();
                
                int totalClassrooms = 0;
                try (PreparedStatement pstmt = conn.prepareStatement(totalSql)) {
                    setParameters(pstmt, campus, building);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) {
                        totalClassrooms = rs.getInt("total");
                    }
                }
                
                // 使用率统计
                String usageSql = "SELECT " +
                                "COUNT(CASE WHEN r.status = 1 THEN 1 END) as in_use, " +
                                "COUNT(CASE WHEN r.status = 2 THEN 1 END) as reserved, " +
                                "COUNT(CASE WHEN r.status = 0 THEN 1 END) as available, " +
                                "COUNT(CASE WHEN r.status = -1 THEN 1 END) as absent " +
                                "FROM classroom_info c " +
                                "JOIN building_info b ON c.building_id = b.building_id " +
                                "LEFT JOIN reservation_info r ON c.classroom_id = r.classroom_id " +
                                "AND " + dateCondition +
                                "WHERE 1=1" + whereClause.toString();
                
                int inUse = 0, reserved = 0, available = 0, absent = 0;
                try (PreparedStatement pstmt = conn.prepareStatement(usageSql)) {
                    setParameters(pstmt, campus, building);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next()) {
                        inUse = rs.getInt("in_use");
                        reserved = rs.getInt("reserved");
                        available = rs.getInt("available");
                        absent = rs.getInt("absent");
                    }
                }
                
                // 更新统计卡片
                updateStatsCards(totalClassrooms, inUse, reserved, available, absent);
                
                // 生成详细报告
                generateDetailedReport(period, campus, building, totalClassrooms, inUse, reserved, available, absent);
                
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "生成统计失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            } finally {
                // 恢复按钮状态
                generateButton.setText("生成统计");
                generateButton.setEnabled(true);
            }
        });
    }
    
    private String getDateCondition(String period) {
        switch (period) {
            case "今日":
                return "r.date = CURDATE()";
            case "本周":
                return "r.date >= DATE_SUB(CURDATE(), INTERVAL WEEKDAY(CURDATE()) DAY) AND r.date <= CURDATE()";
            case "本月":
                return "YEAR(r.date) = YEAR(CURDATE()) AND MONTH(r.date) = MONTH(CURDATE())";
            case "本学期":
                return "r.date >= DATE_SUB(CURDATE(), INTERVAL 4 MONTH) AND r.date <= CURDATE()";
            default:
                return "r.date = CURDATE()";
        }
    }
    
    private void setParameters(PreparedStatement pstmt, String campus, String building) throws SQLException {
        int paramIndex = 1;
        if (!"全部".equals(campus)) {
            pstmt.setString(paramIndex++, campus);
        }
        if (!"全部".equals(building)) {
            pstmt.setString(paramIndex++, building);
        }
    }
    
    private void updateStatsCards(int total, int inUse, int reserved, int available, int absent) {
        totalClassroomsLabel.setText(String.valueOf(total));
        inUseLabel.setText(String.valueOf(inUse));
        reservedLabel.setText(String.valueOf(reserved));
        availableLabel.setText(String.valueOf(available));
        
        int usedTotal = inUse + reserved;
        double usageRate = total > 0 ? (double) usedTotal / total * 100 : 0;
        usageRateLabel.setText(String.format("%.1f", usageRate));
    }
    
    private void generateDetailedReport(String period, String campus, String building, 
                                      int total, int inUse, int reserved, int available, int absent) {
        StringBuilder report = new StringBuilder();
        
        // 报告头部
        report.append("═══════════════════════════════════════════════════════════════\n");
        report.append("                    教室使用情况统计报告\n");
        report.append("═══════════════════════════════════════════════════════════════\n\n");
        
        // 基本信息
        report.append("📊 统计信息\n");
        report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        report.append("统计周期: ").append(period).append("\n");
        report.append("校区范围: ").append(campus).append("\n");
        report.append("楼宇范围: ").append(building).append("\n");
        report.append("生成时间: ").append(new java.util.Date().toString()).append("\n\n");
        
        // 总体统计
        report.append("📈 总体统计\n");
        report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        report.append("总教室数: ").append(total).append(" 间\n");
        report.append("使用中: ").append(inUse).append(" 间 (").append(total > 0 ? String.format("%.1f", (double)inUse/total*100) : "0").append("%)\n");
        report.append("已预约: ").append(reserved).append(" 间 (").append(total > 0 ? String.format("%.1f", (double)reserved/total*100) : "0").append("%)\n");
        report.append("空闲: ").append(available).append(" 间 (").append(total > 0 ? String.format("%.1f", (double)available/total*100) : "0").append("%)\n");
        if (absent > 0) {
            report.append("缺席: ").append(absent).append(" 间 (").append(total > 0 ? String.format("%.1f", (double)absent/total*100) : "0").append("%)\n");
        }
        
        int usedTotal = inUse + reserved;
        double usageRate = total > 0 ? (double) usedTotal / total * 100 : 0;
        report.append("使用率: ").append(String.format("%.2f", usageRate)).append("%\n\n");
        
        // 使用率分析
        report.append("📊 使用率分析\n");
        report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        if (usageRate >= 80) {
            report.append("使用率较高，建议增加教室数量或优化使用安排\n");
        } else if (usageRate >= 60) {
            report.append("使用率适中，教室资源利用良好\n");
        } else if (usageRate >= 40) {
            report.append("使用率偏低，可考虑调整教室分配策略\n");
        } else {
            report.append("使用率较低，建议检查教室配置和使用需求\n");
        }
        report.append("\n");
        
        // 建议
        report.append("💡 管理建议\n");
        report.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        if (inUse > reserved) {
            report.append("• 当前使用中的教室较多，建议加强预约管理\n");
        }
        if (available > total * 0.5) {
            report.append("• 空闲教室较多，可考虑开放更多预约时段\n");
        }
        if (absent > 0) {
            report.append("• 存在缺席情况，建议加强使用监督\n");
        }
        report.append("• 定期分析使用数据，优化教室资源配置\n");
        report.append("• 建立教室使用效率评估机制\n\n");
        
        report.append("═══════════════════════════════════════════════════════════════\n");
        report.append("报告生成完成 - ").append(new java.util.Date().toString()).append("\n");
        report.append("═══════════════════════════════════════════════════════════════\n");
        
        statisticsArea.setText(report.toString());
    }
    
    private void exportStatistics() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出统计报告");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("文本文件 (*.txt)", "txt"));
        fileChooser.setSelectedFile(new java.io.File("教室使用统计报告_" + 
            new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date()) + ".txt"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (java.io.FileWriter writer = new java.io.FileWriter(fileChooser.getSelectedFile())) {
                writer.write(statisticsArea.getText());
                JOptionPane.showMessageDialog(this, "报告导出成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (java.io.IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "导出失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

class ManualAvailabilityPanel extends JPanel {
    private JComboBox<String> classroomCombo;
    private CalendarDatePicker datePicker;
    private TimeSlotMultiSelector timeSlotSelector;
    private JComboBox<String> statusCombo;
    private JTextArea reasonArea;
    private JButton setButton;
    
    public ManualAvailabilityPanel() {
        setLayout(new BorderLayout());
        initComponents();
        loadClassrooms();
    }
    
    private void initComponents() {
        // 设置面板
        JPanel settingPanel = new JPanel(new GridBagLayout());
        settingPanel.setBorder(BorderFactory.createTitledBorder("手动设置教室可用性"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 教室选择
        gbc.gridx = 0; gbc.gridy = 0;
        settingPanel.add(new JLabel("选择教室:"), gbc);
        gbc.gridx = 1;
        classroomCombo = new JComboBox<>();
        settingPanel.add(classroomCombo, gbc);
        
        // 日期输入
        gbc.gridx = 0; gbc.gridy = 1;
        settingPanel.add(new JLabel("选择日期:"), gbc);
        gbc.gridx = 1;
        datePicker = new CalendarDatePicker();
        settingPanel.add(datePicker, gbc);
        
        // 时段选择（扩大选择区域可视高度）
        gbc.gridx = 0; gbc.gridy = 2;
        settingPanel.add(new JLabel("选择时段:"), gbc);
        gbc.gridx = 1;
        timeSlotSelector = new TimeSlotMultiSelector();
        timeSlotSelector.setPreferredSize(new Dimension(680, 320));
        settingPanel.add(timeSlotSelector, gbc);
        
        // 状态设置
        gbc.gridx = 0; gbc.gridy = 3;
        settingPanel.add(new JLabel("设置状态:"), gbc);
        gbc.gridx = 1;
        statusCombo = new JComboBox<>(new String[]{"空闲", "使用中", "已预约", "缺席"});
        settingPanel.add(statusCombo, gbc);
        
        // 原因说明
        gbc.gridx = 0; gbc.gridy = 4;
        settingPanel.add(new JLabel("原因说明:"), gbc);
        gbc.gridx = 1;
        reasonArea = new JTextArea(3, 20);
        reasonArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(reasonArea);
        settingPanel.add(scrollPane, gbc);
        
        // 将设置面板放在中部以获得更大可用空间
        add(settingPanel, BorderLayout.CENTER);
        
        // 底部区域：分隔线 + 按钮，使操作区域独立
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));
        JSeparator separator = new JSeparator();
        footerPanel.add(separator, BorderLayout.NORTH);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        setButton = new JButton("设置状态");
        setButton.addActionListener(e -> setAvailability());
        buttonPanel.add(setButton);
        footerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(footerPanel, BorderLayout.SOUTH);
    }
    
    private void loadClassrooms() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT classroom_id, classroom_name FROM classroom_info ORDER BY classroom_id");
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                classroomCombo.addItem(rs.getString("classroom_id") + " - " + rs.getString("classroom_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    
    private String getSelectedDate() {
        try {
            return datePicker.getDateString();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "日期选择器错误: " + e.getMessage(), "输入错误", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }
    
    private void setAvailability() {
        if (classroomCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "请选择教室", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        List<String> selectedTimeSlots = timeSlotSelector.getSelectedTimeSlots();
        if (selectedTimeSlots.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请选择时间段", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String date = getSelectedDate();
        if (date == null) {
            return; // 日期验证失败
        }
        
        String classroomId = ((String) classroomCombo.getSelectedItem()).split(" - ")[0];
        String status = (String) statusCombo.getSelectedItem();
        String reason = reasonArea.getText().trim();
        
        int statusValue = getStatusValue(status);
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // 开始事务
            
            try {
                for (String timeSlot : selectedTimeSlots) {
                    // 检查是否已存在记录
                    String checkSql = "SELECT COUNT(*) FROM reservation_info r " +
                                    "JOIN time_slot t ON r.slot_id = t.slot_id " +
                                    "WHERE r.classroom_id = ? AND r.date = ? AND CONCAT(t.start_time, '-', t.end_time) = ?";
                    
                    try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                        checkStmt.setString(1, classroomId);
                        checkStmt.setString(2, date);
                        checkStmt.setString(3, timeSlot);
                        ResultSet rs = checkStmt.executeQuery();
                        
                        if (rs.next() && rs.getInt(1) > 0) {
                            // 更新现有记录
                            String updateSql = "UPDATE reservation_info r " +
                                             "JOIN time_slot t ON r.slot_id = t.slot_id " +
                                             "SET r.status = ? WHERE r.classroom_id = ? AND r.date = ? " +
                                             "AND CONCAT(t.start_time, '-', t.end_time) = ?";
                            
                            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                                updateStmt.setInt(1, statusValue);
                                updateStmt.setString(2, classroomId);
                                updateStmt.setString(3, date);
                                updateStmt.setString(4, timeSlot);
                                updateStmt.executeUpdate();
                            }
                        } else {
                            // 插入新记录（使用当前管理员账号作为student_id）
                            String insertSql = "INSERT INTO reservation_info (student_id, classroom_id, date, slot_id, status) " +
                                             "SELECT ?, ?, ?, slot_id, ? FROM time_slot WHERE CONCAT(start_time, '-', end_time) = ?";
                            
                            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                                insertStmt.setString(1, "admin"); // 使用管理员标识
                                insertStmt.setString(2, classroomId);
                                insertStmt.setString(3, date);
                                insertStmt.setInt(4, statusValue);
                                insertStmt.setString(5, timeSlot);
                                insertStmt.executeUpdate();
                            }
                        }
                    }
                }
                
                conn.commit(); // 提交事务
                JOptionPane.showMessageDialog(this, "状态设置成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                reasonArea.setText("");
                timeSlotSelector.clearAll();
                
            } catch (SQLException e) {
                conn.rollback(); // 回滚事务
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "设置失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private int getStatusValue(String status) {
        switch (status) {
            case "空闲": return 0;
            case "使用中": return 1;
            case "已预约": return 2;
            case "缺席": return -1;
            default: return 0;
        }
    }
}
