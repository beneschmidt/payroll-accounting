package com.schmidt.benedikt.payroll_accounting.security;

import com.schmidt.benedikt.payroll_accounting.domain.usr.Usr;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.MacAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Helper for JWT related tasks like generating tokens, extracting values and token validation.
 * Required configuration can be set in the properties.
 */
@Service
public class JwtService {

    private static final MacAlgorithm HMAC_ALGORITHM = Jwts.SIG.HS256;

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expirationMs;

    /**
     * @param user the usr to generate token for
     * @return JwtToken token with additional information
     */
    public JwtToken generateToken(Usr user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        SecretKey key = getSecretKey();

        String token = Jwts.builder()
                .subject(user.getId() + "")
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key, HMAC_ALGORITHM)
                .compact();
        return new JwtToken(token, expirationMs, "Bearer");
    }

    public Long extractUsrId(String token) {
        try {
            return Long.parseLong(parse(token).getPayload().getSubject());
        } catch (NumberFormatException e) {
            // if the subject can't be parsed to a number, then we don't have usrId
            return null;
        }
    }


    public boolean isTokenValid(String token, Usr usr) {
        Long usrId = extractUsrId(token);
        return usrId.equals(usr.getId()) && !isExpired(token);
    }

    private boolean isExpired(String token) {
        return parse(token).getPayload().getExpiration().before(new Date());
    }

    /**
     * Parses and verifies the given JWT using the application's HMAC secret key.
     * <p>
     * Returns the signed JWT claims if the signature is valid; otherwise the
     * parser throws a corresponding JWT verification exception.
     *
     * @param token the signed JWT to parse
     * @return the verified JWT with its decoded claims
     */
    private Jws<Claims> parse(String token) {
        SecretKey key = getSecretKey();
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
    }


    /**
     * Creates a SecretKey suitable for HMAC-based JWT signing.
     * <p>
     * The secret is stored as a Base64-encoded string so it can represent strong
     * binary key material safely in configuration files. At runtime it is decoded
     * and converted into a {@link SecretKey} using
     * {@link Keys#hmacShaKeyFor(byte[])}, which verifies that the key is long
     * enough for secure HMAC algorithms (e.g. HS256, HS384, HS512).
     * <p>
     * The actual HMAC algorithm is not selected here.
     *
     * @return a SecretKey for HMAC JWT signing
     */
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
}
