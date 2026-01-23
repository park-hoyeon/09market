package com._market.market09_api.repository.home;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.hibernate.type.descriptor.java.CoercionHelper.toDouble;
import static org.hibernate.type.descriptor.java.CoercionHelper.toLong;
import static org.springframework.expression.common.ExpressionUtils.toInt;

@Repository
@RequiredArgsConstructor
public class HomeRepository {

    private final EntityManager em;
    /**
     * HOME popular 조회
     * - products + product_stats 조인
     * - OPEN 상품만
     * - 평균평점 desc, 조회수 desc 정렬
     */
    public List<PopularCard> findPopular(int size){
        String sql = """
            SELECT
              p.product_id,
              p.influencer_id,
              p.category_id,
              p.name,
              p.thumbnail_url,
              p.sale_price,
              p.sale_start_at,
              p.sale_end_at,
              COALESCE(ps.view_count, 0) AS view_count,
              COALESCE(ps.wish_count, 0) AS wish_count,
              COALESCE(ps.buy_click_count, 0) AS buy_click_count,
              COALESCE(ps.review_count, 0) AS review_count,
              COALESCE(ps.average_score, 0) AS average_score
            FROM products p
            LEFT JOIN product_stats ps
              ON p.product_id = ps.product_id
            WHERE p.status = 'OPEN'
            ORDER BY
              COALESCE(ps.average_score, 0) DESC,
              COALESCE(ps.view_count, 0) DESC
            LIMIT :size
        """;

        Query query = em.createNativeQuery(sql);
        query.setParameter("size", size);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<PopularCard> result = new ArrayList<>();
        for (Object[] r : rows) {
            result.add(mapPopularCard(r));
        }
        return result;
    }

    private PopularCard mapPopularCard(Object[] r){

        Long productId = toLong(r[0]);
        Long influencerId = toLong(r[1]);
        Integer categoryId = toInt(r[2]);

        String name = (String) r[3];
        String thumbnailUrl = (String) r[4];
        Integer salePrice = toIntNullable(r[5]);

        LocalDateTime saleStartAt = toLocalDateTime(r[6]);
        LocalDateTime saleEndAt = toLocalDateTime(r[7]);

        Integer viewCount = toInt(r[8]);
        Integer wishCount = toInt(r[9]);
        Integer buyClickCount = toInt(r[10]);
        Integer reviewCount = toInt(r[11]);

        Double averageScore = toDouble(r[12]);

        return new PopularCard(
                productId, influencerId, categoryId,
                name, thumbnailUrl, salePrice,
                saleStartAt, saleEndAt,
                viewCount, wishCount, buyClickCount, reviewCount,
                averageScore
        );
    }

    public static class PopularCard {
        public final Long productId;
        public final Long influencerId;
        public final Integer categoryId;

        public final String name;
        public final String thumbnailUrl;
        public final Integer salePrice;

        public final LocalDateTime saleStartAt;
        public final LocalDateTime saleEndAt;

        public final Integer viewCount;
        public final Integer wishCount;
        public final Integer buyClickCount;
        public final Integer reviewCount;

        public final Double averageScore;

        public PopularCard(
                Long productId,
                Long influencerId,
                Integer categoryId,
                String name,
                String thumbnailUrl,
                Integer salePrice,
                LocalDateTime saleStartAt,
                LocalDateTime saleEndAt,
                Integer viewCount,
                Integer wishCount,
                Integer buyClickCount,
                Integer reviewCount,
                Double averageScore
        ) {
            this.productId = productId;
            this.influencerId = influencerId;
            this.categoryId = categoryId;
            this.name = name;
            this.thumbnailUrl = thumbnailUrl;
            this.salePrice = salePrice;
            this.saleStartAt = saleStartAt;
            this.saleEndAt = saleEndAt;
            this.viewCount = viewCount;
            this.wishCount = wishCount;
            this.buyClickCount = buyClickCount;
            this.reviewCount = reviewCount;
            this.averageScore = averageScore;
        }
    }

    private Long toLong(Object v) {
        return (v == null) ? null : ((Number) v).longValue();
    }

    private Integer toInt(Object v) {
        return (v == null) ? 0 : ((Number) v).intValue();
    }

    private Integer toIntNullable(Object v) {
        return (v == null) ? null : ((Number) v).intValue();
    }

    private Double toDouble(Object v) {
        if (v == null) return 0.0;
        if (v instanceof BigDecimal bd) return bd.doubleValue();
        return ((Number) v).doubleValue();
    }

    private LocalDateTime toLocalDateTime(Object v) {
        if (v == null) return null;
        if (v instanceof Timestamp ts) return ts.toLocalDateTime();
        if (v instanceof LocalDateTime ldt) return ldt;
        return LocalDateTime.parse(v.toString().replace(" ", "T"));
    }

    // find Trending
    public static class TrendingCard {
        public final Long productId;
        public final Long influencerId;
        public final Integer categoryId;

        public final String name;
        public final String thumbnailUrl;
        public final Integer salePrice;

        public final LocalDateTime saleStartAt;
        public final LocalDateTime saleEndAt;

        public final Integer viewDelta;
        public final Integer wishDelta;
        public final Integer buyClickDelta;
        public final Integer reviewDelta;

        public final Double trendScore;

        public TrendingCard(
                Long productId, Long influencerId, Integer categoryId,
                String name, String thumbnailUrl, Integer salePrice,
                LocalDateTime saleStartAt, LocalDateTime saleEndAt,
                Integer viewDelta, Integer wishDelta, Integer buyClickDelta, Integer reviewDelta,
                Double trendScore
        ) {
            this.productId = productId;
            this.influencerId = influencerId;
            this.categoryId = categoryId;
            this.name = name;
            this.thumbnailUrl = thumbnailUrl;
            this.salePrice = salePrice;
            this.saleStartAt = saleStartAt;
            this.saleEndAt = saleEndAt;
            this.viewDelta = viewDelta;
            this.wishDelta = wishDelta;
            this.buyClickDelta = buyClickDelta;
            this.reviewDelta = reviewDelta;
            this.trendScore = trendScore;
        }
    }

    public List<TrendingCard> findTrending(int size, int hours){
        // 최근 N시간(base_hour 기준) rollup을 합산해서 trend_score로 정렬
        // 가중치는 "나중에 기획 내용으로" 바꾸기 (지금은 임시 기본값)
        String sql = """
        SELECT
          p.product_id,
          p.influencer_id,
          p.category_id,
          p.name,
          p.thumbnail_url,
          p.sale_price,
          p.sale_start_at,
          p.sale_end_at,

          COALESCE(SUM(r.view_delta), 0) AS view_delta_sum,
          COALESCE(SUM(r.wish_delta), 0) AS wish_delta_sum,
          COALESCE(SUM(r.buy_click_delta), 0) AS buy_click_delta_sum,
          COALESCE(SUM(r.review_delta), 0) AS review_delta_sum,

          (
            COALESCE(SUM(r.view_delta), 0) * 0.05
            + COALESCE(SUM(r.wish_delta), 0) * 2
            + COALESCE(SUM(r.buy_click_delta), 0) * 3
            + COALESCE(SUM(r.review_delta), 0) * 5
          ) AS trend_score
        FROM products p
        LEFT JOIN product_stat_rollups r
          ON p.product_id = r.product_id
         AND r.base_hour >= DATE_FORMAT(NOW() - INTERVAL :hours HOUR, '%Y-%m-%d %H:00:00')
        WHERE p.status = 'OPEN'
        GROUP BY
          p.product_id, p.influencer_id, p.category_id,
          p.name, p.thumbnail_url, p.sale_price, p.sale_start_at, p.sale_end_at
        ORDER BY trend_score DESC
        LIMIT :size
    """;

        Query query = em.createNativeQuery(sql);
        query.setParameter("hours", hours);
        query.setParameter("size", size);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<TrendingCard> result = new ArrayList<>();
        for (Object[] r : rows) {
            result.add(mapTrendingCard(r));
        }
        return result;
    }

    private TrendingCard mapTrendingCard(Object[] r) {
        Long productId = toLong(r[0]);
        Long influencerId = toLong(r[1]);
        Integer categoryId = toInt(r[2]);

        String name = (String) r[3];
        String thumbnailUrl = (String) r[4];
        Integer salePrice = toIntNullable(r[5]);

        LocalDateTime saleStartAt = toLocalDateTime(r[6]);
        LocalDateTime saleEndAt = toLocalDateTime(r[7]);

        Integer viewDelta = toInt(r[8]);
        Integer wishDelta = toInt(r[9]);
        Integer buyClickDelta = toInt(r[10]);
        Integer reviewDelta = toInt(r[11]);

        Double trendScore = toDouble(r[12]);

        return new TrendingCard(
                productId, influencerId, categoryId,
                name, thumbnailUrl, salePrice,
                saleStartAt, saleEndAt,
                viewDelta, wishDelta, buyClickDelta, reviewDelta,
                trendScore
        );
    }

    public static class VerifiedNewCard {
        public final Long productId;
        public final Long influencerId;
        public final Integer categoryId;

        public final String name;
        public final String thumbnailUrl;
        public final Integer salePrice;

        public final LocalDateTime saleStartAt;
        public final LocalDateTime saleEndAt;

        public final Integer viewCount;
        public final Integer wishCount;
        public final Integer buyClickCount;
        public final Integer reviewCount;
        public final Double averageScore;

        public VerifiedNewCard(
                Long productId, Long influencerId, Integer categoryId,
                String name, String thumbnailUrl, Integer salePrice,
                LocalDateTime saleStartAt, LocalDateTime saleEndAt,
                Integer viewCount, Integer wishCount, Integer buyClickCount, Integer reviewCount,
                Double averageScore
        ) {
            this.productId = productId;
            this.influencerId = influencerId;
            this.categoryId = categoryId;
            this.name = name;
            this.thumbnailUrl = thumbnailUrl;
            this.salePrice = salePrice;
            this.saleStartAt = saleStartAt;
            this.saleEndAt = saleEndAt;
            this.viewCount = viewCount;
            this.wishCount = wishCount;
            this.buyClickCount = buyClickCount;
            this.reviewCount = reviewCount;
            this.averageScore = averageScore;
        }
    }

    public List<VerifiedNewCard> findVerifiedNew(int size) {

        String sql = """
        SELECT
          p.product_id,
          p.influencer_id,
          p.category_id,
          p.name,
          p.thumbnail_url,
          p.sale_price,
          p.sale_start_at,
          p.sale_end_at,

          COALESCE(ps.view_count, 0) AS view_count,
          COALESCE(ps.wish_count, 0) AS wish_count,
          COALESCE(ps.buy_click_count, 0) AS buy_click_count,
          COALESCE(ps.review_count, 0) AS review_count,
          COALESCE(ps.average_score, 0) AS average_score
        FROM products p
        JOIN influencer i
          ON p.influencer_id = i.influencer_id
        LEFT JOIN product_stats ps
          ON p.product_id = ps.product_id
        WHERE p.status = 'OPEN'
          AND i.verified = 1
        ORDER BY p.created_at DESC
        LIMIT :size
    """;

        Query query = em.createNativeQuery(sql);
        query.setParameter("size", size);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        List<VerifiedNewCard> result = new ArrayList<>();
        for (Object[] r : rows) {
            result.add(mapVerifiedNewCard(r));
        }
        return result;
    }

    private VerifiedNewCard mapVerifiedNewCard(Object[] r) {
        Long productId = toLong(r[0]);
        Long influencerId = toLong(r[1]);
        Integer categoryId = toInt(r[2]);

        String name = (String) r[3];
        String thumbnailUrl = (String) r[4];
        Integer salePrice = toIntNullable(r[5]);

        LocalDateTime saleStartAt = toLocalDateTime(r[6]);
        LocalDateTime saleEndAt = toLocalDateTime(r[7]);

        Integer viewCount = toInt(r[8]);
        Integer wishCount = toInt(r[9]);
        Integer buyClickCount = toInt(r[10]);
        Integer reviewCount = toInt(r[11]);
        Double averageScore = toDouble(r[12]);

        return new VerifiedNewCard(
                productId, influencerId, categoryId,
                name, thumbnailUrl, salePrice,
                saleStartAt, saleEndAt,
                viewCount, wishCount, buyClickCount, reviewCount,
                averageScore
        );
    }


}
