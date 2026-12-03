package com.euphorie.market.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class CuckooHistoryResponseDto {
    
        private List<CuckooBarDto> results;

}
