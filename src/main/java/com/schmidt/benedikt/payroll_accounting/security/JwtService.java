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
                .subject(user.getId()+"")
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
        return new JwtToken(token,  expirationMs, "Bearer");
    }

    public Long extractUsrId(String token) {
        try {
            return Long.parseLong(parse(token).getBody().getSubject());
        } catch(NumberFormatException e){
            // if there is no number in the subject, then we don't have usrId
            return null;
        }
    }

    public boolean isTokenValid(String token, Usr usr) {
        Long usrId = extractUsrId(token);
        return usrId.equals(usr.getId()) && !isExpired(token);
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
