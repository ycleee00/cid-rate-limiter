package com.example.asset.exception;

/**
 * Rate Limit 초과 예외
 * 모든 CID의 분당 제한이 초과되었을 때 발생
 */
public class RateLimitExceededException extends RuntimeException {
    /**
     * 지정된 메시지로 예외를 생성
     *
     * @param message 예외 메시지
     */
    public RateLimitExceededException(String message) {
        super(message);
    }
}
