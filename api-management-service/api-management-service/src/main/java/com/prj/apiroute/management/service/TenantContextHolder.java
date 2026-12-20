package com.prj.apiroute.management.service;

import com.prj.apiroute.management.entity.Organization;
import com.prj.apiroute.management.entity.OrganizationStatus;
import com.prj.apiroute.management.exception.ApiException;
import com.prj.apiroute.management.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TenantContextHolder {

    private final OrganizationRepository organizationRepository;

    public Organization getOrganization(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if(!(authentication instanceof JwtAuthenticationToken)){
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant Identity is missing");
        }

        Long organizationId = ((JwtAuthenticationToken)authentication).getToken()
                .getClaim("organizationId");

        if(organizationId == null){
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant identity is missing");
        }

        Organization organization = organizationRepository.findById(organizationId).orElseThrow(()->
                new ApiException(HttpStatus.FORBIDDEN,"Organization is not exist."));

        if(organization.getStatus() != OrganizationStatus.ACTIVE){
            throw new ApiException(HttpStatus.FORBIDDEN,"The organization is not ACTIVE.");
        }

        return organization;
    }
}
