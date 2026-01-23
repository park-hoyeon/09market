package com._market.market09_api.domain.product;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_stats")
@Getter
public class ProductStats {

    @Id @GeneratedValue
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "view_count", nullable = false)
    private Integer viewCount;

    @Column(name = "wish_count", nullable = false)
    private Integer wishCount;

    @Column(name = "buy_click_count", nullable = false)
    private Integer buyClickCount;

    @Column(name = "review_count", nullable = false)
    private Integer reviewCount;

    @Column(name = "average_score", nullable = false)
    private BigDecimal averageScore;

    @Column(name = "last_aggregated_at")
    private LocalDateTime lastAggregatedAt;

    protected ProductStats() {}

    public static ProductStats create(
            Long productId,
            int viewCount,
            int wishCount,
            int buyClickCount,
            int reviewCount,
            double averageScore,
            LocalDateTime lastAggregatedAt
    ) {
        ProductStats ps = new ProductStats();
        ps.productId = productId;
        ps.viewCount = viewCount;
        ps.wishCount = wishCount;
        ps.buyClickCount = buyClickCount;
        ps.reviewCount = reviewCount;
        ps.averageScore = java.math.BigDecimal.valueOf(averageScore);
        ps.lastAggregatedAt = LocalDateTime.now();
        return ps;
    }
}
