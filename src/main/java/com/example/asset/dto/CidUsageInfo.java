package com.example.asset.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * CID 사용량 정보 DTO
 * 특정 CID의 현재 사용량, 제한값, 남은 용량, 사용률을 포함
 */
@Getter
@AllArgsConstructor
public class CidUsageInfo {
    private int current;
    private int limit;
    private int remaining;
    private double usageRate;

    /**
     * CID 사용량 정보 객체를 생성
     * 남은 용량과 사용률을 자동으로 계산
     *
     * @param current 현재 사용량
     * @param limit 제한값
     * @return 계산된 정보가 포함된 CidUsageInfo 객체
     */
    public static CidUsageInfo of(int current, int limit) {
        int remaining = Math.max(0, limit - current);
        double usageRate = limit > 0 ? (double) current / limit * 100 : 0;
        return new CidUsageInfo(current, limit, remaining, usageRate);
    }
}
