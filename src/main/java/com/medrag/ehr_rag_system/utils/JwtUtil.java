package com.medrag.ehr_rag_system.utils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;
@Component
public class JwtUtil {
    // Ideally this should be in application.properties, but for now we keep it here to keep it simple.
    // It must be long enough (32+ chars) for security.
    private static final String SECRET_KEY = "mySuperSecretKeyForMedicalAppMustBeLongEnough"; 
    
    private final Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    // 1. Generate Token for user
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username) //We tell it: "Put the username inside"
                .setIssuedAt(new Date(System.currentTimeMillis())) // When the token is issued start thr timer
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // Valid for 10 hours
                .signWith(key, SignatureAlgorithm.HS256) // Sign the token with our secret key
                .compact();// Build the token
    }

    // 2. Extract Username from Token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // 3. Validate if Token belongs to user and is not expired
    public boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }

    // Helper methods
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parserBuilder()
                                    .setSigningKey(key)
                                    .build()
                                    .parseClaimsJws(token)
                                    .getBody();
        return claimsResolver.apply(claims);
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }
}
