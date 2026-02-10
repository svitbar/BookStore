package com.epam.rd.autocode.spring.project.security;

import com.epam.rd.autocode.spring.project.repo.ClientProfileRepository;
import com.epam.rd.autocode.spring.project.service.impl.UserDetailsServiceImpl;
import com.epam.rd.autocode.spring.project.utils.CookieUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtService jwtService;

    public JwtAuthenticationFilter(UserDetailsServiceImpl userDetailsService, JwtService jwtService, ClientProfileRepository clientProfileRepository) {
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String accessToken = CookieUtils.extractCookie(request, "ACCESS_TOKEN");
        String refreshToken = CookieUtils.extractCookie(request, "REFRESH_TOKEN");
        String username = null;

        if (accessToken != null) {
            username = jwtService.extractUsername(accessToken);
        }

        if (username == null && refreshToken != null) {
            if (jwtService.isValidRefreshToken(refreshToken)) {
                username = jwtService.extractUsername(refreshToken);

                String newAccessToken = jwtService.generateAccessTokenFromRefreshToken(refreshToken);

                CookieUtils.addCookie("ACCESS_TOKEN", newAccessToken, 60);
                accessToken = newAccessToken;
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (!userDetails.isAccountNonLocked()) {
                    CookieUtils.deleteCookie("ACCESS_TOKEN", response);
                    CookieUtils.deleteCookie("REFRESH_TOKEN", response);
                    response.sendRedirect("/auth/login");
                    return;
                }

                if (jwtService.validateToken(accessToken, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities()
                            );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }

            } catch (UsernameNotFoundException ex) {
                CookieUtils.deleteCookie("ACCESS_TOKEN", response);
                CookieUtils.deleteCookie("REFRESH_TOKEN", response);

                response.sendRedirect("/auth/login");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}


