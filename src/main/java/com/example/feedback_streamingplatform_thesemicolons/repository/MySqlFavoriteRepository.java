package com.example.feedback_streamingplatform_thesemicolons.repository;

import com.example.feedback_streamingplatform_thesemicolons.exceptions.DataAccessException;
import com.example.feedback_streamingplatform_thesemicolons.infrastructure.DbConfig;
import com.example.feedback_streamingplatform_thesemicolons.model.Movie;
import com.example.feedback_streamingplatform_thesemicolons.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlFavoriteRepository {
    private final DbConfig db;

    public MySqlFavoriteRepository(DbConfig db) {this.db = db;}

    //TODO - for testing
    public String findAll() {
        String sql = "SELECT * FROM favorites";

        //try-with-resources
        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            String result = "F-id  m-id   u-id";
            while (rs.next()) {
                result += "\n" + rs.getInt("favorite_id") + "    " + rs.getInt("movie_id") + "    " + rs.getInt("user_id");
            }
            return result;

        } catch (Exception e) {
            throw new DataAccessException("Error in findAllFavorites()", e);
        }
    }


    public List<Movie> findUserFavoritesByUserId(int id) {
        String sql = "SELECT movies.movie_id, movie_name, movie_genre, movie_rating " +
                "FROM movies, users, favorites " +
                "WHERE favorites.user_id = users.user_id " +
                "AND favorites.movie_id = movies.movie_id " +
                "AND favorites.user_id = ?";

        List<Movie> result = new ArrayList<>();

        try (Connection con = db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                result.add(mapMovieRow(rs));
            }
            return result;

        } catch (Exception e) {
            throw new DataAccessException("Error in findUserFavoritesByUserId()", e);
        }
    }

    public void addUserFavorite(int movieId, int userId) {
        String sql = "INSERT INTO favorites (movie_id, user_id) VALUES (?, ?)";

        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, movieId);
            ps.setInt(2, userId);

            ps.executeUpdate();

        } catch (Exception e) {
            throw new DataAccessException("Error in addUserFavorite()", e);
        }
    }

    public void removeUserFavorite(int movieId, int userId) {
        //limit makes sure only one will be deleted
        String sql = "delete from favorites where movie_id = ? and user_id = ? limit 1";

        try (Connection con = db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, movieId);
            ps.setInt(2, userId);

            ps.executeUpdate();

        } catch (Exception e) {
            throw new DataAccessException("Error in removeUserFavorite()", e);
        }
    }

    private Movie mapMovieRow(ResultSet rs) throws SQLException {
        return new Movie(rs.getInt("movie_id"), rs.getString("movie_name"), rs.getString("movie_genre"), rs.getInt("movie_rating"));
    }
}
