package com.example.TaskAPI.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@EnableWebSecurity
@EnableMethodSecurity
@Configuration
public class SecurityConfig {

    private JwtRequestFilter jwtRequestFilter;

    public SecurityConfig(JwtRequestFilter jwtRequestFilter) {
        this.jwtRequestFilter = jwtRequestFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http
            // API:t använder JWT och inte server-side sessioner.
            // Därför stängs CSRF av för att undvika onödig blockering av stateless-anrop.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests( auth -> auth
                // Inloggning måste vara öppen, annars kan ingen få sin första token.
                        .requestMatchers(HttpMethod.POST, "/login").permitAll()
                // GET tillåts publikt här för enkel test/demo; ändra till authenticated() i skarp miljö.
                        .requestMatchers(HttpMethod.GET, "/tasks/**").permitAll()
                        .anyRequest().authenticated()
                )
                //.httpBasic(Customizer.withDefaults());
            // JWT-filtret ska köras innan Spring försöker standardautentisering,
            // så att SecurityContext redan är satt när behörighetskontroller sker.
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
       return new BCryptPasswordEncoder();
    }


    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        // In-memory-användare används för enkel utveckling utan databasberoende.
        // Det gör att säkerhetsflödet kan verifieras tidigt i projektet.

        UserDetails user1 = User.builder()
                .username("david")
                .password(encoder.encode("123456"))
                .roles("USER")
                .build();

        UserDetails user2 = User.builder()
                .username("susan")
                .password(encoder.encode("123456"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(user1, user2);
    }

}
