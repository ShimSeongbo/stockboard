package com.shim.stockboard.portfolio.application;

public class HoldingNotFoundException extends RuntimeException {

    public HoldingNotFoundException(Long id) {
        super("보유 종목을 찾을 수 없습니다. id=" + id);
    }
}
