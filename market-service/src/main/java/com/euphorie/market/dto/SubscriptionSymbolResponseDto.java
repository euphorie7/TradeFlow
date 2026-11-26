package com.euphorie.market.dto;

import java.time.LocalDateTime;


import lombok.Data;
import lombok.experimental.SuperBuilder;


@Data 
@SuperBuilder  
public class SubscriptionSymbolResponseDto  extends SymbolResponseDto{
    
     
     private LocalDateTime createdAt;
     private LocalDateTime updatedAt;
}
