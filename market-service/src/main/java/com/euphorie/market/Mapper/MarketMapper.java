package com.euphorie.market.Mapper;

import org.springframework.stereotype.Component;

import com.euphorie.market.dto.SubscriptionSymbolResponseDto;
import com.euphorie.market.dto.SymbolResponseDto;
import com.euphorie.market.entity.Subscription;
import com.euphorie.market.entity.Symbol;

@Component 
public class MarketMapper {

    public SymbolResponseDto toSymbolRepsonseDto(Symbol symbol) {
        return SymbolResponseDto.builder()
                                    .symbolName(symbol.getSymbolName())
                                    .name(symbol.getName())
                                    .build();
    }

    public SubscriptionSymbolResponseDto toSubscriptionSymbolDto(Subscription sub) {
        Symbol s = sub.getSymbol();
        return  SubscriptionSymbolResponseDto.builder()  
                                    .symbolName(s.getSymbolName())
                                    .name(s.getName())
                                    .createdAt(sub.getCreatedAt())
                                    .updatedAt(sub.getUpdatedAt())
                                    .build();

    }

    
    
}
