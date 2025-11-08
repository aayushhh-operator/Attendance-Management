package com.attendance.repository.jdbc;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SchemaInitializer {
    public static void ensureSchema(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS classes (id VARCHAR(64) PRIMARY KEY, name VARCHAR(255) NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users (id VARCHAR(64) PRIMARY KEY, name VARCHAR(255) NOT NULL, username VARCHAR(255) UNIQUE NOT NULL, password VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS students (id VARCHAR(64) PRIMARY KEY, name VARCHAR(255) NOT NULL, class_id VARCHAR(64) NOT NULL, username VARCHAR(255) UNIQUE NOT NULL, password VARCHAR(255) NOT NULL, FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE CASCADE)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS attendance (id VARCHAR(64) PRIMARY KEY, student_id VARCHAR(64) NOT NULL, class_id VARCHAR(64) NOT NULL, date DATE NOT NULL, status VARCHAR(10) NOT NULL, marked_by VARCHAR(64) NOT NULL, UNIQUE(student_id, date), FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE, FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE CASCADE)");
        }
    }
}


