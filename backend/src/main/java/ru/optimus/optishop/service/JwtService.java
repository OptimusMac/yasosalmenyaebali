package ru.optimus.optishop.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.optimus.optishop.dto.TokenInfo;

import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secretKey}")
    private String SECRET_KEY;
    private final long EXPIRATION_TIME = 10000; // 1 секунда для теста

    public String generateToken(String username, String transactionId) {
        return Jwts.builder()
                .setSubject(username)
                .claim("transactionId", transactionId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    // Единый метод для проверки валидности токена
    public boolean validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token)
                    .getBody();

            // Дополнительно проверяем expiration
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            System.out.println("❌ JWT validation failed: " + e.getMessage());
            return false;
        }
    }

    // Удалите isTokenValid() чтобы не было дублирования
    public boolean isTokenValid(String token) {
        return validateToken(token); // делегируем основному методу
    }

    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    public Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }

    public TokenInfo getTokenInfo(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            TokenInfo info = new TokenInfo();
            info.setUsername(claims.getSubject());
            info.setTokenId(claims.get("tokenId", String.class));
            info.setIssuedAt(claims.getIssuedAt().toInstant());
            info.setExpiresAt(claims.getExpiration().toInstant());
            info.setValid(validateToken(token)); // используем единый метод
            return info;
        } catch (Exception e) {
            return null;
        }
    }

    public String getTransactionIdFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
        return claims.get("transactionId", String.class);
    }

    public Date getExpirationDateFromToken(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
        return claims.getExpiration();
    }

    public boolean isTokenExpired(String token) {
        return getExpirationDateFromToken(token).before(new Date());
    }
}