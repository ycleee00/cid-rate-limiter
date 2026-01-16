package com.example.asset.controller;

import com.example.asset.dto.CidUsageResponse;
import com.example.asset.service.CidRateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CID 사용량 모니터링을 위한 REST API 컨트롤러
 * 현재 CID별 사용량 통계를 조회할 수 있는 엔드포인트를 제공
 */
@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor
public class MonitoringController {

    private final CidRateLimiter cidRateLimiter;

    /**
     * 현재 모든 CID의 사용량 통계를 조회
     * 각 CID별로 현재 사용량과 제한값을 반환
     *
     * @return CID별 사용량 통계 (현재 사용량 / 제한값)
     */
    @GetMapping("/cid-usage")
    public ResponseEntity<CidUsageResponse> getCidUsage() {
        return ResponseEntity.ok(CidUsageResponse.of(cidRateLimiter.getGlobalUsageSummary()));
    }
}
