package Main;

import javax.swing.*;

import admin.AdminMainFrame;
import student.StudentMainFrame;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.DatabaseConnection;
import util.ReservationStatusUpdater;
import util.MD5Util;

public class Main {
    private static JFrame loginFrame;		//登录窗口
    private static JTextField idField;		//用户名输入
    private static JPasswordField passwordField;		//密码输入
    private static JComboBox<String> roleComboBox;		//身份选择
    
    public static void main(String[] args) {
        // 设置界面外观，尝试设置系统外观，如果失败则使用默认外观
        try {
            String systemLookAndFeel = UIManager.getSystemLookAndFeelClassName();
            if (systemLookAndFeel != null) {
                UIManager.setLookAndFeel(systemLookAndFeel);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 启动预约状态自动更新服务
        try {
            ReservationStatusUpdater.startAutoUpdate();
            System.out.println("预约状态自动更新服务已启动");
        } catch (Exception e) {
            System.err.println("启动预约状态自动更新服务失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        // 添加关闭钩子，确保程序退出时停止自动更新服务
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("程序正在退出，停止预约状态自动更新服务...");
            ReservationStatusUpdater.stopAutoUpdate();
        }));
        
        createLoginFrame();		// 创建登录界面
    }
    
    private static void createLoginFrame() {
        loginFrame = new JFrame("教室预约管理系统 - 登录");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(400, 300);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setResizable(true);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // 标题
        JLabel titleLabel = new JLabel("教室预约管理系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        
        // 身份选择
        JLabel roleLabel = new JLabel("身份选择:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(roleLabel, gbc);
        
        roleComboBox = new JComboBox<>(new String[]{"学生", "管理员"});
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(roleComboBox, gbc);
        
        // 学号/工号
        JLabel idLabel = new JLabel("学号/工号:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(idLabel, gbc);
        
        idField = new JTextField(20);
        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(idField, gbc);
        
        // 密码
        JLabel passwordLabel = new JLabel("密码:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(passwordLabel, gbc);
        
        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        gbc.gridy = 3;
        mainPanel.add(passwordField, gbc);
        
        // 登录按钮
        JButton loginButton = new JButton("登录");
        loginButton.setPreferredSize(new Dimension(100, 35));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(loginButton, gbc);
        
        // 设置回车键触发登录按钮
        loginButton.addActionListener(e -> handleLogin());
        loginFrame.getRootPane().setDefaultButton(loginButton);
        
        // 添加主面板到窗口并显示
        loginFrame.add(mainPanel);
        loginFrame.setVisible(true);
    }
    
    //验证用户输入并执行相应的身份验证
    private static void handleLogin() {
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();
        
        System.out.println("输入信息 - 角色: " + role + ", ID: " + id + ", 密码: " + password);
        
        if (id.isEmpty() || password.isEmpty()) {
            System.out.println("输入为空，显示警告");
            JOptionPane.showMessageDialog(loginFrame, "请输入学号/工号和密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            System.out.println("尝试登录 - 角色: " + role + ", ID: " + id);
            
            if ("学生".equals(role)) {
                System.out.println("验证学生身份...");
                if (validateStudent(id, password)) {
                    System.out.println("学生验证成功，创建学生主界面...");
                    loginFrame.dispose();
                    System.out.println("登录窗口已关闭，正在创建学生主界面...");
                    StudentMainFrame studentFrame = new student.StudentMainFrame(id);
                    System.out.println("学生主界面创建完成，ID: " + id);
                } else {
                    System.out.println("学生验证失败");
                    JOptionPane.showMessageDialog(loginFrame, "学号或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                System.out.println("验证管理员身份...");
                if (validateAdmin(id, password)) {
                    System.out.println("管理员验证成功，创建管理员主界面...");
                    loginFrame.dispose();
                    System.out.println("登录窗口已关闭，正在创建管理员主界面...");
                    AdminMainFrame adminFrame = new admin.AdminMainFrame(id);
                    System.out.println("管理员主界面创建完成，ID: " + id);
                } else {
                    System.out.println("管理员验证失败");
                    JOptionPane.showMessageDialog(loginFrame, "工号或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            System.err.println("登录过程中出现异常: " + ex.getMessage());
            ex.printStackTrace();
            JOptionPane.showMessageDialog(loginFrame, "登录失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    //验证学生身份
    private static boolean validateStudent(String studentId, String password) throws SQLException {
        System.out.println("验证学生 - ID: " + studentId);
        String sql = "SELECT student_password FROM student_info WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("student_password");
                System.out.println("数据库中的密码: " + (storedPassword != null ? 
                    (MD5Util.isMD5Format(storedPassword) ? 
                        storedPassword.substring(0, Math.min(16, storedPassword.length())) + "..." : 
                        storedPassword) : "null"));
                
                // 使用向后兼容的密码验证
                boolean isValid = MD5Util.verifyPasswordCompatible(password, storedPassword);
                System.out.println("密码验证结果: " + isValid);
                return isValid;
            } else {
                System.out.println("未找到学号为 " + studentId + " 的学生");
                return false;
            }
        } catch (SQLException e) {
            System.err.println("验证学生时数据库错误: " + e.getMessage());
            throw e;
        }
    }
    
    //验证管理员身份
    private static boolean validateAdmin(String adminId, String password) throws SQLException {
        System.out.println("验证管理员 - ID: " + adminId);
        String sql = "SELECT admin_password FROM admin_info WHERE admin_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, adminId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("admin_password");
                System.out.println("数据库中的密码: " + (storedPassword != null ? 
                    (MD5Util.isMD5Format(storedPassword) ? 
                        storedPassword.substring(0, Math.min(16, storedPassword.length())) + "..." : 
                        storedPassword) : "null"));
                
                // 使用向后兼容的密码验证
                boolean isValid = MD5Util.verifyPasswordCompatible(password, storedPassword);
                System.out.println("密码验证结果: " + isValid);
                return isValid;
            } else {
                System.out.println("未找到工号为 " + adminId + " 的管理员");
                return false;
            }
        } catch (SQLException e) {
            System.err.println("验证管理员时数据库错误: " + e.getMessage());
            throw e;
        }
    }
}
