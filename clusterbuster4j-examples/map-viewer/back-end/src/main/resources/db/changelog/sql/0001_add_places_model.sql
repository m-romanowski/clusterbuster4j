CREATE TABLE places
(
    id       UUID         NOT NULL PRIMARY KEY NOT NULL,
    name     VARCHAR(255) NOT NULL,
    location geometry(Point, 4326) NOT NULL
);

CREATE INDEX idx_places_location
    ON places USING gist (location);
