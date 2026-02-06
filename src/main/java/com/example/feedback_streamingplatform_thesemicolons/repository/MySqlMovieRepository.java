package com.example.feedback_streamingplatform_thesemicolons.repository;

import com.example.feedback_streamingplatform_thesemicolons.exceptions.DataAccessException;
import com.example.feedback_streamingplatform_thesemicolons.infrastructure.DbConfig;
import com.example.feedback_streamingplatform_thesemicolons.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlMovieRepository {

    private final DbConfig db;

    public MySqlMovieRepository(DbConfig db) {this.db = db;}


    public int returnCount() {
        String sql = "SELECT COUNT(*) FROM movies";

        //try-with-resources
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("COUNT(*)");
            } else {
                return -1; //there needed to be another return value
            }

        } catch (Exception e) {
            throw new DataAccessException("Error in returnCount()", e);
        }
    }

    public List<Movie> findAll() {
        String sql = "SELECT movie_id, movie_name, movie_genre, movie_rating FROM movies ORDER BY movie_name";

        List<Movie> result = new ArrayList<>();

        //try-with-resources
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;

        } catch (Exception e) {
            throw new DataAccessException("Error in findAll()", e);
        }
    }

    private Movie mapRow(ResultSet rs) throws SQLException {
        return new Movie(rs.getInt("movie_id"), rs.getString("movie_name"), rs.getString("movie_genre"), rs.getInt("movie_rating"));
    }

}
