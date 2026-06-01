package com.farmstay;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.farmstay.mapper")
@ConfigurationPropertiesScan("com.farmstay.config.properties")
@EnableTransactionManagement
@EnableAsync
public class FarmstayApplication {

    public static void main(String[] args) {
        SpringApplication.run(FarmstayApplication.class, args);
    }
}
