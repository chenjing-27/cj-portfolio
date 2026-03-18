//主控制框架
package admin;

import javax.swing.*;
import admin.BlacklistSystemPanel;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import util.DatabaseConnection;

public class AdminMainFrame extends JFrame {
    private String adminId;
    private JTabbedPane tabbedPane;		//选项卡面板
    
    public AdminMainFrame(String adminId) {
        this.adminId = adminId;
        initComponents();		// 初始化界面组件
        setVisible(true);		// 设置窗口可见
    }
    
    private void initComponents() {
        setTitle("教室预约管理系统 - 管理员端");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        
        // 信息维护标签页
        tabbedPane.addTab("信息维护", new InfoMaintenancePanel());
        
        // 教室管理标签页
        tabbedPane.addTab("教室管理", new ClassroomManagementPanel());
        
        // 预约系统标签页
        tabbedPane.addTab("预约系统", new ReservationSystemPanel());
        
        // 用户管理标签页
        tabbedPane.addTab("用户管理", new UserManagementPanel());
        
        // 黑名单系统标签页
        tabbedPane.addTab("黑名单系统", new BlacklistSystemPanel(adminId));
        
        // 将选项卡面板添加到主窗口
        add(tabbedPane);
    }
}