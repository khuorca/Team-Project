package util;

import java.sql.*;

public final class Database {
    private Database() {}
    public static Connection connect() throws Exception {
        Class.forName("oracle.jdbc.OracleDriver");
        return DriverManager.getConnection(config("DB_URL"),config("DB_USER"),config("DB_PASSWORD"));
    }

    private static String config(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) throw new IllegalStateException(key+" is required");
        return value;
    }

}
