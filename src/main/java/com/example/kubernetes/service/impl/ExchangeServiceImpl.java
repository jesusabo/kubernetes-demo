package com.example.kubernetes.service.impl;

import com.example.kubernetes.config.AppProperties;
import com.example.kubernetes.dto.ExchangeResDTO;
import com.example.kubernetes.dto.Response;
import com.example.kubernetes.entity.ExchangeEntity;
import com.example.kubernetes.repository.ExchangeRepository;
import com.example.kubernetes.service.ExchangeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
@Service
public class ExchangeServiceImpl implements ExchangeService {

    private final ExchangeRepository exchangeRepository;
    private final RestClient restClient;
    private final AppProperties properties;
    private final ConcurrentMap<String, CacheEntry> exchangeRatesCache = new ConcurrentHashMap<>();

    public ExchangeServiceImpl(ExchangeRepository exchangeRepository, RestClient restClient,
                               AppProperties properties) {
        this.exchangeRepository=exchangeRepository;
        this.restClient=restClient;
        this.properties=properties;
    }

    @Override
    public Map<String, Double> consult(String from) {

        log.info("consult from: {}", from);
        return getRates(from);

    }

    @Override
    public ExchangeResDTO exchange(String from, String to) {
        Map<String, Double> mapExchange = getRates(from);
        Double rate = mapExchange.get(to);
        return saveDB(from, to, rate, properties.getValueForConfigMap());
    }

    @Override
    public List<ExchangeResDTO> listExchanges() {

        return exchangeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();

    }

    private ExchangeResDTO saveDB(String from, String to, Double rate, String value) {
        ExchangeEntity exchange = new ExchangeEntity();
        exchange.setFrom(from);
        exchange.setTo(to);
        exchange.setRate(BigDecimal.valueOf(rate));
        exchange.setValue(value);
        return toResponse(exchangeRepository.save(exchange));
    }

    ExchangeResDTO toResponse(ExchangeEntity entity){
        return new ExchangeResDTO(
                entity.getId(),
                entity.getFrom(),
                entity.getTo(),
                entity.getRate(),
                entity.getValue()
        );
    }

    private Map<String, Double> getRates(String from) {
        CacheEntry cachedEntry = exchangeRatesCache.get(from);
        if (cachedEntry != null && !cachedEntry.isExpired()) {
            log.info("exchange cache hit for {}", from);
            return cachedEntry.rates();
        }

        log.info("exchange cache miss for {}", from);

        Response getExchange = restClient
                .get()
                .uri("/" + from)
                .retrieve()
                .body(Response.class);

        if (getExchange == null || getExchange.getRates() == null) {
            throw new IllegalStateException("No se pudo recuperar el tipo de cambio para " + from);
        }

        Duration cacheTtl = properties.getExchangeCacheTtl();
        Instant expiresAt = Instant.now().plus(cacheTtl);
        exchangeRatesCache.put(from, new CacheEntry(getExchange.getRates(), expiresAt));
        return getExchange.getRates();
    }

    private record CacheEntry(Map<String, Double> rates, Instant expiresAt) {
        private boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }

}
