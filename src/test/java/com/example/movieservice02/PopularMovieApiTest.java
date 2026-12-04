package com.example.movieservice02;

import com.example.movieservice02.dto.MovieSummary;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@AutoConfigureRestTestClient
class PopularMovieApiTest {

    @Autowired
    RestTestClient restTestClient;

    @Test
    @DisplayName("Should sort by voteCount desc with id desc as tie-breaker")
    void shouldSortByVoteCountDescWithIdTieBreaker() {
        var movies = fetchPopular("/api/movies/popular");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(4L, 2L, 10L, 8L, 1L, 7L, 3L, 6L, 9L, 11L, 12L, 5L);
    }

    @Test
    @DisplayName("Should place null voteCount last")
    void shouldPlaceNullVoteCountLast() {
        var movies = fetchPopular("/api/movies/popular");

        assertThat(movies.getLast().id()).isEqualTo(5L);
    }

    @Test
    @DisplayName("Should honor a valid limit")
    void shouldHonorValidLimit() {
        var movies = fetchPopular("/api/movies/popular?limit=5");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(4L, 2L, 10L, 8L, 1L);
    }

    @Test
    @Sql(scripts = "/sql/insert-movie-bulk.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-movie-fixtures.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @DisplayName("Should use default limit 20 when limit is missing, zero, or non-numeric")
    void shouldUseDefaultLimitForInvalidValues() {
        assertThat(fetchPopular("/api/movies/popular")).hasSize(20);
        assertThat(fetchPopular("/api/movies/popular?limit=0")).hasSize(20);
        assertThat(fetchPopular("/api/movies/popular?limit=abc")).hasSize(20);
    }

    @Test
    @Sql(scripts = "/sql/insert-movie-bulk.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-movie-fixtures.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @DisplayName("Should clamp limit above 100 to 100")
    void shouldClampLimitAbove100() {
        var movies = fetchPopular("/api/movies/popular?limit=500");

        assertThat(movies).hasSize(100);
    }

    private List<MovieSummary> fetchPopular(String uri) {
        return restTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<MovieSummary>>() {})
                .returnResult()
                .getResponseBody();
    }
}
