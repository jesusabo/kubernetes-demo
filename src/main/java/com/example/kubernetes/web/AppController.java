package com.example.kubernetes.web;

import com.example.kubernetes.config.AppProperties;
import lombok.extern.log4j.Log4j2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.*;

@Slf4j
@RestController
public class AppController {
    private final AppProperties appProperties;
    private final Environment environment;

    public AppController(AppProperties appProperties, Environment environment) {
        this.appProperties = appProperties;
        this.environment = environment;
    }

    @GetMapping("/")
    public Map<String, Object> home() {

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("appName", appProperties.getName());
        response.put("message", appProperties.getMessage());
        response.put("environment", appProperties.getEnv());
        response.put("featureFlag", appProperties.isFeatureFlag());
        response.put("activeProfiles", activeProfiles());
        response.put("hostname", environment.getProperty("HOSTNAME", "unknown"));
        response.put("timestamp", Instant.now().toString());
        response.put("docs", "Usa /health y /config para validar probes, ConfigMap, Secret y perfiles");
        return response;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "UP");
        response.put("app", appProperties.getName());
        response.put("profiles", activeProfiles());
        response.put("timestamp", Instant.now().toString());
        return response;
    }

    @GetMapping("/config")
    public Map<String, Object> config() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("appName", appProperties.getName());
        response.put("environment", appProperties.getEnv());
        response.put("message", appProperties.getMessage());
        response.put("featureFlag", appProperties.isFeatureFlag());
        response.put("activeProfiles", activeProfiles());
        response.put("apiKeyConfigured", isPresent(appProperties.getApiKey()));
        response.put("dbPasswordConfigured", isPresent(appProperties.getDbPassword()));
        response.put("apiKeyPreview", maskedValue(appProperties.getApiKey()));
        response.put("dbPasswordPreview", maskedValue(appProperties.getDbPassword()));
        return response;
    }

    private String activeProfiles() {
        String[] profiles = environment.getActiveProfiles();
        return profiles.length == 0 ? "default" : Arrays.toString(profiles);
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    private String maskedValue(String value) {
        if (!isPresent(value)) {
            return "NOT_SET";
        }
        if (value.length() <= 4) {
            return "****";
        }
        return value.substring(0, 2) + "****" + value.substring(value.length() - 2);
    }

}
