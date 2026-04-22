package com.cqrs.demo.service;

import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.cqrs.demo.config.DBType;
import com.cqrs.demo.config.DataSourceContext;
import com.cqrs.demo.exception.CustomException;

@Component
public class DBExecutor {

    private static final Logger log = LoggerFactory.getLogger(DBExecutor.class);

    public <T> T execute(DBType dbType, Supplier<T> action) {

        log.info(" Switching to DB → {}", dbType);

        try {
            //  Setting DB context (
            DataSourceContext.set(dbType);

            //Execute actual business logic
            T result = action.get();

            log.info(" Successfully executed on DB → {}", dbType);

            return result;

        } catch (CustomException ex) {
            //  Handle business exceptions 
            log.error("business exception → {}", ex.getMessage());

            throw ex; 

        } catch (Exception ex) {
            // Handle system exceptions
            log.error("system error on DB → {}", dbType, ex);

            throw new RuntimeException("Database operation failed");

        } finally {
            
            DataSourceContext.clear();

            log.info("Cleared DB context");
        }
    }
}
