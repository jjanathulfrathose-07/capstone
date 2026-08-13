package com.janathulfrathose.janathulfrathosemart.dao.impl;

import com.janathulfrathose.janathulfrathosemart.exception.DatabaseException;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/** Shared plumbing for JDBC-based DAO implementations. */
public abstract class AbstractDao {

    protected final DataSource dataSource;

    protected AbstractDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    protected Connection connection() {
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new DatabaseException("Could not obtain a database connection", e);
        }
    }

    protected static SQLException unwrap(SQLException e) {
        return e;
    }

    protected static RuntimeException dbError(String message, SQLException e) {
        return new DatabaseException(message, e);
    }
}