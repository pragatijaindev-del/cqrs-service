package com.cqrs.demo.config;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

public class RoutingDataSource extends AbstractRoutingDataSource {

    @Override
    protected Object determineCurrentLookupKey() {

        DBType dbType = DataSourceContext.get();

        if (dbType == null) {
            return DBType.WRITE;
        }

        return dbType;
    }
}