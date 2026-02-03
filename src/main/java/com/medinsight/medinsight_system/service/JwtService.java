package com.medinsight.medinsight_system.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration}")
    private Long jwtExpiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userDetails.getUsername());
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // CORRECTION ICI : 2 méthodes validateToken
    // 1. Méthode qui prend seulement le token (utilisée dans JwtAuthFilter)
    public Boolean validateToken(String token) {
        return !isTokenExpired(token);
    }

    // 2. Méthode qui prend token + userDetails (si besoin)
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    // Pour Streamlit - générer un token temporaire
    public String generateStreamlitToken(String email, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        claims.put("token_type", "streamlit");

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600000)) // 1 heure
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateStreamlitToken(String token) {
        try {
            Claims claims = extractAllClaims(token);

            // Vérifier que c'est un token Streamlit
            String tokenType = claims.get("token_type", String.class);
            if (!"streamlit".equals(tokenType)) {
                return false;
            }

            // Vérifier l'expiration
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    public UserInfo extractStreamlitUserInfo(String token) {
        Claims claims = extractAllClaims(token);
        return new UserInfo(
                claims.getSubject(),
                claims.get("role", String.class)
        );
    }

    public record UserInfo(String email, String role) {}

    // Getter pour jwtExpiration (si besoin dans AuthService)
    public Long getJwtExpiration() {
        return jwtExpiration;
    }
}