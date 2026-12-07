package com.faultrc;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.faultrc.mapper")
public class FaultRcApplication {
    public static void main(String[] args) {
        SpringApplication.run(FaultRcApplication.class, args);
    }
}
