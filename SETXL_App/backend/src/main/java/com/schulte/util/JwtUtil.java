package com.schulte.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT工具类
 * 用于生成和验证JSON Web Token
 */
public class JwtUtil {
    
    // JWT密钥（应从配置文件中读取）
    private static final String SECRET = "schulte-table-secret-key-2024";
    
    // 过期时间（毫秒），7天
    private static final long EXPIRATION = 604800000L;
    
    /**
     * 生成JWT Token
     * 
     * @param userId 用户ID
     * @return JWT Token字符串
     */
    public static String generateToken(Long userId) {
        // 生成密钥
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());
        
        // 创建JWT
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRATION);
        
        return Jwts.builder()
                // 设置主题（用户ID）
                .setSubject(String.valueOf(userId))
                // 设置签发时间
                .setIssuedAt(now)
                // 设置过期时间
                .setExpiration(expiration)
                // 设置签名算法和密钥
                .signWith(key, SignatureAlgorithm.HS256)
                // 生成字符串
                .compact();
    }
    
    /**
     * 解析JWT Token
     * 
     * @param token JWT Token字符串
     * @return Claims（包含用户信息）
     */
    public static Claims parseToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());
            
            return Jwts.parser()
                    // 设置密钥
                    .verifyWith(key)
                    // 解析Token
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            // Token解析失败，返回null
            return null;
        }
    }
    
    /**
     * 从Token中获取用户ID
     * 
     * @param token JWT Token
     * @return 用户ID
     */
    public static Long getUserId(String token) {
        Claims claims = parseToken(token);
        if (claims != null) {
            String userId = claims.getSubject();
            return userId != null ? Long.parseLong(userId) : null;
        }
        return null;
    }
    
    /**
     * 验证Token是否有效
     * 
     * @param token JWT Token
     * @return 是否有效
     */
    public static boolean validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
