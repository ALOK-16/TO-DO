package com.example.securityconfig.oauth2.handler;

import com.example.entity.RefreshToken;
import com.example.entity.User;
import com.example.repo.UserRepository;
import com.example.securityconfig.AuthUtil;
import com.example.securityconfig.UserDetail;
import com.example.securityconfig.oauth2.service.OAuth2UserDetail;
import com.example.service.RefreshTokenService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler
{
    private final AuthUtil authUtil;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;

//    @Override
//    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException
//    {
//
//            OAuth2UserDetail userDetail = (OAuth2UserDetail) authentication.getPrincipal();
//            //UserDetail springUserDetail=new UserDetail();
//
//            String accessToken = authUtil.generateTokenFromUsername(userDetail.getUsername(), userDetail.getId());
//            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetail.getUsername());
//
//            response.setContentType("application/json");
//            response.getWriter().write(
//                    "{"
//                            + "\"accessToken\":\"" + accessToken + "\","
//                            + "\"refreshToken\":\"" + refreshToken.getRefreshToken() + "\","
//                            + "\"userId\":" + userDetail.getId()
//                            + "}"
//            );
//
//
//
//    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        try {
            Object principal = authentication.getPrincipal();

            String username;
            Long userId;

            if (principal instanceof OAuth2UserDetail userDetail) {
                // GitHub, Facebook
                username = userDetail.getUsername();
                userId = userDetail.getId();

            } else if (principal instanceof OidcUser oidcUser) {
                // ✅ Google returns OidcUser — fetch from DB by email
                String email = oidcUser.getEmail();
                User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new RuntimeException("User not found: " + email));
                username = user.getUsername();

                userId = user.getId();

            } else {
                throw new RuntimeException("Unknown principal type: " + principal.getClass());
            }

            String accessToken = authUtil.generateTokenFromUsername(username, userId);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(username);

            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"accessToken\":\"" + accessToken + "\"," +
                            "\"refreshToken\":\"" + refreshToken.getRefreshToken() + "\"," +
                            "\"userId\":" + userId + "}"
            );
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
}
