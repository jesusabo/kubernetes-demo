package com.example.kubernetes.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
@Entity
@Table(name = "exchange_entity")
public class ExchangeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "currency_from")
    private String from;


    @Column(name = "currency_to")
    private String to;

    @Column(name= "rate")
    private BigDecimal rate;

    @Column(name= "value")
    private String value;

    @Column(name= "name")
    private String name;
}
