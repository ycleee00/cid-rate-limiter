package com.example.asset.exception;

/**
 * 알림 전송 실패 예외
 * 알림 전송 중 오류가 발생했을 때 발생
 */
public class NotificationSendException extends RuntimeException {
    /**
     * 지정된 메시지와 원인으로 예외를 생성
     *
     * @param message 예외 메시지
     * @param cause 예외 원인
     */
    public NotificationSendException(String message, Throwable cause) {
        super(message, cause);
    }
}
