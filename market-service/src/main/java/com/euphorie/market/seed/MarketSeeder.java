package com.euphorie.market.seed;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.euphorie.market.entity.Symbol;
import com.euphorie.market.repository.SymbolRepository;

@Component
public class MarketSeeder implements CommandLineRunner {

    private final SymbolRepository symbolRepository;

    public MarketSeeder(SymbolRepository symbolRepository) {
        this.symbolRepository = symbolRepository;
    }

    @Override
    public void run(String... args) {

        for (SymbolName s : SymbolName.values()) {

            if (!symbolRepository.existsById(s.name())) {
                Symbol symbol =Symbol.builder()
                    .symbolName(s.name())
                    .name(s.getCompanyName())
                    .build();
                symbolRepository.save(symbol);
            }
        }
    }
}