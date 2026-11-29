package com.euphorie.market.client.event;

import java.math.BigDecimal;
import java.time.Instant;

import com.euphorie.market.seed.SymbolName;

public record MarketEvent(
    SymbolName symbol,
    BigDecimal price,
    Instant timestamp
) {}