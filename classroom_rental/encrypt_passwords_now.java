import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 立即加密数据库密码工具
 * 将数据库中的明文密码加密为MD5格式
 */
public class encrypt_passwords_now {
    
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
     * 加密学生密码
     */
    public static void encryptStudentPasswords() {
        System.out.println("开始加密学生密码...");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // 查询所有学生密码
            String selectSql = "SELECT student_id, student_name, student_password FROM student_info WHERE student_password IS NOT NULL";
            String updateSql = "UPDATE student_info SET student_password = ? WHERE student_id = ?";
            
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                
                ResultSet rs = selectStmt.executeQuery();
                int totalCount = 0;
                int encryptedCount = 0;
                int skippedCount = 0;
                
                System.out.println("学生密码加密详情:");
                System.out.println("学号\t\t姓名\t\t原密码\t\tMD5密码");
                System.out.println("------------------------------------------------------------");
                
                while (rs.next()) {
                    String studentId = rs.getString("student_id");
                    String studentName = rs.getString("student_name");
                    String storedPassword = rs.getString("student_password");
                    totalCount++;
                    
                    // 检查是否已经是MD5格式
                    if (isMD5Format(storedPassword)) {
                        System.out.printf("%-12s\t%-8s\t%-12s\t%s%n", 
                            studentId, studentName, "已加密", storedPassword.substring(0, 16) + "...");
                        skippedCount++;
                        continue;
                    }
                    
                    // 加密密码
                    String md5Password = md5Encrypt(storedPassword);
                    
                    // 更新数据库
                    updateStmt.setString(1, md5Password);
                    updateStmt.setString(2, studentId);
                    updateStmt.executeUpdate();
                    
                    encryptedCount++;
                    System.out.printf("%-12s\t%-8s\t%-12s\t%s%n", 
                        studentId, studentName, storedPassword, md5Password.substring(0, 16) + "...");
                }
                
                System.out.println("------------------------------------------------------------");
                System.out.println("学生密码加密完成:");
                System.out.println("  总数量: " + totalCount);
                System.out.println("  已加密: " + encryptedCount);
                System.out.println("  已跳过: " + skippedCount);
                
            }
            
        } catch (SQLException e) {
            System.err.println("加密学生密码失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 加密管理员密码
     */
    public static void encryptAdminPasswords() {
        System.out.println("开始加密管理员密码...");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // 查询所有管理员密码
            String selectSql = "SELECT admin_id, admin_name, admin_password FROM admin_info WHERE admin_password IS NOT NULL";
            String updateSql = "UPDATE admin_info SET admin_password = ? WHERE admin_id = ?";
            
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                
                ResultSet rs = selectStmt.executeQuery();
                int totalCount = 0;
                int encryptedCount = 0;
                int skippedCount = 0;
                
                System.out.println("管理员密码加密详情:");
                System.out.println("工号\t\t姓名\t\t原密码\t\tMD5密码");
                System.out.println("------------------------------------------------------------");
                
                while (rs.next()) {
                    String adminId = rs.getString("admin_id");
                    String adminName = rs.getString("admin_name");
                    String storedPassword = rs.getString("admin_password");
                    totalCount++;
                    
                    // 检查是否已经是MD5格式
                    if (isMD5Format(storedPassword)) {
                        System.out.printf("%-12s\t%-8s\t%-12s\t%s%n", 
                            adminId, adminName, "已加密", storedPassword.substring(0, 16) + "...");
                        skippedCount++;
                        continue;
                    }
                    
                    // 加密密码
                    String md5Password = md5Encrypt(storedPassword);
                    
                    // 更新数据库
                    updateStmt.setString(1, md5Password);
                    updateStmt.setString(2, adminId);
                    updateStmt.executeUpdate();
                    
                    encryptedCount++;
                    System.out.printf("%-12s\t%-8s\t%-12s\t%s%n", 
                        adminId, adminName, storedPassword, md5Password.substring(0, 16) + "...");
                }
                
                System.out.println("------------------------------------------------------------");
                System.out.println("管理员密码加密完成:");
                System.out.println("  总数量: " + totalCount);
                System.out.println("  已加密: " + encryptedCount);
                System.out.println("  已跳过: " + skippedCount);
                
            }
            
        } catch (SQLException e) {
            System.err.println("加密管理员密码失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 检查当前密码状态
     */
    public static void checkPasswordStatus() {
        System.out.println("=== 检查当前密码状态 ===");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // 检查学生密码
            String studentSql = "SELECT student_id, student_password FROM student_info WHERE student_password IS NOT NULL";
            try (PreparedStatement stmt = conn.prepareStatement(studentSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                int totalStudents = 0;
                int md5Students = 0;
                int plainStudents = 0;
                
                System.out.println("学生密码状态:");
                while (rs.next()) {
                    totalStudents++;
                    String studentId = rs.getString("student_id");
                    String password = rs.getString("student_password");
                    
                    if (isMD5Format(password)) {
                        md5Students++;
                        System.out.println("  " + studentId + ": MD5格式 (" + password.substring(0, 16) + "...)");
                    } else {
                        plainStudents++;
                        System.out.println("  " + studentId + ": 明文格式 (" + password + ")");
                    }
                }
                
                System.out.println("学生密码统计: 总数=" + totalStudents + ", MD5=" + md5Students + ", 明文=" + plainStudents);
            }
            
            // 检查管理员密码
            String adminSql = "SELECT admin_id, admin_password FROM admin_info WHERE admin_password IS NOT NULL";
            try (PreparedStatement stmt = conn.prepareStatement(adminSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                int totalAdmins = 0;
                int md5Admins = 0;
                int plainAdmins = 0;
                
                System.out.println("\n管理员密码状态:");
                while (rs.next()) {
                    totalAdmins++;
                    String adminId = rs.getString("admin_id");
                    String password = rs.getString("admin_password");
                    
                    if (isMD5Format(password)) {
                        md5Admins++;
                        System.out.println("  " + adminId + ": MD5格式 (" + password.substring(0, 16) + "...)");
                    } else {
                        plainAdmins++;
                        System.out.println("  " + adminId + ": 明文格式 (" + password + ")");
                    }
                }
                
                System.out.println("管理员密码统计: 总数=" + totalAdmins + ", MD5=" + md5Admins + ", 明文=" + plainAdmins);
            }
            
        } catch (SQLException e) {
            System.err.println("检查密码状态失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 主方法
     */
    public static void main(String[] args) {
        System.out.println("=== 数据库密码加密工具 ===");
        System.out.println("此工具将把数据库中的明文密码加密为MD5格式");
        System.out.println();
        
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 检查当前状态
            checkPasswordStatus();
            
            System.out.println("\n开始加密密码...");
            System.out.println();
            
            // 加密学生密码
            encryptStudentPasswords();
            System.out.println();
            
            // 加密管理员密码
            encryptAdminPasswords();
            
            System.out.println("\n=== 加密完成 ===");
            System.out.println("现在数据库中的密码已经加密为MD5格式");
            System.out.println("用户仍可使用原密码登录（系统会自动验证）");
            
        } catch (Exception e) {
            System.err.println("程序执行失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
