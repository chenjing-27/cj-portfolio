package student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.ArrayList;
import util.DatabaseConnection;
import util.TimeSlotMultiSelector;
import util.CalendarDatePicker;

public class ReservationDialog extends JDialog {
    private String studentId;
    private String classroomId;
    private CalendarDatePicker datePicker;
    private TimeSlotMultiSelector timeSlotSelector;
    private JTextField purposeField;
    private JTextArea descriptionArea;
    private boolean confirmed = false;
    
    public ReservationDialog(JFrame parent, String studentId, String classroomId) {
        super(parent, "预约教室", true);
        this.studentId = studentId;
        this.classroomId = classroomId;
        
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // 主面板
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 教室信息
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("教室编号:"), gbc);
        gbc.gridx = 1;
        mainPanel.add(new JLabel(classroomId), gbc);
        
        // 预约日期
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("预约日期:"), gbc);
        gbc.gridx = 1;
        datePicker = new CalendarDatePicker();
        mainPanel.add(datePicker, gbc);
        
        // 预约时段
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("预约时段:"), gbc);
        gbc.gridx = 1;
        timeSlotSelector = new TimeSlotMultiSelector();
        timeSlotSelector.setPreferredSize(new Dimension(500, 200));
        mainPanel.add(timeSlotSelector, gbc);
        
        // 预约用途
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("预约用途:"), gbc);
        gbc.gridx = 1;
        purposeField = new JTextField(20);
        mainPanel.add(purposeField, gbc);
        
        // 详细描述
        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("详细描述:"), gbc);
        gbc.gridx = 1;
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        mainPanel.add(scrollPane, gbc);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton confirmButton = new JButton("确认预约");
        JButton cancelButton = new JButton("取消");
        
        confirmButton.addActionListener(e -> handleConfirm());
        cancelButton.addActionListener(e -> handleCancel());
        
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // 回车键确认
        getRootPane().setDefaultButton(confirmButton);
    }
    
    
    
    private void handleConfirm() {
        String date = datePicker.getDateString();
        List<String> selectedTimeSlots = timeSlotSelector.getSelectedTimeSlots();
        String purpose = purposeField.getText().trim();
        
        if (date.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请选择预约日期", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (selectedTimeSlots.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请选择预约时间段", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 现在允许选择不连续的时间段，不需要验证连续性
        
        if (purpose.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入预约用途", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // 检查是否在黑名单中
        if (isStudentBlacklisted()) {
            JOptionPane.showMessageDialog(this, 
                "您的账户处于黑名单中，无法预约教室", 
                "预约失败", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 检查时间冲突
        if (hasTimeConflict(date, selectedTimeSlots)) {
            JOptionPane.showMessageDialog(this, 
                "所选时间段中存在已被预约的时间，请选择其他时间", 
                "预约失败", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // 执行预约
        if (createReservation(date, selectedTimeSlots, purpose)) {
            confirmed = true;
            JOptionPane.showMessageDialog(this, "预约成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "预约失败，请重试", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleCancel() {
        dispose();
    }
    
    private boolean isStudentBlacklisted() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT COUNT(*) FROM blacklist WHERE student_id = ? AND status = 1 AND end_date >= CURDATE()")) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private boolean hasTimeConflict(String date, List<String> timeSlots) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            for (String timeSlot : timeSlots) {
                try (PreparedStatement pstmt = conn.prepareStatement(
                        "SELECT COUNT(*) FROM reservation_info r " +
                        "JOIN time_slot t ON r.slot_id = t.slot_id " +
                        "WHERE r.classroom_id = ? AND r.date = ? AND CONCAT(TIME_FORMAT(t.start_time, '%H:%i'), '-', TIME_FORMAT(t.end_time, '%H:%i')) = ?")) {
                    pstmt.setString(1, classroomId);
                    pstmt.setString(2, date);
                    pstmt.setString(3, timeSlot);
                    ResultSet rs = pstmt.executeQuery();
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true; // 发现冲突
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private boolean createReservation(String date, List<String> timeSlots, String purpose) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // 开始事务
            
            try {
                for (String timeSlot : timeSlots) {
                    try (PreparedStatement pstmt = conn.prepareStatement(
                            "INSERT INTO reservation_info (student_id, classroom_id, date, slot_id, status) " +
                            "SELECT ?, ?, ?, slot_id, 2 FROM time_slot WHERE CONCAT(TIME_FORMAT(start_time, '%H:%i'), '-', TIME_FORMAT(end_time, '%H:%i')) = ?")) {
                        pstmt.setString(1, studentId);
                        pstmt.setString(2, classroomId);
                        pstmt.setString(3, date);
                        pstmt.setString(4, timeSlot);
                        
                        int result = pstmt.executeUpdate();
                        if (result == 0) {
                            throw new SQLException("无法找到时间段: " + timeSlot);
                        }
                    }
                }
                
                conn.commit(); // 提交事务
                return true;
            } catch (SQLException e) {
                conn.rollback(); // 回滚事务
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}

