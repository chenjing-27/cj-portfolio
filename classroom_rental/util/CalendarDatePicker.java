package util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * 完整的日历日期选择器组件
 * 带有月份导航、星期标题和日期网格的完整日历界面
 */
public class CalendarDatePicker extends JPanel {
    private JTextField dateField;
    private JButton calendarButton;
    private JPopupMenu calendarPopup;
    private JPanel calendarPanel;
    private JLabel monthYearLabel;
    private JButton prevYearButton, prevMonthButton, nextMonthButton, nextYearButton;
    private JPanel daysPanel;
    private LocalDate selectedDate;
    private LocalDate currentMonth;
    private DateTimeFormatter formatter;
    
    public CalendarDatePicker() {
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        this.selectedDate = LocalDate.now();
        this.currentMonth = LocalDate.now();
        initComponents();
    }
    
    public CalendarDatePicker(String initialDate) {
        this();
        setDate(initialDate);
    }
    
    private void initComponents() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
        setBackground(Color.WHITE);
        
        // 日期输入框
        dateField = new JTextField(10);
        dateField.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        dateField.setPreferredSize(new Dimension(100, 28));
        dateField.setEditable(false);
        dateField.setText(selectedDate.format(formatter));
        
        // 设置边框
        Border border = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        );
        dateField.setBorder(border);
        
        add(dateField);
        
        // 日历按钮
        calendarButton = new JButton("📅");
        calendarButton.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        calendarButton.setPreferredSize(new Dimension(28, 28));
        calendarButton.setBackground(new Color(108, 117, 125));
        calendarButton.setForeground(Color.WHITE);
        calendarButton.setFocusPainted(false);
        calendarButton.setBorderPainted(false);
        calendarButton.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        
        // 按钮悬停效果
        calendarButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                calendarButton.setBackground(new Color(73, 80, 87));
            }
            public void mouseExited(MouseEvent evt) {
                calendarButton.setBackground(new Color(108, 117, 125));
            }
        });
        
        calendarButton.addActionListener(e -> toggleCalendar());
        add(calendarButton);
        
        // 创建日历弹窗
        createCalendarPopup();
    }
    
    private void createCalendarPopup() {
        calendarPopup = new JPopupMenu();
        calendarPopup.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
        
        calendarPanel = new JPanel(new BorderLayout());
        calendarPanel.setBackground(new Color(45, 55, 65));
        calendarPanel.setPreferredSize(new Dimension(280, 300));
        
        // 创建头部面板
        JPanel headerPanel = createHeaderPanel();
        calendarPanel.add(headerPanel, BorderLayout.NORTH);
        
        // 创建星期标题
        JPanel weekHeaderPanel = createWeekHeaderPanel();
        calendarPanel.add(weekHeaderPanel, BorderLayout.CENTER);
        
        // 创建日期网格
        daysPanel = new JPanel(new GridLayout(0, 7, 1, 1));
        daysPanel.setBackground(new Color(45, 55, 65));
        calendarPanel.add(daysPanel, BorderLayout.SOUTH);
        
        calendarPopup.add(calendarPanel);
        
        // 更新日历显示
        updateCalendar();
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(45, 55, 65));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 左侧导航按钮
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftPanel.setBackground(new Color(45, 55, 65));
        
        prevYearButton = createNavButton("<<");
        prevMonthButton = createNavButton("<");
        
        leftPanel.add(prevYearButton);
        leftPanel.add(prevMonthButton);
        
        // 中间月份年份标签
        monthYearLabel = new JLabel();
        monthYearLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        monthYearLabel.setForeground(Color.WHITE);
        monthYearLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // 右侧导航按钮
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightPanel.setBackground(new Color(45, 55, 65));
        
        nextMonthButton = createNavButton(">");
        nextYearButton = createNavButton(">>");
        
        rightPanel.add(nextMonthButton);
        rightPanel.add(nextYearButton);
        
        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(monthYearLabel, BorderLayout.CENTER);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(30, 25));
        button.setBackground(new Color(70, 80, 90));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(new Color(90, 100, 110));
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(new Color(70, 80, 90));
            }
        });
        
        // 添加导航功能
        if (text.equals("<<")) {
            button.addActionListener(e -> {
                currentMonth = currentMonth.minusYears(1);
                updateCalendar();
            });
        } else if (text.equals("<")) {
            button.addActionListener(e -> {
                currentMonth = currentMonth.minusMonths(1);
                updateCalendar();
            });
        } else if (text.equals(">")) {
            button.addActionListener(e -> {
                currentMonth = currentMonth.plusMonths(1);
                updateCalendar();
            });
        } else if (text.equals(">>")) {
            button.addActionListener(e -> {
                currentMonth = currentMonth.plusYears(1);
                updateCalendar();
            });
        }
        
        return button;
    }
    
    private JPanel createWeekHeaderPanel() {
        JPanel weekHeaderPanel = new JPanel(new GridLayout(1, 7, 1, 1));
        weekHeaderPanel.setBackground(new Color(45, 55, 65));
        weekHeaderPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 10));
        
        String[] weekDays = {"日", "一", "二", "三", "四", "五", "六"};
        for (String day : weekDays) {
            JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
            dayLabel.setFont(new Font("微软雅黑", Font.BOLD, 11));
            dayLabel.setForeground(Color.WHITE);
            dayLabel.setBackground(new Color(45, 55, 65));
            weekHeaderPanel.add(dayLabel);
        }
        
        return weekHeaderPanel;
    }
    
    private void updateCalendar() {
        // 更新月份年份标签
        String monthYear = currentMonth.getYear() + "年 " + currentMonth.getMonthValue() + "月";
        monthYearLabel.setText(monthYear);
        
        // 清空日期网格
        daysPanel.removeAll();
        
        // 获取当月第一天和最后一天
        LocalDate firstDayOfMonth = currentMonth.withDayOfMonth(1);
        LocalDate lastDayOfMonth = currentMonth.withDayOfMonth(currentMonth.lengthOfMonth());
        
        // 获取第一天是星期几（0=周日，1=周一，...）
        int firstDayOfWeek = firstDayOfMonth.getDayOfWeek().getValue() % 7;
        
        // 添加上个月的日期（灰色显示）
        LocalDate prevMonth = currentMonth.minusMonths(1);
        int daysInPrevMonth = prevMonth.lengthOfMonth();
        for (int i = firstDayOfWeek - 1; i >= 0; i--) {
            int day = daysInPrevMonth - i;
            JLabel dayLabel = createDayLabel(String.valueOf(day), false, false);
            daysPanel.add(dayLabel);
        }
        
        // 添加当月的日期
        for (int day = 1; day <= currentMonth.lengthOfMonth(); day++) {
            LocalDate currentDay = currentMonth.withDayOfMonth(day);
            boolean isSelected = currentDay.equals(selectedDate);
            boolean isToday = currentDay.equals(LocalDate.now());
            JLabel dayLabel = createDayLabel(String.valueOf(day), isSelected, isToday);
            daysPanel.add(dayLabel);
        }
        
        // 添加下个月的日期（灰色显示）
        int remainingCells = 42 - (firstDayOfWeek + currentMonth.lengthOfMonth());
        for (int day = 1; day <= remainingCells; day++) {
            JLabel dayLabel = createDayLabel(String.valueOf(day), false, false);
            daysPanel.add(dayLabel);
        }
        
        daysPanel.revalidate();
        daysPanel.repaint();
    }
    
    private JLabel createDayLabel(String day, boolean isSelected, boolean isToday) {
        JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
        dayLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        dayLabel.setPreferredSize(new Dimension(35, 25));
        dayLabel.setOpaque(true);
        
        if (isSelected) {
            dayLabel.setBackground(new Color(0, 123, 255));
            dayLabel.setForeground(Color.WHITE);
        } else if (isToday) {
            dayLabel.setBackground(new Color(255, 193, 7));
            dayLabel.setForeground(Color.BLACK);
        } else {
            dayLabel.setBackground(new Color(45, 55, 65));
            dayLabel.setForeground(Color.WHITE);
        }
        
        // 添加点击事件
        if (!day.equals("")) {
            dayLabel.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    try {
                        int dayValue = Integer.parseInt(day);
                        selectedDate = currentMonth.withDayOfMonth(dayValue);
                        dateField.setText(selectedDate.format(formatter));
                        calendarPopup.setVisible(false);
                        updateCalendar();
                    } catch (Exception ex) {
                        // 忽略无效日期
                    }
                }
                
                public void mouseEntered(MouseEvent evt) {
                    if (!isSelected) {
                        dayLabel.setBackground(new Color(70, 80, 90));
                    }
                }
                
                public void mouseExited(MouseEvent evt) {
                    if (!isSelected) {
                        if (isToday) {
                            dayLabel.setBackground(new Color(255, 193, 7));
                        } else {
                            dayLabel.setBackground(new Color(45, 55, 65));
                        }
                    }
                }
            });
        }
        
        return dayLabel;
    }
    
    private void toggleCalendar() {
        if (calendarPopup.isVisible()) {
            calendarPopup.setVisible(false);
        } else {
            calendarPopup.show(calendarButton, 0, calendarButton.getHeight());
        }
    }
    
    /**
     * 获取选中的日期字符串
     * @return 格式为 yyyy-MM-dd 的日期字符串
     */
    public String getDateString() {
        return selectedDate.format(formatter);
    }
    
    /**
     * 获取选中的日期对象
     * @return LocalDate对象
     */
    public LocalDate getDate() {
        return selectedDate;
    }
    
    /**
     * 设置日期
     * @param dateString 格式为 yyyy-MM-dd 的日期字符串
     */
    public void setDate(String dateString) {
        try {
            selectedDate = LocalDate.parse(dateString, formatter);
            currentMonth = selectedDate;
            dateField.setText(selectedDate.format(formatter));
            updateCalendar();
        } catch (Exception e) {
            System.err.println("设置日期失败: " + e.getMessage());
        }
    }
    
    /**
     * 设置日期为今天
     */
    public void setToday() {
        selectedDate = LocalDate.now();
        currentMonth = selectedDate;
        dateField.setText(selectedDate.format(formatter));
        updateCalendar();
    }
    
    /**
     * 设置日期选择器是否可用
     * @param enabled 是否可用
     */
    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        dateField.setEnabled(enabled);
        calendarButton.setEnabled(enabled);
    }
}
