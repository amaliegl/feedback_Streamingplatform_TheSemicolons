package com.example.feedback_streamingplatform_thesemicolons.service;

import com.example.feedback_streamingplatform_thesemicolons.model.Movie;
import com.example.feedback_streamingplatform_thesemicolons.repository.MySqlMovieRepository;

import java.util.List;

public class MovieService {
    private final MySqlMovieRepository repo;

    public MovieService(MySqlMovieRepository repo) {this.repo = repo;}

    public int getCount() {
        return repo.returnCount();
    }

    public List<Movie> getAll() {
        return repo.findAll();
    }
}
