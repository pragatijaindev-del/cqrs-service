package com.cqrs.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// context holder which decide for current request which database should use		
public class DataSourceContext {

    private static final Logger log = LoggerFactory.getLogger(DataSourceContext.class);

    // ThreadLocal per request db selection store
    private static final ThreadLocal<DBType> context = new ThreadLocal<>();

    // Set DB type
    public static void set(DBType dbType) {
        log.info("Switching DB to: {}", dbType); 
        context.set(dbType);
    }

    
    public static DBType get() {
        return context.get();
    }

    
    public static void clear() {
        log.info("Clearing DB context");
        context.remove();
    }
}