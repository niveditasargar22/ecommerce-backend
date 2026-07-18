package com.nivedita.ecommerce.service;

import java.security.Key;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import com.nivedita.ecommerce.entity.User;
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;



private SecretKey getSigningKey() {

    return Keys.hmacShaKeyFor(secretKey.getBytes());

}
public String generateToken(User user) {

    return Jwts.builder()
            .subject(user.getEmail())
            .claim("role", user.getRole().name())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60))
            .signWith(getSigningKey())
            .compact();
}
private Claims extractAllClaims(String token) {

    JwtParser parser = Jwts.parser()
            .verifyWith(getSigningKey())
            .build();

    return parser
            .parseSignedClaims(token)
            .getPayload();
}
public String extractEmail(String token) {

    return extractAllClaims(token).getSubject();

}
public Date extractExpiration(String token) {

    return extractAllClaims(token).getExpiration();

}
public boolean isTokenExpired(String token) {

    return extractExpiration(token).before(new Date());

}
public boolean validateToken(String token, String email) {

    String extractedEmail = extractEmail(token);

    return extractedEmail.equals(email) && !isTokenExpired(token);

}
}