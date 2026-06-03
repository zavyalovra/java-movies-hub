package ru.practicum.moviehub.http;

import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.store.MoviesStore;

import java.io.IOException;

public class MoviesHandler extends BaseHttpHandler {
    private final MoviesStore moviesStore;

    public MoviesHandler(MoviesStore moviesStore) {
        this.moviesStore = moviesStore;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method =  exchange.getRequestMethod().toUpperCase();

        switch(method) {
            case "GET":
                sendJson(exchange, 200, moviesStore.getMovieList());
                break;
            case "POST":
                break;
            default:
                sendJson(exchange, 400, new ErrorResponse("Метод не поддерживается").getError());
        }
    }
}
