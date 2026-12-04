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
class LatestMovieApiTest {

    @Autowired
    RestTestClient restTestClient;

    @Test
    @DisplayName("Should sort by releaseDate desc with id desc as tie-breaker")
    void shouldSortByReleaseDateDescWithIdTieBreaker() {
        var movies = fetchLatest("/api/movies/latest");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(9L, 4L, 10L, 8L, 2L, 12L, 5L, 1L, 7L, 3L, 11L, 6L);
    }

    @Test
    @DisplayName("Should place null releaseDate last")
    void shouldPlaceNullReleaseDateLast() {
        var movies = fetchLatest("/api/movies/latest");

        assertThat(movies.getLast().id()).isEqualTo(6L);
    }

    @Test
    @DisplayName("Should honor a valid limit")
    void shouldHonorValidLimit() {
        var movies = fetchLatest("/api/movies/latest?limit=3");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(9L, 4L, 10L);
    }

    @Test
    @Sql(scripts = "/sql/insert-movie-bulk.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-movie-fixtures.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @DisplayName("Should apply shared limit rules")
    void shouldApplySharedLimitRules() {
        assertThat(fetchLatest("/api/movies/latest?limit=500")).hasSize(100);
        assertThat(fetchLatest("/api/movies/latest?limit=0")).hasSize(20);
        assertThat(fetchLatest("/api/movies/latest?limit=abc")).hasSize(20);
    }

    private List<MovieSummary> fetchLatest(String uri) {
        return restTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<MovieSummary>>() {})
                .returnResult()
                .getResponseBody();
    }
}
