//package com.userRegistration.utilities;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.io.Decoders;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.stereotype.Component;
//
//import javax.crypto.SecretKey;
//import java.time.Instant;
//import java.util.Date;
//
//@Component
//public class JwtUtil {
//
//    private final SecretKey key;
//    private final long expirationMs;
//
//    public JwtUtil(
//            @Value("${jwt.secret}") String secret,
//            @Value("${jwt.expiration-ms:3600000}") long expirationMs
//    ) {
//        this.expirationMs = expirationMs;
//
//        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
//    }
//
//    public String generateToken(UserDetails userDetails) {
//        Instant now = Instant.now();
//
//        return Jwts.builder()
//                .subject(userDetails.getUsername())
//                .issuedAt(Date.from(now))
//                .expiration(Date.from(now.plusMillis(expirationMs)))
//                .signWith(key)
//                .compact();
//    }
//
//
//    public boolean validateToken(String token, UserDetails userDetails) {
//        String username = extractUsername(token);
//        return username != null
//                && username.equals(userDetails.getUsername())
//                && !isExpired(token);
//    }
//
//    public String extractUsername(String token) {
//        return parseClaims(token).getSubject();
//    }
//
//    public Date extractExpiration(String token) {
//        return parseClaims(token).getExpiration();
//    }
//
//    private Claims parseClaims(String token) {
//        return Jwts.parser()
//                .verifyWith(key)
//                .build()
//                .parseSignedClaims(token)
//                .getPayload();
//    }
//
//    private boolean isExpired(String token) {
//        return extractExpiration(token).before(new Date());
//    }
//}

package com.userRegistration.utilities;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtUtil {

    private String secretKey = "";

    public JwtUtil() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
            SecretKey sk = keyGen.generateKey();
            secretKey = Base64.getEncoder().encodeToString(sk.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public String generateToken(String username) {

        Map<String, Object> claims = new HashMap<>();

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 60 * 60 * 1000)) // 1 hour
                .signWith(getKey())
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public boolean isTokenExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    // ✅ VALIDATE TOKEN
    public boolean validateToken(String token, String username) {
        return extractUsername(token).equals(username) && !isTokenExpired(token);
    }

    // 🔐 GET CLAIMS
    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    private Key getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}