package com.attendance.repository.jdbc;

import com.attendance.config.DbConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JdbcUtil {
    private final DbConfig config;
    public JdbcUtil(DbConfig config) { this.config = config; }
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(config.url, config.user, config.password);
    }
}


