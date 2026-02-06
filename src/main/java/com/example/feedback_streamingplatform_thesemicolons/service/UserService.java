package com.example.feedback_streamingplatform_thesemicolons.service;

import com.example.feedback_streamingplatform_thesemicolons.exceptions.InvalidEmailException;
import com.example.feedback_streamingplatform_thesemicolons.model.User;
import com.example.feedback_streamingplatform_thesemicolons.repository.MySqlMovieRepository;
import com.example.feedback_streamingplatform_thesemicolons.repository.MySqlUserRepository;

public class UserService {
    private final MySqlUserRepository repo;

    public UserService(MySqlUserRepository repo) {this.repo = repo;}

    public User findUserByEmail(String email) {
        validateEmail(email);
        return repo.findUserByEmail(email);
    }

    private void validateEmail(String email) {
        if (!email.contains("@")){
            throw new InvalidEmailException("Email must contain '@'");
        }
    }
}
