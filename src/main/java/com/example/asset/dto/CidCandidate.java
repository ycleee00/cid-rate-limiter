package com.example.asset.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * CID 후보 정보 DTO
 * Rate Limiter가 CID를 할당할 때 사용
 * 남은 비율(ratio)을 기준으로 정렬하여 부하를 분산
 */
@Getter
@AllArgsConstructor
public class CidCandidate {
    private String cid;
    private int limit;
    private int current;
    private int remaining;
    private double ratio;   // 남은 비율(0.0 ~ 1.0)

    /**
     * CID 후보 객체를 생성
     * 남은 용량과 비율을 자동으로 계산
     *
     * @param cid CID 식별자
     * @param limit 제한값
     * @param current 현재 사용량
     * @return 계산된 정보가 포함된 CidCandidate 객체
     */
    public static CidCandidate of(String cid, int limit, int current) {
        int remaining = Math.max(0, limit - current);
        double ratio = limit > 0 ? (double) remaining / limit : 0;
        return new CidCandidate(cid, limit, current, remaining, ratio);
    }
}
