package com.example.movies.util;

import com.example.movies.model.Movie;
import com.example.movies.repository.MovieRepository;
import com.opencsv.CSVReader;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;

@Component
public class MovieDataLoader {

    private final MovieRepository movieRepository;

    public MovieDataLoader(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @PostConstruct
    public void loadMovies() {
        if (movieRepository.count() == 0) {
            try (CSVReader reader = new CSVReader(new InputStreamReader(
                    getClass().getResourceAsStream("/movies.csv")))) {

                reader.skip(1); // Skip header

                String[] data;
                while ((data = reader.readNext()) != null) {
                    Movie movie = new Movie(
                            data[1], // title
                            data[2], // genre
                            Double.parseDouble(data[3]), // rating
                            Integer.parseInt(data[4]) // year
                    );
                    movieRepository.save(movie);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
