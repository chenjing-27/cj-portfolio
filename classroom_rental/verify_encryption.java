import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 验证密码加密结果
 * 检查数据库中的密码是否已正确加密
 */
public class verify_encryption {
    
    // 数据库连接信息
    private static final String DB_URL = "jdbc:mysql://localhost:3306/classroom_rental?useSSL=false&serverTimezone=UTC&characterEncoding=utf8";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "123456";
    
    /**
     * MD5加密方法
     */
    public static String md5Encrypt(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(password.getBytes());
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : digest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            System.err.println("MD5加密失败: " + e.getMessage());
            return password;
        }
    }
    
    /**
     * 检查是否为MD5格式
     */
    public static boolean isMD5Format(String password) {
        return password != null && password.matches("^[a-fA-F0-9]{32}$");
    }
    
    /**
     * 验证密码是否正确
     */
    public static boolean verifyPassword(String plainPassword, String storedPassword) {
        if (plainPassword == null || storedPassword == null) {
            return false;
        }
        
        if (isMD5Format(storedPassword)) {
            // MD5格式验证
            String encryptedInput = md5Encrypt(plainPassword);
            return encryptedInput.equals(storedPassword);
        } else {
            // 明文密码验证
            return plainPassword.equals(storedPassword);
        }
    }
    
    /**
     * 验证学生密码
     */
    public static void verifyStudentPasswords() {
        System.out.println("=== 验证学生密码 ===");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "SELECT student_id, student_name, student_password FROM student_info WHERE student_password IS NOT NULL";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                System.out.println("学号\t\t姓名\t\t密码格式\t\t验证测试");
                System.out.println("------------------------------------------------------------");
                
                while (rs.next()) {
                    String studentId = rs.getString("student_id");
                    String studentName = rs.getString("student_name");
                    String storedPassword = rs.getString("student_password");
                    
                    String format = isMD5Format(storedPassword) ? "MD5" : "明文";
                    String passwordExample = isMD5Format(storedPassword) ? 
                        storedPassword.substring(0, 16) + "..." : storedPassword;
                    
                    // 测试验证（使用常见密码）
                    String[] testPasswords = {"123456", "password123", "abc123", "admin123"};
                    String verificationResult = "未测试";
                    
                    for (String testPassword : testPasswords) {
                        if (verifyPassword(testPassword, storedPassword)) {
                            verificationResult = "匹配: " + testPassword;
                            break;
                        }
                    }
                    
                    System.out.printf("%-12s\t%-8s\t%-8s\t\t%s%n", 
                        studentId, studentName, format, verificationResult);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("验证学生密码失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 验证管理员密码
     */
    public static void verifyAdminPasswords() {
        System.out.println("\n=== 验证管理员密码 ===");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "SELECT admin_id, admin_name, admin_password FROM admin_info WHERE admin_password IS NOT NULL";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                System.out.println("工号\t\t姓名\t\t密码格式\t\t验证测试");
                System.out.println("------------------------------------------------------------");
                
                while (rs.next()) {
                    String adminId = rs.getString("admin_id");
                    String adminName = rs.getString("admin_name");
                    String storedPassword = rs.getString("admin_password");
                    
                    String format = isMD5Format(storedPassword) ? "MD5" : "明文";
                    String passwordExample = isMD5Format(storedPassword) ? 
                        storedPassword.substring(0, 16) + "..." : storedPassword;
                    
                    // 测试验证（使用常见密码）
                    String[] testPasswords = {"admin123", "password456", "123456", "admin"};
                    String verificationResult = "未测试";
                    
                    for (String testPassword : testPasswords) {
                        if (verifyPassword(testPassword, storedPassword)) {
                            verificationResult = "匹配: " + testPassword;
                            break;
                        }
                    }
                    
                    System.out.printf("%-12s\t%-8s\t%-8s\t\t%s%n", 
                        adminId, adminName, format, verificationResult);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("验证管理员密码失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 统计密码格式
     */
    public static void statisticsPasswordFormats() {
        System.out.println("\n=== 密码格式统计 ===");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // 学生密码统计
            String studentSql = "SELECT student_password FROM student_info WHERE student_password IS NOT NULL";
            try (PreparedStatement stmt = conn.prepareStatement(studentSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                int totalStudents = 0;
                int md5Students = 0;
                int plainStudents = 0;
                
                while (rs.next()) {
                    totalStudents++;
                    String password = rs.getString("student_password");
                    if (isMD5Format(password)) {
                        md5Students++;
                    } else {
                        plainStudents++;
                    }
                }
                
                System.out.println("学生密码统计:");
                System.out.println("  总数: " + totalStudents);
                System.out.println("  MD5格式: " + md5Students);
                System.out.println("  明文格式: " + plainStudents);
                System.out.println("  加密率: " + (totalStudents > 0 ? String.format("%.1f%%", (double)md5Students/totalStudents*100) : "0%"));
            }
            
            // 管理员密码统计
            String adminSql = "SELECT admin_password FROM admin_info WHERE admin_password IS NOT NULL";
            try (PreparedStatement stmt = conn.prepareStatement(adminSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                int totalAdmins = 0;
                int md5Admins = 0;
                int plainAdmins = 0;
                
                while (rs.next()) {
                    totalAdmins++;
                    String password = rs.getString("admin_password");
                    if (isMD5Format(password)) {
                        md5Admins++;
                    } else {
                        plainAdmins++;
                    }
                }
                
                System.out.println("\n管理员密码统计:");
                System.out.println("  总数: " + totalAdmins);
                System.out.println("  MD5格式: " + md5Admins);
                System.out.println("  明文格式: " + plainAdmins);
                System.out.println("  加密率: " + (totalAdmins > 0 ? String.format("%.1f%%", (double)md5Admins/totalAdmins*100) : "0%"));
            }
            
        } catch (SQLException e) {
            System.err.println("统计密码格式失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 主方法
     */
    public static void main(String[] args) {
        System.out.println("=== 密码加密验证工具 ===");
        System.out.println("检查数据库中的密码加密状态");
        System.out.println();
        
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 验证学生密码
            verifyStudentPasswords();
            
            // 验证管理员密码
            verifyAdminPasswords();
            
            // 统计密码格式
            statisticsPasswordFormats();
            
            System.out.println("\n=== 验证完成 ===");
            System.out.println("如果看到MD5格式的密码，说明加密成功");
            System.out.println("如果看到'匹配'的验证结果，说明密码验证正常");
            
        } catch (Exception e) {
            System.err.println("程序执行失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
