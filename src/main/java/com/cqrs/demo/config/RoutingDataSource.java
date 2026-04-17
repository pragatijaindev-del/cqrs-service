package com.cqrs.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

public class RoutingDataSource extends AbstractRoutingDataSource {

    private static final Logger log = LoggerFactory.getLogger(RoutingDataSource.class);

    @Override
    protected Object determineCurrentLookupKey() {

        // Get DB type from ThreadLocal
        DBType dbType = DataSourceContext.get();

        // Fallback → WRITE
        if (dbType == null) {
            dbType = DBType.WRITE;
        }

        log.info("Routing to DB: {}", dbType); 

        return dbType; 
    }
}