package com.Ecommerce.Trends.auth.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Custom JWT filter that intercepts every incoming HTTP request
 * and validates the Bearer token from the Authorization header.
 */
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private final JWTTokenHelper jwtTokenHelper;
    private final UserDetailsService userDetailsService;

    public JWTAuthenticationFilter(UserDetailsService userDetailsService, JWTTokenHelper jwtTokenHelper) {
        this.userDetailsService = userDetailsService;
        this.jwtTokenHelper = jwtTokenHelper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

            // Extract the Authorization header from the incoming request
            String bearerHeader = request.getHeader("Authorization");

            if (bearerHeader == null || !bearerHeader.startsWith("Bearer")) {
                filterChain.doFilter(request, response);
                return;
            }

            try {
                String jwtToken = jwtTokenHelper.getToken(request);

                if (jwtToken != null) {
                    String userEmail = jwtTokenHelper.getUserNameFromToken(jwtToken);

                    if (userEmail != null) {
                        UserDetails loadedUser = userDetailsService.loadUserByUsername(userEmail);

                        // Validate token and set authentication context
                        if (jwtTokenHelper.validateToken(jwtToken, loadedUser)) {
                            UsernamePasswordAuthenticationToken securityToken =
                                    new UsernamePasswordAuthenticationToken(loadedUser, null, loadedUser.getAuthorities());
                            securityToken.setDetails(new WebAuthenticationDetails(request));

                            SecurityContextHolder.getContext().setAuthentication(securityToken);
                        }
                    }
                }

                filterChain.doFilter(request, response);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
    }
}
