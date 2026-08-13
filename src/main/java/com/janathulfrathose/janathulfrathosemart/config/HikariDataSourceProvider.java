package com.janathulfrathose.janathulfrathosemart.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Owns the single application-wide HikariCP DataSource. Initialised once by
 * {@code DatabaseListener} and shut down there too, so nothing else in the
 * app ever calls DriverManager.
 */
public final class HikariDataSourceProvider {

    private static final Logger LOG = LoggerFactory.getLogger(HikariDataSourceProvider.class);

    private static volatile HikariDataSource dataSource;

    private HikariDataSourceProvider() {
    }

    public static synchronized void init() {
        if (dataSource != null) {
            return;
        }
        HikariConfig config = new HikariConfig();
        config.setDriverClassName(AppConfig.jdbcDriver());
        config.setJdbcUrl(AppConfig.jdbcUrl());
        config.setUsername(AppConfig.jdbcUser());
        config.setPassword(AppConfig.jdbcPassword());
        config.setMaximumPoolSize(AppConfig.poolMaxSize());
        config.setMinimumIdle(AppConfig.poolMinIdle());
        config.setConnectionTimeout(AppConfig.poolConnectionTimeoutMs());
        dataSource = new HikariDataSource(config);
        LOG.info("DataSource initialised for {}", AppConfig.jdbcUrl());
    }

    public static HikariDataSource get() {
        if (dataSource == null) {
            init();
        }
        return dataSource;
    }

    public static synchronized void close() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
            LOG.info("DataSource closed");
        }
    }
}