package com.prj.apiroute.management.controller;


import com.prj.apiroute.management.dto.requestDto.RouteStatusRequest;
import com.prj.apiroute.management.dto.responseDto.AuditRecordResponse;
import com.prj.apiroute.management.dto.responseDto.RouteResponse;
import com.prj.apiroute.management.dto.requestDto.RouteRequest;
import com.prj.apiroute.management.dto.requestDto.RouteStatus;
import com.prj.apiroute.management.dto.responseDto.RouteVersionResponse;
import com.prj.apiroute.management.service.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenant/routes")
@RequiredArgsConstructor
public class TenantRouteController {

        private final RouteService routeService;

        @PostMapping
        public ResponseEntity<RouteResponse> create(@Valid @RequestBody RouteRequest request){
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(routeService.create(request));
        }

        @GetMapping()
        public ResponseEntity<List<RouteResponse>> findAllRoute(){
            return ResponseEntity.ok(routeService.findAllForTenant());
        }

        @GetMapping("/{id}")
        public ResponseEntity<RouteResponse> findById(@PathVariable Long id){
            return ResponseEntity.ok(routeService.findById(id));
        }

        @PutMapping("/{id}")
        public ResponseEntity<RouteResponse> update(@PathVariable Long id,
                                                    @Valid @RequestBody RouteRequest request){
            return ResponseEntity.ok(routeService.update(id,request));
        }

        @PatchMapping("/{id}/status")
        public ResponseEntity<RouteResponse> changeStatus(@PathVariable Long id,
                                                          @Valid @RequestBody RouteStatusRequest status){
            return ResponseEntity.ok(routeService.changeStatus(id,status));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> delete(@PathVariable Long id){
            routeService.delete(id);
            return ResponseEntity.noContent().build();
        }

        @GetMapping("/route-versions/{routeId}")
        public ResponseEntity<List<RouteVersionResponse>> getVersion(@PathVariable String routeId){
            return ResponseEntity.ok(routeService.getVersions(routeId));
        }

        @GetMapping("/audit-records")
        public ResponseEntity<List<AuditRecordResponse>> getAuditRecords(){
            return ResponseEntity.ok(routeService.getAuditRecords());
        }

}
