package com.curious.rag.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.curious.rag.api",
    "com.curious.rag.infrastructure",
    "com.curious.rag.common"
})
@EnableJpaRepositories(basePackages = "com.curious.rag.infrastructure.adapter.mysql")
@EntityScan(basePackages = "com.curious.rag.infrastructure.adapter.mysql")
public class ApiServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiServerApplication.class, args);
    }
}
