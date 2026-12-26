package com.seaman.config;

import com.seaman.exception.CustomAuthenticationEntryPoint;
import com.seaman.filter.TokenFilterConfiguerer;
import com.seaman.service.JwtTokenService;
import com.seaman.service.MessageCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.header.writers.StaticHeadersWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Collections;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final JwtTokenService jwtTokenService;
    private final MessageCodeService messageCodeService;

    private final String[] PUBLIC = {
            "/actuator/**",
            "/swagger-ui.html/**",
            "/swagger-ui/**",
            "/smart-seaman-swagger/**",
            "/v1/login",
            "/v1/register",
            // Temporary: bypass auth for document request API testing
            "/v1/document-request",
            "/v1/document-request/**",
            "/v1/document-request-detail",
            "/v1/document-request-detail/**",
            "/v1/document-request-inspection",
            "/v1/document-request-inspection/**",
            "/v1/document-request-action",
            "/v1/document-request-action/**",
            "/v1/document-request-dept-result",
            "/v1/document-request-dept-result/**",
            "/v1/document-request-pickup-action",
            "/v1/document-request-pickup-action/**",
            "/v1/document-request-attachment-upload",
            "/v1/document-request-attachment-upload/**",
            "/v1/document-request-attachment-file",
            "/v1/document-request-attachment-file/**",

            // Master data
            "/v1/master",
            "/.well-known/assetlinks.json",
            "/v1/send-noti/news"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.cors(config -> {
                    CorsConfiguration cors = new CorsConfiguration();
                    cors.setAllowCredentials(true);
                    cors.setAllowedOrigins(List.of(
                            "https://dev.smartseaman.com",
                            "https://smartseaman.com",
                            "http://localhost:8080",
                            "http://127.0.0.1:8080",
                            "http://localhost:9090",
                            "http://127.0.0.1:9090"
                        ));
                    cors.addAllowedHeader("*");
                    cors.addAllowedMethod("GET");
                    cors.addAllowedMethod("POST");
                    cors.addAllowedMethod("PUT");
                    cors.addAllowedMethod("DELETE");
                    cors.addAllowedMethod("OPTIONS");
                    cors.setExposedHeaders(List.of("Content-Disposition"));

                    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                    source.registerCorsConfiguration("/**", cors);

                    config.configurationSource(source);
                })
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(PUBLIC).permitAll()
                        .anyRequest().authenticated())
                .apply(new TokenFilterConfiguerer(jwtTokenService, messageCodeService));

        http.exceptionHandling(exception -> exception.authenticationEntryPoint(authenticationEntryPoint()));

        http.headers(headers -> headers
                .addHeaderWriter(new StaticHeadersWriter("X-Frame-Options", "SAMEORIGIN"))
                .addHeaderWriter(new StaticHeadersWriter("X-Content-Security-Policy", "script-src 'self'"))
                .addHeaderWriter(new StaticHeadersWriter("Strict-Transport-Security", "max-age=31536000 ; includeSubDomains")));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint(){
        return new CustomAuthenticationEntryPoint();
    }
}
