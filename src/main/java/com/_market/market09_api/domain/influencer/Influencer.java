package com._market.market09_api.domain.influencer;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "influencer")
@Getter
public class Influencer {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "influencer_id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "profile_image_url", columnDefinition = "TEXT")
    private String profileImageUrl;

    @Column(name = "bio")
    private String bio;

    @Column(name = "grade")
    private String grade; // enum 매핑은 나중에 Enum 클래스로 바꿔도 됨

    @Column(name = "verified", nullable = false)
    private Boolean verified;

    @Column(name = "follower_count", nullable = false)
    private Integer followerCount;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Influencer() {}
}
