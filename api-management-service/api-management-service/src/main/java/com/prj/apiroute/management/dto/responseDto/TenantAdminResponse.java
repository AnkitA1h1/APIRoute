package com.prj.apiroute.management.dto.responseDto;

import com.prj.apiroute.management.entity.ManagementUser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@AllArgsConstructor
@Getter
public class TenantAdminResponse {

    private Long id;
    private Long organizationId;
    private String username;
    private boolean enabled;

    public static TenantAdminResponse from(ManagementUser user){
        return new TenantAdminResponse(user.getId(),
                user.getOrganization().getId(),
                user.getUsername(),
                user.isEnabled()
                );
    }

}
