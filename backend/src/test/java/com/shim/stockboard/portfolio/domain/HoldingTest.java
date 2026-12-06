package com.shim.stockboard.portfolio.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HoldingTest {

    @Test
    void 매입금액은_수량_곱하기_평균단가() {
        Holding holding = Holding.create(AssetType.CRYPTO, "krw-btc", "비트코인",
                new BigDecimal("0.05"), new BigDecimal("140000000"));

        assertThat(holding.costBasis()).isEqualByComparingTo("7000000");
    }

    @Test
    void 종목코드는_공백을_제거하고_대문자로_저장() {
        Holding holding = Holding.create(AssetType.US_STOCK, "  aapl ", "Apple",
                BigDecimal.ONE, new BigDecimal("230.50"));

        assertThat(holding.getSymbol()).isEqualTo("AAPL");
    }

    @Test
    void 통화는_자산유형에서_결정() {
        Holding us = Holding.create(AssetType.US_STOCK, "AAPL", "Apple", BigDecimal.ONE, BigDecimal.TEN);
        Holding kr = Holding.create(AssetType.KR_STOCK, "005930", "삼성전자", BigDecimal.ONE, BigDecimal.TEN);

        assertThat(us.currency()).isEqualTo(Currency.USD);
        assertThat(kr.currency()).isEqualTo(Currency.KRW);
    }

    @Test
    void 수량이_0이하면_생성할_수_없다() {
        assertThatThrownBy(() -> Holding.create(AssetType.KR_STOCK, "005930", "삼성전자",
                BigDecimal.ZERO, BigDecimal.TEN))
                .isInstanceOf(InvalidHoldingException.class);
    }

    @Test
    void 평균단가가_음수면_변경할_수_없다() {
        Holding holding = Holding.create(AssetType.KR_STOCK, "005930", "삼성전자", BigDecimal.ONE, BigDecimal.TEN);

        assertThatThrownBy(() -> holding.changePosition(BigDecimal.ONE, new BigDecimal("-1")))
                .isInstanceOf(InvalidHoldingException.class);
    }
}
