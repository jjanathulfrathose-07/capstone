package com.janathulfrathose.janathulfrathosemart.listener;

import com.janathulfrathose.janathulfrathosemart.config.DatabaseInitializer;
import com.janathulfrathose.janathulfrathosemart.config.HikariDataSourceProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/**
 * On startup: builds the connection pool, then applies schema.sql and seeds
 * demo data if the database is empty. On shutdown: releases the pool.
 */
public class DatabaseListener implements ServletContextListener {

    private static final Logger LOG = LoggerFactory.getLogger(DatabaseListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        LOG.info("JanathulFrathoseMart starting up");
        HikariDataSourceProvider.init();
        DatabaseInitializer.apply();
        LOG.info("Application ready");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        HikariDataSourceProvider.close();
        LOG.info("Application shut down");
    }
}