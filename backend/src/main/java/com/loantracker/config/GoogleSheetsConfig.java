package com.loantracker.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;

@Configuration
public class GoogleSheetsConfig {

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 30_000;

    @Value("${GOOGLE_APPLICATION_CREDENTIALS:}")
    private String credentialsPath;

    @Value("${GOOGLE_SHEET_ID:}")
    private String sheetId;

    @Bean
    @Lazy
    public Sheets sheets() {
        validateConfiguration();

        try {
            GoogleCredentials credentials;
            try (FileInputStream input = new FileInputStream(credentialsPath)) {
                credentials = GoogleCredentials.fromStream(input)
                        .createScoped("https://www.googleapis.com/auth/spreadsheets");
            }

            HttpRequestInitializer initializer = new HttpRequestInitializer() {
                private final HttpRequestInitializer credentialsInitializer =
                        new HttpCredentialsAdapter(credentials);

                @Override
                public void initialize(HttpRequest request) throws IOException {
                    credentialsInitializer.initialize(request);
                    request.setConnectTimeout(CONNECT_TIMEOUT_MS);
                    request.setReadTimeout(READ_TIMEOUT_MS);
                }
            };

            return new Sheets.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    initializer)
                    .setApplicationName("Smart Loan & Credit Card Tracker")
                    .build();
        } catch (IOException | GeneralSecurityException exception) {
            throw new IllegalStateException("Google Sheets client could not be initialized.", exception);
        }
    }

    @Bean
    public GoogleSheetProperties googleSheetProperties() {
        return new GoogleSheetProperties(sheetId);
    }

    public record GoogleSheetProperties(String sheetId) {
    }

    private void validateConfiguration() {
        if (credentialsPath == null || credentialsPath.isBlank()) {
            throw new IllegalStateException("GOOGLE_APPLICATION_CREDENTIALS is not configured.");
        }
        if (sheetId == null || sheetId.isBlank()) {
            throw new IllegalStateException("GOOGLE_SHEET_ID is not configured.");
        }
        if (!Files.isRegularFile(Path.of(credentialsPath))) {
            throw new IllegalStateException("GOOGLE_APPLICATION_CREDENTIALS points to a missing file.");
        }
    }
}
