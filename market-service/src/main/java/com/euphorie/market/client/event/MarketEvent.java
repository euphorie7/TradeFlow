package com.euphorie.market.client.event;

import java.math.BigDecimal;
import java.time.Instant;

import com.euphorie.market.seed.SymbolName;
import com.fasterxml.jackson.annotation.JsonAlias;

public record MarketEvent(
    @JsonAlias("S") SymbolName symbol,
    @JsonAlias("p") BigDecimal price,
    @JsonAlias("t") Instant timestamp
) {}