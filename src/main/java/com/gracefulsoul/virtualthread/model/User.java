package com.gracefulsoul.virtualthread.model;

import lombok.Builder;
import lombok.Data;

/**
 * 사용자 데이터 모델
 */
@Data
@Builder
public class User {
    private Long id;
    private String name;
    private String email;
    private String department;
    private String location;
    private String role;
}
