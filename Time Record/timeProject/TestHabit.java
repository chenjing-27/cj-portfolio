import java.io.*;
import java.net.*;

public class TestHabit {
    public static void main(String[] args) {
        try {
            // Create URL
            URL url = new URL("http://localhost:8080/api/habit");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            
            // Set request method and headers
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setDoOutput(true);
            
            // Create JSON data with Chinese category "学习"
            String json = "{\"id\":2,\"userId\":\"java_test\",\"habitName\":\"Updated Habit\",\"icon\":\"test_icon\",\"category\":\"学习\",\"targetDays\":30}";
            System.out.println("Sending JSON: " + json);
            
            // Write request body with UTF-8 encoding
            OutputStream os = conn.getOutputStream();
            os.write(json.getBytes("UTF-8"));
            os.flush();
            os.close();
            
            // Check response code
            int responseCode = conn.getResponseCode();
            System.out.println("Response Code: " + responseCode);
            
            // Read response
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            String inputLine;
            StringBuffer response = new StringBuffer();
            
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            
            // Print response
            System.out.println("Response: " + response.toString());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}