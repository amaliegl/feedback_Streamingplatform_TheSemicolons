package com.example.feedback_streamingplatform_thesemicolons.infrastructure;

import com.example.feedback_streamingplatform_thesemicolons.exceptions.DataAccessException;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * SRP: Ansvarlig for at læse db.properties og give en Connection.
 * Controller må ikke kende til url/user/password direkte.
 */
public class DbConfig {

    private final String url;
    private final String user;
    private final String password;

    public DbConfig() {
        Properties props = new Properties();

        try (InputStream is = getClass().getResourceAsStream("/db.properties")) {
            if (is == null) {
                throw new DataAccessException("Kunne ikke finde db.properties i resources");
            }
            props.load(is);
        } catch (Exception e) {
            throw new DataAccessException("Kunne ikke læse db.properties", e);
        }

        this.url = props.getProperty("db.url");
        this.user = props.getProperty("db.user");
        this.password = props.getProperty("db.password");
    }

    public Connection getConnection() {
        try {
            // DriverManager håndterer MySQL-driveren via mysql-connector dependency
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            throw new DataAccessException("Kunne ikke oprette forbindelse til databasen", e);
        }
    }
}