package com.cqrs.demo.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.ConfigurationProperties;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class DataSourceConfig {

    // WRITE DB (Master)
    @Bean
    @ConfigurationProperties("spring.datasource.write")
    public DataSource writeDataSource() {
        return new HikariDataSource();
    }

    // READ DB (Replica)
    @Bean
    @ConfigurationProperties("spring.datasource.read")
    public DataSource readDataSource() {
        return new HikariDataSource();
    }

    // Routing DataSource
    @Bean
    public DataSource dataSource() {

        Map<Object, Object> map = new HashMap<>();
        map.put(DBType.WRITE, writeDataSource());
        map.put(DBType.READ, readDataSource());

        RoutingDataSource routing = new RoutingDataSource();
        routing.setTargetDataSources(map);

        // Default fallback
        routing.setDefaultTargetDataSource(writeDataSource());

        return routing;
    }
}