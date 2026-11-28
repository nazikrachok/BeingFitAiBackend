package org.example.beingfiraibackend.identity.security;

import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Jwts;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtCore {
    @Value(value = "${security.app.secret}")
    private String secret;
    @Value(value = "${security.app.lifetime}")
    private int lifetime;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateToken(Authentication authentication) {
        Date now = new Date();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return Jwts.builder().subject(userDetails.getEmail()).issuedAt(now)
                .expiration(new Date(now.getTime()+lifetime))
                .signWith(getSigningKey(),Jwts.SIG.HS256)
                .compact();
    }

    public String getEmailFromJwt(String jwt) {
        return Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(jwt).getPayload().getSubject();
    }
}
