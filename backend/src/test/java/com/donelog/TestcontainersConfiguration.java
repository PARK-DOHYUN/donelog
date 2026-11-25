package com.donelog;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection   // 스프링이 이 MySQL로 자동 연결
    MySQLContainer mysqlContainer() {
        return new MySQLContainer("mysql:8.0");   // 개발용과 같은 버전
    }
}