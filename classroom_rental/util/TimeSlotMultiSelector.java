package util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.DatabaseConnection;

/**
 * 时间段多选组件
 * 支持选择多个时间段，可以连续也可以不连续
 * 使用复选框列表形式展示
 */
public class TimeSlotMultiSelector extends JPanel {
    private List<TimeSlotCheckBox> timeSlotCheckBoxes;
    private List<String> selectedTimeSlots;
    private List<String> availableTimeSlots;
    private JLabel statusLabel;
    private JScrollPane scrollPane;
    private JPanel checkBoxPanel;
    private TimeSlotChangeListener changeListener;
    
    // 颜色定义 - 现代化配色方案
    private static final Color AVAILABLE_COLOR = new Color(248, 249, 250); // 浅灰色背景
    private static final Color SELECTED_COLOR = new Color(52, 144, 220); // 现代蓝色
    private static final Color SELECTED_TEXT_COLOR = Color.WHITE; // 选中时白色文字
    private static final Color HOVER_COLOR = new Color(230, 235, 240); // 悬停时的浅蓝色
    private static final Color BORDER_COLOR = new Color(220, 220, 220); // 边框颜色
    private static final Color SELECTED_BORDER_COLOR = new Color(41, 128, 185); // 选中时边框颜色
    
    public interface TimeSlotChangeListener {
        void onTimeSlotChanged(List<String> selectedTimeSlots, boolean isValid);
    }
    
    public TimeSlotMultiSelector() {
        this.timeSlotCheckBoxes = new ArrayList<>();
        this.selectedTimeSlots = new ArrayList<>();
        this.availableTimeSlots = new ArrayList<>();
        
        initComponents();
        loadTimeSlots();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));
        setBackground(Color.WHITE);
        
        // 标题面板
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(Color.WHITE);
        JLabel titleLabel = new JLabel("选择时间段");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        titleLabel.setForeground(new Color(60, 60, 60));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
        
        // 状态标签
        statusLabel = new JLabel("请选择时间段");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(120, 120, 120));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 6, 0));
        add(statusLabel, BorderLayout.CENTER);
        
        // 复选框面板 - 垂直列表布局
        checkBoxPanel = new JPanel();
        checkBoxPanel.setLayout(new BoxLayout(checkBoxPanel, BoxLayout.Y_AXIS));
        checkBoxPanel.setBackground(Color.WHITE);
        checkBoxPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        
        // 滚动面板
        scrollPane = new JScrollPane(checkBoxPanel);
        // 扩大可视区域宽度与高度（进一步加大）
        scrollPane.setPreferredSize(new Dimension(600, 460));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        // 将滚动面板放在状态标签下方
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(statusLabel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
        
        // 操作按钮面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actionPanel.setBackground(Color.WHITE);
        actionPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JButton clearButton = createStyledButton("清空", false);
        JButton selectAllButton = createStyledButton("全选", true);
        
        clearButton.addActionListener(e -> clearSelection());
        selectAllButton.addActionListener(e -> selectAll());
        
        actionPanel.add(clearButton);
        actionPanel.add(selectAllButton);
        add(actionPanel, BorderLayout.SOUTH);
    }
    
    private JButton createStyledButton(String text, boolean isPrimary) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        button.setPreferredSize(new Dimension(60, 28));
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        
        if (isPrimary) {
            button.setBackground(new Color(52, 144, 220));
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 1));
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(new Color(100, 100, 100));
            button.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        }
        
        // 添加悬停效果
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isPrimary) {
                    button.setBackground(new Color(41, 128, 185));
                } else {
                    button.setBackground(new Color(240, 240, 240));
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (isPrimary) {
                    button.setBackground(new Color(52, 144, 220));
                } else {
                    button.setBackground(Color.WHITE);
                }
            }
        });
        
        return button;
    }
    
    private void loadTimeSlots() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT slot_id, CONCAT(DATE_FORMAT(start_time, '%H:%i'), '-', DATE_FORMAT(end_time, '%H:%i')) as time_range " +
                 "FROM time_slot ORDER BY start_time")) {
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String timeRange = rs.getString("time_range");
                availableTimeSlots.add(timeRange);
                
                TimeSlotCheckBox checkBox = new TimeSlotCheckBox(timeRange);
                checkBox.addActionListener(e -> toggleTimeSlot(checkBox));
                timeSlotCheckBoxes.add(checkBox);
                checkBoxPanel.add(checkBox);
                checkBoxPanel.add(Box.createVerticalStrut(2)); // 缩小行间距
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "加载时间段失败: " + e.getMessage(), 
                "错误", JOptionPane.ERROR_MESSAGE);
        }
        
        revalidate();
        repaint();
    }
    
    private void toggleTimeSlot(TimeSlotCheckBox checkBox) {
        String timeSlot = checkBox.getTimeSlot();
        
        if (selectedTimeSlots.contains(timeSlot)) {
            // 取消选择
            selectedTimeSlots.remove(timeSlot);
            checkBox.setSelected(false);
        } else {
            // 添加选择（允许不连续）
            selectedTimeSlots.add(timeSlot);
            checkBox.setSelected(true);
        }
        
        updateCheckBoxStates();
        updateStatusLabel();
        notifyChangeListener();
    }
    
    private boolean isValidSelection(List<String> selection) {
        // 现在允许任何选择，包括不连续的时间段
        return true;
    }
    
    private boolean isConsecutiveTimeSlots(String timeSlot1, String timeSlot2) {
        // 解析时间段，例如 "08:00-09:00"
        String[] parts1 = timeSlot1.split("-");
        String[] parts2 = timeSlot2.split("-");
        
        if (parts1.length != 2 || parts2.length != 2) {
            return false;
        }
        
        // 检查第一个时间段的结束时间是否等于第二个时间段的开始时间
        return parts1[1].equals(parts2[0]);
    }
    
    private int compareTimeSlots(String timeSlot1, String timeSlot2) {
        // 按开始时间排序
        String startTime1 = timeSlot1.split("-")[0];
        String startTime2 = timeSlot2.split("-")[0];
        return startTime1.compareTo(startTime2);
    }
    
    private void updateCheckBoxStates() {
        for (TimeSlotCheckBox checkBox : timeSlotCheckBoxes) {
            String timeSlot = checkBox.getTimeSlot();
            
            if (selectedTimeSlots.contains(timeSlot)) {
                checkBox.setSelected(true);
            } else {
                checkBox.setSelected(false);
            }
        }
    }
    
    private void updateStatusLabel() {
        if (selectedTimeSlots.isEmpty()) {
            statusLabel.setText("请选择时间段");
            statusLabel.setForeground(new Color(120, 120, 120));
        } else {
            String statusText = "已选择 " + selectedTimeSlots.size() + " 个时间段";
            statusLabel.setText(statusText);
            statusLabel.setForeground(new Color(52, 144, 220));
        }
    }
    
    private void showInvalidSelectionMessage() {
        // 不再需要显示无效选择消息，因为现在允许任何选择
    }
    
    private void clearSelection() {
        selectedTimeSlots.clear();
        updateCheckBoxStates();
        updateStatusLabel();
        notifyChangeListener();
    }
    
    private void selectAll() {
        selectedTimeSlots.clear();
        selectedTimeSlots.addAll(availableTimeSlots);
        updateCheckBoxStates();
        updateStatusLabel();
        notifyChangeListener();
    }
    
    private void notifyChangeListener() {
        if (changeListener != null) {
            boolean isValid = isValidSelection(selectedTimeSlots);
            changeListener.onTimeSlotChanged(new ArrayList<>(selectedTimeSlots), isValid);
        }
    }
    
    // 公共方法
    public List<String> getSelectedTimeSlots() {
        return new ArrayList<>(selectedTimeSlots);
    }
    
    public void setSelectedTimeSlots(List<String> timeSlots) {
        selectedTimeSlots.clear();
        selectedTimeSlots.addAll(timeSlots);
        updateCheckBoxStates();
        updateStatusLabel();
        notifyChangeListener();
    }
    
    public void setChangeListener(TimeSlotChangeListener listener) {
        this.changeListener = listener;
    }
    
    public boolean hasValidSelection() {
        return isValidSelection(selectedTimeSlots);
    }
    
    public void clearAll() {
        clearSelection();
    }
    
    /**
     * 时间段复选框类
     */
    private class TimeSlotCheckBox extends JPanel {
        private String timeSlot;
        private JCheckBox checkBox;
        private JLabel timeLabel;
        
        public TimeSlotCheckBox(String timeSlot) {
            this.timeSlot = timeSlot;
            
            initComponents();
        }
        
        private void initComponents() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            // 调低行高，保持更紧凑
            setPreferredSize(new Dimension(760, 38));
            // 允许在滚动面板中横向自适应铺满
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            
            // 复选框
            checkBox = new JCheckBox();
            checkBox.setBackground(Color.WHITE);
            checkBox.setFocusPainted(false);
            checkBox.setPreferredSize(new Dimension(20, 20));
            
            // 时间标签
            timeLabel = new JLabel(timeSlot);
            timeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            timeLabel.setForeground(new Color(60, 60, 60));
            timeLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
            
            // 布局
            add(checkBox, BorderLayout.WEST);
            add(timeLabel, BorderLayout.CENTER);
            
            // 添加鼠标悬停效果
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setBackground(new Color(248, 250, 252));
                    timeLabel.setForeground(new Color(52, 144, 220));
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(Color.WHITE);
                    timeLabel.setForeground(new Color(60, 60, 60));
                }
                
                @Override
                public void mouseClicked(MouseEvent e) {
                    checkBox.setSelected(!checkBox.isSelected());
                    fireActionEvent();
                }
            });
            
            // 复选框变化监听
            checkBox.addActionListener(e -> fireActionEvent());
        }
        
        public String getTimeSlot() {
            return timeSlot;
        }
        
        public void setSelected(boolean selected) {
            checkBox.setSelected(selected);
        }
        
        public boolean isSelected() {
            return checkBox.isSelected();
        }
        
        private void fireActionEvent() {
            // 触发父组件的ActionEvent
            for (ActionListener listener : getActionListeners()) {
                listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, ""));
            }
        }
        
        public void addActionListener(ActionListener listener) {
            listenerList.add(ActionListener.class, listener);
        }
        
        public void removeActionListener(ActionListener listener) {
            listenerList.remove(ActionListener.class, listener);
        }
        
        public ActionListener[] getActionListeners() {
            return listenerList.getListeners(ActionListener.class);
        }
    }
}
