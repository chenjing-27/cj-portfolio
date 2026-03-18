package util;

import java.sql.*;
import java.util.Scanner;

/**
 * 密码迁移工具
 * 用于将现有明文密码升级为MD5格式
 */
public class PasswordMigrationTool {
    
    /**
     * 升级所有学生密码为MD5格式
     */
    public static void upgradeStudentPasswords() {
        System.out.println("开始升级学生密码为MD5格式...");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 查询所有学生密码
            String selectSql = "SELECT student_id, student_name, student_password FROM student_info WHERE student_password IS NOT NULL";
            String updateSql = "UPDATE student_info SET student_password = ? WHERE student_id = ?";
            
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                
                ResultSet rs = selectStmt.executeQuery();
                int totalCount = 0;
                int upgradedCount = 0;
                int skippedCount = 0;
                
                System.out.println("学生密码升级详情:");
                System.out.println("学号\t\t姓名\t\t原密码\t\tMD5密码");
                System.out.println("------------------------------------------------------------");
                
                while (rs.next()) {
                    String studentId = rs.getString("student_id");
                    String studentName = rs.getString("student_name");
                    String storedPassword = rs.getString("student_password");
                    totalCount++;
                    
                    // 检查是否已经是MD5格式
                    if (MD5Util.isMD5Format(storedPassword)) {
                        System.out.printf("%-12s\t%-8s\t%-12s\t%s%n", 
                            studentId, studentName, "已加密", storedPassword.substring(0, 16) + "...");
                        skippedCount++;
                        continue;
                    }
                    
                    // 升级密码
                    String md5Password = MD5Util.encryptPassword(storedPassword);
                    
                    // 更新数据库
                    updateStmt.setString(1, md5Password);
                    updateStmt.setString(2, studentId);
                    updateStmt.executeUpdate();
                    
                    upgradedCount++;
                    System.out.printf("%-12s\t%-8s\t%-12s\t%s%n", 
                        studentId, studentName, storedPassword, md5Password.substring(0, 16) + "...");
                }
                
                System.out.println("------------------------------------------------------------");
                System.out.println("学生密码升级完成:");
                System.out.println("  总数量: " + totalCount);
                System.out.println("  已升级: " + upgradedCount);
                System.out.println("  已跳过: " + skippedCount);
                
            }
            
        } catch (SQLException e) {
            System.err.println("升级学生密码失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 升级所有管理员密码为MD5格式
     */
    public static void upgradeAdminPasswords() {
        System.out.println("开始升级管理员密码为MD5格式...");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 查询所有管理员密码
            String selectSql = "SELECT admin_id, admin_name, admin_password FROM admin_info WHERE admin_password IS NOT NULL";
            String updateSql = "UPDATE admin_info SET admin_password = ? WHERE admin_id = ?";
            
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                
                ResultSet rs = selectStmt.executeQuery();
                int totalCount = 0;
                int upgradedCount = 0;
                int skippedCount = 0;
                
                System.out.println("管理员密码升级详情:");
                System.out.println("工号\t\t姓名\t\t原密码\t\tMD5密码");
                System.out.println("------------------------------------------------------------");
                
                while (rs.next()) {
                    String adminId = rs.getString("admin_id");
                    String adminName = rs.getString("admin_name");
                    String storedPassword = rs.getString("admin_password");
                    totalCount++;
                    
                    // 检查是否已经是MD5格式
                    if (MD5Util.isMD5Format(storedPassword)) {
                        System.out.printf("%-12s\t%-8s\t%-12s\t%s%n", 
                            adminId, adminName, "已加密", storedPassword.substring(0, 16) + "...");
                        skippedCount++;
                        continue;
                    }
                    
                    // 升级密码
                    String md5Password = MD5Util.encryptPassword(storedPassword);
                    
                    // 更新数据库
                    updateStmt.setString(1, md5Password);
                    updateStmt.setString(2, adminId);
                    updateStmt.executeUpdate();
                    
                    upgradedCount++;
                    System.out.printf("%-12s\t%-8s\t%-12s\t%s%n", 
                        adminId, adminName, storedPassword, md5Password.substring(0, 16) + "...");
                }
                
                System.out.println("------------------------------------------------------------");
                System.out.println("管理员密码升级完成:");
                System.out.println("  总数量: " + totalCount);
                System.out.println("  已升级: " + upgradedCount);
                System.out.println("  已跳过: " + skippedCount);
                
            }
            
        } catch (SQLException e) {
            System.err.println("升级管理员密码失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 升级所有密码
     */
    public static void upgradeAllPasswords() {
        System.out.println("=== MD5密码升级工具 ===");
        System.out.println("此工具将把所有明文密码升级为MD5加密格式");
        System.out.println("升级后，现有用户仍可使用原密码登录（向后兼容）");
        System.out.println();
        
        upgradeStudentPasswords();
        System.out.println();
        upgradeAdminPasswords();
        
        System.out.println();
        System.out.println("所有密码升级完成！");
        System.out.println("现在系统支持:");
        System.out.println("- 明文密码登录（向后兼容）");
        System.out.println("- MD5加密密码登录（新格式）");
    }
    
    /**
     * 检查密码格式统计
     */
    public static void checkPasswordFormats() {
        System.out.println("=== 密码格式检查 ===");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 检查学生密码格式
            String studentSql = "SELECT student_id, student_password FROM student_info WHERE student_password IS NOT NULL";
            try (PreparedStatement stmt = conn.prepareStatement(studentSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                int totalStudents = 0;
                int md5Students = 0;
                int plainStudents = 0;
                
                System.out.println("学生密码统计:");
                System.out.println("学号\t\t密码格式\t\t密码示例");
                System.out.println("------------------------------------------------------------");
                
                while (rs.next()) {
                    totalStudents++;
                    String studentId = rs.getString("student_id");
                    String password = rs.getString("student_password");
                    
                    if (MD5Util.isMD5Format(password)) {
                        md5Students++;
                        System.out.printf("%-12s\t%-8s\t\t%s%n", 
                            studentId, "MD5", password.substring(0, 16) + "...");
                    } else {
                        plainStudents++;
                        System.out.printf("%-12s\t%-8s\t\t%s%n", 
                            studentId, "明文", password);
                    }
                }
                
                System.out.println("------------------------------------------------------------");
                System.out.println("学生密码统计:");
                System.out.println("  总数: " + totalStudents);
                System.out.println("  MD5格式: " + md5Students);
                System.out.println("  明文格式: " + plainStudents);
                System.out.println("  加密率: " + (totalStudents > 0 ? String.format("%.1f%%", (double)md5Students/totalStudents*100) : "0%"));
            }
            
            // 检查管理员密码格式
            String adminSql = "SELECT admin_id, admin_password FROM admin_info WHERE admin_password IS NOT NULL";
            try (PreparedStatement stmt = conn.prepareStatement(adminSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                int totalAdmins = 0;
                int md5Admins = 0;
                int plainAdmins = 0;
                
                System.out.println("\n管理员密码统计:");
                System.out.println("工号\t\t密码格式\t\t密码示例");
                System.out.println("------------------------------------------------------------");
                
                while (rs.next()) {
                    totalAdmins++;
                    String adminId = rs.getString("admin_id");
                    String password = rs.getString("admin_password");
                    
                    if (MD5Util.isMD5Format(password)) {
                        md5Admins++;
                        System.out.printf("%-12s\t%-8s\t\t%s%n", 
                            adminId, "MD5", password.substring(0, 16) + "...");
                    } else {
                        plainAdmins++;
                        System.out.printf("%-12s\t%-8s\t\t%s%n", 
                            adminId, "明文", password);
                    }
                }
                
                System.out.println("------------------------------------------------------------");
                System.out.println("管理员密码统计:");
                System.out.println("  总数: " + totalAdmins);
                System.out.println("  MD5格式: " + md5Admins);
                System.out.println("  明文格式: " + plainAdmins);
                System.out.println("  加密率: " + (totalAdmins > 0 ? String.format("%.1f%%", (double)md5Admins/totalAdmins*100) : "0%"));
            }
            
        } catch (SQLException e) {
            System.err.println("检查密码格式失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建测试数据
     */
    public static void createTestData() {
        System.out.println("=== 创建测试数据 ===");
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 检查是否有学生数据
            String checkStudentSql = "SELECT COUNT(*) FROM student_info";
            try (PreparedStatement stmt = conn.prepareStatement(checkStudentSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next() && rs.getInt(1) == 0) {
                    System.out.println("数据库中没有学生数据，创建测试学生...");
                    createTestStudents(conn);
                } else {
                    System.out.println("数据库中已有学生数据，跳过创建");
                }
            }
            
            // 检查是否有管理员数据
            String checkAdminSql = "SELECT COUNT(*) FROM admin_info";
            try (PreparedStatement stmt = conn.prepareStatement(checkAdminSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next() && rs.getInt(1) == 0) {
                    System.out.println("数据库中没有管理员数据，创建测试管理员...");
                    createTestAdmins(conn);
                } else {
                    System.out.println("数据库中已有管理员数据，跳过创建");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("创建测试数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建测试学生
     */
    private static void createTestStudents(Connection conn) throws SQLException {
        String sql = "INSERT INTO student_info (student_id, student_name, student_password, major, grade, student_class) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            // 创建几个测试学生
            String[][] students = {
                {"2021001", "张三", "123456", "计算机科学与技术", "2021", "计科1班"},
                {"2021002", "李四", "password123", "软件工程", "2021", "软工1班"},
                {"2022001", "王五", "abc123", "网络工程", "2022", "网工1班"}
            };
            
            for (String[] student : students) {
                stmt.setString(1, student[0]);
                stmt.setString(2, student[1]);
                stmt.setString(3, student[2]); // 明文密码
                stmt.setString(4, student[3]);
                stmt.setString(5, student[4]);
                stmt.setString(6, student[5]);
                stmt.executeUpdate();
                System.out.println("创建测试学生: " + student[0] + " - " + student[1] + " (密码: " + student[2] + ")");
            }
        }
    }
    
    /**
     * 创建测试管理员
     */
    private static void createTestAdmins(Connection conn) throws SQLException {
        String sql = "INSERT INTO admin_info (admin_id, admin_name, admin_password) VALUES (?, ?, ?)";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            // 创建几个测试管理员
            String[][] admins = {
                {"admin001", "王老师", "admin123"},
                {"admin002", "李老师", "password456"}
            };
            
            for (String[] admin : admins) {
                stmt.setString(1, admin[0]);
                stmt.setString(2, admin[1]);
                stmt.setString(3, admin[2]); // 明文密码
                stmt.executeUpdate();
                System.out.println("创建测试管理员: " + admin[0] + " - " + admin[1] + " (密码: " + admin[2] + ")");
            }
        }
    }
    
    /**
     * 主方法
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== MD5密码迁移工具 ===");
        System.out.println("1. 检查密码格式统计");
        System.out.println("2. 创建测试数据");
        System.out.println("3. 升级学生密码");
        System.out.println("4. 升级管理员密码");
        System.out.println("5. 升级所有密码");
        System.out.println("6. 退出");
        System.out.println();
        
        while (true) {
            System.out.print("请选择操作 (1-6): ");
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    checkPasswordFormats();
                    break;
                    
                case "2":
                    createTestData();
                    break;
                    
                case "3":
                    System.out.println("确认升级所有学生密码？(y/N): ");
                    String confirm1 = scanner.nextLine().trim();
                    if ("y".equalsIgnoreCase(confirm1) || "yes".equalsIgnoreCase(confirm1)) {
                        upgradeStudentPasswords();
                    } else {
                        System.out.println("操作已取消");
                    }
                    break;
                    
                case "4":
                    System.out.println("确认升级所有管理员密码？(y/N): ");
                    String confirm2 = scanner.nextLine().trim();
                    if ("y".equalsIgnoreCase(confirm2) || "yes".equalsIgnoreCase(confirm2)) {
                        upgradeAdminPasswords();
                    } else {
                        System.out.println("操作已取消");
                    }
                    break;
                    
                case "5":
                    System.out.println("确认升级所有密码？(y/N): ");
                    String confirm3 = scanner.nextLine().trim();
                    if ("y".equalsIgnoreCase(confirm3) || "yes".equalsIgnoreCase(confirm3)) {
                        upgradeAllPasswords();
                    } else {
                        System.out.println("操作已取消");
                    }
                    break;
                    
                case "6":
                    System.out.println("退出程序");
                    scanner.close();
                    return;
                    
                default:
                    System.out.println("无效选择，请重新输入");
            }
            
            System.out.println();
        }
    }
}
