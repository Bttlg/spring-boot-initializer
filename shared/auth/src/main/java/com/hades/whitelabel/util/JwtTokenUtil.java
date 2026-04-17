package com.hades.whitelabel.util;

import com.hades.whitelabel.model.user.User;
import com.hades.whitelabel.repository.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenUtil {

    @Value("${jwt.token.secret}")
    private String secret;

    @Value("${jwt.token.expiration}")
    private Long expiration;

    @Value("${jwt.token.refresh-expiration}")
    private Long refreshExpiration;

    private final UserRepository userRepository;

    private SecretKey secretKey;
    private final EncryptionUtils encryptionUtils;

    @PostConstruct
    public void initSecretKey() {
        secretKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String getUsernameFromToken(String token) {
        String username = null;
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            username = claims.getSubject();
        }
        return username;
    }

    public String getCompanyIdFromToken(String token) {
        String companyId = null;
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            companyId = String.valueOf(claims.get("companyId"));
        }
        return companyId;
    }

    public boolean isRefreshToken(String token) {
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            final String refreshString = String.valueOf(claims.get("refresh"));

            if (refreshString == null) {
                return false;
            }

            return Boolean.parseBoolean(refreshString);
        }

        return false;
    }

    public Date getCreatedDateFromToken(String token) {
        Date created = null;
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            created = new Date((Long) claims.get("iat"));
        }
        return created;
    }

    public Date getExpirationDateFromToken(String token) {
        Date expirationDate = null;
        Claims claims = getClaimsFromToken(token);
        if (claims != null) {
            expirationDate = claims.getExpiration();
        }
        return expirationDate;
    }

    public Boolean validateToken(String token) {
        String username = getUsernameFromToken(token);
        User user = userRepository.findOneByEmail(username);

        return !ObjectUtils.isEmpty(user) && !isTokenExpired(token);
    }

    private Claims getClaimsFromToken(String token) {
        Claims claims = null;
        if (StringUtils.hasText(token)) {
            claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        }
        return claims;
    }

    private Date generateExpirationDate() {
        return new Date(System.currentTimeMillis() + expiration * 1000);
    }

    private Date generateRefreshExpirationDate() {
        return new Date(System.currentTimeMillis() + refreshExpiration * 1000);
    }

    private Boolean isTokenExpired(String token) {
        Date expirationDate = getExpirationDateFromToken(token);
        return expirationDate != null && expirationDate.before(new Date());
    }


    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", username);
        claims.put("aud", "WEB");
        claims.put("iss", "E-Geree");
        claims.put("iat", new Date());
        return generateToken(claims);
    }

    public String generateToken(String username, String deviceId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", username);
        claims.put("audience", deviceId);
        claims.put("created", new Date());
        return generateToken(claims);
    }

    public String generateTokenWithCompanyId(String username,
                                             String companyId) throws Exception {

        try {
            Map<String, Object> claims = new HashMap<>();

            claims.put("sub", username);
            claims.put("aud", "WEB");
            claims.put("iss", "E-Geree");
            claims.put("iat", new Date());
            claims.put("companyId", encryptionUtils.encrypt(companyId,
                    StaticKeys.encryptSecretKeyValue));

            return generateToken(claims);
        } catch (Exception e) {
            log.info("COMPANY TOKEN GENERATING ERROR: {}", e.getMessage());
            throw new Exception("Encrypt хийхэд алдаа гарлаа");
        }
    }

    public String generateRefreshToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", username);
        claims.put("aud", "WEB");
        claims.put("iss", "E-Geree");
        claims.put("iat", new Date());
        claims.put("refresh", true);
        return generateRefreshToken(claims);
    }

    public String generateRefreshTokenWithCompanyId(String username,
                                                    String companyId) throws Exception {

        try {
            Map<String, Object> claims = new HashMap<>();

            claims.put("sub", username);
            claims.put("aud", "WEB");
            claims.put("iss", "E-Geree");
            claims.put("iat", new Date());
            claims.put("refresh", true);
            claims.put("companyId", encryptionUtils.encrypt(companyId,
                    StaticKeys.encryptSecretKeyValue));

            return generateRefreshToken(claims);
        } catch (Exception e) {
            log.info("COMPANY TOKEN GENERATING ERROR: {}", e.getMessage());
            throw new Exception("Encrypt хийхэд алдаа гарлаа");
        }
    }

    private String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .expiration(generateExpirationDate())
                .signWith(secretKey, Jwts.SIG.HS512)
                .compact();
    }

    private String generateRefreshToken(Map<String, Object> claims) {
        return Jwts.builder()
                .claims(claims)
                .expiration(generateExpirationDate())
                .signWith(secretKey, Jwts.SIG.HS512)
                .compact();
    }
}
