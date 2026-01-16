package com.example.asset.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * CID 설정 엔티티
 * 각 CID의 분당 제한값을 저장하는 DB 테이블과 매핑
 */
@Getter
@Entity
@Table(name = "cid_config")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CidConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cid")
    private String cid;

    @Column(name = "limit_per_minute")
    private Integer limitPerMinute;

    /**
     * CidConfig 생성자
     *
     * @param cid CID 식별자
     * @param limitPerMinute 분당 제한값
     */
    @Builder
    public CidConfig(String cid, Integer limitPerMinute) {
        this.cid = cid;
        this.limitPerMinute = limitPerMinute;
    }
}
