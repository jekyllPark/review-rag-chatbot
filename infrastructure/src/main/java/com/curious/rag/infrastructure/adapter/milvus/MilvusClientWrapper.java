package com.curious.rag.infrastructure.adapter.milvus;

import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Slf4j
@Component
public class MilvusClientWrapper {

    private final MilvusProperties properties;
    private MilvusServiceClient client;

    public MilvusClientWrapper(MilvusProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    public void init() {
        log.info("Milvus 연결 초기화: {}:{}", properties.getHost(), properties.getPort());

        ConnectParam connectParam = ConnectParam.newBuilder()
                .withHost(properties.getHost())
                .withPort(properties.getPort())
                .build();

        this.client = new MilvusServiceClient(connectParam);

        log.info("Milvus 연결 완료");
    }

    @PreDestroy
    public void destroy() {
        if (client != null) {
            client.close();
            log.info("Milvus 연결 종료");
        }
    }

    public MilvusServiceClient getClient() {
        if (client == null) {
            throw new IllegalStateException("Milvus client가 초기화되지 않았습니다");
        }
        return client;
    }
}