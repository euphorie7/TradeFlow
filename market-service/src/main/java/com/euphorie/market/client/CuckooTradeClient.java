package com.euphorie.market.client;


import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;

import com.euphorie.market.client.event.MarketEvent;
import com.euphorie.market.dto.CuckooBarDto;
import com.euphorie.market.dto.CuckooHistoryResponseDto;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.util.retry.Retry;
import jakarta.annotation.PostConstruct;
import com.euphorie.market.seed.SymbolName;

import org.springframework.web.client.RestClient;

@Component
public class CuckooTradeClient {

    private final WebClient webClient;
    
    private final Map<SymbolName, Sinks.Many<MarketEvent>> sinks =
    new ConcurrentHashMap<>();

    private final RestClient restClient = RestClient.create(
        "https://cuckootrade.com/api/v1/polygon"
    );

    public CuckooTradeClient(WebClient.Builder builder) {
        this.webClient = builder
                        .baseUrl("https://cuckootrade.com")
                        .build();
    }

    public List<CuckooBarDto> getHistoryBySymbolNameAndTimeStamp(SymbolName symbolName,
         Long timestamp) {
            
            long from = timestamp - 5 * 60_000L;

            CuckooHistoryResponseDto response = restClient.get()
                .uri("/v2/aggs/ticker/{symbol}/range/1/minute/{from}/{to}",
                    symbolName , from , timestamp
                )
                .retrieve()
                .body(CuckooHistoryResponseDto.class);
            
            if (response == null || response.getResults() == null) {
                return List.of();
            }

            return  response.getResults();

    }

    private Sinks.Many<MarketEvent> getSink(SymbolName symbol) {
        return sinks.computeIfAbsent(symbol,
            key -> Sinks.many().replay().latest());
    }

    public Flux<MarketEvent> getFluxBySymbolName(SymbolName symbol) {
        return this.getSink(symbol).asFlux();
    }



    @PostConstruct
    public void connect() {
        webClient.get()
                .uri("/api/v1/stream?symbols=AAPL,MSFT,NVDA&clock=demo")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(
                    new org.springframework.core.ParameterizedTypeReference<
                        ServerSentEvent<MarketEvent>>() {}
                )
                .filter(event -> "tick".equals(event.event()))
                .map(event -> event.data())
                       // Reconnexion après une fermeture normale
                .repeatWhen(repeat -> repeat.delayElements(Duration.ofSeconds(5)))
                .doOnError(error -> System.out.println("Erreur détectée"))
                // Reconnexion après une erreur
                .retryWhen(
                    Retry.backoff(Long.MAX_VALUE, Duration.ofSeconds(5))
                        .maxBackoff(Duration.ofMinutes(1))
                )
                .subscribe(
                    data -> {
                        System.out.println(data);
                        this.getSink(data.symbol()).tryEmitNext((MarketEvent) data);
                    },
                    error -> {
                        System.err.println("Erreur SSE : " + error);
                        error.printStackTrace();
                    }
                );

    }




}