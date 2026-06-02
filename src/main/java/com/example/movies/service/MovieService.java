package com.example.movies.service;

import com.example.movies.model.Movie;
import com.example.movies.repository.MovieRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MovieService {

    private final MovieRepository movieRepository;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @PostConstruct
    public void initMovies() {
        // Optionally initialize movies into DB here (run only once initially)
        // movieRepository.save(new Movie("Inception", "Sci-Fi", 8.8, 2010));
    }

    public List<Movie> getMoviesFiltered(String title, String genre, String ratingStr, String yearStr) {
        // Trim and assign to final local variables
        final String trimmedTitle = (title != null) ? title.trim() : null;
        final String trimmedGenre = (genre != null) ? genre.trim() : null;
        final String trimmedRatingStr = (ratingStr != null) ? ratingStr.trim() : null;
        final String trimmedYearStr = (yearStr != null) ? yearStr.trim() : null;

        final Double rating = parseDoubleOrNull(trimmedRatingStr);
        final Integer year = parseIntOrNull(trimmedYearStr);

        return movieRepository.findAll().stream()
                .filter(m -> trimmedTitle == null || trimmedTitle.isBlank() || m.getTitle().toLowerCase().contains(trimmedTitle.toLowerCase()))
                .filter(m -> trimmedGenre == null || trimmedGenre.isBlank() || m.getGenre().equalsIgnoreCase(trimmedGenre))
                .filter(m -> rating == null || m.getRating() >= rating)
                .filter(m -> year == null || m.getYear().equals(year))
                .toList();
    }

    private Double parseDoubleOrNull(String str) {
        try {
            return (str != null && !str.isBlank()) ? Double.parseDouble(str) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseIntOrNull(String str) {
        try {
            return (str != null && !str.isBlank()) ? Integer.parseInt(str) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Movie getMovieById(Long id) {
        return movieRepository.findById(id).orElse(null);
    }

    public Movie saveMovie(Movie movie) {
        return movieRepository.save(movie);
    }
}
