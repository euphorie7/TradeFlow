package com.euphorie.market.client;


import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;

import com.euphorie.market.service.MarketService;
import java.time.Duration;
import reactor.util.retry.Retry;
import jakarta.annotation.PostConstruct;


@Component
public class CuckooTradeClient {

    private final MarketService marketService;
    private final WebClient webClient;

    public CuckooTradeClient(MarketService marketService , WebClient.Builder builder) {
        this.marketService = marketService;
        this.webClient = builder
                        .baseUrl("https://cuckootrade.com")
                        .build();
    }

    //@PostConstruct
    // public void connect() {
    //     webClient.get()
    //             .uri("/api/v1/stream?symbols=AAPL,MSFT,NVDA&clock=demo")
    //             .accept(MediaType.TEXT_EVENT_STREAM)
    //             .retrieve()
    //             .bodyToFlux(
    //                 new org.springframework.core.ParameterizedTypeReference<
    //                     ServerSentEvent<String>>() {}
    //             )
    //             .filter(event -> "tick".equals(event.event()))
    //             .map(event -> event.data())
    //                    // Reconnexion après une fermeture normale
    //             .repeatWhen(repeat -> repeat.delayElements(Duration.ofSeconds(5)))

    //             // Reconnexion après une erreur
    //             .retryWhen(
    //                 Retry.backoff(Long.MAX_VALUE, Duration.ofSeconds(5))
    //                     .maxBackoff(Duration.ofMinutes(1))
    //             )
    //             .subscribe(
    //                 data -> System.out.println("Prix reçu : " + data),
    //                 error -> System.err.println("Erreur SSE : " + error)
    //             );

    // }




}