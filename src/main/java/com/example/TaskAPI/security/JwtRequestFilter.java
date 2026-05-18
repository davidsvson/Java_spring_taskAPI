package com.example.TaskAPI.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private JwtService jwtService;
    private UserDetailsService userDetailsService;

    // vi har ett cirkulärt beroende, Jwtrequestfilter behöver Userdetalervice, men för att skapa userdertailservice så behövs JwtRequestfilter
    // därfär läggs @LAzy till och gör därmed en "lazy instatiering" ett tomt placeholder objekt skapas först
    public JwtRequestFilter(JwtService jwtService, @Lazy UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            String userName = jwtService.validateTokenAndGetUsername(token);

            if ( userName != null) {
                UserDetails user = userDetailsService.loadUserByUsername(userName);

                //skapa en intern token som spring security använder internt
                var authToken = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());


                // med hjälp av den interna tokenen sätt användare som autentifierad
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

        }

        filterChain.doFilter(request, response);
    }
}
