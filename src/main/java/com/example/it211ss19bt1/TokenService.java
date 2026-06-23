package com.example.it211ss19bt1;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class TokenService {
    private final String SECRET_KEY = "superSecretKey";
    
    // Đã sửa đổi: Chuyển từ 30 giây sang 15 phút theo yêu cầu nghiệp vụ
    private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.MINUTES.toMillis(15); 

    public String generateAccessToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);
        
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Phương thức main để kiểm chứng thời gian hết hạn của Token
     */
    public static void main(String[] args) {
        TokenService tokenService = new TokenService();
        String username = "dev_user";
        
        String token = tokenService.generateAccessToken(username);
        System.out.println("Token generated successfully.");

        // Parse token để lấy thông tin Claims
        Claims claims = Jwts.parser()
                .setSigningKey(tokenService.SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();

        long durationMillis = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        long durationMinutes = TimeUnit.MILLISECONDS.toMinutes(durationMillis);

        System.out.println("--- Kiểm tra thông số Token ---");
        System.out.println("Subject: " + claims.getSubject());
        System.out.println("Issued At: " + claims.getIssuedAt());
        System.out.println("Expiration: " + claims.getExpiration());
        System.out.println("Thời gian hiệu lực (ms): " + durationMillis);
        System.out.println("Thời gian hiệu lực (phút): " + durationMinutes);
        
        if (durationMinutes == 15) {
            System.out.println("Kết quả: CHÍNH XÁC (15 phút)");
        } else {
            System.out.println("Kết quả: SAI LỆCH");
        }
    }
}
