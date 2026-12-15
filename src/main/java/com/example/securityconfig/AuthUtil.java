package com.example.securityconfig;

import com.example.entity.type.AuthProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Component
public class AuthUtil
{
    @Value("${jwt.access-token-expiry}")
    private  long EXPIRATION_TIME;

    @Value("${jwt.secretKey}")
    private String jwtSecretKey;

    //2.(Header) throw which we are specifying which algorithm are we using
    private SecretKey getSecretKey()
    {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

    //3.payload
    public String generateAccessToken(UserDetail user)
    {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("userId",user.getId())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+EXPIRATION_TIME))
                .signWith(getSecretKey())
                .compact();
    }
     //extract all claims
//    public String getUsernameFromToken(String token) {
//        Claims claims= Jwts.parser()                               //“tool to open and read JWT”
//                .verifyWith(getSecretKey())
//                .build()
//                .parseSignedClaims(token)
//                .getPayload();
//
//        return claims.getSubject();
//    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long getUserIdFromToken(String token) {
        Number id = extractAllClaims(token).get("userId", Number.class);
        return id == null ? null : id.longValue();
    }

    public Date getExpirationFromToken(String token) {
        return extractAllClaims(token).getExpiration();
    }

    public String getUsernameFromToken(String token) {
        return extractAllClaims(token).getSubject();
    }
    public boolean isTokenExpired(String token) {
        return getExpirationFromToken(token).before(new Date());
    }

    public boolean isTokenValid(String token, UserDetail user)
    {
        try {
            final String username = getUsernameFromToken(token);

            return (username.equals(user.getUsername()) && !isTokenExpired(token));

        } catch (Exception e) {
            return false; // invalid / tampered / expired
        }
    }




    public AuthProvider getProviderTypeFromRegistration(String registrationId)
    {
      return switch (registrationId.toLowerCase())
      {
          case "google"-> AuthProvider.GOOGLE;
          case "github"-> AuthProvider.GITHUB;
          case "facebook"-> AuthProvider.FACEBOOK;
          default -> throw new IllegalArgumentException("Unsupported OAuth2 provider :"+ registrationId);
      };
    }


    public String determineProviderIdFromOAuth2User(OAuth2User oAuth2User,String registrationId) {
        String providerId = switch (registrationId.toLowerCase()) {
            case "google" -> oAuth2User.getAttribute("sub");
            case "github" -> oAuth2User.getAttribute("id").toString();
            default -> {
                log.error("Unsupported OAuth2 provider :{}", registrationId);
                throw new IllegalArgumentException("Unsupported OAuth2 provider:" + registrationId);
            }
        };

        if (providerId == null || providerId.isBlank()) {
            log.error("Unable to determine providerId for provider:{}", registrationId);
            throw new IllegalArgumentException("Unable to determine providerId for OAuth2 login");
        }
        return providerId;
    }

    public String determineUsernameFromOAuth2User(OAuth2User oAuth2User,String registrationId,String providerId)
    {
        String email=oAuth2User.getAttribute("email");
        if (email!=null && !email.isBlank())
        {
            return email;
        }
        return switch (registrationId.toLowerCase())
        {
            case "google"->oAuth2User.getAttribute("sub");
            case "github"->oAuth2User.getAttribute("login");
            default -> providerId;
        };
    }


    public String generateTokenFromUsername(String username, Long userId) {
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() +EXPIRATION_TIME))
                .signWith(getSecretKey())
                .compact();
    }

}
