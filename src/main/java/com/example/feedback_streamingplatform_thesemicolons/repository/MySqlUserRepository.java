package com.example.feedback_streamingplatform_thesemicolons.repository;

import com.example.feedback_streamingplatform_thesemicolons.exceptions.DataAccessException;
import com.example.feedback_streamingplatform_thesemicolons.infrastructure.DbConfig;
import com.example.feedback_streamingplatform_thesemicolons.model.Movie;
import com.example.feedback_streamingplatform_thesemicolons.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MySqlUserRepository {
    private final DbConfig db;

    public MySqlUserRepository(DbConfig db) {this.db = db;}

    public User findUserByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email =?";

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            } else {
                return null; //there needed to be another return value
            }
            
        } catch (Exception e) {
            throw new DataAccessException("Error in findUserByEmail()");
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(rs.getInt("user_id"), rs.getString("user_name"), rs.getString("email"));
    }
}
