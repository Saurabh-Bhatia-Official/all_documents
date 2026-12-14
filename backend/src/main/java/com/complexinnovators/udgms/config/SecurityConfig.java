package com.complexinnovators.udgms.config;

import com.complexinnovators.udgms.security.FirebaseAuthenticationFilter;
import com.complexinnovators.udgms.security.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Map;

@Configuration
public class SecurityConfig {
    @Bean
    JwtAuthenticationFilter jwtAuthenticationFilter(JwtDecoder jwtDecoder, ObjectMapper objectMapper) {
        return new JwtAuthenticationFilter(jwtDecoder, objectMapper);
    }

    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterServletRegistration(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(jwtAuthenticationFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            JwtAuthenticationFilter jwtFilter,
                                            ObjectProvider<FirebaseAuthenticationFilter> firebaseFilter)
            throws Exception {
        var chain = http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        // Match against the servlet request URI so this works whether /v1
                        // is configured as the servlet context path or included in the route.
                        .requestMatchers(request -> isPublicAuthPost(request))
                        .permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**",
                                "/v1/actuator/health", "/v1/actuator/health/**")
                        .permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) -> writeError(
                                response, HttpServletResponse.SC_UNAUTHORIZED,
                                "UNAUTHENTICATED", "A valid bearer token is required"))
                        .accessDeniedHandler((request, response, exception) -> writeError(
                                response, HttpServletResponse.SC_FORBIDDEN,
                                "FORBIDDEN", "You do not have permission to access this resource")))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable);

        chain.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        FirebaseAuthenticationFilter firebaseAuthFilter = firebaseFilter.getIfAvailable();
        if (firebaseAuthFilter != null) {
            chain.addFilterAfter(firebaseAuthFilter, JwtAuthenticationFilter.class);
        }
        return chain.build();
    }

    private static void writeError(HttpServletResponse response, int status, String code, String message)
            throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        new ObjectMapper().writeValue(response.getWriter(), Map.of(
                "error", Map.of("code", code, "message", message, "status", status)));
    }

    private static boolean isPublicAuthPost(jakarta.servlet.http.HttpServletRequest request) {
        if (!HttpMethod.POST.matches(request.getMethod())) {
            return false;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/v1/")) {
            path = path.substring(3);
        }
        return path.equals("/auth/register")
                || path.equals("/auth/login")
                || path.equals("/auth/refresh")
                || path.equals("/auth/firebase/register");
    }
}
