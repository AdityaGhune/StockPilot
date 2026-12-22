package com.stockpilot.backend.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JWTService {

    private final SecretKey signingKey;
    private final long jwtexpiration;

    public JWTService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration}") long jwtExpiration) {
        this.signingKey= Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.jwtexpiration = jwtExpiration;
    }

    private Claims extractAllClaims(String token){
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String generateToken(String email,String role){
        Date now = new Date();
        Date expiration = new Date(
                now.getTime()+jwtexpiration
        );

        return Jwts.builder()
                .subject(email)
                .claim("Role",role)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(signingKey)
                .compact();
    }

    public String extractEmail(String token){
        return extractAllClaims(token).getSubject();
    }

    private Boolean isTokenExpired(String token){
        return extractAllClaims(token)
                .getExpiration()
                .before(new Date());
    }

    public Boolean isTokenValid(String token , String email){
        String tokenEmail = extractEmail(token);

        return tokenEmail.equalsIgnoreCase(email)
                && !isTokenExpired(token);
    }
}
