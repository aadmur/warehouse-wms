package com.warehouse.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private String refreshToken;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private Long expiresIn;

    public static LoginResponse of(String token, String refreshToken, Long userId,
                                    String username, String realName, String role, Long expiresIn) {
        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setRefreshToken(refreshToken);
        resp.setUserId(userId);
        resp.setUsername(username);
        resp.setRealName(realName);
        resp.setRole(role);
        resp.setExpiresIn(expiresIn);
        return resp;
    }
}
