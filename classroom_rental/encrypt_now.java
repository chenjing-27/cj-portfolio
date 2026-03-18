import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 立即加密数据库密码
 */
public class encrypt_now {
    
    // 使用项目中的数据库连接配置
    private static final String URL = "jdbc:mysql://localhost:3306/classroom_rental?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456";
    
    /**
     * MD5加密
     */
    public static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());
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
            e.printStackTrace();
            return input;
        }
    }
    
    /**
     * 检查是否为MD5格式
     */
    public static boolean isMD5(String password) {
        return password != null && password.matches("^[a-fA-F0-9]{32}$");
    }
    
    /**
     * 加密学生密码
     */
    public static void encryptStudents() {
        System.out.println("=== 加密学生密码 ===");
        
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            // 查询所有学生
            String selectSql = "SELECT student_id, student_name, student_password FROM student_info";
            String updateSql = "UPDATE student_info SET student_password = ? WHERE student_id = ?";
            
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                
                ResultSet rs = selectStmt.executeQuery();
                int count = 0;
                
                while (rs.next()) {
                    String studentId = rs.getString("student_id");
                    String studentName = rs.getString("student_name");
                    String password = rs.getString("student_password");
                    
                    if (password != null && !isMD5(password)) {
                        String md5Password = md5(password);
                        updateStmt.setString(1, md5Password);
                        updateStmt.setString(2, studentId);
                        updateStmt.executeUpdate();
                        
                        System.out.println("加密学生: " + studentId + " - " + studentName);
                        System.out.println("  原密码: " + password);
                        System.out.println("  MD5密码: " + md5Password);
                        count++;
                    } else {
                        System.out.println("跳过学生: " + studentId + " - " + studentName + " (已是MD5格式)");
                    }
                }
                
                System.out.println("学生密码加密完成，共加密 " + count + " 个账户");
            }
            
        } catch (SQLException e) {
            System.err.println("加密学生密码失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 加密管理员密码
     */
    public static void encryptAdmins() {
        System.out.println("\n=== 加密管理员密码 ===");
        
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            // 查询所有管理员
            String selectSql = "SELECT admin_id, admin_name, admin_password FROM admin_info";
            String updateSql = "UPDATE admin_info SET admin_password = ? WHERE admin_id = ?";
            
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                
                ResultSet rs = selectStmt.executeQuery();
                int count = 0;
                
                while (rs.next()) {
                    String adminId = rs.getString("admin_id");
                    String adminName = rs.getString("admin_name");
                    String password = rs.getString("admin_password");
                    
                    if (password != null && !isMD5(password)) {
                        String md5Password = md5(password);
                        updateStmt.setString(1, md5Password);
                        updateStmt.setString(2, adminId);
                        updateStmt.executeUpdate();
                        
                        System.out.println("加密管理员: " + adminId + " - " + adminName);
                        System.out.println("  原密码: " + password);
                        System.out.println("  MD5密码: " + md5Password);
                        count++;
                    } else {
                        System.out.println("跳过管理员: " + adminId + " - " + adminName + " (已是MD5格式)");
                    }
                }
                
                System.out.println("管理员密码加密完成，共加密 " + count + " 个账户");
            }
            
        } catch (SQLException e) {
            System.err.println("加密管理员密码失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 检查加密结果
     */
    public static void checkResult() {
        System.out.println("\n=== 检查加密结果 ===");
        
        try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            // 检查学生密码
            String studentSql = "SELECT student_id, student_password FROM student_info";
            try (PreparedStatement stmt = conn.prepareStatement(studentSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                System.out.println("学生密码状态:");
                while (rs.next()) {
                    String studentId = rs.getString("student_id");
                    String password = rs.getString("student_password");
                    String status = isMD5(password) ? "MD5加密" : "明文";
                    System.out.println("  " + studentId + ": " + status + " (" + 
                        (isMD5(password) ? password.substring(0, 16) + "..." : password) + ")");
                }
            }
            
            // 检查管理员密码
            String adminSql = "SELECT admin_id, admin_password FROM admin_info";
            try (PreparedStatement stmt = conn.prepareStatement(adminSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                System.out.println("\n管理员密码状态:");
                while (rs.next()) {
                    String adminId = rs.getString("admin_id");
                    String password = rs.getString("admin_password");
                    String status = isMD5(password) ? "MD5加密" : "明文";
                    System.out.println("  " + adminId + ": " + status + " (" + 
                        (isMD5(password) ? password.substring(0, 16) + "..." : password) + ")");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("检查结果失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 主方法
     */
    public static void main(String[] args) {
        System.out.println("=== 立即加密数据库密码 ===");
        System.out.println("将明文密码加密为MD5格式");
        System.out.println();
        
        try {
            // 加载MySQL驱动
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 加密学生密码
            encryptStudents();
            
            // 加密管理员密码
            encryptAdmins();
            
            // 检查结果
            checkResult();
            
            System.out.println("\n=== 加密完成 ===");
            System.out.println("现在数据库中的密码已经加密为MD5格式");
            System.out.println("用户仍可使用原密码登录（系统会自动验证）");
            
        } catch (Exception e) {
            System.err.println("程序执行失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
