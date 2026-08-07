package com.example.kubernetes.web;

import com.example.kubernetes.dto.ExchangeResDTO;
import com.example.kubernetes.dto.Response;
import com.example.kubernetes.service.ExchangeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/exchange")
public class ExchangeController {

    private final ExchangeService exchangeService;
    private static final Set<String> ALLOWED = Set.of("USD", "PEN", "EUR", "BRL");

    public ExchangeController(ExchangeService exchangeService) {
        this.exchangeService=exchangeService;
    }

    @GetMapping("/{from}")
    public ResponseEntity<Map<String, Double>> consult(@PathVariable String from) {
        log.info("consult");
        if (!ALLOWED.contains(from)) {
            throw new RuntimeException("No es una moneda disponible");
        }

        try {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(exchangeService.consult(from));
        } catch (Exception ex) {
            log.warn("Error consult: ", ex);
            throw new RuntimeException("Error en llamado");
        }
    }

    @GetMapping("/{from}/{to}")
    public ResponseEntity<ExchangeResDTO> getExchange(@PathVariable String from, @PathVariable String to) {

        log.info("getExchange");

        try {
           return ResponseEntity.status(HttpStatus.OK)
                   .body(exchangeService.exchange(from, to));
        } catch(Exception ex) {
            throw new RuntimeException("Error" + ex.getMessage());
        }

    }
    @GetMapping
    public ResponseEntity<List<ExchangeResDTO>> getListExchange(){
        return ResponseEntity.status(HttpStatus.OK).body(exchangeService.listExchanges());
    }


}
