package com.prj.apiroute.management.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RouteStatus {

    @NotBlank
    private boolean active;
}
