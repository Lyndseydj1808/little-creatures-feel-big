package com.lyndsey.littlecreatures.little_creatures_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Tells Spring: "This class contains setup instructions. Read it at startup."
@Configuration
public class SecurityConfig {

    // The website addresses allowed to call this API, from application.properties
    @Value("${app.allowed-origins}")
    private List<String> allowedOrigins;

    // Tells Spring: "Run this method, keep the object it returns, and use it
    // as the app's security rulebook." Spring Security looks for a
    // SecurityFilterChain Bean and uses it to guard every incoming request.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF is when another website uses a logged-in parent's cookie to send
                // requests as them. We don't use Spring's CSRF tokens. Instead, the CORS
                // guest list below does that job: browsers label every cross-site
                // POST/PUT/DELETE with the website it came from, and Spring refuses (403)
                // any website that isn't on the list. Two rules keep this safe:
                // never put "*" on the guest list, and never change data in a GET.
                .csrf(csrf -> csrf.disable())

                // Turn on CORS using the guest list defined in the method below.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Let every request reach the controllers. Each controller method checks
                // the login itself with CurrentParentService, so new endpoints must too.
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );
        // Build the finished rulebook and hand it to Spring.
        return http.build();
    }

    // Another Bean: the CORS guest list. Spring Security picks it up
    // because the filter chain above points to it.
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}