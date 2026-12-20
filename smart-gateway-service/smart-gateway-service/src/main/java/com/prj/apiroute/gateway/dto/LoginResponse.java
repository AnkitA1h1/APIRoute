package com.prj.apiroute.gateway.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LoginResponse {
    private String jwtToken;
    private String tokenType;
    private long expiresInSeconds;
    private String role;
    private Long organizationId;
}
