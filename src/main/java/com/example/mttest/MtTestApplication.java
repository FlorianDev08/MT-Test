package com.example.mttest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.example.mttest.config.TenantDataSourceProperties;

@SpringBootApplication
@EnableConfigurationProperties(TenantDataSourceProperties.class)
public class MtTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(MtTestApplication.class, args);
    }
}
