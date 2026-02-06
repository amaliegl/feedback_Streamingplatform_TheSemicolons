package com.example.feedback_streamingplatform_thesemicolons.ui;

import com.example.feedback_streamingplatform_thesemicolons.exceptions.DataAccessException;
import com.example.feedback_streamingplatform_thesemicolons.exceptions.EmailNotFoundException;
import com.example.feedback_streamingplatform_thesemicolons.exceptions.InvalidEmailException;
import com.example.feedback_streamingplatform_thesemicolons.infrastructure.DbConfig;
import com.example.feedback_streamingplatform_thesemicolons.model.Movie;
import com.example.feedback_streamingplatform_thesemicolons.model.User;
import com.example.feedback_streamingplatform_thesemicolons.repository.MySqlFavoriteRepository;
import com.example.feedback_streamingplatform_thesemicolons.repository.MySqlMovieRepository;
import com.example.feedback_streamingplatform_thesemicolons.repository.MySqlUserRepository;
import com.example.feedback_streamingplatform_thesemicolons.service.FavoriteService;
import com.example.feedback_streamingplatform_thesemicolons.service.MovieService;
import com.example.feedback_streamingplatform_thesemicolons.service.UserService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;

public class StreamingController {

    @FXML private Label refreshLabel;
    @FXML private TextField emailField;
    @FXML private Label userFavoriteLabel;
    @FXML private Label emailLabel;

    //binding movie table
    @FXML private TableView<Movie> movieTable;
    @FXML private TableColumn<Movie, String> movieNameColumn;
    @FXML private TableColumn<Movie, String> movieGenreColumn;
    @FXML private TableColumn<Movie, Integer> movieRatingColumn;

    //binding favorite movie table
    @FXML private TableView<Movie> favoriteMovieTable;
    @FXML private TableColumn<Movie, String> favoriteMovieColumn;


    private final ObservableList<Movie> movies = FXCollections.observableArrayList();
    private final ObservableList<Movie> favoriteMoviesByUser = FXCollections.observableArrayList();

    MovieService movieService;
    UserService userService;
    FavoriteService favoriteService;

    @FXML
    public void initialize() {
        DbConfig db = new DbConfig();
        MySqlMovieRepository movieRepo = new MySqlMovieRepository(db);
        movieService = new MovieService(movieRepo);

        MySqlUserRepository userRepo = new MySqlUserRepository(db);
        userService = new UserService(userRepo);

        MySqlFavoriteRepository favoriteRepo = new MySqlFavoriteRepository(db);
        favoriteService = new FavoriteService(favoriteRepo, movieService, userService);

        //set cell value for movies table
        movieNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        movieGenreColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getGenre()));
        movieRatingColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getRating()).asObject());

        //set cell value for Favorite movies table
        favoriteMovieColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));

        movieTable.setItems(movies);
        favoriteMovieTable.setItems(favoriteMoviesByUser);

        refreshMovieTable();
    }


    private void refreshMovieTable() {
        try {
            List<Movie> allMovies = movieService.getAll();
            movies.setAll(allMovies);
            refreshLabel.setText("Amount of loaded movies: " + allMovies.size());
        } catch (DataAccessException dae) {
            dae.printStackTrace();
            String errorDetails = rootCauseMessage(dae);
            showAlert("Error", dae.getMessage() + "\n" + errorDetails);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", e.getMessage());
        }
    }

    private void refreshFavoriteTable(List<Movie> favorites) {
        try {
            favoriteMoviesByUser.setAll(favorites);
            //refreshLabel.setText("Amount of loaded movies: " + allFavorites.size());
            //above is wrong label for favorite table
        } catch (DataAccessException dae) {
            dae.printStackTrace();
            String errorDetails = rootCauseMessage(dae);
            showAlert("Error", dae.getMessage() + "\n" + errorDetails);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", e.getMessage());
        }
    }

    private String rootCauseMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current.getClass().getSimpleName() + ": " + current.getMessage();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    protected void onRefreshButtonClick() {
        refreshMovieTable();
    }

    @FXML
    protected void onSearchButtonClick() {
        clearFavoriteTable(); //clear table
        emailLabel.setText(""); //clear "current chosen user" email label
        String email = emailField.getText().trim();
        favoriteMovieTable.getItems().clear();
        try {
            List<Movie> userFavorites = favoriteService.findFavoritesByUserEmail(email);
            favoriteMoviesByUser.setAll(userFavorites);
            refreshFavoriteTable(userFavorites);

            //Setting labels
            userFavoriteLabel.setText(userService.findUserByEmail(email).getName());
            emailLabel.setText(email);
        } catch (EmailNotFoundException e){
            userFavoriteLabel.setText("Email " + email + " not found");
        } catch (InvalidEmailException e){
            userFavoriteLabel.setText("Invalid email");
        } catch (DataAccessException dae) {
            dae.printStackTrace();
            String errorDetails = rootCauseMessage(dae);
            showAlert("Error", dae.getMessage() + "\n" + errorDetails);
        }
    }

    @FXML
    protected void onAddButtonClick(){
        Movie movie = movieTable.selectionModelProperty().getValue().getSelectedItem();
        String email = emailLabel.getText();
        try {
            List<Movie> newFavoriteList = favoriteService.addUserFavorite(movie, email);
            refreshFavoriteTable(newFavoriteList);

        } catch (DataAccessException dae) {
            dae.printStackTrace();
            String errorDetails = rootCauseMessage(dae);
            showAlert("Error", dae.getMessage() + "\n" + errorDetails);
        }
    }

    @FXML
    protected void onRemoveButtonClick() {
        Movie movie = favoriteMovieTable.selectionModelProperty().getValue().getSelectedItem();
        String email = emailLabel.getText();
        try{
            List<Movie> updatedFavoriteList = favoriteService.removeUserFavorite(movie, email);
            refreshFavoriteTable(updatedFavoriteList);
        } catch (DataAccessException dae){
            dae.printStackTrace();
            String errorDetails = rootCauseMessage(dae);
            showAlert("Error", dae.getMessage() + "\n" + errorDetails);
        }
    }

    private void clearFavoriteTable() {
        List<Movie> emptyList = new ArrayList<>();
        favoriteMoviesByUser.setAll(emptyList);
    }
}
