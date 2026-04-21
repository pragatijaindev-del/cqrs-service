package com.cqrs.demo.service;

import com.cqrs.demo.config.DBType;
import com.cqrs.demo.config.DataSourceContext;
import org.slf4j.Logger; 
import org.slf4j.LoggerFactory; 
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component

// wrapper class ensure correct db setoperation excute,cleanup
public class DBExecutor {

    
    private static final Logger log = LoggerFactory.getLogger(DBExecutor.class);

    public <T> T execute(DBType dbType, Supplier<T> action) {

        log.info("DBExecutor: Switching to DB → {}", dbType); 

        try {
            DataSourceContext.set(dbType);

            T result = action.get(); 

            log.info("DBExecutor: Successfully executed on DB → {}", dbType); 

            return result;

        } catch (Exception ex) {

            log.error("DBExecutor: Error while executing on DB → {}", dbType, ex); 

            throw ex; 

        } finally {

            DataSourceContext.clear(); 

            log.info("DBExecutor: Cleared DB context"); 
        }
    }
}