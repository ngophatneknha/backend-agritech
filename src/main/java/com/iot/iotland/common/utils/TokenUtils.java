package com.iot.iotland.common.utils;

public class TokenUtils {
    /**
     * Extract token từ Authorization header
     */
    public static String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}
