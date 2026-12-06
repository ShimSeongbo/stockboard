package com.shim.stockboard.portfolio.application;

import com.shim.stockboard.portfolio.domain.AssetType;

import java.math.BigDecimal;

/**
 * 서비스 계층의 입력. API 요청 DTO 와 분리해, 웹 계층이 바뀌어도 서비스는 영향받지 않게 한다.
 */
public final class HoldingCommands {

    private HoldingCommands() {
    }

    public record Create(AssetType assetType, String symbol, String name,
                         BigDecimal quantity, BigDecimal averagePrice) {
    }

    public record Update(String name, BigDecimal quantity, BigDecimal averagePrice) {
    }
}
