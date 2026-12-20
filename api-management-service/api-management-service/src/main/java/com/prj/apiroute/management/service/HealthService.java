package com.prj.apiroute.management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HealthService {

    private final JdbcTemplate jdbcTemplate;

    public String dbStatus(){
        String dbStatus= "DOWN";

        try{
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if(Integer.valueOf(1).equals(result)){
                dbStatus = "UP";
            }
        }catch (Exception e){
            System.out.println("db is not reachable - "+e.getMessage());
        }
        return dbStatus;
    }
}
