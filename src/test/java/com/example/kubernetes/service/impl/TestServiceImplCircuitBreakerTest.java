package com.example.kubernetes.service.impl;

import com.example.kubernetes.service.TestService;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static io.github.resilience4j.circuitbreaker.CircuitBreaker.State.CLOSED;
import static io.github.resilience4j.circuitbreaker.CircuitBreaker.State.OPEN;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TestServiceImplCircuitBreakerTest {

    private static MockWebServer mockWebServer;

    @Autowired
    private TestService testService;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    private int initialRequestCount;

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
        registry.add("app.test-service-base-url", () -> mockWebServer.url("/").toString());
        registry.add("app.test-service-connect-timeout-ms", () -> 300);
        registry.add("app.test-service-read-timeout-ms", () -> 2000);
        registry.add("resilience4j.timelimiter.instances.quarkusService.timeout-duration", () -> "300ms");
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");
        registry.add("spring.datasource.driver-class-name", () -> "org.h2.Driver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
    }

    @BeforeEach
    void setUp() {
        circuitBreakerRegistry.circuitBreaker("quarkusService").reset();
        initialRequestCount = mockWebServer.getRequestCount();
    }

    @Test
    void shouldOpenCircuitAfterRepeatedFailures() {
        for (int i = 0; i < 12; i++) {
            mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("error"));
        }

        for (int i = 0; i < 4; i++) {
            String response = testService.consultar();
            assertThat(response).isEqualTo("Servicio Quarkus no disponible. Fallback desde circuit breaker.");
        }

        assertThat(circuitBreakerRegistry.circuitBreaker("quarkusService").getState()).isEqualTo(OPEN);
        assertThat(mockWebServer.getRequestCount() - initialRequestCount).isEqualTo(12);
    }

    @Test
    void shouldCallRemoteServiceWhenCircuitIsClosed() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody("hola quarkus"));

        String response = testService.consultar();

        assertThat(response).isEqualTo("hola quarkus");
        assertThat(circuitBreakerRegistry.circuitBreaker("quarkusService").getState()).isEqualTo(CLOSED);
    }

    @Test
    void shouldRetryAndSucceedOnThirdAttempt() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("error-1"));
        mockWebServer.enqueue(new MockResponse().setResponseCode(500).setBody("error-2"));
        mockWebServer.enqueue(new MockResponse().setResponseCode(200).setBody("hola quarkus"));

        String response = testService.consultar();

        assertThat(response).isEqualTo("hola quarkus");
        assertThat(mockWebServer.getRequestCount() - initialRequestCount).isEqualTo(3);
        assertThat(circuitBreakerRegistry.circuitBreaker("quarkusService").getState()).isEqualTo(CLOSED);
    }

    @Test
    void shouldFallbackAfterTimeoutRetriesAreExhausted() {
        for (int i = 0; i < 3; i++) {
            mockWebServer.enqueue(new MockResponse()
                    .setBodyDelay(1, TimeUnit.SECONDS)
                    .setBody("late-response"));
        }

        String response = testService.consultar();

        assertThat(response).isEqualTo("Servicio Quarkus no disponible. Fallback desde circuit breaker.");
        assertThat(mockWebServer.getRequestCount() - initialRequestCount).isEqualTo(3);
    }
}
