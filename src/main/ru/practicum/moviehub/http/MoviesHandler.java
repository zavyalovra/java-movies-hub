package ru.practicum.moviehub.http;

import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class MoviesHandler extends BaseHttpHandler {
    private final MoviesStore moviesStore;

    public MoviesHandler(MoviesStore moviesStore) {
        this.moviesStore = moviesStore;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Headers headers = exchange.getRequestHeaders();
        String  contentType = headers.getFirst("Content-Type");

        try {
            Endpoint endpoint = getEndpoint(exchange.getRequestURI(), exchange.getRequestMethod());
            if (contentType != null && contentType.toLowerCase().startsWith("application/json")) {
                switch (endpoint) {
                    case GET_MOVIES: {
                        sendJson(exchange, 200, moviesStore.getMovieList());
                        break;
                    }
                    case GET_MOVIE_BY_ID: {
                        try {
                            int movieId = getMovieId(exchange.getRequestURI());
                            if (moviesStore.getMovieById(movieId).isPresent()) {
                                sendJson(exchange, 200, moviesStore.getMovieById(movieId).get());
                            } else {
                                ErrorResponse movieNotFound = new ErrorResponse("Ошибка поиска фильма");
                                movieNotFound.addDetail("Фильм с id=" + movieId + " не найден");
                                sendJson(exchange, 404, movieNotFound);
                            }
                        } catch (Exception e) {
                            ErrorResponse idError = new ErrorResponse("Ошибка идентификатора фильма");
                            idError.addDetail(e.getMessage());
                            sendJson(exchange, 400, idError);
                            return;
                        }
                        break;
                    }
                    case GET_MOVIE_BY_YEAR: {
                        try {
                            int year = getMovieYear(exchange.getRequestURI());
                            sendJson(exchange, 200, moviesStore.getMoviesByYear(year));
                        } catch (Exception e) {
                            ErrorResponse yearError = new ErrorResponse("Ошибка года фильма");
                            yearError.addDetail(e.getMessage());
                            sendJson(exchange, 400, yearError);
                            return;
                        }
                        break;
                    }
                    case POST_MOVIE: {
                        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                        Movie movie;
                        try {
                            movie = gson.fromJson(body, Movie.class);
                        } catch (JsonSyntaxException e) {
                            ErrorResponse parseError = new ErrorResponse("Ошибка парсинга JSON");
                            parseError.addDetail("Проверьте структуру запроса JSON");
                            sendJson(exchange, 422, parseError);
                            return;
                        }

                        ErrorResponse errors = moviesStore.validationErrors(movie);
                        if (!errors.getDetails().isEmpty()) {
                            sendJson(exchange, 422, errors);
                            return;
                        }

                        int result = moviesStore.addMovie(movie);
                        if (result > 0) {
                            if (moviesStore.getMovieById(result).isPresent()) {
                                sendJson(exchange, 201, moviesStore.getMovieById(result).get());
                            } else {
                                ErrorResponse addError = new ErrorResponse("Ошибка добавления фильма");
                                addError.addDetail("Неизвестная ошибка при добавлении фильма");
                                sendJson(exchange, 500, addError);
                            }
                        } else {
                            ErrorResponse addError = new ErrorResponse("Ошибка добавления фильма");
                            addError.addDetail("Фильм с таким названием и годом уже существует");
                            sendJson(exchange, 422, addError);
                        }
                        break;
                    }
                    case DELETE_MOVIE: {
                        try {
                            int movieId = getMovieId(exchange.getRequestURI());
                            if (moviesStore.deleteMovie(movieId)) {
                                sendNoContent(exchange, 204);
                            } else {
                                ErrorResponse movieNotFound = new ErrorResponse("Ошибка поиска фильма");
                                movieNotFound.addDetail("Фильм с id=" + movieId + " не найден");
                                sendJson(exchange, 404, movieNotFound);
                            }
                        } catch (Exception e) {
                            ErrorResponse idError = new ErrorResponse("Ошибка идентификатора фильма");
                            idError.addDetail(e.getMessage());
                            sendJson(exchange, 400, idError);
                            return;
                        }
                        break;
                    }
                    default: {
                        ErrorResponse methodError = new ErrorResponse("Ошибка эндпоинта");
                        methodError.addDetail("эндпоинт не поддерживается");
                        sendJson(exchange, 404, methodError);
                    }
                }
            } else {
                sendNoContent(exchange, 415);
            }
        } catch (Exception e) {
            ErrorResponse unknownError = new ErrorResponse("Ошибка запроса");
            unknownError.addDetail(e.getMessage());
            sendJson(exchange, 405, unknownError);
        }
    }
}