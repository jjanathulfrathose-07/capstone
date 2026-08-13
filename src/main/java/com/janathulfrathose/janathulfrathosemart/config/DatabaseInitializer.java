package com.janathulfrathose.janathulfrathosemart.config;

import com.janathulfrathose.janathulfrathosemart.util.SqlScript;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Applies schema.sql on startup and seeds demo data (from seed.sql) the first
 * time the database is empty. Both files ship inside the WAR under /db.
 */
public final class DatabaseInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(DatabaseInitializer.class);

    private DatabaseInitializer() {
    }

    public static void apply() {
        try (Connection conn = HikariDataSourceProvider.get().getConnection()) {
            applyScript(conn, "/db/schema.sql", "schema");
            if (AppConfig.autoSeed() && isEmpty(conn, "SELECT COUNT(*) FROM users")) {
                applyScript(conn, "/db/seed.sql", "seed");
                LOG.info("Demo data seeded");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialise the database", e);
        }
    }

    private static void applyScript(Connection conn, String resource, String label) {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Missing resource " + resource);
            }
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement st = conn.createStatement()) {
                for (String statement : SqlScript.statements(script)) {
                    st.execute(statement);
                }
            }
            LOG.info("Applied {} script: {}", label, resource);
        } catch (Exception e) {
            throw new IllegalStateException("Could not apply " + label + " script", e);
        }
    }

    private static boolean isEmpty(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1) == 0;
        }
    }
}