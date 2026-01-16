package com.example.asset.controller;

import com.example.asset.dto.NotificationRequest;
import com.example.asset.dto.NotificationResponse;
import com.example.asset.exception.RateLimitExceededException;
import com.example.asset.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 알림 전송을 처리하는 REST API 컨트롤러
 * CID 기반 Rate Limiting을 적용한 알림 전송 기능을 제공
 */
@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 알림 메시지를 전송
     * CID Rate Limiter를 통해 사용 가능한 CID를 할당받아 알림을 전송
     *
     * @param request 알림 전송 요청 객체 (메시지 포함)
     * @return 성공 시 200 OK와 성공 메시지,
     *         Rate Limit 초과 시 429 Too Many Requests,
     *         내부 오류 시 500 Internal Server Error
     */
    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(@RequestBody @Valid NotificationRequest request) {
        try {
            notificationService.sendNotification(request.getMessage());
            return ResponseEntity.ok(NotificationResponse.success("알림이 전송되었습니다."));
        } catch (RateLimitExceededException e) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(NotificationResponse.error("RATE_LIMIT_EXCEEDED", e.getMessage()));
        } catch (Exception e) {
            log.error("알림 전송 중 오류 발생", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(NotificationResponse.error("INTERNAL_ERROR", "알림 전송 중 오류가 발생했습니다."));
        }
    }
}
