package com.gracefulsoul.virtualthread.controller;

import com.gracefulsoul.virtualthread.service.VirtualThreadBasicService;
import com.gracefulsoul.virtualthread.service.ThreadPinningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.concurrent.CompletableFuture;

/**
 * REST Controller for VirtualThread Demonstrations
 */
@Slf4j
@RestController
@RequestMapping("/api/virtual-thread")
@RequiredArgsConstructor
public class VirtualThreadController {

    private final VirtualThreadBasicService basicService;
    private final ThreadPinningService pinningService;

    /**
     * VirtualThread를 사용한 비동기 작업 처리
     */
    @GetMapping("/async/{taskId}")
    public CompletableFuture<String> asyncProcess(@PathVariable int taskId) {
        log.info("Request received for task: {}", taskId);
        return basicService.processWithVirtualThread(taskId);
    }

    /**
     * 직접 VirtualThread 생성 시연
     */
    @PostMapping("/direct-creation")
    public String directVirtualThreadCreation() {
        log.info("Direct VirtualThread Creation demonstration");
        basicService.demonstrateDirectVirtualThreadCreation();
        return "Direct VirtualThread creation started";
    }

    /**
     * 고정 크기의 VirtualThread 풀
     */
    @PostMapping("/fixed-pool/{count}")
    public String fixedVirtualThreadPool(@PathVariable int count) {
        log.info("Fixed VirtualThread Pool with {} threads", count);
        basicService.demonstrateFixedVirtualThreadPool(count);
        return String.format("Fixed VirtualThread pool with %d threads created", count);
    }

    /**
     * 메모리 사용량 비교
     */
    @GetMapping("/memory-comparison/{count}")
    public String compareMemory(@PathVariable int count) {
        log.info("Memory usage comparison for {} threads", count);
        basicService.compareMemoryUsage(count);
        return String.format("Memory comparison completed for %d threads", count);
    }

    /**
     * Thread Pinning 개선 사항 시연 (Java 24+)
     */
    @PostMapping("/java24-improvement")
    public String demonstrateJava24Improvement() {
        log.info("Java 24+ synchronized improvement demonstration");
        pinningService.demonstrateJava24Improvement();
        return "Java 24+ synchronized improvement demonstration started";
    }

    /**
     * Lock 성능 비교 (Synchronized vs ReentrantLock)
     */
    @GetMapping("/lock-comparison/{count}")
    public String compareLockPerformance(@PathVariable int count) {
        log.info("Lock performance comparison with {} tasks", count);
        pinningService.compareLockPerformance(count);
        return String.format("Lock performance comparison completed for %d tasks", count);
    }

    /**
     * Thread Pinning 감지
     */
    @PostMapping("/detect-pinning")
    public String detectThreadPinning() {
        log.info("Detecting thread pinning");
        pinningService.detectThreadPinning();
        return "Thread pinning detection started";
    }

    /**
     * Java 버전별 차이점 설명
     */
    @GetMapping("/version-differences")
    public String explainVersionDifferences() {
        return pinningService.explainJavaVersionDifferences();
    }

    /**
     * Health Check
     */
    @GetMapping("/health")
    public String health() {
        return "VirtualThread API is running on Java 25 with Spring Boot 4.0.5";
    }

}
