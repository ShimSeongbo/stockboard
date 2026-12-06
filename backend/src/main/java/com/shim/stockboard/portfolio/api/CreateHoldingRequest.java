package com.shim.stockboard.portfolio.api;

import com.shim.stockboard.portfolio.application.HoldingCommands;
import com.shim.stockboard.portfolio.domain.AssetType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateHoldingRequest(
        @NotNull AssetType assetType,
        @NotBlank @Size(max = 30) String symbol,
        @NotBlank @Size(max = 100) String name,
        @NotNull @Positive @Digits(integer = 20, fraction = 8) BigDecimal quantity,
        @NotNull @PositiveOrZero @Digits(integer = 20, fraction = 8) BigDecimal averagePrice
) {
    HoldingCommands.Create toCommand() {
        return new HoldingCommands.Create(assetType, symbol, name, quantity, averagePrice);
    }
}
