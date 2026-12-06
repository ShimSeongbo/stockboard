package com.shim.stockboard.portfolio.domain;

/**
 * 자산 유형. 유형마다 거래 통화가 정해져 있어 통화를 따로 저장하지 않는다.
 */
public enum AssetType {
    KR_STOCK(Currency.KRW),
    US_STOCK(Currency.USD),
    CRYPTO(Currency.KRW); // 업비트 원화 마켓 기준

    private final Currency currency;

    AssetType(Currency currency) {
        this.currency = currency;
    }

    public Currency currency() {
        return currency;
    }
}
