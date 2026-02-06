package com.example.feedback_streamingplatform_thesemicolons.service;

import com.example.feedback_streamingplatform_thesemicolons.exceptions.DataAccessException;
import com.example.feedback_streamingplatform_thesemicolons.exceptions.EmailNotFoundException;
import com.example.feedback_streamingplatform_thesemicolons.model.Movie;
import com.example.feedback_streamingplatform_thesemicolons.model.User;
import com.example.feedback_streamingplatform_thesemicolons.repository.MySqlFavoriteRepository;
import com.example.feedback_streamingplatform_thesemicolons.repository.MySqlMovieRepository;

import java.util.List;

public class FavoriteService {
    private final MySqlFavoriteRepository repo;
    private final MovieService movieService;
    private final UserService userService;

    public FavoriteService(MySqlFavoriteRepository repo, MovieService movieService, UserService userService) {
        this.repo = repo;
        this.movieService = movieService;
        this.userService = userService;
    }

    //TODO - til test
    public String getAll() {
        return repo.findAll();
    }

    public List<Movie> findFavoritesByUserEmail(String email) {
        User user = userService.findUserByEmail(email);
        if (user == null) {
            throw new EmailNotFoundException("Email " + email + " does not exist");
        }
        return repo.findUserFavoritesByUserId(user.getId());
    }

    public List<Movie> addUserFavorite(Movie movie, String email) throws DataAccessException {
        int movieId = movie.getId();
        User user = userService.findUserByEmail(email);
        int userId = user.getId();
        repo.addUserFavorite(movieId, userId);

        /*Movie newFavorite = repo.addUserFavorite(movieId, userId);
        List<Movie> oldFavorites = findFavoritesByUserEmail(email);
        List<Movie> newFavoritesList = oldFavorites;
        newFavoritesList.add(newFavorite);

        return newFavoritesList;*/

        List<Movie> updatedFavorites = findFavoritesByUserEmail(email);

        return updatedFavorites;
    }

    public List<Movie> removeUserFavorite(Movie movie, String email) {
        int movieId = movie.getId();
        User user = userService.findUserByEmail(email);
        int userId = user.getId();
        repo.removeUserFavorite(movieId, userId);

        List<Movie> updatedFavorites = findFavoritesByUserEmail(email);

        return updatedFavorites;
    }
}
