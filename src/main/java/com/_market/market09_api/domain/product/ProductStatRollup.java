package com._market.market09_api.domain.product;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_stat_rollups")
@Getter
public class ProductStatRollup {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rollup_id")
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "base_hour", nullable = false)
    private LocalDateTime baseHour;

    @Column(name = "view_delta", nullable = false)
    private Integer viewDelta;

    @Column(name = "wish_delta", nullable = false)
    private Integer wishDelta;

    @Column(name = "buy_click_delta", nullable = false)
    private Integer buyClickDelta;

    @Column(name = "review_delta", nullable = false)
    private Integer reviewDelta;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected ProductStatRollup() {}

    public static ProductStatRollup create(Long productId, LocalDateTime baseHour,
                                           int viewDelta, int wishDelta, int buyClickDelta, int reviewDelta) {
        ProductStatRollup r = new ProductStatRollup();
        r.productId = productId;
        r.baseHour = baseHour;
        r.viewDelta = viewDelta;
        r.wishDelta = wishDelta;
        r.buyClickDelta = buyClickDelta;
        r.reviewDelta = reviewDelta;
        r.createdAt = LocalDateTime.now();
        return r;
    }
}