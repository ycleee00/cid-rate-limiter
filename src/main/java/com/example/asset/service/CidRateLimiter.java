package com.example.asset.service;

import com.example.asset.dto.CidCandidate;
import com.example.asset.dto.CidUsageInfo;
import com.example.asset.exception.RateLimitExceededException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * CID 기반 Rate Limiter 컴포넌트
 * 여러 CID의 분당 사용량을 추적하고, 가용 CID를 할당하는 기능을 제공
 * Global 카운터와 ThreadLocal 카운터를 함께 사용하여 동시성을 제어
 */
@Slf4j
@Component
public class CidRateLimiter {

    private static final ThreadLocal<Map<String, AtomicInteger>> threadLocalUsage = ThreadLocal.withInitial(HashMap::new);

    private final ConcurrentHashMap<String, AtomicInteger> globalUsage = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Integer> cidLimits = new ConcurrentHashMap<>();

    /**
     * 1분마다 모든 CID의 사용량을 초기화
     * 매분마다 Rate Limit 카운터를 리셋하여 새로운 분당 할당량을 시작
     */
    @Scheduled(fixedRate = 60_000)
    public void resetUsage() {
        if (!globalUsage.isEmpty()) {
            log.info("1분 사용량 리셋: {}", getGlobalUsageSummary());
        }
        globalUsage.clear();
    }

    /**
     * CID 제한값들을 업데이트
     * DB에서 로드된 CID 설정을 적용하여 Rate Limiter의 제한값을 갱신
     *
     * @param limits CID별 분당 제한값 맵
     */
    public void updateCidLimits(Map<String, Integer> limits) {
        log.info("CID 설정 업데이트: {}", limits);
        cidLimits.clear();
        cidLimits.putAll(limits);
    }

    /**
     * 사용 가능한 CID를 할당
     *
     * 알고리즘:
     * 1. 잔여 용량이 있는 CID 후보들을 필터링
     * 2. 가용 비율(remaining/limit)이 높은 순으로 정렬하여 부하 분산
     * 3. CAS(Compare-And-Set)를 사용하여 원자적으로 카운터 증가
     * 4. 첫 번째 후보가 실패하면 다음 후보로 자동 폴백
     *
     * @return 할당된 CID
     * @throws IllegalStateException CID 설정이 비어있는 경우
     * @throws RateLimitExceededException 모든 CID의 제한이 초과된 경우
     */
    public String acquireCid() {
        if (cidLimits.isEmpty()) {
            throw new IllegalStateException("CID 설정이 비어 있습니다.");
        }

        List<CidCandidate> candidates = cidLimits.entrySet().stream()
                .map(entry -> {
                    String cid = entry.getKey();
                    int limit = entry.getValue();
                    int current = globalUsage
                            .computeIfAbsent(cid, k -> new AtomicInteger(0))
                            .get();
                    return CidCandidate.of(cid, limit, current);
                })
                .filter(c -> c.getRemaining() > 0)
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            log.warn("모든 CID 제한 초과, 현재 사용량: {}", getGlobalUsageSummary());
            throw new RateLimitExceededException("모든 CID가 분당 제한을 초과했습니다.");
        }

        candidates.sort(Comparator.comparingDouble(CidCandidate::getRatio).reversed());

        Map<String, AtomicInteger> threadUsage = threadLocalUsage.get();

        for (CidCandidate candidate : candidates) {
            AtomicInteger usage = globalUsage.get(candidate.getCid());

            while (true) {
                int current = usage.get();
                if (current >= candidate.getLimit()) {
                    log.info("CID {} 제한 도달: {}/{}", candidate.getCid(), current, candidate.getLimit());
                    break;
                }

                if (usage.compareAndSet(current, current + 1)) {
                    threadUsage
                            .computeIfAbsent(candidate.getCid(), k -> new AtomicInteger(0))
                            .incrementAndGet();

                    log.info("CID {} 할당 성공: {}/{} (비율: {})", candidate.getCid(), current + 1, candidate.getLimit(), String.format("%.2f", candidate.getRatio()));
                    return candidate.getCid();
                }
            }
        }

        throw new RateLimitExceededException("모든 CID가 분당 제한을 초과했습니다.");
    }

    /**
     * ThreadLocal에 저장된 사용량 정보를 제거
     * 메모리 누수를 방지하기 위해 요청 처리 완료 후 반드시 호출
     */
    public void clearThreadLocal() {
        threadLocalUsage.remove();
    }

    /**
     * 모든 CID의 전역 사용량 요약 정보를 조회
     *
     * @return CID별 사용량 정보 맵 (현재 사용량, 제한값 포함)
     */
    public Map<String, CidUsageInfo> getGlobalUsageSummary() {
        return cidLimits.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> {
                            String cid = entry.getKey();
                            int limit = entry.getValue();
                            int current = globalUsage
                                    .computeIfAbsent(cid, k -> new AtomicInteger(0))
                                    .get();
                            return CidUsageInfo.of(current, limit);
                        }
                ));
    }

    /**
     * 현재 스레드의 CID 사용량 정보를 조회
     *
     * @return 현재 스레드에서 사용한 CID별 사용 횟수 맵
     */
    public Map<String, Integer> getThreadLocalUsage() {
        Map<String, AtomicInteger> usage = threadLocalUsage.get();
        return usage.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().get()
                ));
    }
}
