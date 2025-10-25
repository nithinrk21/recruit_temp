package com.recruitment.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired private JwtTokenUtil jwtTokenUtil;
    @Autowired private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        System.out.println("=== JWT FILTER DEBUG ===");
        System.out.println("JwtAuthenticationFilter triggered for URI: " + request.getRequestURI());
        System.out.println("Request method: " + request.getMethod());
        System.out.println("Authorization header: " + request.getHeader("Authorization"));
        System.out.println("=== END JWT FILTER DEBUG ===");
        // Optional: if no auth header on multipart, just pass through (prevents edge errors)
        if (request.getContentType() != null
                && request.getContentType().startsWith("multipart/")
                && request.getHeader("Authorization") == null) {
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");
        String jwt = null;
        String email = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            try {
                email = jwtTokenUtil.extractEmail(jwt);
            } catch (Exception ignored) { /* invalid token */ }
        }



        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails ud = userDetailsService.loadUserByUsername(email);
            System.out.println("=== JWT ROLE DEBUG START ===");
            System.out.println("Email from JWT: " + email);
            System.out.println("Authorities from UserDetails: " + ud.getAuthorities());
            System.out.println("Role claim from JWT: " + jwtTokenUtil.extractRole(jwt));
            System.out.println("=== JWT ROLE DEBUG END ===");
            if (jwtTokenUtil.validateToken(jwt)) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
