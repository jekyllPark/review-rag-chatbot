package com.curious.rag.batch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.curious.rag.batch",
    "com.curious.rag.infrastructure",
    "com.curious.rag.common"
})
@EnableJpaRepositories(basePackages = "com.curious.rag.infrastructure.adapter.mysql")
@EntityScan(basePackages = "com.curious.rag.infrastructure.adapter.mysql")
public class EmbeddingBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmbeddingBatchApplication.class, args);
    }
}
