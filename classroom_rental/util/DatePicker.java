package util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

/**
 * 简单的日期选择器组件
 * 使用JSpinner和JButton组合实现日期选择功能
 */
public class DatePicker extends JPanel {
    private JSpinner dateSpinner;
    private JButton todayButton;
    private SimpleDateFormat dateFormat;
    private DateTimeFormatter formatter;
    
    public DatePicker() {
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        initComponents();
    }
    
    public DatePicker(String initialDate) {
        this();
        setDate(initialDate);
    }
    
    private void initComponents() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        setBackground(Color.WHITE);
        
        // 创建日期选择器
        SpinnerDateModel model = new SpinnerDateModel();
        model.setCalendarField(Calendar.DAY_OF_MONTH);
        dateSpinner = new JSpinner(model);
        
        // 设置日期格式
        JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(editor);
        
        // 设置默认值为今天
        dateSpinner.setValue(new Date());
        
        // 设置简洁样式
        dateSpinner.setPreferredSize(new Dimension(110, 28));
        dateSpinner.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        
        // 设置简洁边框
        Border border = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        );
        dateSpinner.setBorder(border);
        
        add(dateSpinner);
        
        // 添加简洁的"今天"按钮
        todayButton = new JButton("今天");
        todayButton.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        todayButton.setPreferredSize(new Dimension(45, 28));
        todayButton.setBackground(new Color(108, 117, 125));
        todayButton.setForeground(Color.WHITE);
        todayButton.setFocusPainted(false);
        todayButton.setBorderPainted(false);
        todayButton.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        
        // 设置按钮悬停效果
        todayButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                todayButton.setBackground(new Color(73, 80, 87));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                todayButton.setBackground(new Color(108, 117, 125));
            }
        });
        
        todayButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setToday();
            }
        });
        
        add(todayButton);
    }
    
    /**
     * 获取选中的日期字符串
     * @return 格式为 yyyy-MM-dd 的日期字符串
     */
    public String getDateString() {
        Date selectedDate = (Date) dateSpinner.getValue();
        return dateFormat.format(selectedDate);
    }
    
    /**
     * 获取选中的日期对象
     * @return LocalDate对象
     */
    public LocalDate getDate() {
        Date selectedDate = (Date) dateSpinner.getValue();
        return LocalDate.parse(dateFormat.format(selectedDate), formatter);
    }
    
    /**
     * 设置日期
     * @param dateString 格式为 yyyy-MM-dd 的日期字符串
     */
    public void setDate(String dateString) {
        try {
            Date date = dateFormat.parse(dateString);
            dateSpinner.setValue(date);
        } catch (Exception e) {
            System.err.println("设置日期失败: " + e.getMessage());
            setToday();
        }
    }
    
    /**
     * 设置日期为今天
     */
    public void setToday() {
        dateSpinner.setValue(new Date());
    }
    
    /**
     * 设置日期为指定日期
     * @param date 日期对象
     */
    public void setDate(LocalDate date) {
        try {
            Date javaDate = java.sql.Date.valueOf(date);
            dateSpinner.setValue(javaDate);
        } catch (Exception e) {
            System.err.println("设置日期失败: " + e.getMessage());
            setToday();
        }
    }
    
    /**
     * 设置日期选择器是否可用
     * @param enabled 是否可用
     */
    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        dateSpinner.setEnabled(enabled);
        todayButton.setEnabled(enabled);
    }
    
    /**
     * 添加日期变化监听器
     * @param listener 监听器
     */
    public void addDateChangeListener(ActionListener listener) {
        dateSpinner.addChangeListener(e -> {
            ActionEvent event = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "dateChanged");
            listener.actionPerformed(event);
        });
    }
}
