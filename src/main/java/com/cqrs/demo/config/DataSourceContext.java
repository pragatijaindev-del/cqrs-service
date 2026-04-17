package com.cqrs.demo.config;

// this class is responsible to decide  which db will use for current request,

//without this class routing will not work

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DataSourceContext {

	private static final Logger log = LoggerFactory.getLogger(DataSourceContext.class);

	// ThreadLocal per request
	private static final ThreadLocal<DBType> context = new ThreadLocal<>();

	// selecting  DB type
	public static void set(DBType dbType) {
		log.info("Switching DB to: {}", dbType); 
		context.set(dbType);
	}

	// fetching DB type
	public static DBType get() {
		return context.get();
	}

	// Clear after request
	public static void clear() {
		log.info("Clearing DB context");
		context.remove();
	}
}
