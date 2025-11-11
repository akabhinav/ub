package com.uber.notification.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.io.FileInputStream;
import java.io.IOException;

@Configuration
@Slf4j
public class FirebaseConfig {

    @Value("${firebase.config.path:}")
    private String firebaseConfigPath;

    @Value("${firebase.database.url:https://uber-app.firebaseio.com}")
    private String databaseUrl;

    @PostConstruct
    public void initialize() {
        try {
            if (firebaseConfigPath != null && !firebaseConfigPath.isEmpty()) {
                FileInputStream serviceAccount = new FileInputStream(firebaseConfigPath);

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .setDatabaseUrl(databaseUrl)
                        .build();

                if (FirebaseApp.getApps().isEmpty()) {
                    FirebaseApp.initializeApp(options);
                    log.info("Firebase has been initialized successfully");
                }
            } else {
                log.warn("Firebase configuration path not provided. Push notifications will be simulated.");
                log.warn("To enable Firebase, set firebase.config.path in application.yml");
            }
        } catch (IOException e) {
            log.error("Failed to initialize Firebase", e);
            log.warn("Push notifications will be simulated");
        }
    }
}
