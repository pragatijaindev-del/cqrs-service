package com.cqrs.demo.config;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
// this class gives setup for write database connection, entity manager and transaction manager.
// It is annotated with @Primary to indicate that it should be used as the default when multiple beans of the same type are present.
// The @EnableJpaRepositories annotation specifies the base package for JPA repositories, the entity manager factory reference, and the transaction manager reference for the write database.
@Configuration
@EnableJpaRepositories(
        basePackages = "com.cqrs.demo.repository.write",
        entityManagerFactoryRef = "writeEntityManagerFactory",
        transactionManagerRef = "writeTransactionManager"
)
public class WriteDbConfig {

    @Primary
    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.write")
    public DataSource writeDataSource() {

        return new HikariDataSource();
    }

    @Primary
    @Bean
    public LocalContainerEntityManagerFactoryBean writeEntityManagerFactory(
            EntityManagerFactoryBuilder builder,
            @Qualifier("writeDataSource") DataSource dataSource
    ) {


        return builder
                .dataSource(dataSource)
                .packages("com.cqrs.demo.entity")
                .persistenceUnit("write")
                .properties(new HashMap<>() {{
                    put("hibernate.hbm2ddl.auto", "update");
                    put("hibernate.dialect",
                            "org.hibernate.dialect.MySQLDialect");
                }})
                .build();


    }

    @Primary
    @Bean
    public PlatformTransactionManager writeTransactionManager(
            @Qualifier("writeEntityManagerFactory")
            EntityManagerFactory entityManagerFactory
    ) {

        return new JpaTransactionManager(entityManagerFactory);
    }
}

