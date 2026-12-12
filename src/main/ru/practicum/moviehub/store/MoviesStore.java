package ru.practicum.moviehub.store;

import ru.practicum.moviehub.model.Movie;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class MoviesStore {
    private final Map<Integer, Movie> movieMap = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    public List<Movie> getAllMovie() {
        return new ArrayList<>(movieMap.values());
    }

    public Movie add(String title, Integer year) {
        int newId = idGenerator.getAndIncrement();
        Movie movie = new Movie(newId, title, year);
        movieMap.put(newId, movie);
        return movie;
    }

    public Movie findById(int id) {
        return movieMap.get(id);
    }

    public boolean delete(int id) {
        return movieMap.remove(id) != null;
    }

    public void clear() {
        movieMap.clear();
        idGenerator.set(1);
    }
}