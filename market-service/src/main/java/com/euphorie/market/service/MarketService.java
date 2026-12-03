package com.euphorie.market.service;

import com.euphorie.market.Mapper.MarketMapper;
import com.euphorie.market.entity.Subscription;
import com.euphorie.market.model.Asset;
import com.euphorie.market.repository.SymbolRepository;
import com.euphorie.market.seed.SymbolName;

import jakarta.transaction.Transactional;
import reactor.core.publisher.Flux;

import com.euphorie.market.repository.SubscriptionRepository;
import com.euphorie.market.dto.SymbolResponseDto;
import com.euphorie.market.dto.CuckooBarDto;
import com.euphorie.market.dto.CuckooHistoryResponseDto;
import com.euphorie.market.dto.SubscriptionSymbolResponseDto;
import org.springframework.stereotype.Service;


import java.util.HashSet;
import java.util.List;

import java.util.Set;

import com.euphorie.market.client.CuckooTradeClient;
import com.euphorie.market.client.event.MarketEvent;
import java.util.stream.Collectors;

@Service
public  class MarketService {

    private final SymbolRepository symbolRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final MarketMapper marketMapper;
    private final CuckooTradeClient client;

    public MarketService (SymbolRepository symbolRepository,
                          SubscriptionRepository subscruptionRepository,
                          MarketMapper marketMapper,
                          CuckooTradeClient cuckooclient
    ) {
        this.symbolRepository = symbolRepository;
        this.subscriptionRepository=subscruptionRepository;
        this.marketMapper = marketMapper;
        this.client = cuckooclient;
    }

    public Flux<MarketEvent> getFluxBySymbolName(SymbolName symbolName) {
        return client.getFluxBySymbolName(symbolName);
    }

    public List<CuckooBarDto> getHistory(SymbolName symbolName , Long timestamp) {
        return client.getHistoryBySymbolNameAndTimeStamp(symbolName , timestamp);
    }
    
    public List<SymbolResponseDto> getAllSymbols() {
        return this.symbolRepository.findAll()
                .stream()
                .map(s -> this.marketMapper.toSymbolRepsonseDto(s))
                .toList();
    }

    public List<SubscriptionSymbolResponseDto> getSubsByUserId(Long userId) {
        return this.subscriptionRepository.findSubsByUserId(userId)
                    .stream()
                    .map(sub -> this.marketMapper.toSubscriptionSymbolDto(sub))
                    .toList();
    }

    @Transactional 
    public void updateSubscruptions(Long userId , List<String> symbolNames) {

        Set<String> symbolNamesSet = new HashSet<>(symbolNames);

        Set<String> currectUsersSymboleNames = subscriptionRepository
                                                .findSubsByUserId(userId)
                                                .stream()
                                                .map(s -> s.getSymbol().getSymbolName())
                                                .collect(Collectors.toSet());
        // Abonements a ajouter 
        Set<String> toAdd  = new HashSet<>(symbolNamesSet);
        // presente deja
        toAdd.removeAll(currectUsersSymboleNames);

        // Abonnement a supprimer
        Set<String> subsToRemove = new HashSet<>(currectUsersSymboleNames);
        // Plus presente
        subsToRemove.removeAll(symbolNamesSet);

        if(!subsToRemove.isEmpty()) {
            subscriptionRepository.deleteSubscriptions(userId, subsToRemove);
        }

        if(!toAdd.isEmpty()) { 
            Set<Subscription> subsToAdd = toAdd.stream()
                                    .map(symbolName -> Subscription.builder()
                                                        .userId(userId)
                                                        .symbol(symbolRepository.getReferenceById(symbolName))
                                                        .build()
                                    )
                                    .collect(Collectors.toSet());
            subscriptionRepository.saveAll(subsToAdd);
        }
    }


  
}
