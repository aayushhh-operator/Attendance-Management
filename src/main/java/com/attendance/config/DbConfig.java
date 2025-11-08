package com.attendance.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class DbConfig {
    public final String url;
    public final String user;
    public final String password;

    private DbConfig(String url, String user, String password) {
        this.url = url; this.user = user; this.password = password;
    }

    public static DbConfig loadIfPresent() {
        Path p = Path.of("db.properties");
        if (!Files.exists(p)) return null;
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(p.toFile())) {
            props.load(fis);
            String url = props.getProperty("jdbc.url");
            String user = props.getProperty("jdbc.user");
            String password = props.getProperty("jdbc.password");
            if (url == null || user == null) return null;
            return new DbConfig(url, user, password == null ? "" : password);
        } catch (IOException e) {
            return null;
        }
    }
}


