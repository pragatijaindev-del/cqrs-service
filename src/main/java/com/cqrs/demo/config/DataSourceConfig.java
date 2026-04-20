package com.cqrs.demo.config;

import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.*;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@RequiredArgsConstructor

// central configuration for multiple datasources
public class DataSourceConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.write")
    public DataSource writeDataSource() {
        return new HikariDataSource();
    }

    @Bean
    @ConfigurationProperties("spring.datasource.read")
    public DataSource readDataSource() {
        return new HikariDataSource();
    }

    
    @Bean
    @Primary
    public DataSource dataSource() {

        Map<Object, Object> map = new HashMap<>();
        map.put(DBType.WRITE, writeDataSource());
        map.put(DBType.READ, readDataSource());

        RoutingDataSource routing = new RoutingDataSource();
        routing.setTargetDataSources(map);
        routing.setDefaultTargetDataSource(writeDataSource());

        
        routing.afterPropertiesSet();

        return routing;
    }
   
    }
