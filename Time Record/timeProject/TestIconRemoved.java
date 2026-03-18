import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class TestIconRemoved {
    public static void main(String[] args) {
        try {
            // 创建习惯的测试
            System.out.println("=== 测试创建习惯 ===");
            String createUrl = "http://localhost:8080/api/habit";
            String createJson = "{\"userId\":\"fixed_user\",\"habitName\":\"测试习惯\",\"category\":\"学习\",\"isActive\":true}";
            
            String createResponse = sendPostRequest(createUrl, createJson);
            System.out.println("创建习惯响应:");
            System.out.println(createResponse);
            
            // 检查响应中是否包含icon字段
            if (!createResponse.contains("\"icon\":")) {
                System.out.println("✅ 验证成功：创建习惯的响应中不包含icon字段");
            } else {
                System.out.println("❌ 验证失败：创建习惯的响应中包含icon字段");
            }
            
            // 解析习惯ID（简单实现，仅用于演示）
            int idStart = createResponse.indexOf("\"id\":") + 5;
            int idEnd = createResponse.indexOf(",", idStart);
            String habitId = createResponse.substring(idStart, idEnd);
            System.out.println("创建的习惯ID: " + habitId);
            
            // 更新习惯的测试
            System.out.println("\n=== 测试更新习惯 ===");
            String updateUrl = "http://localhost:8080/api/habit";
            String updateJson = "{\"id\":" + habitId + ",\"userId\":\"fixed_user\",\"habitName\":\"更新后的测试习惯\",\"category\":\"健康\",\"isActive\":true}";
            
            String updateResponse = sendPutRequest(updateUrl, updateJson);
            System.out.println("更新习惯响应:");
            System.out.println(updateResponse);
            
            // 检查响应中是否包含icon字段
            if (!updateResponse.contains("\"icon\":")) {
                System.out.println("✅ 验证成功：更新习惯的响应中不包含icon字段");
            } else {
                System.out.println("❌ 验证失败：更新习惯的响应中包含icon字段");
            }
            
            // 获取习惯详情的测试
            System.out.println("\n=== 测试获取习惯详情 ===");
            String detailUrl = "http://localhost:8080/api/habit/" + habitId;
            
            String detailResponse = sendGetRequest(detailUrl);
            System.out.println("获取习惯详情响应:");
            System.out.println(detailResponse);
            
            // 检查响应中是否包含icon字段
            if (!detailResponse.contains("\"icon\":")) {
                System.out.println("✅ 验证成功：获取习惯详情的响应中不包含icon字段");
            } else {
                System.out.println("❌ 验证失败：获取习惯详情的响应中包含icon字段");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static String sendPostRequest(String urlStr, String json) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);
        
        try (DataOutputStream dos = new DataOutputStream(conn.getOutputStream())) {
            dos.write(json.getBytes("UTF-8"));
            dos.flush();
        }
        
        return getResponse(conn);
    }
    
    private static String sendPutRequest(String urlStr, String json) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("PUT");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);
        
        try (DataOutputStream dos = new DataOutputStream(conn.getOutputStream())) {
            dos.write(json.getBytes("UTF-8"));
            dos.flush();
        }
        
        return getResponse(conn);
    }
    
    private static String sendGetRequest(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        
        return getResponse(conn);
    }
    
    private static String getResponse(HttpURLConnection conn) throws Exception {
        int responseCode = conn.getResponseCode();
        System.out.println("响应码: " + responseCode);
        
        StringBuilder response = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
        }
        
        return response.toString();
    }
}