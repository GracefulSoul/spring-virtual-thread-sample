package com.gracefulsoul.virtualthread.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * VirtualThread Basic Service
 * 
 * Demonstrates the basic usage of Virtual Threads
 * Virtual Thread는 경량 스레드로, 비용이 적게 드는 스레드 풀 사용
 */
@Slf4j
@Service
public class VirtualThreadBasicService {

    /**
     * VirtualThread를 사용한 비동기 작업
     * @Async 어노테이션과 VirtualThread Executor를 결합
     */
    @Async("virtualThreadExecutor")
    public CompletableFuture<String> processWithVirtualThread(int taskId) {
        try {
            long threadId = Thread.currentThread().threadId();
            String threadName = Thread.currentThread().getName();
            boolean isVirtual = Thread.currentThread().isVirtual();
            
            log.info("Task {} - ThreadID: {}, ThreadName: {}, IsVirtual: {}", 
                taskId, threadId, threadName, isVirtual);
            
            // Simulate some I/O operation
            Thread.sleep(1000);
            
            String result = String.format("Task %d completed by %s (Virtual: %s)", 
                taskId, threadName, isVirtual);
            log.info(result);
            
            return CompletableFuture.completedFuture(result);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * ExecutorService를 사용하여 VirtualThread 직접 생성 및 관리
     * newVirtualThreadPerTaskExecutor()는 각 작업마다 새로운 VirtualThread 생성
     */
    public void demonstrateDirectVirtualThreadCreation() {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            log.info("=== Direct VirtualThread Creation ===");
            
            IntStream.range(0, 10).forEach(i -> {
                executor.submit(() -> {
                    try {
                        String threadInfo = String.format(
                            "Task %d - Virtual: %s, ID: %d, Name: %s",
                            i,
                            Thread.currentThread().isVirtual(),
                            Thread.currentThread().threadId(),
                            Thread.currentThread().getName()
                        );
                        log.info(threadInfo);
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            });
        }
    }

    /**
     * 고정 크기의 VirtualThread 풀 생성
     * ofVirtual().name().factory()로 맞춤형 VirtualThread 생성
     */
    public void demonstrateFixedVirtualThreadPool(int threadCount) {
        try (ExecutorService executor = Executors.newThreadPerTaskExecutor(
            Thread.ofVirtual()
                .name("custom-vthread-", 0)
                .factory())) {
            
            log.info("=== Fixed VirtualThread Pool ===");
            
            IntStream.range(0, threadCount).forEach(i -> {
                executor.submit(() -> {
                    try {
                        log.info("Task {} running on {}", i, Thread.currentThread().getName());
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            });
        }
    }

    /**
     * Platform Thread와 VirtualThread의 메모리 사용량 비교
     * VirtualThread는 Platform Thread보다 훨씬 적은 메모리 사용
     */
    public void compareMemoryUsage(int count) {
        log.info("=== Memory Usage Comparison ===");
        
        // Platform Thread
        long platformBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        try (ExecutorService platformExecutor = Executors.newFixedThreadPool(count)) {
            IntStream.range(0, count).forEach(_ -> {
                platformExecutor.submit(() -> {
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            });
        }
        long platformAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        // Virtual Thread
        long virtualBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        try (ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, count).forEach(_ -> {
                virtualExecutor.submit(() -> {
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            });
        }
        long virtualAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        log.info("Platform Thread Memory Usage: {} bytes", Math.abs(platformAfter - platformBefore));
        log.info("Virtual Thread Memory Usage: {} bytes", Math.abs(virtualAfter - virtualBefore));
    }

}
