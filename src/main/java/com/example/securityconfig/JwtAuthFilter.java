package com.example.securityconfig;

import com.example.entity.User;
import com.example.repo.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;
    private final AuthUtil authUtil;

    private final HandlerExceptionResolver handlerExceptionResolver;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException
    {
        try
        {
            String requestURI = request.getRequestURI();

            // ✅ Skip JWT check for OAuth2 URLs — Spring handles these itself
            if (requestURI.startsWith("/oauth2/") || requestURI.startsWith("/login/oauth2/")) {
                filterChain.doFilter(request, response);
                return;
            }
            log.info("incoming request:{}", request.getRequestURI());
            final String requestTokenHeader = request.getHeader("Authorization");
            if (requestTokenHeader == null || !requestTokenHeader.startsWith("Bearer "))
            {
                filterChain.doFilter(request, response);
                return;
            }

            String token = requestTokenHeader.substring(7); //"Bearer ","dadjdada.ewedf.ddadad"(first index) here we got the token
            String username = authUtil.getUsernameFromToken(token);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null)
            {
                User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found"));

                Long tokenUserId = authUtil.getUserIdFromToken(token);
                if (tokenUserId != null && !user.getId().equals(tokenUserId)) {
                    throw new JwtException("Token does not belong to this user");
                }

                UserDetail userDetail = new UserDetail(user);

                if (authUtil.isTokenValid(token,userDetail))
                {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetail,
                                    null,
                                    userDetail.getAuthorities()
                            );

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }

            }

            filterChain.doFilter(request, response);

        }
        catch (Exception e)
        {
         handlerExceptionResolver.resolveException(request,response,null,e);
        }

    }
}
