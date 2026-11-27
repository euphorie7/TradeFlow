package com.euphorie.market.seed;

public enum SymbolName {

    AAPL("Apple"),
    MSFT("Microsoft"),
    NVDA("NVIDIA"),
    AMZN("Amazon"),
    GOOGL("Alphabet"),
    META("Meta"),
    TSLA("Tesla"),
    AMD("AMD"),
    INTC("Intel"),
    NFLX("Netflix"),
    ORCL("Oracle"),
    IBM("IBM"),
    ADBE("Adobe"),
    CRM("Salesforce"),
    JPM("JPMorgan"),
    V("Visa"),
    MA("Mastercard"),
    WMT("Walmart"),
    KO("Coca-Cola"),
    DIS("Disney");

    private final String companyName;

    SymbolName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyName() {
        return companyName;
    }
}
