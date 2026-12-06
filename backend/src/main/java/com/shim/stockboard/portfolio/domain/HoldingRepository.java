package com.shim.stockboard.portfolio.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HoldingRepository extends JpaRepository<Holding, Long> {

    boolean existsByAssetTypeAndSymbol(AssetType assetType, String symbol);

    List<Holding> findAllByOrderByAssetTypeAscSymbolAsc();
}
