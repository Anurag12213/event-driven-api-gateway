package in.projects.routex.management.service;

import lombok.RequiredArgsConstructor;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class HealthService {

    private final JdbcTemplate jdbcTemplate;

    public String getHealth(){
        String dataBaseStatus= "Down";

        try {
            Integer result=jdbcTemplate.queryForObject("SELECT 1",Integer.class);
            if(Integer.valueOf(1).equals(result)){
                dataBaseStatus="UP";
            }
        }catch (Exception e){
            System.out.println("MySql Health Check Failed"+e.getMessage());
        }
        return dataBaseStatus;
    }
}
