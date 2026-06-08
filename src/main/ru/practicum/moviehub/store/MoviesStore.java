package ru.practicum.moviehub.store;

import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.model.Movie;

import java.time.LocalDate;
import java.util.*;

public class MoviesStore {
    private final Map<Integer, Movie> movies = new HashMap<>();
    private int nextId = 1;

    public int addMovie(Movie movie) {
        if (isDuplicate(movie)) return -1;

        movie.setId(nextId++);
        movies.put(movie.getId(), movie);
        return movie.getId();
    }

    public boolean deleteMovie(int id) {
        return movies.remove(id) != null;
    }

    public Optional<Movie> getMovieById(int id) {
        return Optional.ofNullable(movies.get(id));
    }

    public boolean isDuplicate(Movie movie) {
        return movies.values().stream()
                .anyMatch(m -> m.getTitle().equalsIgnoreCase(movie.getTitle()) && m.getYear() == movie.getYear());
    }

    public List<Movie> getMoviesByYear(int year) {
        return movies.values().stream()
                .filter(movie -> movie.getYear() == year)
                .toList();
    }

    public List<Movie> getMovieList() {
        return new ArrayList<>(movies.values());
    }

    public ErrorResponse validationErrors(Movie movie) {
        ErrorResponse errorResponse = new ErrorResponse("ошибка валидации фильма");
        try {
            if (movie == null) {
                errorResponse.addDetail("Фильм не может быть null");
            } else {
                int currentYear = LocalDate.now().getYear();
                if ((movie.getYear() < 1888) || (movie.getYear() > currentYear + 1)) {
                    errorResponse.addDetail("год должен быть между 1888 и " + currentYear);
                }
                if (movie.getTitle() == null || movie.getTitle().isBlank()) {
                    errorResponse.addDetail("название не должно быть пустым");
                }
                if (movie.getTitle().length() > 100) {
                    errorResponse.addDetail("Название не может превышать 100 символов");
                }
            }

            return errorResponse;
        } catch (Exception e) {
            errorResponse.addDetail("синтаксическая ошибка JSON");
            return errorResponse;
        }
    }

    public void clearListMovie() {
        movies.clear();
        nextId = 1;
    }
}