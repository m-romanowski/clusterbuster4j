# map-viewer

`map-viewer` is the first end-to-end example in the repository. It demonstrates how to:

- seed PostgreSQL and PostGIS with example places
- query clustered markers for a viewport and zoom level
- return singleton markers with extra fields such as `placeName`
- render the results on a browser map

## Layout

- [back-end](./back-end) is the Spring Boot API and database setup
- [front-end](./front-end) is the React and Vite client

## Run Everything With Docker Compose

From `clusterbuster4j-examples/map-viewer`:

```bash
docker compose up --build
```

This starts:

- PostgreSQL with PostGIS on `localhost:5432`
- the backend API on `localhost:8080`
- the frontend UI on `http://localhost:4173`

The frontend proxies `/api` requests to the backend container, so the browser only needs the frontend URL.

## Run The Backend

From the repository root:

```bash
./mvnw -pl clusterbuster4j-examples/map-viewer/back-end spring-boot:run
```

The backend expects PostgreSQL with PostGIS on `localhost:5432` using the default credentials defined in
`back-end/src/main/resources/application.yml`.

## Run The Frontend

From `clusterbuster4j-examples/map-viewer/front-end`:

```bash
npm install
npm run dev
```

The Vite development server proxies `/api` requests to `http://localhost:8080`.

## Controls

- mouse wheel zooms the map around its center
- `P` pans the map up
- `L` pans the map down
- `J` zooms out
- `K` zooms in

## Test The Backend

```bash
./mvnw -pl clusterbuster4j-examples/map-viewer/back-end -am test
```
