package com.shim.stockboard;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * 테스트용 PostgreSQL 컨테이너. @ServiceConnection 이 컨테이너 접속 정보를 datasource 설정으로 자동 연결한다.
 * 운영과 같은 이미지(postgres:18-alpine)를 써서 H2 와의 SQL 방언 차이 같은 문제를 원천 차단한다.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer("postgres:18-alpine");
    }
}
