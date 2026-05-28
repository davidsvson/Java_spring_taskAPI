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

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    // @Lazy används här för att bryta ett cirkulärt beroende vid uppstart.
    // Poängen är att applikationen ska kunna starta stabilt innan alla beroenden skapas fullt ut.
    public JwtRequestFilter(JwtService jwtService, @Lazy UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // JWT skickas normalt som "Authorization: Bearer <token>".
        // Vi läser headern tidigt för att avgöra om begäran kan kopplas till en användare.

        String authHeader = request.getHeader("Authorization");


        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // Prefixet "Bearer " tas bort eftersom själva tokenen används vid validering.
            String token = authHeader.substring(7);

            String userName = jwtService.validateTokenAndGetUsername(token);

            // Endast giltig token ska skapa en autentiserad säkerhetskontext.
            if ( userName != null) {
                UserDetails user = userDetailsService.loadUserByUsername(userName);

                // Vi bygger Spring Securitys interna autentiseringsobjekt.
                // Det gör att efterföljande kod kan använda roller/rättigheter utan att känna till JWT-detaljer.
                var authToken = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());


                // Säkerhetskontexten sätts här så att controllers och @PreAuthorize ser användaren som inloggad.
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

        }

        // Kedjan måste alltid fortsätta så att nästa filter eller endpoint kan hantera requesten.
        filterChain.doFilter(request, response);
    }
}
