package com.euphorie.market.dto;


import lombok.Data;
import lombok.experimental.SuperBuilder;


@Data 
@SuperBuilder  
public class SymbolResponseDto  {

    private  String symbolName;
    private String name;

}