package com.qi.dto;

import lombok.Data;

@Data
public class AuthResponse {
    private String token;
    // 可以添加其他信息如用户名、角色等
    public AuthResponse(String token) {
        this.token = token;
    }
}
