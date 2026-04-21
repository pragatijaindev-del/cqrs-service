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
//by using routingdatasource at runtime we are deciding which database will use
public class DataSourceConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.write")// yha se config uthake hikari connection create
    public DataSource writeDataSource() {// write db connection
        return new HikariDataSource();
    }

    @Bean
    @ConfigurationProperties("spring.datasource.read")
    public DataSource readDataSource() {
        return new HikariDataSource();
    }

    
    @Bean
    @Primary
    public DataSource dataSource() {// dynamic datasource routing  provide

        Map<Object, Object> map = new HashMap<>();
        map.put(DBType.WRITE, writeDataSource());
        map.put(DBType.READ, readDataSource());

        RoutingDataSource routing = new RoutingDataSource(); //class which run time pr datasource decide krega
        routing.setTargetDataSources(map);// dono db register
        routing.setDefaultTargetDataSource(writeDataSource());// if fallback then write db

        
        routing.afterPropertiesSet(); // this is spring lifecycle method ensures all property sets properly

        return routing;
    }
   
    }
