package com.euphorie.market.client;


import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;

import com.euphorie.market.client.event.MarketEvent;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.util.retry.Retry;
import jakarta.annotation.PostConstruct;
import com.euphorie.market.seed.SymbolName;

@Component
public class CuckooTradeClient {

    private final WebClient webClient;

    private final Map<SymbolName, Sinks.Many<MarketEvent>> sinks =
    new ConcurrentHashMap<>();

    public CuckooTradeClient(WebClient.Builder builder) {
        this.webClient = builder
                        .baseUrl("https://cuckootrade.com")
                        .build();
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
                    data -> this.getSink(data.symbol()).tryEmitNext((MarketEvent) data),
                    error -> System.err.println("Erreur SSE : " + error)
                );

    }




}