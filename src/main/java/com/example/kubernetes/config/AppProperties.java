package com.example.kubernetes.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String name;
    private String env;
    private String message;
    private boolean featureFlag;
    private String apiKey;
    private String dbPassword;
    private String exchangeBaseUrl;
    private String testServiceBaseUrl;
    private int testServiceConnectTimeoutMs = 1000;
    private int testServiceReadTimeoutMs = 1000;
    private String valueForConfigMap;
    private Duration exchangeCacheTtl = Duration.ofHours(24);

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEnv() {
        return env;
    }

    public void setEnv(String env) {
        this.env = env;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isFeatureFlag() {
        return featureFlag;
    }

    public void setFeatureFlag(boolean featureFlag) {
        this.featureFlag = featureFlag;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public void setDbPassword(String dbPassword) {
        this.dbPassword = dbPassword;
    }

    public String getExchangeBaseUrl() {
        return exchangeBaseUrl;
    }

    public void setExchangeBaseUrl(String exchangeBaseUrl) {
        this.exchangeBaseUrl = exchangeBaseUrl;
    }

    public String getValueForConfigMap() {
        return valueForConfigMap;
    }

    public void setValueForConfigMap(String valueForConfigMap) {
        this.valueForConfigMap = valueForConfigMap;
    }

    public String getTestServiceBaseUrl() {
        return testServiceBaseUrl;
    }

    public void setTestServiceBaseUrl(String testServiceBaseUrl) {
        this.testServiceBaseUrl = testServiceBaseUrl;
    }

    public int getTestServiceConnectTimeoutMs() {
        return testServiceConnectTimeoutMs;
    }

    public void setTestServiceConnectTimeoutMs(int testServiceConnectTimeoutMs) {
        this.testServiceConnectTimeoutMs = testServiceConnectTimeoutMs;
    }

    public int getTestServiceReadTimeoutMs() {
        return testServiceReadTimeoutMs;
    }

    public void setTestServiceReadTimeoutMs(int testServiceReadTimeoutMs) {
        this.testServiceReadTimeoutMs = testServiceReadTimeoutMs;
    }

    public Duration getExchangeCacheTtl() {
        return exchangeCacheTtl;
    }

    public void setExchangeCacheTtl(Duration exchangeCacheTtl) {
        this.exchangeCacheTtl = exchangeCacheTtl;
    }
}
