package com.janathulfrathose.janathulfrathosemart.util;

import java.util.ArrayList;
import java.util.List;

/** Tiny SQL script reader: strips comments and splits on statement terminators. */
public final class SqlScript {

    private SqlScript() {
    }

    /**
     * Splits a script into individual statements. Lines starting with '--' are
     * treated as comments and removed; a statement ends with ';'.
     */
    public static List<String> statements(String script) {
        StringBuilder current = new StringBuilder();
        List<String> statements = new ArrayList<>();
        for (String rawLine : script.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("--")) {
                continue;
            }
            current.append(line).append('\n');
            if (line.endsWith(";")) {
                statements.add(current.toString());
                current.setLength(0);
            }
        }
        if (!current.toString().isBlank()) {
            statements.add(current.toString());
        }
        return statements;
    }
}