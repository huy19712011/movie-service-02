package com.example.movieservice02;

import com.example.movieservice02.dto.MovieDetails;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.ProblemDetail;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@AutoConfigureRestTestClient
class MovieDetailsApiTest {

    @Autowired
    RestTestClient restTestClient;

    @Test
    @DisplayName("Should return full movie details by id")
    void shouldReturnMovieDetails() {
        var movie = restTestClient.get()
                .uri("/api/movies/{id}", 1)
                .exchange()
                .expectStatus().isOk()
                .expectBody(MovieDetails.class)
                .returnResult()
                .getResponseBody();

        assertThat(movie.id()).isEqualTo(1L);
        assertThat(movie.title()).isEqualTo("Silver Harbor");
        assertThat(movie.voteCount()).isEqualTo(500);
        assertThat(movie.releaseDate()).isEqualTo(LocalDate.of(2018, 5, 10));
        assertThat(movie.genres()).containsExactly("Drama", "Thriller");
        assertThat(movie.themes()).containsExactly("Coastal");
    }

    @Test
    @DisplayName("Should return null fields as JSON null")
    void shouldReturnNullFieldsAsJsonNull() {
        var body = restTestClient.get()
                .uri("/api/movies/{id}", 12)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult()
                .getResponseBody();

        assertThat(body)
                .contains("\"posterPath\":null")
                .contains("\"genres\":null");
    }

    @Test
    @DisplayName("Should return 404 ProblemDetail when ID does not exist")
    void shouldReturn404WhenNotFound() {
        var problem = restTestClient.get()
                .uri("/api/movies/{id}", 99999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(ProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(problem.getStatus()).isEqualTo(404);
        assertThat(problem.getTitle()).isEqualTo("Not Found");
    }

    @Test
    @DisplayName("Should return 400 ProblemDetail when ID is not numeric")
    void shouldReturn400WhenIdIsNotNumeric() {
        var problem = restTestClient.get()
                .uri("/api/movies/{id}", "abc")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(problem.getTitle()).isEqualTo("Bad Request");
    }
}
