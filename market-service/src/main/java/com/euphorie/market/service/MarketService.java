package com.euphorie.market.service;

import com.euphorie.market.Mapper.MarketMapper;
import com.euphorie.market.entity.Subscription;
import com.euphorie.market.entity.Symbol;
import com.euphorie.market.model.Asset;
import com.euphorie.market.repository.SymbolRepository;

import jakarta.transaction.Transactional;

import com.euphorie.market.repository.SubscriptionRepository;
import com.euphorie.market.dto.SymbolResponseDto;
import com.euphorie.market.dto.SubscriptionSymbolResponseDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
public  class MarketService {

    private SymbolRepository symbolRepository;
    private SubscriptionRepository subscriptionRepository;
    private MarketMapper marketMapper;

    public MarketService (SymbolRepository symbolRepository,
                          SubscriptionRepository subscruptionRepository,
                          MarketMapper marketMapper
    ) {
        this.symbolRepository = symbolRepository;
        this.subscriptionRepository=subscruptionRepository;
        this.marketMapper = marketMapper;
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



     private final List<Asset> assets = List.of(
        new Asset("AAPL", "Apple"),
        new Asset("MSFT", "Microsoft"),
        new Asset("NVDA", "NVIDIA"),
        new Asset("AMZN", "Amazon"),
        new Asset("TSLA", "Tesla")
    );

    private final Map<String, BigDecimal> prices =
        new ConcurrentHashMap<>();

    public void updatePrice(String symbol, BigDecimal price) {
        prices.put(symbol, price);
    }

    public BigDecimal getPrice(String symbol) {
        return prices.get(symbol);
    }

    public List<Asset> getAssets() {
        return assets;
    }
}
