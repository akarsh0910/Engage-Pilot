package com.engagepilot.auth;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.engagepilot.users.User;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    // Local development only; replace with a securely managed secret before deployment.
    private static final String LOCAL_DEVELOPMENT_SECRET =
            "3btWDlg35+9wRJ1I393XGa0gLICcaZh8mLWWiqgEn4U=";
    private static final long TOKEN_VALIDITY_MILLIS = 24 * 60 * 60 * 1000L;

    private final SecretKey signingKey = Keys.hmacShaKeyFor(
            Decoders.BASE64.decode(LOCAL_DEVELOPMENT_SECRET));

    public String generateToken(User user) {
        Date issuedAt = new Date();
        Date expiration = new Date(issuedAt.getTime() + TOKEN_VALIDITY_MILLIS);
        return Jwts.builder()
                .subject(user.getUsername())
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        var claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return userDetails.getUsername().equals(claims.getSubject())
                && claims.getExpiration().after(new Date());
    }
}
