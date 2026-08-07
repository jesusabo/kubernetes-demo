package com.example.kubernetes.service;


import com.example.kubernetes.dto.ExchangeResDTO;
import com.example.kubernetes.dto.Response;

import java.util.List;
import java.util.Map;

public interface ExchangeService {

    Map<String, Double> consult(String from);

    ExchangeResDTO exchange(String from, String to);

    List<ExchangeResDTO> listExchanges();

}
