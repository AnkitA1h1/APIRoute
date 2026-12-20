package com.prj.apiroute.management.controller;

import com.prj.apiroute.management.dto.requestDto.TenantOrganizationRequest;
import com.prj.apiroute.management.dto.responseDto.OrganizationResponse;
import com.prj.apiroute.management.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenant/organization")
@RequiredArgsConstructor
public class TenantOrganizationController {

    private final OrganizationService organizationService;
    @GetMapping
    public ResponseEntity<OrganizationResponse> getOwmOrganization(){
        return ResponseEntity.ok(organizationService.getOwmOrganization());
    }

    @PostMapping
    public ResponseEntity<OrganizationResponse> updateOwmOrganization(@Valid @RequestBody TenantOrganizationRequest request){
        return ResponseEntity.ok(organizationService.updateOwmOrganization(request));
    }
}
