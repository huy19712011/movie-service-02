INSERT INTO movie (id, title, vote_average, vote_count, release_date, genres)
SELECT 1000 + g, 'Bulk ' || g, 5.0, g, DATE '2000-01-01', ARRAY['Drama']
FROM generate_series(1, 110) AS g;
