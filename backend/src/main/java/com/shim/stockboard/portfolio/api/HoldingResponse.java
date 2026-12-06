package com.shim.stockboard.portfolio.api;

import com.shim.stockboard.portfolio.domain.AssetType;
import com.shim.stockboard.portfolio.domain.Currency;
import com.shim.stockboard.portfolio.domain.Holding;

import java.math.BigDecimal;
import java.time.Instant;

public record HoldingResponse(
        Long id,
        AssetType assetType,
        Currency currency,
        String symbol,
        String name,
        BigDecimal quantity,
        BigDecimal averagePrice,
        BigDecimal costBasis,
        Instant createdAt,
        Instant updatedAt
) {
    static HoldingResponse from(Holding holding) {
        return new HoldingResponse(
                holding.getId(),
                holding.getAssetType(),
                holding.currency(),
                holding.getSymbol(),
                holding.getName(),
                holding.getQuantity(),
                holding.getAveragePrice(),
                holding.costBasis(),
                holding.getCreatedAt(),
                holding.getUpdatedAt()
        );
    }
}
