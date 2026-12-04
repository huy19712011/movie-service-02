package com.example.movieservice02;

import com.example.movieservice02.dto.MovieSummary;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ProblemDetail;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@AutoConfigureRestTestClient
class SearchMovieApiTest {

    @Autowired
    RestTestClient restTestClient;

    @Test
    @DisplayName("Should return 400 ProblemDetail when neither title nor genre is provided")
    void shouldReturn400WhenNoTitleOrGenre() {
        var problem = restTestClient.get()
                .uri("/api/movies/search?limit=5")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(problem.getTitle()).isEqualTo("Bad Request");
    }

    @Test
    @DisplayName("Should return 400 ProblemDetail when title and genre are blank")
    void shouldReturn400WhenTitleAndGenreBlank() {
        restTestClient.get()
                .uri("/api/movies/search?title={title}&genre={genre}", " ", " ")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Should match title partially and case-insensitively")
    void shouldMatchTitlePartiallyAndCaseInsensitively() {
        var movies = fetchSearch("/api/movies/search?title={title}", "HARBOR");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(10L, 1L);
    }

    @Test
    @DisplayName("Should match genre partially and case-insensitively")
    void shouldMatchGenrePartiallyAndCaseInsensitively() {
        var movies = fetchSearch("/api/movies/search?genre={genre}", "THRILL");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(4L, 1L);
    }

    @Test
    @DisplayName("Should combine title and genre with AND")
    void shouldCombineTitleAndGenreWithAnd() {
        var matching = fetchSearch("/api/movies/search?title={title}&genre={genre}", "harbor", "drama");
        var noMatch = fetchSearch("/api/movies/search?title={title}&genre={genre}", "harbor", "western");

        assertThat(matching).extracting(MovieSummary::id)
                .containsExactly(10L, 1L);
        assertThat(noMatch).isEmpty();
    }

    @Test
    @DisplayName("Should ignore the director parameter")
    void shouldIgnoreDirectorParameter() {
        var movies = fetchSearch("/api/movies/search?title={title}&director={director}", "harbor", "anyone");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(10L, 1L);
    }

    @Test
    @DisplayName("Should ignore blank title when genre is provided")
    void shouldIgnoreBlankTitleWhenGenreProvided() {
        var movies = fetchSearch("/api/movies/search?title={title}&genre={genre}", " ", "drama");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(10L, 1L, 6L);
    }

    @Test
    @Sql(scripts = "/sql/insert-movie-fixtures.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-movie-fixtures.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @DisplayName("Should treat percent sign in title as a literal character")
    void shouldTreatPercentInTitleAsLiteral() {
        var movies = fetchSearch("/api/movies/search?title={title}", "%");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(2001L);
    }

    @Test
    @Sql(scripts = "/sql/insert-movie-fixtures.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-movie-fixtures.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @DisplayName("Should treat underscore in title as a literal character")
    void shouldTreatUnderscoreInTitleAsLiteral() {
        var movies = fetchSearch("/api/movies/search?title={title}", "_");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(2002L);
    }

    @Test
    @DisplayName("Should return empty list when genre contains the separator")
    void shouldReturnEmptyListWhenGenreContainsSeparator() {
        var movies = fetchSearch("/api/movies/search?genre={genre}", "Drama|Thriller");

        assertThat(movies).isEmpty();
    }

    @Test
    @DisplayName("Should sort by voteCount desc with id desc as tie-breaker")
    void shouldSortByVoteCountDesc() {
        var movies = fetchSearch("/api/movies/search?genre={genre}", "drama");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(10L, 1L, 6L);
    }

    @Test
    @DisplayName("Should place null voteCount last")
    void shouldPlaceNullVoteCountLast() {
        var movies = fetchSearch("/api/movies/search?genre={genre}", "romance");

        assertThat(movies).extracting(MovieSummary::id)
                .containsExactly(10L, 5L);
    }

    @Test
    @Sql(scripts = "/sql/insert-movie-bulk.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "/sql/delete-movie-fixtures.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    @DisplayName("Should apply shared limit rules")
    void shouldApplySharedLimitRules() {
        assertThat(fetchSearch("/api/movies/search?genre={genre}&limit={limit}", "drama", "500"))
                .hasSize(100);
        assertThat(fetchSearch("/api/movies/search?genre={genre}&limit={limit}", "drama", "abc"))
                .hasSize(20);
    }

    private List<MovieSummary> fetchSearch(String uri, Object... vars) {
        return restTestClient.get()
                .uri(uri, vars)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<MovieSummary>>() {})
                .returnResult()
                .getResponseBody();
    }
}
