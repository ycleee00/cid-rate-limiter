package com.example.asset.service;

import com.example.asset.exception.NotificationSendException;
import com.example.asset.exception.RateLimitExceededException;
import com.example.asset.model.CidConfig;
import com.example.asset.repository.CidConfigRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 알림 전송 서비스
 * CID 설정을 DB에서 로드하고, Rate Limiter를 통해 알림을 전송
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final CidRateLimiter cidRateLimiter;
    private final CidConfigRepository cidConfigRepository;

    /**
     * 서비스 초기화 시 CID 설정을 DB에서 로드
     */
    @PostConstruct
    public void init() {
        loadCidConfigs();
    }

    /**
     * DB에서 CID 설정을 주기적으로 로드
     * 초기 지연 5분, 5분 간격으로 실행
     * DB 변경사항이 자동으로 애플리케이션에 반영
     */
    @Scheduled(initialDelay = 300_000, fixedRate = 300_000)
    public void loadCidConfigs() {
        try {
            List<CidConfig> configs = cidConfigRepository.findAll();

            if (configs.isEmpty()) {
                log.warn("DB에 CID 설정이 없습니다.");
                return;
            }

            Map<String, Integer> limits = configs.stream()
                    .collect(Collectors.toMap(
                            CidConfig::getCid,
                            CidConfig::getLimitPerMinute
                    ));

            cidRateLimiter.updateCidLimits(limits);
            log.info("CID 설정 로드 완료: {}개", configs.size());
        } catch (Exception e) {
            log.error("CID 설정 로드 실패", e);
        }
    }

    /**
     * 알림 메시지를 전송
     * Rate Limiter를 통해 사용 가능한 CID를 할당받아 전송을 시도
     *
     * @param message 전송할 알림 메시지
     * @throws RateLimitExceededException 모든 CID의 Rate Limit이 초과된 경우
     * @throws NotificationSendException 알림 전송 중 오류가 발생한 경우
     */
    public void sendNotification(String message) {
        String assignedCid = null;

        try {
            assignedCid = cidRateLimiter.acquireCid();
            sendMessageWithCid(assignedCid, message);
            log.info("알림 전송 성공: CID={}", assignedCid);
        } catch (RateLimitExceededException e) {
            log.warn("Rate limit 초과: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("알림 전송 실패: CID={}", assignedCid, e);
            throw new NotificationSendException("알림 전송 실패: CID=" + assignedCid, e);
        } finally {
            cidRateLimiter.clearThreadLocal();
        }
    }

    /**
     * 지정된 CID를 사용하여 실제 메시지를 전송
     *
     * @param cid 할당된 CID
     * @param message 전송할 메시지
     */
    private void sendMessageWithCid(String cid, String message) {
        log.info("Sending with CID: {}, Message: {}", cid, message);
    }
}
