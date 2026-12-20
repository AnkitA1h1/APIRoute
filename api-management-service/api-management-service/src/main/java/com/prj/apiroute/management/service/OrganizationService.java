package com.prj.apiroute.management.service;

import com.prj.apiroute.management.dto.requestDto.OrganizationRequest;
import com.prj.apiroute.management.dto.requestDto.OrganizationStatusRequest;
import com.prj.apiroute.management.dto.requestDto.TenantAdminRequest;
import com.prj.apiroute.management.dto.requestDto.TenantOrganizationRequest;
import com.prj.apiroute.management.dto.responseDto.OrganizationResponse;
import com.prj.apiroute.management.dto.responseDto.TenantAdminResponse;
import com.prj.apiroute.management.entity.ManagementUser;
import com.prj.apiroute.management.entity.Organization;
import com.prj.apiroute.management.entity.OrganizationStatus;
import com.prj.apiroute.management.entity.Role;
import com.prj.apiroute.management.event.GatewayConfigurationEventService;
import com.prj.apiroute.management.exception.ApiException;
import com.prj.apiroute.management.repository.ManagementUserRepository;
import com.prj.apiroute.management.repository.OrganizationRepository;
import com.prj.apiroute.management.repository.RoleRepository;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final ManagementUserRepository managementUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TenantContextHolder tenantContextHolder;
    private final AuditService auditService;
    private final GatewayConfigurationEventService gatewayConfigurationEventService;

    @Transactional
    public OrganizationResponse create(@Valid OrganizationRequest request) {
        long startedAt = System.nanoTime();

        checkUnique(request.getName(),request.getSlug(),null);

        Organization organization = new Organization();
        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setStatus(OrganizationStatus.PENDING);
        organization.setCreatedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        organizationRepository.save(organization);

        auditService.record(organization,"CREATE ORGANIZATION","ORGANIZATION",organization.getId().toString(),
               startedAt,"Organization created in PENDING status");

        return OrganizationResponse.from(organization);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> findAll(){
        List<OrganizationResponse> responses = new ArrayList<>();

        for(Organization response :
                organizationRepository.findAllByStatusNot(OrganizationStatus.DELETED)){
            responses.add(OrganizationResponse.from(response));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public OrganizationResponse findById(Long id){
        return OrganizationResponse.from(getOrganization(id));
    }

    @Transactional
    public OrganizationResponse update(Long id, OrganizationRequest request){
        long startedAt = System.nanoTime();

        Organization organization = getOrganization(id);
        checkUnique(request.getName(),request.getSlug(),id);
        organization.setName(request.getName());
        organization.setSlug(request.getSlug());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization,"UPDATE_ORGANIZATION","ORGANIZATION",id.toString(),
                startedAt, "Organization name and slug updated");

        //event publish
        gatewayConfigurationEventService.publish("ORGANIZATION_UPDATED", organization.getId(),
                null,null);

        return OrganizationResponse.from(organization);
    }

    @Transactional
    public OrganizationResponse changeStatus(Long id, OrganizationStatusRequest request){
        long startedAt = System.nanoTime();
        Organization organization = getOrganization(id);

        if(request.getStatus() == OrganizationStatus.DELETED){
            throw new ApiException(HttpStatus.BAD_REQUEST,"Use DELETE to soft-delete an organization");
        }

        organization.setStatus(request.getStatus());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization,"CHANGED_STATUS","ORGANIZATION", id.toString(),
                startedAt,"Status changed to "+request.getStatus());
        //event publish
        gatewayConfigurationEventService.publish("ORGANIZATION_"+ request.getStatus(), organization.getId(),
                null,null);

        return OrganizationResponse.from(organization);
    }

    @Transactional
    public void delete(Long id){
        long startedAt = System.nanoTime();

        Organization organization = getOrganization(id);
        organization.setStatus(OrganizationStatus.DELETED);
        organization.setDeletedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization,"DELETE_ORGANIZATION", "ORGANIZATION", id.toString(),
                startedAt, "Organization soft-deleted");

        //event publish
        gatewayConfigurationEventService.publish("ORGANIZATION_DELETED", organization.getId(),
                null,null);

    }

    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, TenantAdminRequest request){
        long staredAt = System.nanoTime();

        Organization organization = getOrganization(organizationId);
        if(managementUserRepository.findByOrganizationId(organizationId).isPresent()){
            throw new ApiException(HttpStatus.CONFLICT,
                    "This Organization already has Tenant Administrator");
        }

        if(managementUserRepository.existsByUsername(request.getUsername())){
            throw new ApiException(HttpStatus.CONFLICT,
                    "Username already exits.");
        }

        Role role = roleRepository.findByName("TENANT_ADMIN").orElseThrow(()->
            new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "TENANT_ADMIN role is missing.")
        );

        ManagementUser user = new ManagementUser();
        user.setOrganization(organization);
        user.setRole(role);
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        managementUserRepository.save(user);

        auditService.record(organization,"CREATE_TENANT_ADMIN", "MANAGEMENT_USER", user.getId().toString(),
                staredAt,"Tenant administrator created");

        return TenantAdminResponse.from(user);
    }


    public Organization getOrganization(Long id){
        return organizationRepository.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Organization is not present with id - "+id));
    }


    private void checkUnique(String name,String slug, Long currentId) {
        if(organizationRepository.existsByNameIgnoreCase(name)){
            Organization current = currentId == null ? null :
                    organizationRepository.findById(currentId).orElse(null);

            if(current == null || !current.getName().equalsIgnoreCase(name)){
                throw new ApiException(HttpStatus.CONFLICT,"Organization name already exists.");
            }
        }

        if(organizationRepository.existsBySlugIgnoreCase(name)){
            Organization current = currentId == null ? null :
                    organizationRepository.findById(currentId).orElse(null);

            if(current == null || !current.getSlug().equalsIgnoreCase(slug)){
                throw new ApiException(HttpStatus.CONFLICT,"Organization Slug already exists.");
            }
        }

    }
    @Transactional(readOnly = true)
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        Organization organization = getOrganization(organizationId);
        return TenantAdminResponse.from(managementUserRepository.findByOrganizationId(organizationId)
                .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"This Organization not have Tenant Admin."))
        );
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId,TenantAdminRequest request) {
        long startedAt = System.nanoTime();

        Organization organization = getOrganization(organizationId);
        ManagementUser user = getManagementUser(organizationId);

        if(!user.getUsername().equals(request.getUsername())
                        && managementUserRepository.existsByUsername(request.getUsername())){
            throw new ApiException(HttpStatus.CONFLICT,"Username already exists.");
        }
        //update Tenant Admin
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);
        user.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization,"UPDATE_TENANT_ADMIN", "MANAGEMENT_USER", user.getId().toString(),
                startedAt,"Tenant administrator updated");

        return TenantAdminResponse.from(user);
    }

    public ManagementUser getManagementUser(Long organizationId){
        return managementUserRepository.findByOrganizationId(organizationId)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"This Organization not have Tenant Admin."));
    }

    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        long startedAt = System.nanoTime();

        ManagementUser user = getManagementUser(organizationId);
        managementUserRepository.delete(user);

        auditService.record(user.getOrganization(),"DELETE_TENANT_ADMIN", "MANAGEMENT_USER", user.getId().toString(),
                startedAt,"Tenant administrator soft-deleted");
    }



    // tenant Crud
    //get
    @Transactional(readOnly = true)
    public OrganizationResponse getOwmOrganization() {
       return OrganizationResponse.from(tenantContextHolder.getOrganization());
    }

    //update
    @Transactional
    public OrganizationResponse updateOwmOrganization(TenantOrganizationRequest request){
        long startedAt = System.nanoTime();

        Organization organization = tenantContextHolder.getOrganization();

        if(!organization.getName().equalsIgnoreCase(request.getName())
                && organizationRepository.existsByNameIgnoreCase(request.getName())){
            throw new ApiException(HttpStatus.CONFLICT,"Organization name already exist");
        }

        organization.setName(request.getName());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization,"UPDATE_OWN_ORGANIZATION", "ORGANIZATION", organization.getId().toString(),
                startedAt,"Tenant updated its organization name");

        return OrganizationResponse.from(organization);
    }
}
