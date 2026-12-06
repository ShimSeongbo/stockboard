package com.shim.stockboard.portfolio.domain;

/** 보유 종목의 불변 조건(수량 > 0, 평균 단가 >= 0 등)을 어겼을 때 */
public class InvalidHoldingException extends RuntimeException {

    public InvalidHoldingException(String message) {
        super(message);
    }
}
