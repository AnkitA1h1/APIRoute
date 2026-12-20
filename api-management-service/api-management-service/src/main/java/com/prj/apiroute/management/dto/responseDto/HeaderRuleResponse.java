package com.prj.apiroute.management.dto.responseDto;

import com.prj.apiroute.management.entity.RouteHeaderRule;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class HeaderRuleResponse {

    private Long id;
    private String direction;
    private String action;
    private String headerName;
    private String headerValue;

    public static HeaderRuleResponse from(RouteHeaderRule rule){
        return new HeaderRuleResponse(rule.getId(),
                rule.getDirection(),
                rule.getAction(),
                rule.getHeaderName(),
                rule.getHeaderValue());
    }
}
