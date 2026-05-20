package com.cqrs.demo.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
// this class gives setup for read database connection, entity manager and transaction manager.
@Configuration
@EnableJpaRepositories( // Binding repositories to the read database configuration so read accidently not hit write db
        basePackages = "com.cqrs.demo.repository.read",
        entityManagerFactoryRef = "readEntityManagerFactory",
        transactionManagerRef = "readTransactionManager" // binds transaction manager to read database configuration
)
public class ReadDbConfig {

    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.read") // use spring.datasource.read prefix to read read database properties from application.properties
    public DataSource readDataSource() { // create actual connection pool

        return new HikariDataSource();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean readEntityManagerFactory( // creates hibernate session factory for read database
            EntityManagerFactoryBuilder builder,
            @Qualifier("readDataSource") DataSource dataSource // Binds entity manager to read_db
    ) {


        return builder
                .dataSource(dataSource)
                .packages("com.cqrs.demo.entity")
                .persistenceUnit("read")// database specitific hibernate config
                .properties(new HashMap<>() {{
                    put("hibernate.hbm2ddl.auto", "update");
                    put("hibernate.dialect",
                            "org.hibernate.dialect.MySQLDialect");// tells hibernate
                }})
                .build();

    }
// creates transaction manager for read database, binds it to read entity manager factory
    @Bean
    public PlatformTransactionManager readTransactionManager(
            @Qualifier("readEntityManagerFactory")
            EntityManagerFactory entityManagerFactory
    ) {

        return new JpaTransactionManager(entityManagerFactory);
    }
}