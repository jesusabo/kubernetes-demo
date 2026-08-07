package com.example.kubernetes.service.impl;

import com.example.kubernetes.service.ExchangeService;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ExchangeServiceImplCacheTest {

    private static MockWebServer mockWebServer;

    @Autowired
    private ExchangeService exchangeService;

    @BeforeAll
    static void beforeAll() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterAll
    static void afterAll() throws IOException {
        mockWebServer.shutdown();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("app.exchange-base-url", () -> mockWebServer.url("/").toString());
        registry.add("app.exchange-cache-ttl", () -> "PT24H");
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:exchange-cache-test;DB_CLOSE_DELAY=-1");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Test
    void shouldReuseExternalExchangeResponseFromMemoryCache() {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "result": "success",
                          "base_code": "USD",
                          "rates": {
                            "PEN": 3.75,
                            "EUR": 0.93
                          }
                        }
                        """));

        Map<String, Double> firstResponse = exchangeService.consult("USD");
        Map<String, Double> secondResponse = exchangeService.consult("USD");

        assertThat(firstResponse).containsEntry("PEN", 3.75);
        assertThat(secondResponse).containsEntry("EUR", 0.93);
        assertThat(mockWebServer.getRequestCount()).isEqualTo(1);
    }
}
