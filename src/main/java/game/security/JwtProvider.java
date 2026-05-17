package game.security;

import game.domain.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.Duration;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Component
public class JwtProvider {
    private static final String SECRET = "my_JWT_key_for_tic-tac-toe_game_web_site";
    private final Long refreshTokenExpiration = Duration.ofDays(7).toMillis();
    private final Long accessTokenExpiration = Duration.ofMinutes(5).toMillis();
    private final Set<String> notValidRefreshTokens = new HashSet<>();

    public Key getKey() {
        byte[] keyBytes = SECRET.getBytes();
        // generates a secret key based on the HMAC algorithm
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(User user) {
        return Jwts.builder()
                .subject(user.getUuid().toString())
                .claim("roles", user.getRoles())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(getKey())
                .compact();
    }

    public String generateRefreshToken(User user) {
        return Jwts.builder()
                .subject(user.getUuid().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(getKey())
                .compact();
    }

    public boolean validateAccessToken(String accessToken) {
        try {
            Claims claims = Jwts.parser().verifyWith((SecretKey) getKey()).build().parseSignedClaims(accessToken).getPayload();
            if (claims.getExpiration().before(new Date(System.currentTimeMillis() + 5000)))
                return false; // can't authorize if it's less than 5 sec until expiration
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    public boolean validateRefreshToken(String refreshToken) {
        if (notValidRefreshTokens.contains(refreshToken)) return false;
        return validateAccessToken(refreshToken);
    }

    public Claims getClaims(String token) {
        try {
            return Jwts.parser().verifyWith((SecretKey) getKey()).build()
                    .parseSignedClaims(token).getPayload();
        } catch (Exception e) {
            return null;
        }
    }

    public void addNotValidRefreshToken(String refreshToken) {
        notValidRefreshTokens.add(refreshToken);
    }
}
