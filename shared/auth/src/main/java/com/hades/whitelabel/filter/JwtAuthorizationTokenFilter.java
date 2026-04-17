package com.hades.whitelabel.filter;

import com.hades.whitelabel.exception.auth.AuthorizationException;
import com.hades.whitelabel.service.AuthService;
import com.hades.whitelabel.service.JwtUserDetailsService;
import com.hades.whitelabel.util.EncryptionUtils;
import com.hades.whitelabel.util.JwtTokenUtil;
import com.hades.whitelabel.util.StaticKeys;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtAuthorizationTokenFilter extends OncePerRequestFilter {
    @Value("${jwt.token.header}")
    private String tokenHeader;

    private final AuthService authService;
    private final JwtUserDetailsService userDetailsService;

    private final JwtTokenUtil jwtTokenUtil;
    private final EncryptionUtils encryptionUtils;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain chain) throws ServletException, IOException {
        String authToken = request.getHeader(tokenHeader);

        if (authToken == null) {
            chain.doFilter(request, response);
            return;
        }

        try {
            if (StringUtils.hasText(authToken) && jwtTokenUtil.validateToken(authToken)) {
                String username = jwtTokenUtil.getUsernameFromToken(authToken);

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);

                String companyId = jwtTokenUtil.getCompanyIdFromToken(authToken);
                if (!companyId.equals("null"))
                    request.setAttribute("companyId", encryptionUtils.decrypt(companyId, StaticKeys.encryptSecretKeyValue));

                chain.doFilter(request, response);
            } else
                authService.unauthorizedResponse(request, response);
        } catch (ExpiredJwtException | AuthorizationException e) {
            authService.unauthorizedResponse(request, response);
        } catch (Exception e) {
            authService.forbiddenResponse(request, response, e);
        }
    }
}
