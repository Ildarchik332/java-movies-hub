package ru.practicum.moviehub.http;

import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import ru.practicum.moviehub.api.ErrorResponse;
import ru.practicum.moviehub.api.MovieValidator;
import ru.practicum.moviehub.model.Movie;
import ru.practicum.moviehub.store.MoviesStore;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class MoviesHandler extends BaseHttpHandler {
    private final MoviesStore store;

    public MoviesHandler(MoviesStore store) {
        this.store = store;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        String query = ex.getRequestURI().getQuery();

        try {
            if (method.equalsIgnoreCase("GET")) {
                if (path.equals("/movies")) {
                    if (query != null) {
                        if (query.startsWith("year=")) {
                            try {
                                String yearStr = query.substring(5);
                                int year = Integer.parseInt(yearStr);
                                List<Movie> filtered = store.getAllMovie().stream()
                                        .filter(m -> m.getYear() == year)
                                        .collect(Collectors.toList());
                                sendJson(ex, 200, filtered);
                            } catch (NumberFormatException e) {
                                sendJson(ex, 400, new ErrorResponse("Некорректный параметр запроса — 'year'"));
                            }
                        } else {
                            sendJson(ex, 400, new ErrorResponse("Некорректный параметр запроса"));
                        }
                    } else {
                        sendJson(ex, 200, store.getAllMovie());
                    }
                } else if (path.startsWith("/movies/")) {
                    String[] parts = path.split("/");
                    try {
                        int id = Integer.parseInt(parts[2]);
                        Movie movie = store.findById(id);
                        if (movie != null) {
                            sendJson(ex, 200, movie);
                        } else {
                            sendJson(ex, 404, new ErrorResponse("Фильм не найден"));
                        }
                    } catch (NumberFormatException e) {
                        sendJson(ex, 400, new ErrorResponse("Некорректный ID"));
                    }
                } else {
                    sendJson(ex, 404, new ErrorResponse("Такого эндпоинта не существует"));
                }

            } else if (method.equalsIgnoreCase("POST")) {
                String contentType = ex.getRequestHeaders().getFirst("Content-Type");
                if (contentType == null || !contentType.toLowerCase().startsWith("application/json")) {
                    sendJson(ex, 415, new ErrorResponse("Неподдерживаемый тип данных"));
                    return;
                }

                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Movie incomingMovie;
                try {
                    incomingMovie = gson.fromJson(body, Movie.class);
                    if (incomingMovie == null) {
                        throw new JsonSyntaxException("Пустое тело");
                    }
                } catch (JsonSyntaxException e) {
                    sendJson(ex, 400, new ErrorResponse("Некорректный JSON"));
                    return;
                }
                List<String> details = MovieValidator.validate(incomingMovie);
                if (!details.isEmpty()) {
                    sendJson(ex, 422, new ErrorResponse("Ошибка валидации", details));
                    return;
                }
                Movie savedMovie = store.add(incomingMovie.getTitle(), incomingMovie.getYear());
                sendJson(ex, 201, savedMovie);

            } else if (method.equalsIgnoreCase("DELETE")) {
                if (path.startsWith("/movies/")) {
                    String[] parts = path.split("/");
                    try {
                        int id = Integer.parseInt(parts[2]);
                        boolean deleted = store.delete(id);
                        if (deleted) {
                            sendNoContent(ex);
                        } else {
                            sendJson(ex, 404, new ErrorResponse("Фильм не найден"));
                        }
                    } catch (NumberFormatException e) {
                        sendJson(ex, 400, new ErrorResponse("Некорректный ID"));
                    }
                } else {
                    sendJson(ex, 405, new ErrorResponse("Метод не поддерживается"));
                }

            } else {
                sendJson(ex, 405, new ErrorResponse("Метод не поддерживается"));
            }
        } catch (Exception e) {
            sendJson(ex, 500, new ErrorResponse("Внутренняя ошибка сервера"));
        }
    }
}