package com.example.asset.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 스케줄링 설정 클래스
 * Spring의 @Scheduled 애노테이션을 활성화하여
 * Rate Limiter의 주기적인 리셋과 CID 설정 갱신
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
