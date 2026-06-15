package com.ttms;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.ttms.mapper")
public class TTMSApplication {
    public static void main(String[] args) {
        SpringApplication.run(TTMSApplication.class, args);
    }
}
