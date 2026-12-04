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
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@AutoConfigureRestTestClient
class BatchMovieApiTest {

    @Autowired
    RestTestClient restTestClient;

    @Test
    @DisplayName("Should return summaries for the requested ids")
    void shouldReturnSummariesForRequestedIds() {
        var movies = fetchBatch("/api/movies/batch?ids=1,3");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactlyInAnyOrder(1L, 3L);
    }

    @Test
    @DisplayName("Should return empty list when ids parameter is missing")
    void shouldReturnEmptyListWhenIdsMissing() {
        var movies = fetchBatch("/api/movies/batch");

        assertThat(movies).isEmpty();
    }

    @Test
    @DisplayName("Should return empty list when ids parameter is empty")
    void shouldReturnEmptyListWhenIdsEmpty() {
        var movies = fetchBatch("/api/movies/batch?ids=");

        assertThat(movies).isEmpty();
    }

    @Test
    @DisplayName("Should omit ids that do not exist")
    void shouldOmitUnknownIds() {
        var movies = fetchBatch("/api/movies/batch?ids=1,99999");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(1L);
    }

    @Test
    @DisplayName("Should skip malformed ids")
    void shouldSkipMalformedIds() {
        var movies = fetchBatch("/api/movies/batch?ids=1,abc,2");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactlyInAnyOrder(1L, 2L);
    }

    @Test
    @DisplayName("Should dedupe repeated ids")
    void shouldDedupeRepeatedIds() {
        var movies = fetchBatch("/api/movies/batch?ids=1,1,2");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactlyInAnyOrder(1L, 2L);
    }

    @Test
    @Sql(scripts = "/sql/insert-movie-bulk.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-movie-fixtures.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @DisplayName("Should truncate to the first 100 distinct ids")
    void shouldTruncateToFirst100Ids() {
        var ids = IntStream.rangeClosed(1001, 1105)
                .mapToObj(String::valueOf)
                .toList();

        var movies = fetchBatch("/api/movies/batch?ids=" + String.join(",", ids));

        assertThat(movies).hasSize(100);
        assertThat(movies).extracting(MovieSummary::id)
                .contains(1001L, 1100L)
                .doesNotContain(1101L);
    }

    private List<MovieSummary> fetchBatch(String uri) {
        return restTestClient.get()
                .uri(uri)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<MovieSummary>>() {})
                .returnResult()
                .getResponseBody();
    }
}
