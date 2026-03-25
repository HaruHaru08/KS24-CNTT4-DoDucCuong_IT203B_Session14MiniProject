package com.flashsale.util;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static boolean initialize() {
        try (Connection connection = DatabaseConnectionManager.getInstance().requireConnection();
             BufferedReader reader = new BufferedReader(new InputStreamReader(loadSchemaStream(), StandardCharsets.UTF_8));
             Statement statement = connection.createStatement()) {

            StringBuilder sql = new StringBuilder();
            String line;
            String delimiter = ";";

            while ((line = reader.readLine()) != null) {
                String trimmedLine = line.trim();

                if (trimmedLine.isEmpty() || trimmedLine.startsWith("--")) {
                    continue;
                }

                if (trimmedLine.startsWith("DELIMITER")) {
                    delimiter = trimmedLine.substring("DELIMITER".length()).trim();
                    continue;
                }

                sql.append(trimmedLine).append('\n');

                if (trimmedLine.endsWith(delimiter)) {
                    String command = sql.toString().trim();
                    command = command.substring(0, command.length() - delimiter.length()).trim();
                    try {
                        statement.execute(command);
                    } catch (SQLException e) {
                        System.err.println("Khong the khoi tao schema voi lenh:");
                        System.err.println(command);
                        System.err.println("Chi tiet: " + e.getMessage());
                    }
                    sql.setLength(0);
                }
            }

            return true;
        } catch (IOException | SQLException e) {
            System.err.println("Khoi tao database that bai: " + e.getMessage());
            return false;
        }
    }

    private static InputStream loadSchemaStream() throws IOException {
        java.io.File sourceSchema = new java.io.File("src/database/schema.sql");
        if (sourceSchema.exists()) {
            return new FileInputStream(sourceSchema);
        }

        InputStream inputStream = DatabaseInitializer.class.getClassLoader().getResourceAsStream("database/schema.sql");
        if (inputStream != null) {
            return inputStream;
        }

        throw new IOException("Khong tim thay file schema.sql");
    }
}
