package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5密码加密工具类
 * 提供MD5密码加密和验证功能
 */
public class MD5Util {
    
    /**
     * 对密码进行MD5加密
     * @param plainPassword 原始密码
     * @return MD5加密后的密码
     */
    public static String encryptPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(plainPassword.getBytes());
            
            // 将字节数组转换为十六进制字符串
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
            throw new RuntimeException("MD5加密失败", e);
        }
    }
    
    /**
     * 验证密码是否正确
     * @param plainPassword 原始密码
     * @param encryptedPassword MD5加密后的密码
     * @return 密码是否正确
     */
    public static boolean verifyPassword(String plainPassword, String encryptedPassword) {
        if (plainPassword == null || encryptedPassword == null) {
            return false;
        }
        
        try {
            String encryptedInput = encryptPassword(plainPassword);
            boolean isValid = encryptedInput.equals(encryptedPassword);
            
            if (isValid) {
                System.out.println("MD5密码验证成功");
            } else {
                System.out.println("MD5密码验证失败");
            }
            
            return isValid;
            
        } catch (Exception e) {
            System.err.println("密码验证失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 检查密码是否为MD5格式
     * @param password 密码字符串
     * @return 是否为MD5格式
     */
    public static boolean isMD5Format(String password) {
        if (password == null) {
            return false;
        }
        // MD5哈希值通常是32位十六进制字符串
        return password.matches("^[a-fA-F0-9]{32}$");
    }
    
    /**
     * 向后兼容的密码验证
     * 支持明文密码和MD5加密密码
     * @param plainPassword 原始密码
     * @param storedPassword 存储的密码（可能是明文或MD5格式）
     * @return 密码是否正确
     */
    public static boolean verifyPasswordCompatible(String plainPassword, String storedPassword) {
        if (plainPassword == null || storedPassword == null) {
            return false;
        }
        
        try {
            // 检查是否为MD5格式
            if (isMD5Format(storedPassword)) {
                // MD5格式验证
                return verifyPassword(plainPassword, storedPassword);
            } else {
                // 明文密码验证（向后兼容）
                boolean isValid = plainPassword.equals(storedPassword);
                if (isValid) {
                    System.out.println("使用明文密码验证成功，建议升级为MD5加密");
                }
                return isValid;
            }
            
        } catch (Exception e) {
            System.err.println("密码验证失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 升级明文密码为MD5格式
     * @param plainPassword 明文密码
     * @return MD5格式的密码
     */
    public static String upgradePassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        
        return encryptPassword(plainPassword);
    }
    
    /**
     * 生成随机密码
     * @param length 密码长度
     * @return 随机密码
     */
    public static String generateRandomPassword(int length) {
        if (length < 6) {
            length = 6;
        }
        
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            password.append(chars.charAt(index));
        }
        
        return password.toString();
    }
    
    /**
     * 测试MD5加密功能
     */
    public static void testMD5Encryption() {
        System.out.println("=== MD5加密测试 ===");
        
        String[] testPasswords = {"123456", "admin123", "password", "test"};
        
        for (String password : testPasswords) {
            String encrypted = encryptPassword(password);
            boolean isValid = verifyPassword(password, encrypted);
            
            System.out.println("原始密码: " + password);
            System.out.println("MD5加密: " + encrypted);
            System.out.println("验证结果: " + (isValid ? "成功" : "失败"));
            System.out.println("格式检查: " + (isMD5Format(encrypted) ? "MD5格式" : "非MD5格式"));
            System.out.println("---");
        }
    }
    
    /**
     * 主方法 - 用于测试
     */
    public static void main(String[] args) {
        System.out.println("MD5密码加密工具");
        System.out.println("================");
        
        // 运行测试
        testMD5Encryption();
        
        // 测试向后兼容性
        System.out.println("\n=== 向后兼容性测试 ===");
        String plainPassword = "123456";
        String md5Password = encryptPassword(plainPassword);
        
        System.out.println("明文密码验证: " + verifyPasswordCompatible(plainPassword, plainPassword));
        System.out.println("MD5密码验证: " + verifyPasswordCompatible(plainPassword, md5Password));
    }
}
