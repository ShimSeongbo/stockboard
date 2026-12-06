CREATE TABLE holding
(
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    asset_type    VARCHAR(20)    NOT NULL,
    symbol        VARCHAR(30)    NOT NULL,
    name          VARCHAR(100)   NOT NULL,
    quantity      NUMERIC(28, 8) NOT NULL,
    average_price NUMERIC(28, 8) NOT NULL,
    created_at    TIMESTAMPTZ    NOT NULL,
    updated_at    TIMESTAMPTZ    NOT NULL,

    CONSTRAINT uk_holding_asset_type_symbol UNIQUE (asset_type, symbol),
    CONSTRAINT ck_holding_asset_type CHECK (asset_type IN ('KR_STOCK', 'US_STOCK', 'CRYPTO')),
    CONSTRAINT ck_holding_quantity CHECK (quantity > 0),
    CONSTRAINT ck_holding_average_price CHECK (average_price >= 0)
);

COMMENT ON TABLE holding IS '보유 종목';
COMMENT ON COLUMN holding.symbol IS '종목 코드 (예: 005930, AAPL, KRW-BTC)';
COMMENT ON COLUMN holding.quantity IS '보유 수량 (암호화폐는 소수점 8자리까지)';
COMMENT ON COLUMN holding.average_price IS '평균 매수 단가 (자산 유형의 통화 기준)';
