package com.loantracker.config;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    @Value("${app.cors.allowed-origins}")
    private String[] allowedOrigins;

    @Value("${app.security.username}")
    private String username;

    @Value("${app.security.password-hash}")
    private String passwordHash;

    @Bean
    PasswordEncoder passwordEncoder() {
        if (username == null || username.isBlank()) {
            throw new IllegalStateException("APP_USERNAME is not configured.");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalStateException("APP_PASSWORD_HASH is not configured.");
        }
        if (!passwordHash.startsWith("$2")) {
            throw new IllegalStateException("APP_PASSWORD_HASH must be a BCrypt hash.");
        }
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername(username)
                        .password(passwordHash)
                        .roles("USER")
                        .build());
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(allowedOrigins));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepository.setCookieName("XSRF-TOKEN");
        csrfRepository.setHeaderName("X-XSRF-TOKEN");

        XorCsrfTokenRequestAttributeHandler xorHandler = new XorCsrfTokenRequestAttributeHandler();
        xorHandler.setCsrfRequestAttributeName(null);
        CsrfTokenRequestHandler csrfHandler = new CsrfTokenRequestHandler() {
            @Override
            public void handle(HttpServletRequest request, HttpServletResponse response,
                    Supplier<CsrfToken> csrfToken) {
                xorHandler.handle(request, response, csrfToken);
            }

            @Override
            public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
                String header = request.getHeader(csrfToken.getHeaderName());
                if (header != null && MessageDigest.isEqual(
                        header.getBytes(StandardCharsets.UTF_8),
                        csrfToken.getToken().getBytes(StandardCharsets.UTF_8))) {
                    return header;
                }
                return xorHandler.resolveCsrfTokenValue(request, csrfToken);
            }
        };

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf
                    .csrfTokenRepository(csrfRepository)
                    .csrfTokenRequestHandler(csrfHandler))
            .sessionManagement(session -> session
                    .sessionFixation(sessionFixation -> sessionFixation.migrateSession())
                    .maximumSessions(1)
                    .maxSessionsPreventsLogin(false))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/health", "/api/auth/login",
                            "/api/auth/csrf", "/api/auth/logout")
                    .permitAll()
                    .requestMatchers("/api/**")
                    .authenticated()
                    .anyRequest()
                    .permitAll())
            .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint((request, response, exception) -> {
                        response.setStatus(HttpStatus.UNAUTHORIZED.value());
                        response.setContentType("application/json");
                        response.getWriter().write(
                                "{\"timestamp\":\"" + java.time.Instant.now()
                                        + "\",\"status\":401,\"code\":\"UNAUTHORIZED\","
                                        + "\"message\":\"Authentication is required.\",\"fieldErrors\":{}}");
                    })
                    .accessDeniedHandler((request, response, exception) -> {
                        response.setStatus(HttpStatus.FORBIDDEN.value());
                        response.setContentType("application/json");
                        response.getWriter().write(
                                "{\"timestamp\":\"" + java.time.Instant.now()
                                        + "\",\"status\":403,\"code\":\"FORBIDDEN\","
                                        + "\"message\":\"Access is denied.\",\"fieldErrors\":{}}");
                    }))
            .headers(headers -> headers
                    .frameOptions(frame -> frame.deny())
                    .contentTypeOptions(contentType -> {})
                    .xssProtection(xss -> xss.disable())
                    .referrerPolicy(referrer ->
                            referrer.policy(org.springframework.security.web.header.writers
                                    .ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                    .permissionsPolicyHeader(permissions ->
                            permissions.policy(
                                    "camera=(), microphone=(), geolocation=(), payment=()"))
                    .contentSecurityPolicy(csp ->
                            csp.policyDirectives(
                                    "default-src 'self'; img-src 'self' data:; "
                                            + "style-src 'self' 'unsafe-inline'; "
                                            + "script-src 'self'; connect-src 'self' http://localhost:8080")));

        return http.build();
    }
}
