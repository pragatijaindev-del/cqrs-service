package com.cqrs.demo.service;

import com.cqrs.demo.config.DBType;
import com.cqrs.demo.config.DataSourceContext;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;
// for reusable DB switching, to make service class clean
@Component
public class DBExecutor {

    public <T> T execute(DBType dbType, Supplier<T> action) {
        try {
            DataSourceContext.set(dbType); // set DB
            return action.get();           // execute logic
        } finally {
            DataSourceContext.clear();    // cleanup
        }
    }
}