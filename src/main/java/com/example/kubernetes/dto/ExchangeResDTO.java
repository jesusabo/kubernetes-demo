package com.example.kubernetes.dto;

import java.math.BigDecimal;

public record ExchangeResDTO (
    Long id,
    String from,
    String to,
    BigDecimal rate,
    String value
){
}
