package com.example.feedback_streamingplatform_thesemicolons.model;

public class Movie {
    private int id;
    private String name;
    private String genre;
    private int rating;

    public Movie(int id, String name, String genre, int rating){
        this.id = id;
        this.name = name;
        this.genre = genre;
        this.rating = rating;
    }

    public String getName() {return name;}

    public int getId() {return id;}

    public String getGenre() {return genre;}

    public int getRating() {return rating;}

    @Override
    public String toString() {
        return "Movie:" +
                "id:" + id +
                ", name:" + name +
                ", genre:" + genre +
                ", rating:" + rating;
    }
}
