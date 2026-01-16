package com.example.asset.filter;

import com.example.asset.service.CidRateLimiter;
import jakarta.servlet.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * ThreadLocal 데이터 정리 필터
 * 모든 요청 처리 후 ThreadLocal 메모리를 정리하여 메모리 누수를 방지
 * 최우선 순위로 실행되어 모든 요청에 대해 확실한 정리를 보장
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@Component
@RequiredArgsConstructor
public class ThreadLocalCleanupFilter implements Filter {

    private final CidRateLimiter cidRateLimiter;

    /**
     * 요청을 필터링하고 ThreadLocal을 정리
     * 요청 처리가 완료되면 finally 블록에서 ThreadLocal을 정리
     *
     * @param request 서블릿 요청
     * @param response 서블릿 응답
     * @param chain 필터 체인
     * @throws IOException I/O 오류 발생 시
     * @throws ServletException 서블릿 오류 발생 시
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(request, response);
        } finally {
            cidRateLimiter.clearThreadLocal();
        }
    }
}
