package ru.practicum.moviehub.store;

import ru.practicum.moviehub.model.Movie;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MoviesStore {
    private final List<Movie> movieList;

    public MoviesStore() {
        movieList = new ArrayList<>();
    }
    public MoviesStore(List<Movie> movieList) {
        this.movieList = new ArrayList<>(movieList);
    }

    public void addMovie(Movie movie) {
        movieList.add(movie);
    }

    public void removeMovie(Movie movie) {
        movieList.remove(movie);
    }

    public Optional<Movie> getMovie(Movie movie) {
        if (movie == null) return Optional.empty();

        return movieList.stream()
                .filter(result -> result.equals(movie))
                .findFirst();
    }

    public List<Movie> getMovieList() {
        return new ArrayList<>(movieList);
    }

    public void clearListMovie() {
        movieList.clear();
    }
}