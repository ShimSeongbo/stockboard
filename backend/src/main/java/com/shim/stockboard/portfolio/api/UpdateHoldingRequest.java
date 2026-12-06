package com.shim.stockboard.portfolio.api;

import com.shim.stockboard.portfolio.application.HoldingCommands;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** 종목(자산 유형, 코드)은 바꿀 수 없다. 바꾸려면 삭제 후 새로 등록한다. */
public record UpdateHoldingRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull @Positive @Digits(integer = 20, fraction = 8) BigDecimal quantity,
        @NotNull @PositiveOrZero @Digits(integer = 20, fraction = 8) BigDecimal averagePrice
) {
    HoldingCommands.Update toCommand() {
        return new HoldingCommands.Update(name, quantity, averagePrice);
    }
}
