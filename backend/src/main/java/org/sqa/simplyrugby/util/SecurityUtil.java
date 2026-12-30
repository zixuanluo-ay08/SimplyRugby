package org.sqa.simplyrugby.util;

import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Security Utility Class
 */
public class SecurityUtil {
    
    /**
     * Generate random salt value
     */
    public static String generateSalt() {
        return UUID.randomUUID().toString().replaceAll("-", "").substring(0, 20);
    }
    
    /**
     * Encrypt password
     * @param password Original password
     * @param salt Salt value
     * @return Encrypted password
     */
    public static String encryptPassword(String password, String salt) {
        // Concatenate password and salt, then encrypt with MD5
        String str = password + salt;
        return DigestUtils.md5DigestAsHex(str.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * Verify password
     * @param password Original password
     * @param salt Salt value
     * @param encryptedPassword Encrypted password
     * @return Whether they match
     */
    public static boolean verifyPassword(String password, String salt, String encryptedPassword) {
        return encryptPassword(password, salt).equals(encryptedPassword);
    }
} 