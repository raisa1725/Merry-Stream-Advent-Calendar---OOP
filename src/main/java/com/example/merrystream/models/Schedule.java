package com.example.merrystream.models;

import java.util.HashMap;
import java.util.Map;

public class Schedule {
    private Map<Integer, Movie> calendar;

    public Schedule() {
        this.calendar = new HashMap<>();
    }

    public void addMovie(int day, Movie movie) {
        calendar.put(day, movie);
    }

    public Movie getMovie(int day) {
        return calendar.get(day);
    }
}
