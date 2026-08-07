package com.example.kubernetes.service.impl;

import com.example.kubernetes.config.AppProperties;
import com.example.kubernetes.service.TestService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

@Slf4j
@Service
public class TestServiceImpl implements TestService {

    private static final String QUARKUS_SERVICE_CB = "quarkusService";

    private final RestClient restClient;
    private final Retry retry;
    private final TimeLimiter timeLimiter;
    private final ExecutorService executorService;

    public TestServiceImpl(
            RestClient.Builder builder,
            AppProperties appProperties,
            RetryRegistry retryRegistry,
            TimeLimiterRegistry timeLimiterRegistry
    ) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(appProperties.getTestServiceConnectTimeoutMs());
        requestFactory.setReadTimeout(appProperties.getTestServiceReadTimeoutMs());

        this.restClient = builder
                .requestFactory(requestFactory)
                .baseUrl(appProperties.getTestServiceBaseUrl())
                .build();
        this.retry = retryRegistry.retry(QUARKUS_SERVICE_CB);
        this.timeLimiter = timeLimiterRegistry.timeLimiter(QUARKUS_SERVICE_CB);
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
    }

    @Override
    @CircuitBreaker(name = QUARKUS_SERVICE_CB, fallbackMethod = "fallbackConsultar")
    public String consultar() {
        log.info("consultar");
        Supplier<String> timeLimitedCall = () -> executeWithTimeLimit(this::buildRequest);
        return Retry.decorateSupplier(retry, timeLimitedCall).get();
    }

    private String buildRequest() {

        return restClient
                .get()
                .uri("/hello")
                .retrieve()
                .body(String.class);
    }

    private String executeWithTimeLimit(Supplier<String> supplier) {
        try {
            return timeLimiter.executeFutureSupplier(() -> executorService.submit(supplier::get));
        } catch (Exception exception) {
            throw new RemoteCallTimeoutException("La llamada al microservicio supero el tiempo limite.", exception);
        }
    }

    private String fallbackConsultar(Throwable throwable) {
        return "Servicio Quarkus no disponible. Fallback desde circuit breaker.";
    }

    @PreDestroy
    void shutdownExecutor() {
        executorService.shutdown();
    }
}
