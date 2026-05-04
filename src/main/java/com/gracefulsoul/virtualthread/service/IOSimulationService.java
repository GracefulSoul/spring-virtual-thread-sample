package com.gracefulsoul.virtualthread.service;

import com.gracefulsoul.virtualthread.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 실제 I/O 작업을 시뮬레이션하는 서비스
 * VirtualThread의 I/O 최적화를 보여줌
 */
@Slf4j
@Service
public class IOSimulationService {

    /**
     * 데이터베이스 조회 시뮬레이션
     */
    public User simulateDatabaseQuery(Long userId) {
        try {
            // I/O 대기 시뮬레이션
            Thread.sleep(100);
            
            return User.builder()
                .id(userId)
                .name("User " + userId)
                .email("user" + userId + "@example.com")
                .department("Engineering")
                .location("Seoul")
                .role("Developer")
                .build();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Database query interrupted", e);
        }
    }

    /**
     * 외부 API 호출 시뮬레이션
     */
    public String callExternalAPI(String apiName) {
        try {
            // 네트워크 대기 시뮬레이션
            Thread.sleep(200);
            return "Response from " + apiName;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("API call interrupted", e);
        }
    }

    /**
     * VirtualThread를 사용한 병렬 데이터 조회
     */
    public List<User> fetchMultipleUsers(List<Long> userIds) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            return userIds.stream()
                .map(userId -> CompletableFuture.supplyAsync(
                    () -> simulateDatabaseQuery(userId), 
                    executor
                ))
                .collect(Collectors.toList())
                .stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
        }
    }

    /**
     * 다중 API 호출을 병렬로 처리
     */
    public List<String> callMultipleAPIs(List<String> apiNames) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            return apiNames.stream()
                .map(apiName -> CompletableFuture.supplyAsync(
                    () -> callExternalAPI(apiName), 
                    executor
                ))
                .collect(Collectors.toList())
                .stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
        }
    }

    /**
     * 복합 I/O 작업: 사용자 조회 + API 호출
     */
    public Map<User, String> complexIOOperation(Long userId, String apiName) {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            
            CompletableFuture<User> userFuture = CompletableFuture.supplyAsync(
                () -> simulateDatabaseQuery(userId), 
                executor
            );
            
            CompletableFuture<String> apiFuture = CompletableFuture.supplyAsync(
                () -> callExternalAPI(apiName), 
                executor
            );
            
            User user = userFuture.join();
            String apiResponse = apiFuture.join();
            
            Map<User, String> result = new HashMap<>();
            result.put(user, apiResponse);
            return result;
        }
    }

    /**
     * 대량의 I/O 작업 처리 성능 측정
     */
    public void performanceBenchmark(int numberOfTasks) {
        log.info("=== I/O Performance Benchmark ===");
        
        List<Long> userIds = IntStream.range(0, numberOfTasks)
            .mapToLong(i -> (long) i)
            .boxed()
            .collect(Collectors.toList());
        
        // VirtualThread 성능 측정
        long virtualStart = System.currentTimeMillis();
        List<User> virtualResults = fetchMultipleUsers(userIds);
        long virtualTime = System.currentTimeMillis() - virtualStart;
        
        log.info("VirtualThread: {} tasks completed in {} ms", 
            virtualResults.size(), virtualTime);
        log.info("Average time per task: {:.2f} ms", 
            (double) virtualTime / numberOfTasks);
        
        // Platform Thread 성능 측정 (비교용)
        long platformStart = System.currentTimeMillis();
        try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
            List<CompletableFuture<User>> futures = userIds.stream()
                .map(userId -> CompletableFuture.supplyAsync(
                    () -> simulateDatabaseQuery(userId), 
                    executor
                ))
                .collect(Collectors.toList());
            
            futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());
        }
        long platformTime = System.currentTimeMillis() - platformStart;
        
        log.info("Platform Thread: {} tasks completed in {} ms", 
            numberOfTasks, platformTime);
        log.info("Performance Improvement: {:.2f}%", 
            ((platformTime - virtualTime) / (double) platformTime) * 100);
    }

    /**
     * 리소스 효율성 비교
     */
    public void resourceEfficiencyComparison(int numberOfThreads) {
        log.info("=== Resource Efficiency Comparison ===");
        
        // VirtualThread 생성
        long virtualMemBefore = Runtime.getRuntime().totalMemory() 
            - Runtime.getRuntime().freeMemory();
        long virtualStartTime = System.currentTimeMillis();
        
        try (ExecutorService virtualExecutor = 
                Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, numberOfThreads).forEach(_ -> {
                virtualExecutor.submit(() -> {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            });
        }
        
        long virtualMemAfter = Runtime.getRuntime().totalMemory() 
            - Runtime.getRuntime().freeMemory();
        long virtualEndTime = System.currentTimeMillis();
        
        // Platform Thread 생성
        long platformMemBefore = Runtime.getRuntime().totalMemory() 
            - Runtime.getRuntime().freeMemory();
        long platformStartTime = System.currentTimeMillis();
        
        try (ExecutorService platformExecutor = 
                Executors.newFixedThreadPool(numberOfThreads)) {
            IntStream.range(0, numberOfThreads).forEach(_ -> {
                platformExecutor.submit(() -> {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            });
        }
        
        long platformMemAfter = Runtime.getRuntime().totalMemory() 
            - Runtime.getRuntime().freeMemory();
        long platformEndTime = System.currentTimeMillis();
        
        log.info("VirtualThread Memory: {} MB, Time: {} ms", 
            Math.abs(virtualMemAfter - virtualMemBefore) / 1024 / 1024,
            virtualEndTime - virtualStartTime);
        log.info("Platform Thread Memory: {} MB, Time: {} ms", 
            Math.abs(platformMemAfter - platformMemBefore) / 1024 / 1024,
            platformEndTime - platformStartTime);
    }

}
