package com.gracefulsoul.virtualthread.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.IntStream;

/**
 * Thread Pinning Issue and Solutions
 * 
 * Thread Pinning: VirtualThread가 Platform Thread에 고정되는 현상
 * - Java 21에서 발생: synchronized 키워드 사용 시
 * - Java 24에서 개선: synchronized 키워드가 자동으로 최적화됨
 * - Java 25에서도 계속 개선
 * 
 * VirtualThread가 I/O 대기 중이 아닐 때 Platform Thread에 고정되면
 * 다른 VirtualThread가 해당 Platform Thread를 사용할 수 없음
 */
@Slf4j
@Service
public class ThreadPinningService {

    private final Object lockObject = new Object();
    private final ReentrantLock reentrantLock = new ReentrantLock();
    private volatile int counter = 0;

    /**
     * synchronized 키워드 사용 (Java 21에서 Thread Pinning 발생)
     * Java 24+에서는 자동으로 최적화됨
     */
    public synchronized void synchronizedMethod(int taskId) {
        try {
            long currentThread = Thread.currentThread().threadId();
            boolean isVirtual = Thread.currentThread().isVirtual();
            
            log.info("Synchronized - TaskId: {}, VirtualThread: {}, ThreadId: {}", 
                taskId, isVirtual, currentThread);
            
            // Simulate CPU-bound work
            Thread.sleep(100);
            counter++;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * synchronized 블록 사용 (Java 21에서 Thread Pinning 발생)
     * Java 24+에서는 개선되었지만 ReentrantLock 사용 권장
     */
    public void synchronizedBlock(int taskId) {
        synchronized (lockObject) {
            try {
                log.info("Synchronized Block - TaskId: {}", taskId);
                Thread.sleep(100);
                counter++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * ReentrantLock 사용 (Thread Pinning 없음)
     * Java 21+에서 VirtualThread와 함께 사용하는 권장 방식
     * 더 나은 성능과 확장성을 제공
     */
    public void reentrantLockMethod(int taskId) {
        reentrantLock.lock();
        try {
            long currentThread = Thread.currentThread().threadId();
            boolean isVirtual = Thread.currentThread().isVirtual();
            
            log.info("ReentrantLock - TaskId: {}, VirtualThread: {}, ThreadId: {}", 
                taskId, isVirtual, currentThread);
            
            // Simulate CPU-bound work
            Thread.sleep(100);
            counter++;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            reentrantLock.unlock();
        }
    }

    /**
     * Java 24의 synchronized 개선사항 시연
     * Java 24부터 synchronized가 자동으로 최적화되어
     * 간단한 경우에는 ReentrantLock처럼 동작
     */
    public void demonstrateJava24Improvement() {
        log.info("=== Java 24+ synchronized Improvement ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 100).forEach(i -> {
                executor.submit(() -> {
                    // Java 24+에서 이 synchronized 호출은 자동으로 최적화됨
                    synchronizedMethod(i);
                });
            });
        }
    }

    /**
     * Synchronized vs ReentrantLock 성능 비교
     */
    public void compareLockPerformance(int taskCount) {
        log.info("=== Lock Performance Comparison ===");
        
        // Synchronized 성능 테스트
        long syncStart = System.nanoTime();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, taskCount).forEach(i -> {
                executor.submit(() -> synchronizedBlock(i));
            });
        }
        long syncEnd = System.nanoTime();
        long syncTime = (syncEnd - syncStart) / 1_000_000; // Convert to milliseconds
        
        // ReentrantLock 성능 테스트
        counter = 0; // Reset counter
        long lockStart = System.nanoTime();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, taskCount).forEach(i -> {
                executor.submit(() -> reentrantLockMethod(i));
            });
        }
        long lockEnd = System.nanoTime();
        long lockTime = (lockEnd - lockStart) / 1_000_000; // Convert to milliseconds
        
        log.info("Synchronized Block Time: {} ms", syncTime);
        log.info("ReentrantLock Time: {} ms", lockTime);
        log.info("Performance Improvement (Lock vs Sync): {:.2f}%", 
            ((syncTime - lockTime) / (double) syncTime) * 100);
    }

    /**
     * Thread Pinning 감지
     * VirtualThread의 타임아웃 메서드를 사용하여 감지 가능
     */
    public void detectThreadPinning() {
        log.info("=== Thread Pinning Detection ===");
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> {
                try {
                    // VirtualThread에서 synchronized 사용 시
                    synchronized (lockObject) {
                        log.info("Inside synchronized block - potential pinning");
                        Thread.sleep(100);
                    }
                    
                    // ReentrantLock 사용 - pinning 없음
                    reentrantLock.lock();
                    try {
                        log.info("Inside ReentrantLock - no pinning");
                        Thread.sleep(100);
                    } finally {
                        reentrantLock.unlock();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
    }

    /**
     * Java 21 vs Java 24+ 차이점 설명
     * 
     * Java 21 (Project Loom Preview):
     * - synchronized 키워드 사용 시 Thread Pinning 발생
     * - ReentrantLock 사용 권장
     * 
     * Java 24 (Improvements):
     * - synchronized 자동 최적화 시작
     * - 단순한 synchronized는 Thread Pinning 없음
     * - 복잡한 경우는 여전히 ReentrantLock 권장
     * 
     * Java 25 (Current):
     * - 더욱 개선된 synchronized 최적화
     * - Virtual Thread의 성능 향상
     * - 더 나은 모니터 최적화
     */
    public String explainJavaVersionDifferences() {
        return """
            === Java 21, 24, 25 VirtualThread 차이점 ===
            
            [Java 21 - Project Loom Preview]
            1. synchronized 키워드: Thread Pinning 발생
            2. 권장사항: ReentrantLock 또는 StampedLock 사용
            3. 성능: 예측 불가능한 성능
            
            [Java 24 - Improvements]
            1. synchronized 자동 최적화 시작
            2. 간단한 synchronized: Thread Pinning 없음
            3. 복잡한 synchronized: ReentrantLock 권장
            4. Monitor 기반 동기화 개선
            
            [Java 25 - Further Improvements]
            1. synchronized의 더욱 강화된 최적화
            2. Virtual Thread 스케줄링 개선
            3. 메모리 효율성 증대
            4. 더 정확한 성능 예측
            
            [권장 마이그레이션 전략]
            - Java 21에서는 synchronized를 ReentrantLock으로 변경
            - Java 24+에서는 제한적으로 synchronized 사용 가능
            - Java 25에서도 복잡한 로직은 ReentrantLock 권장
            """;
    }

}
