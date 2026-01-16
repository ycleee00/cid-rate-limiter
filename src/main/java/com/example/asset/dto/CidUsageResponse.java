package com.example.asset.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * CID 사용량 조회 응답 DTO
 * 모니터링 API를 통해 현재 CID 사용량 정보를 반환
 */
@Getter
@AllArgsConstructor
public class CidUsageResponse {
    private Map<String, CidUsageInfo> usage;
    private LocalDateTime timestamp;

    /**
     * CID 사용량 응답 객체를 생성
     *
     * @param usage CID별 사용량 정보 맵
     * @return 현재 타임스탬프가 포함된 응답 객체
     */
    public static CidUsageResponse of(Map<String, CidUsageInfo> usage) {
        return new CidUsageResponse(usage, LocalDateTime.now());
    }
}
