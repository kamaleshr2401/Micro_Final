// security/JwtAuthenticationFilter.java

package com.urbanissue.tracker.security;
 
import jakarta.servlet.*;

import jakarta.servlet.http.*;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

import org.springframework.stereotype.Component;

import org.springframework.util.StringUtils;

import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
 
@Component

public class JwtAuthenticationFilter extends OncePerRequestFilter {
 
    private final JwtTokenProvider tokenProvider;

    private final UserDetailsServiceImpl userDetailsService;
 
    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider,

                                    UserDetailsServiceImpl userDetailsService) {

        this.tokenProvider = tokenProvider;

        this.userDetailsService = userDetailsService;

    }
 
    @Override

    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,

                                     FilterChain chain) throws ServletException, IOException {

        String token = getToken(req);

        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {

            String email = tokenProvider.getUsernameFromToken(token);

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            UsernamePasswordAuthenticationToken auth =

                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));

            SecurityContextHolder.getContext().setAuthentication(auth);

        }

        chain.doFilter(req, res);

    }
 
    private String getToken(HttpServletRequest req) {

        String header = req.getHeader("Authorization");

        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) return header.substring(7);

        return null;

    }

}
 