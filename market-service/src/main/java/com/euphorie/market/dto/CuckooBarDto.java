package com.euphorie.market.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@JsonIgnoreProperties(ignoreUnknown = true)
public class CuckooBarDto {
    @JsonAlias("t")
    private long time;
    @JsonAlias("o")
    private double open;
    @JsonAlias("h")
    private double high;
    @JsonAlias("l")
    private double low;
    @JsonAlias("c")
    private double close;
}
