# clusterbuster4j

`clusterbuster4j` is a small set of Java libraries and examples for clustering geospatial points with SQL and PostGIS.
The core use case is map-style aggregation: given a viewport and zoom level, return markers that are either clusters
or single places with additional details.

![map-viewer demo](./doc/assets/demo.gif)

## Modules

- [clusterbuster4j-sql](./clusterbuster4j-sql) provides the SQL and Querydsl-based clustering query builder.
- [clusterbuster4j-spring](./clusterbuster4j-spring) provides Spring-oriented Querydsl wiring for the SQL module.
- [clusterbuster4j-examples](./clusterbuster4j-examples) contains runnable examples, including `map-viewer`.

## Requirements

- Java 21 for the library modules
- PostgreSQL with the PostGIS extension
- Maven 3.9+ via the provided wrapper
- Docker if you want to run the Testcontainers-backed integration tests

## Build And Test

Build everything:

```bash
./mvnw package
```

Run the full test suite:

```bash
./mvnw test
```

Run only the example backend tests:

```bash
./mvnw -pl clusterbuster4j-examples/map-viewer/back-end -am test
```

## How The Project Is Split

- The SQL module contains the clustering primitives and PostGIS Querydsl template support.
  It supports both raw tuple output and typed `Cluster<T>` projection output.
- The Spring module keeps the Querydsl factory setup small for Spring applications.
- The `map-viewer` example shows an end-to-end flow:
  - `clusterbuster4j-examples/map-viewer/back-end` is a Spring Boot API backed by PostgreSQL/PostGIS
  - `clusterbuster4j-examples/map-viewer/front-end` is a React and Vite UI that renders clustered markers on a map

## Notes

- The clustering query depends on helper SQL aggregation functions. The example application installs them through Liquibase.
- The project currently targets PostgreSQL and PostGIS specifically rather than generic spatial SQL databases.
