package com._market.market09_api.domain.product;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Getter
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long id;

    @Column(name = "influencer_id", nullable = false)
    private Long influencerId;

    @Column(name = "category_id", nullable = false)
    private Integer categoryId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "summary")
    private String summary;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "sale_price", nullable = false)
    private Integer salePrice;

    @Column(name = "original_price")
    private Integer originalPrice;

    @Column(name = "external_purchase_url", columnDefinition = "TEXT", nullable = false)
    private String externalPurchaseUrl;

    @Column(name = "sale_start_at")
    private LocalDateTime saleStartAt;

    @Column(name = "sale_end_at")
    private LocalDateTime saleEndAt;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Product() {}

    //==생성 메서드==//
    public static Product create(
            Long influencerId,
            Integer categoryId,
            String name,
            String summary,
            String thumbnailUrl,
            Integer salePrice,
            Integer originalPrice,
            String externalPurchaseUrl,
            LocalDateTime saleStartAt,
            LocalDateTime saleEndAt,
            String status
    ){
        Product p = new Product();
        p.influencerId = influencerId;
        p.categoryId = categoryId;
        p.name = name;
        p.summary = summary;
        p.thumbnailUrl = thumbnailUrl;
        p.salePrice = salePrice;
        p.originalPrice = originalPrice;
        p.externalPurchaseUrl = externalPurchaseUrl;
        p.saleStartAt = saleStartAt;
        p.saleEndAt = saleEndAt;
        p.status = status;
        p.createdAt = LocalDateTime.now();
        p.updatedAt = LocalDateTime.now();
        return p;
    }
}
