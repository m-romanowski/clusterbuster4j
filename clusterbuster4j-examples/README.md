# clusterbuster4j-examples

This module groups runnable examples that exercise the clustering libraries in a realistic application setup.

## Available Examples

- [map-viewer](./map-viewer) shows clustered map markers backed by PostgreSQL, PostGIS, Spring Boot, and React.

## Build

Run the example backend module from the repository root:

```bash
./mvnw -pl clusterbuster4j-examples/map-viewer/back-end -am test
```
