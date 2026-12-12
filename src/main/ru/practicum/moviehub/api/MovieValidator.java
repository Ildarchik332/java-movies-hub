package ru.practicum.moviehub.api;

import ru.practicum.moviehub.model.Movie;

import java.util.ArrayList;
import java.util.List;

public class MovieValidator {
    private static final int MAX_YEAR = java.time.LocalDate.now().getYear() + 1;

    public static List<String> validate(Movie movie) {
        List<String> details = new ArrayList<>();

        if (movie.getTitle() == null || movie.getTitle().trim().isEmpty()) {
            details.add("название не должно быть пустым");
        } else if (movie.getTitle().length() > 100) {
            details.add("название не должно превышать 100 символов");
        }

        if (movie.getYear() == null || movie.getYear() < 1888 || movie.getYear() > MAX_YEAR) {
            details.add("год должен быть между 1888 и " + MAX_YEAR);
        }

        return details;
    }
}
