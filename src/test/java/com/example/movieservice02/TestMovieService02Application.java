package com.example.movieservice02;

import org.springframework.boot.SpringApplication;

public class TestMovieService02Application {

    public static void main(String[] args) {
        SpringApplication.from(MovieService02Application::main).with(TestcontainersConfiguration.class).run(args);
    }

}
