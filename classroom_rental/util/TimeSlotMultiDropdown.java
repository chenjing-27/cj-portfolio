package util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * 时间段多选下拉框组件
 * 支持多选时间段，显示已选择的时段数量
 */
public class TimeSlotMultiDropdown extends JPanel {
    private JButton dropdownButton;
    private JPopupMenu popupMenu;
    private List<JCheckBox> timeSlotCheckBoxes;
    private List<String> selectedTimeSlots;
    private List<String> allTimeSlots;
    
    public TimeSlotMultiDropdown() {
        initTimeSlots();
        initComponents();
        selectedTimeSlots = new ArrayList<>();
    }
    
    private void initTimeSlots() {
        allTimeSlots = Arrays.asList(
            "08:00-09:00", "09:00-10:00", "10:00-11:00", "11:00-12:00",
            "12:00-13:00", "13:00-14:00", "14:00-15:00", "15:00-16:00",
            "16:00-17:00", "17:00-18:00", "18:00-19:00", "19:00-20:00",
            "20:00-21:00"
        );
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(200, 28));
        
        // 下拉按钮
        dropdownButton = new JButton("选择时间段");
        dropdownButton.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        dropdownButton.setPreferredSize(new Dimension(200, 28));
        dropdownButton.setHorizontalAlignment(SwingConstants.LEFT);
        dropdownButton.setBackground(Color.WHITE);
        dropdownButton.setForeground(new Color(73, 80, 87));
        dropdownButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        dropdownButton.setFocusPainted(false);
        
        // 添加下拉箭头
        dropdownButton.setText("选择时间段 ▼");
        
        // 创建弹出菜单
        popupMenu = new JPopupMenu();
        popupMenu.setPreferredSize(new Dimension(180, 300));
        
        // 创建时间段复选框
        timeSlotCheckBoxes = new ArrayList<>();
        JPanel timeSlotPanel = new JPanel(new GridLayout(0, 1, 2, 2));
        timeSlotPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        
        for (String timeSlot : allTimeSlots) {
            JCheckBox checkBox = new JCheckBox(timeSlot);
            checkBox.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            checkBox.setBackground(Color.WHITE);
            checkBox.setFocusPainted(false);
            checkBox.addActionListener(e -> updateSelection());
            timeSlotCheckBoxes.add(checkBox);
            timeSlotPanel.add(checkBox);
        }
        
        // 添加全选/取消全选按钮
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton selectAllBtn = new JButton("全选");
        JButton clearAllBtn = new JButton("清空");
        
        selectAllBtn.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        clearAllBtn.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        selectAllBtn.setPreferredSize(new Dimension(60, 24));
        clearAllBtn.setPreferredSize(new Dimension(60, 24));
        
        selectAllBtn.addActionListener(e -> selectAll());
        clearAllBtn.addActionListener(e -> clearAll());
        
        buttonPanel.add(selectAllBtn);
        buttonPanel.add(clearAllBtn);
        
        popupMenu.add(timeSlotPanel);
        popupMenu.add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加点击事件
        dropdownButton.addActionListener(e -> togglePopup());
        
        // 添加外部点击关闭功能
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!contains(e.getPoint())) {
                    popupMenu.setVisible(false);
                }
            }
        });
        
        add(dropdownButton);
    }
    
    private void togglePopup() {
        if (popupMenu.isVisible()) {
            popupMenu.setVisible(false);
        } else {
            // 计算弹出菜单位置
            Point location = dropdownButton.getLocationOnScreen();
            SwingUtilities.convertPointFromScreen(location, this);
            popupMenu.show(this, 0, dropdownButton.getHeight());
        }
    }
    
    private void updateSelection() {
        selectedTimeSlots.clear();
        for (JCheckBox checkBox : timeSlotCheckBoxes) {
            if (checkBox.isSelected()) {
                selectedTimeSlots.add(checkBox.getText());
            }
        }
        
        // 更新按钮文本
        if (selectedTimeSlots.isEmpty()) {
            dropdownButton.setText("选择时间段 ▼");
        } else if (selectedTimeSlots.size() == allTimeSlots.size()) {
            dropdownButton.setText("全部时间段 ▼");
        } else {
            dropdownButton.setText("已选择 " + selectedTimeSlots.size() + " 个时段 ▼");
        }
    }
    
    private void selectAll() {
        for (JCheckBox checkBox : timeSlotCheckBoxes) {
            checkBox.setSelected(true);
        }
        updateSelection();
    }
    
    private void clearAll() {
        for (JCheckBox checkBox : timeSlotCheckBoxes) {
            checkBox.setSelected(false);
        }
        updateSelection();
    }
    
    /**
     * 获取选中的时间段列表
     */
    public List<String> getSelectedTimeSlots() {
        return new ArrayList<>(selectedTimeSlots);
    }
    
    /**
     * 设置选中的时间段
     */
    public void setSelectedTimeSlots(List<String> timeSlots) {
        clearAll();
        if (timeSlots != null) {
            for (String timeSlot : timeSlots) {
                for (JCheckBox checkBox : timeSlotCheckBoxes) {
                    if (checkBox.getText().equals(timeSlot)) {
                        checkBox.setSelected(true);
                        break;
                    }
                }
            }
        }
        updateSelection();
    }
    
    /**
     * 获取选中的时间段数量
     */
    public int getSelectedCount() {
        return selectedTimeSlots.size();
    }
    
    /**
     * 检查是否选择了时间段
     */
    public boolean hasSelection() {
        return !selectedTimeSlots.isEmpty();
    }
    
    /**
     * 清空选择
     */
    public void clearSelection() {
        clearAll();
    }
    
    /**
     * 获取所有可选的时间段
     */
    public List<String> getAllTimeSlots() {
        return new ArrayList<>(allTimeSlots);
    }
}