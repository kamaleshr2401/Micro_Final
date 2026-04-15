package com.urbanissue.tracker.security;
 
import io.jsonwebtoken.*;

import io.jsonwebtoken.io.Decoders;

import io.jsonwebtoken.security.Keys;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Component;

import java.security.Key;

import java.util.Date;
 
@Component

public class JwtTokenProvider {
 
    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);
 
    @Value("${app.jwt.secret}")

    private String jwtSecret;
 
    @Value("${app.jwt.expiration-ms}")

    private long jwtExpirationMs;
 
    public JwtTokenProvider() {}
 
    private Key key() {

        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));

    }
 
    public String generateToken(Authentication authentication) {

        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        return Jwts.builder()

            .setSubject(userPrincipal.getUsername())

            .claim("role", userPrincipal.getRole())

            .claim("userId", userPrincipal.getId())

            .claim("mustChangePassword", userPrincipal.isMustChangePassword())

            .setIssuedAt(new Date())

            .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))

            .signWith(key(), SignatureAlgorithm.HS256)

            .compact();

    }
 
    public String getUsernameFromToken(String token) {

        return Jwts.parserBuilder().setSigningKey(key()).build()

            .parseClaimsJws(token).getBody().getSubject();

    }
 
    public boolean validateToken(String token) {

        try {

            Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token);

            return true;

        } catch (JwtException | IllegalArgumentException e) {

            log.warn("Invalid JWT: {}", e.getMessage());

            return false;

        }

    }

}
 