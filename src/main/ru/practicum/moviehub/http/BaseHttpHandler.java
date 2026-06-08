package ru.practicum.moviehub.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.google.gson.Gson;

import java.io.*;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public abstract class BaseHttpHandler implements HttpHandler {
    protected static final String CT_JSON = "application/json; charset=UTF-8";
    protected static final Gson gson = new Gson();

    protected Endpoint getEndpoint(URI requestUri, String requestMethod) throws Exception {
        String path = requestUri.getPath();
        String query = requestUri.getQuery();
        String[] pathParts = path.split("/");
        String method = requestMethod.toUpperCase();

        switch (method) {
            case "GET": {
                if (pathParts.length == 2 && pathParts[1].equalsIgnoreCase("movies")) {
                    if (query != null && query.startsWith("year=")) {
                        return Endpoint.GET_MOVIE_BY_YEAR;
                    }
                    return Endpoint.GET_MOVIES;
                } else if (pathParts.length == 3 && pathParts[1].equalsIgnoreCase("movies")) {
                    return Endpoint.GET_MOVIE_BY_ID;
                }
                break;
            }
            case "POST": {
                if (pathParts.length == 2 && pathParts[1].equalsIgnoreCase("movies")) {
                    return Endpoint.POST_MOVIE;
                }
                break;
            }
            case "DELETE": {
                if (pathParts.length == 3 && pathParts[1].equalsIgnoreCase("movies")) {
                    return Endpoint.DELETE_MOVIE;
                }
                break;
            }
            default:
                throw new Exception("Метод " + method + " не поддерживается");
        }

        return Endpoint.UNKNOWN;
    }

    protected void sendJson(HttpExchange ex, int status, Object data) throws IOException {
        String json = gson.toJson(data);
        ex.getResponseHeaders().set("Content-Type", CT_JSON);

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    protected void sendNoContent(HttpExchange ex, int status) throws IOException {
        ex.getResponseHeaders().set("Content-Type", CT_JSON);
        ex.sendResponseHeaders(status, -1);
    }

    protected int getMovieId(URI uri) throws Exception {
        String path = uri.getPath();
        String[] splitPath = path.split("/");

        try {
            return Integer.parseInt(splitPath[2]);
        } catch (NumberFormatException e) {
            throw new Exception("ID должен быть числом, а получено: " + splitPath[2], e);
        }
    }

    protected int getMovieYear(URI uri) throws Exception {
        String query = uri.getQuery();
        try {
            return Integer.parseInt(query.substring(5));
        } catch (NumberFormatException e) {
            throw new Exception("Год должен быть числом, а получено: " + query.substring(5), e);
        }
    }
}