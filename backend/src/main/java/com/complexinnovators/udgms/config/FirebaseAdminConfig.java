package com.complexinnovators.udgms.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import com.complexinnovators.udgms.security.FirebaseAuthenticationFilter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
@ConditionalOnProperty(name = "firebase.enabled", havingValue = "true")
public class FirebaseAdminConfig {
    @Bean(destroyMethod = "delete")
    FirebaseApp firebaseApp(@Value("${firebase.project-id}") String projectId,
                            @Value("${firebase.credentials-file:}") String credentialsFile) throws IOException {
        GoogleCredentials credentials;
        if (credentialsFile == null || credentialsFile.isBlank()) {
            credentials = GoogleCredentials.getApplicationDefault();
        } else {
            try (InputStream input = Files.newInputStream(Path.of(credentialsFile))) {
                credentials = GoogleCredentials.fromStream(input);
            }
        }
        return FirebaseApp.initializeApp(FirebaseOptions.builder()
                .setCredentials(credentials)
                .setProjectId(projectId)
                .build());
    }

    @Bean
    FirebaseAuthenticationFilter firebaseAuthenticationFilter(FirebaseApp firebaseApp) {
        return new FirebaseAuthenticationFilter(firebaseApp);
    }

    @Bean
    FilterRegistrationBean<FirebaseAuthenticationFilter> firebaseFilterServletRegistration(
            FirebaseAuthenticationFilter firebaseAuthenticationFilter) {
        FilterRegistrationBean<FirebaseAuthenticationFilter> registration =
                new FilterRegistrationBean<>(firebaseAuthenticationFilter);
        registration.setEnabled(false);
        return registration;
    }
}
