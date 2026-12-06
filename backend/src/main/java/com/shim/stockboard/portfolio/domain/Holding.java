package com.shim.stockboard.portfolio.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

/**
 * 보유 종목. setter 를 열지 않고, 상태 변경은 의미 있는 메서드로만 한다.
 */
@Entity
@Table(name = "holding")
public class Holding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "asset_type", nullable = false, length = 20)
    private AssetType assetType;

    @Column(nullable = false, length = 30)
    private String symbol;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, precision = 28, scale = 8)
    private BigDecimal quantity;

    @Column(name = "average_price", nullable = false, precision = 28, scale = 8)
    private BigDecimal averagePrice;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Holding() {
        // JPA 전용
    }

    private Holding(AssetType assetType, String symbol, String name, BigDecimal quantity, BigDecimal averagePrice) {
        this.assetType = Objects.requireNonNull(assetType, "assetType");
        this.symbol = normalizeSymbol(symbol);
        this.name = requireText(name, "name");
        applyPosition(quantity, averagePrice);
    }

    public static Holding create(AssetType assetType, String symbol, String name,
                                 BigDecimal quantity, BigDecimal averagePrice) {
        return new Holding(assetType, symbol, name, quantity, averagePrice);
    }

    /** 수량과 평균 단가를 함께 바꾼다. 둘은 항상 같이 움직이는 값이다. */
    public void changePosition(BigDecimal quantity, BigDecimal averagePrice) {
        applyPosition(quantity, averagePrice);
    }

    private void applyPosition(BigDecimal quantity, BigDecimal averagePrice) {
        Objects.requireNonNull(quantity, "quantity");
        Objects.requireNonNull(averagePrice, "averagePrice");
        if (quantity.signum() <= 0) {
            throw new InvalidHoldingException("수량은 0보다 커야 합니다.");
        }
        if (averagePrice.signum() < 0) {
            throw new InvalidHoldingException("평균 단가는 0 이상이어야 합니다.");
        }
        this.quantity = quantity;
        this.averagePrice = averagePrice;
    }

    public void rename(String name) {
        this.name = requireText(name, "name");
    }

    /** 매입 금액 = 수량 × 평균 단가 (통화는 {@link #currency()}) */
    public BigDecimal costBasis() {
        return quantity.multiply(averagePrice);
    }

    public Currency currency() {
        return assetType.currency();
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public static String normalizeSymbol(String symbol) {
        return requireText(symbol, "symbol").toUpperCase(Locale.ROOT);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidHoldingException(field + " 은(는) 비어 있을 수 없습니다.");
        }
        return value.strip();
    }

    public Long getId() { return id; }
    public AssetType getAssetType() { return assetType; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public BigDecimal getQuantity() { return quantity; }
    public BigDecimal getAveragePrice() { return averagePrice; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
