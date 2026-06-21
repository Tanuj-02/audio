package com.methi.audio.security.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Claims;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class jwtService {
    @Value("${jwt.key}")
    private String secret;

    public String generateToken(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 *7))
                .claim("role",role)
                .signWith(getsignedKey())
                .compact();
    }

    private SecretKey getsignedKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Claims verifyTokenandExtractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getsignedKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token){
        return verifyTokenandExtractClaims(token).getSubject();
    }

    public Date extractExpiration(String token){
        return verifyTokenandExtractClaims(token).getExpiration();
    }

    public boolean isExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
}
