package com.janathulfrathose.janathulfrathosemart.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SqlScriptTest {

    @Test
    void splitsStatementsAndStripsComments() {
        String script = "-- header comment\n"
                + "CREATE TABLE IF NOT EXISTS users (id INT);\n"
                + "\n"
                + "ALTER TABLE users ADD COLUMN name VARCHAR(20);\n";
        List<String> statements = SqlScript.statements(script);
        assertEquals(2, statements.size());
        assertEquals("CREATE TABLE IF NOT EXISTS users (id INT);\n", statements.get(0));
        assertEquals("ALTER TABLE users ADD COLUMN name VARCHAR(20);\n", statements.get(1));
    }

    @Test
    void handlesStatementWithoutTrailingNewline() {
        List<String> statements = SqlScript.statements("SELECT 1;");
        assertEquals(1, statements.size());
    }

    @Test
    void multiLineStatementCollectedIntoOne() {
        String script = "CREATE TABLE t (\n"
                + "  id INT,\n"
                + "  name VARCHAR(10)\n"
                + ");";
        List<String> statements = SqlScript.statements(script);
        assertEquals(1, statements.size());
        assertEquals("CREATE TABLE t (\nid INT,\nname VARCHAR(10)\n);\n", statements.get(0));
    }
}