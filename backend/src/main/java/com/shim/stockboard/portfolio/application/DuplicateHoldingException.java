package com.shim.stockboard.portfolio.application;

import com.shim.stockboard.portfolio.domain.AssetType;

public class DuplicateHoldingException extends RuntimeException {

    public DuplicateHoldingException(AssetType assetType, String symbol) {
        super("이미 등록된 종목입니다. " + assetType + " " + symbol);
    }
}
