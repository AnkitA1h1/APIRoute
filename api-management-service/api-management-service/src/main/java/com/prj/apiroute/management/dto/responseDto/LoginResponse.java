package com.prj.apiroute.management.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class LoginResponse {

    private String jwtToken;
    private String tokenType;
    private long expirationSecond;
    private String role;
    private Long organizationId;
}
