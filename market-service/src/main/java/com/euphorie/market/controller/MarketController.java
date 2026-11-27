package com.euphorie.market.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.euphorie.market.dto.SubscriptionSymbolResponseDto;
import com.euphorie.market.dto.SymbolResponseDto;
import com.euphorie.market.service.MarketService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;



@RestController
@RequestMapping("/markets")
public class MarketController {

    private final MarketService marketService;

    public MarketController(MarketService marketService) {
        this.marketService = marketService;
    }

    @GetMapping("/symbols")
    public List<SymbolResponseDto> getAllSymbols() {
        return marketService.getAllSymbols();
    }

    @GetMapping("/subscriptions")
    public List<SubscriptionSymbolResponseDto> getSubscriptions(
            @AuthenticationPrincipal(expression = "subject") String userId) {

        return marketService.getSubsByUserId(Long.valueOf(userId));
    }

    @PutMapping("/updateSubs")
    public ResponseEntity<Void> updateSubscriptions(
            @AuthenticationPrincipal(expression = "subject") String userId,
            @RequestBody List<String> symbolNames) {

        marketService.updateSubscruptions(Long.valueOf(userId), symbolNames);

        return ResponseEntity.noContent().build();
    }
}
