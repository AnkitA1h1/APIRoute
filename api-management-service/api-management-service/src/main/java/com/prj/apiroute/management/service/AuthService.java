package com.prj.apiroute.management.service;

import com.prj.apiroute.management.dto.requestDto.LoginRequest;
import com.prj.apiroute.management.dto.responseDto.LoginResponse;
import com.prj.apiroute.management.entity.ManagementUser;
import com.prj.apiroute.management.entity.OrganizationStatus;
import com.prj.apiroute.management.exception.ApiException;
import com.prj.apiroute.management.repository.ManagementUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final ManagementUserRepository managementUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    @Value("${jwt.token.expiration-second}")
    private long expirationSecond;

    public LoginResponse login(LoginRequest loginRequest) {
        System.out.println("reach");
        ManagementUser user = managementUserRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(()-> new ApiException(HttpStatus.UNAUTHORIZED,"username and password not match"));

        if(!user.isEnabled() || !passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())){
            throw  new ApiException(HttpStatus.UNAUTHORIZED,"username and password not match");
        }

        if(user.getOrganization() != null && user.getOrganization().getStatus() != OrganizationStatus.ACTIVE){
            throw new ApiException(HttpStatus.FORBIDDEN,"The Organization is not Active");
        }

        Instant issuedAt = Instant.now();
        String role = user.getRole().getName();
        Long organizationId = user.getOrganization() == null ? null : user.getOrganization().getId();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("apiroute-api-management")
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(expirationSecond))
                .subject(user.getUsername())
                .claim("role",role);

        if(organizationId !=null){
            claims.claim("organizationId", organizationId);
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        String jwtToken = jwtEncoder.encode(
                JwtEncoderParameters.from(header,claims.build())).getTokenValue();

        return new LoginResponse(jwtToken,"Bearer",expirationSecond,role,organizationId);
    }
}
