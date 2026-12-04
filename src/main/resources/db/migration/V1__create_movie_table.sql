CREATE TABLE movie (
    id            BIGINT PRIMARY KEY,
    title         TEXT,
    vote_average  DOUBLE PRECISION,
    vote_count    INTEGER,
    release_date  DATE,
    revenue       BIGINT,
    runtime       INTEGER,
    backdrop_path TEXT,
    budget        BIGINT,
    homepage      TEXT,
    overview      TEXT,
    popularity    DOUBLE PRECISION,
    poster_path   TEXT,
    genres        TEXT[],
    themes        TEXT[]
);
