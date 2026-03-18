package util;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 预约状态自动更新工具类
 * 负责将过期的预约状态自动变更为"已使用"
 */
public class ReservationStatusUpdater {
    private static Timer timer;
    private static final long UPDATE_INTERVAL = 60000; // 每分钟检查一次（60秒）
    
    /**
     * 启动自动更新服务
     */
    public static void startAutoUpdate() {
        if (timer != null) {
            timer.cancel();
        }
        
        timer = new Timer("ReservationStatusUpdater", true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    updateExpiredReservations();
                } catch (Exception e) {
                    System.err.println("自动更新预约状态时发生错误: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }, 0, UPDATE_INTERVAL);
        
        System.out.println("预约状态自动更新服务已启动，检查间隔: " + (UPDATE_INTERVAL / 1000) + "秒");
    }
    
    /**
     * 停止自动更新服务
     */
    public static void stopAutoUpdate() {
        if (timer != null) {
            timer.cancel();
            timer = null;
            System.out.println("预约状态自动更新服务已停止");
        }
    }
    
    /**
     * 手动更新过期的预约状态
     * @return 更新的记录数
     */
    public static int updateExpiredReservations() {
        int updatedCount = 0;
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // 获取当前日期和时间
            LocalDate currentDate = LocalDate.now();
            LocalTime currentTime = LocalTime.now();
            
            System.out.println("检查过期预约 - 当前时间: " + currentDate + " " + currentTime);
            
            // 首先查询所有状态为1的预约记录
            String allStatus1Sql = "SELECT r.student_id, c.classroom_name, r.date, " +
                                 "CONCAT(t.start_time, '-', t.end_time) as time_slot, r.status " +
                                 "FROM reservation_info r " +
                                 "JOIN classroom_info c ON r.classroom_id = c.classroom_id " +
                                 "JOIN time_slot t ON r.slot_id = t.slot_id " +
                                 "WHERE r.status = 1";
            
            try (PreparedStatement pstmt = conn.prepareStatement(allStatus1Sql)) {
                ResultSet rs = pstmt.executeQuery();
                System.out.println("所有状态为'已通过'的预约记录:");
                int status1Count = 0;
                while (rs.next()) {
                    status1Count++;
                    System.out.println("  " + rs.getString("student_id") + " - " + 
                                     rs.getString("classroom_name") + " - " + 
                                     rs.getString("date") + " - " + 
                                     rs.getString("time_slot"));
                }
                System.out.println("共找到 " + status1Count + " 条状态为'已通过'的预约记录");
            }
            
            // 查询所有状态为1（已通过）且已过期的预约，将其更新为3（已使用）
            String selectSql = "SELECT r.student_id, r.classroom_id, r.date, r.slot_id, t.end_time " +
                             "FROM reservation_info r " +
                             "JOIN time_slot t ON r.slot_id = t.slot_id " +
                             "WHERE r.status = 1 " + // 状态为已通过
                             "AND (r.date < ? OR (r.date = ? AND t.end_time <= ?))"; // 日期已过或时间已过
            
            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setDate(1, Date.valueOf(currentDate));
                selectStmt.setDate(2, Date.valueOf(currentDate));
                selectStmt.setTime(3, Time.valueOf(currentTime));
                
                ResultSet rs = selectStmt.executeQuery();
                
                System.out.println("过期的预约记录:");
                int expiredCount = 0;
                while (rs.next()) {
                    expiredCount++;
                    System.out.println("  " + rs.getString("student_id") + " - " + 
                                     rs.getString("classroom_id") + " - " + 
                                     rs.getString("date") + " - " + 
                                     rs.getString("end_time"));
                }
                System.out.println("共找到 " + expiredCount + " 条过期预约记录");
                
                if (expiredCount > 0) {
                    // 执行更新
                    String updateSql = "UPDATE reservation_info r " +
                                     "JOIN time_slot t ON r.slot_id = t.slot_id " +
                                     "SET r.status = 3 " +
                                     "WHERE r.status = 1 " +
                                     "AND (r.date < ? OR (r.date = ? AND t.end_time <= ?))";
                    
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setDate(1, Date.valueOf(currentDate));
                        updateStmt.setDate(2, Date.valueOf(currentDate));
                        updateStmt.setTime(3, Time.valueOf(currentTime));
                        
                        updatedCount = updateStmt.executeUpdate();
                        
                        if (updatedCount > 0) {
                            System.out.println("自动更新了 " + updatedCount + " 条过期预约记录，状态变更为'已使用'");
                        } else {
                            System.out.println("没有记录被更新");
                        }
                    }
                } else {
                    System.out.println("没有找到过期的预约记录");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("更新过期预约状态时发生数据库错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        return updatedCount;
    }
    
    /**
     * 获取当前待处理的过期预约数量
     * @return 过期预约数量
     */
    public static int getExpiredReservationCount() {
        int count = 0;
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            LocalDate currentDate = LocalDate.now();
            LocalTime currentTime = LocalTime.now();
            
            String sql = "SELECT COUNT(*) as count " +
                        "FROM reservation_info r " +
                        "JOIN time_slot t ON r.slot_id = t.slot_id " +
                        "WHERE r.status = 1 " + // 状态为已通过
                        "AND (r.date < ? OR (r.date = ? AND t.end_time <= ?))";
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDate(1, Date.valueOf(currentDate));
                pstmt.setDate(2, Date.valueOf(currentDate));
                pstmt.setTime(3, Time.valueOf(currentTime));
                
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    count = rs.getInt("count");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("查询过期预约数量时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        return count;
    }
    
    /**
     * 测试方法 - 手动执行一次更新
     */
    public static void main(String[] args) {
        System.out.println("开始手动更新过期预约状态...");
        int updatedCount = updateExpiredReservations();
        System.out.println("更新完成，共更新了 " + updatedCount + " 条记录");
        
        int expiredCount = getExpiredReservationCount();
        System.out.println("当前还有 " + expiredCount + " 条过期预约待处理");
    }
}
