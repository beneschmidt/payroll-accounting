package com.schmidt.benedikt.payroll_accounting.security;

import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Helper for JTW related tasks like generating tokens, extracting values and token validation
 * configuration like secret and expiration time can be set in the properties
 */
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expirationMs;

    public JwtToken generateToken(Usr user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        SecretKey key = getSecretKey();

        String token = Jwts.builder()
                .subject(user.getUsrname())
                .claim("client", user.getClient().getName())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
        return new JwtToken(token,  expirationMs, "Bearer");
    }

    public String extractUsrname(String token) {
        return parse(token).getBody().getSubject();
    }

    public String extractClaim(String token, String claim) {
        return parse(token).getPayload().get(claim, String.class);
    }

    public boolean isTokenValid(String token, Usr usr) {
        String usrname = extractUsrname(token);
        return usrname.equals(usr.getUsrname()) && !isExpired(token);
    }

    private boolean isExpired(String token) {
        return parse(token).getBody().getExpiration().before(new Date());
    }

    private Jws<Claims> parse(String token) {
        SecretKey key = getSecretKey();
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
}
