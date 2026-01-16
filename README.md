# CID Rate Limiter

여러 CID의 분당 사용량 제한을 관리하고 부하를 분산하는 Spring Boot 애플리케이션

## 핵심 기능

- CAS 기반 동시성 제어로 멀티스레드 환경에서 안전한 Rate Limiting
- 가용 비율 기반 지능형 CID 할당으로 부하 분산
- DB 기반 동적 설정 갱신 (재시작 불필요)
- 매분 자동 리셋

## 기술 스택

Java 17 | Spring Boot 3.5.9 | Spring Data JPA | MariaDB | Gradle

## 빠른 시작

```bash
# 빌드 및 실행
./gradlew bootRun

# 테스트
./gradlew test
```

## 데이터베이스 설정

```sql
CREATE DATABASE testdb;
USE testdb;

-- 애플리케이션 실행 후 CID 설정 추가
INSERT INTO cid_config (cid, limit_per_minute) VALUES
('CID-001', 100),
('CID-002', 150),
('CID-003', 200);
```

환경변수: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (기본값: localhost:3306/testdb, root, qwe123)

## API

### 알림 전송
```bash
POST /api/notifications/send
Content-Type: application/json

{"message": "알림 메시지"}
```

**응답**
- 200: 전송 성공
- 429: Rate Limit 초과
- 500: 서버 오류

### 사용량 조회
```bash
GET /api/monitoring/cid-usage
```

각 CID별 현재 사용량, 제한값, 남은 용량, 사용률 반환

## 핵심 동작 원리

### Rate Limiting 알고리즘 (CidRateLimiter.acquireCid())

1. 잔여 용량 있는 CID 필터링
2. 가용 비율(remaining/limit) 내림차순 정렬
3. CAS 연산으로 카운터 원자적 증가
4. 실패 시 다음 후보로 폴백

### 동시성 제어

- `ConcurrentHashMap` + `AtomicInteger`: Global 카운터
- `ThreadLocal`: 스레드별 추적
- `ThreadLocalCleanupFilter`: 요청 후 메모리 자동 정리

### 스케줄링

- 매 60초: 사용량 카운터 리셋
- 매 5분: DB에서 CID 설정 갱신

## 프로젝트 구조

```
src/main/java/com/example/asset/
├── service/
│   ├── CidRateLimiter.java         # 핵심 Rate Limiter
│   └── NotificationService.java    # 알림 서비스 + DB 로드
├── controller/
│   ├── NotificationController.java # 알림 전송 API
│   └── MonitoringController.java   # 모니터링 API
├── model/CidConfig.java            # JPA 엔티티
├── repository/CidConfigRepository.java
├── filter/ThreadLocalCleanupFilter.java
└── dto/, exception/, config/
```

## 테스트 예제

```bash
# 알림 전송
curl -X POST http://localhost:8080/api/notifications/send \
  -H "Content-Type: application/json" \
  -d '{"message": "테스트"}'

# 사용량 확인
curl http://localhost:8080/api/monitoring/cid-usage

# 부하 테스트 (100개 동시 요청)
for i in {1..100}; do
  curl -X POST http://localhost:8080/api/notifications/send \
    -H "Content-Type: application/json" \
    -d "{\"message\":\"$i\"}" &
done
```