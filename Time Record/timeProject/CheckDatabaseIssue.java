import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class CheckDatabaseIssue {
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            String url = "jdbc:mysql://localhost:3306/time?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai";
            String username = "root";
            String password = "123456";
            Connection conn = DriverManager.getConnection(url, username, password);
            
            System.out.println("=== Check goal table records ===");
            Statement stmt = conn.createStatement();
            
            // Check goalId=9 specifically
            System.out.println("\n--- Records for goalId=9 ---");
            ResultSet rs9 = stmt.executeQuery("SELECT * FROM goal WHERE id = 9");
            int count9 = 0;
            while (rs9.next()) {
                count9++;
                System.out.println("Record " + count9 + ":");
                System.out.println("  ID: " + rs9.getLong("id"));
                System.out.println("  User ID: " + rs9.getString("user_id"));
                System.out.println("  Goal Name: " + rs9.getString("goal_name"));
                System.out.println("  Target Hours: " + rs9.getDouble("target_hours"));
                System.out.println("  Total Days: " + rs9.getInt("total_days"));
                System.out.println("  Completed Days: " + rs9.getInt("completed_days"));
                System.out.println("  Total Hours: " + rs9.getDouble("total_hours"));
                System.out.println("  Progress: " + rs9.getDouble("progress"));
                System.out.println("  Is Active: " + rs9.getBoolean("is_active"));
                System.out.println("  Create Time: " + rs9.getTimestamp("create_time"));
                System.out.println("  Update Time: " + rs9.getTimestamp("update_time"));
                System.out.println();
            }
            System.out.println("Total records for goalId=9: " + count9);
            
            if (count9 > 1) {
                System.out.println("ERROR: Found duplicate records! This is the cause of NonUniqueResultException");
            }
            
            // View all goal records
            System.out.println("\n--- All goal records ---");
            ResultSet rsAll = stmt.executeQuery("SELECT id, user_id, goal_name, target_hours, total_days, completed_days, total_hours, progress, is_active, create_time FROM goal ORDER BY id");
            while (rsAll.next()) {
                System.out.printf("ID: %d, User: %s, Name: %s, Active: %b\n", 
                    rsAll.getLong("id"),
                    rsAll.getString("user_id"),
                    rsAll.getString("goal_name"),
                    rsAll.getBoolean("is_active"));
            }
            
            // Check for duplicate IDs
            System.out.println("\n--- Check duplicate IDs ---");
            ResultSet rsDup = stmt.executeQuery("SELECT id, COUNT(*) as count FROM goal GROUP BY id HAVING COUNT(*) > 1");
            boolean hasDuplicates = false;
            while (rsDup.next()) {
                hasDuplicates = true;
                System.out.println("Duplicate ID: " + rsDup.getLong("id") + ", Count: " + rsDup.getInt("count"));
            }
            if (!hasDuplicates) {
                System.out.println("No duplicate IDs found");
            }
            
            rs9.close();
            rsAll.close();
            rsDup.close();
            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}