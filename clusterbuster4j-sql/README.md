# clusterbuster4j-sql

`clusterbuster4j-sql` builds Querydsl queries that aggregate nearby geometries into map-friendly clusters.
It is designed for PostgreSQL with PostGIS and returns cluster metadata such as coordinates and cluster size.

## What It Does

- groups nearby points with SQL instead of clustering in application memory
- uses viewport bounds and zoom level to drive the clustering result
- keeps singleton rows rich and multi-point clusters compact
- integrates with Querydsl SQL

Internally the generated query uses CTEs and spatial functions, so the target database must support that style of SQL.

## Dependency

```xml
<dependency>
    <groupId>dev.marcinromanowski</groupId>
    <artifactId>clusterbuster4j-sql</artifactId>
    <version>${clusterbuster4j.version}</version>
</dependency>
```

## Database Prerequisites

The clustering query depends on helper SQL aggregation functions. You can install them with the prepared schema under:

- `clusterbuster4j-sql/src/main/resources/sql/postgresql/schema.sql`

Equivalent SQL:

```sql
CREATE OR REPLACE FUNCTION FIRST_AGG(anyelement, anyelement)
    RETURNS anyelement
    LANGUAGE SQL IMMUTABLE STRICT AS 'SELECT $1;';

CREATE OR REPLACE AGGREGATE FIRST (
    sfunc = FIRST_AGG,
    basetype = anyelement,
    stype = anyelement
);
```

## Usage Example

### Raw Tuple Output

```java
final int zoom = 12;
final BoundingBox bbox = new BoundingBox(
    new LatLng(54.10656, 18.78838),
    new LatLng(52.94136, 18.35364)
);

final Connection connection = DriverManager.getConnection(
    "jdbc:postgresql://127.0.0.1:5432/test",
    "postgres",
    "postgres"
);
final SQLQueryFactory factory = new SQLQueryFactory(
    new Configuration(new PostGISTemplateExtension()),
    () -> connection
);
final SimplePath<Geometry> locationExpr = Expressions.path(Geometry.class, "location");
final SQLQuery<Tuple> baseQuery = new SQLQuery<>()
    .select(Expressions.path(String.class, "name"), locationExpr)
    .from(Expressions.path(String.class, "places"));

final ClusterQuery<Tuple> clusterQuery = ClusterQueryBuilder.builder(factory)
    .withBaseQuery(baseQuery)
    .withZoom(zoom)
    .withMinZoom(6)
    .withMaxZoom(20)
    .withBoundingBox(bbox)
    .withGeometryExpression(locationExpr)
    .build();

final List<Tuple> result = clusterQuery.get().fetch();
```

### Typed Cluster Output

If you want a typed payload instead of reading singleton data from `Tuple`, use `build(...)` with an output
projection. The final result shape is `Cluster<T>`.

```java
final SQLQuery<?> baseQuery = new SQLQuery<>()
    .select(
        Projections.constructor(
            PlaceProjection.class,
            Expressions.path(String.class, "name"),
            Expressions.stringTemplate("upper({0})", Expressions.path(String.class, "name"))
                .as("display_name"),
            locationExpr.as("projected_location")
        )
    )
    .from(Expressions.path(String.class, "places"));

final ClusterQuery<Cluster<PlaceProjection>> clusterQuery = ClusterQueryBuilder.builder(factory)
    .withBaseQuery(baseQuery)
    .withZoom(zoom)
    .withMinZoom(6)
    .withMaxZoom(20)
    .withBoundingBox(bbox)
    .withGeometryExpression(locationExpr.as("projected_location"))
    .build(
        Projections.constructor(
            PlaceProjection.class,
            Expressions.path(String.class, "name"),
            Expressions.path(String.class, "display_name"),
            Expressions.path(Geometry.class, "projected_location")
        )
    );

final List<Cluster<PlaceProjection>> result = clusterQuery.get().fetch();
```

## Result Shape

The query returns:

- cluster coordinates in SRID 4326
- cluster size
- original projected fields only when the cluster contains exactly one geometry
- with typed output, singleton payload is available as `cluster.data()`
- with typed output, grouped clusters return `Optional.empty()`

That conditional projection makes it possible to show richer information for singleton markers while keeping grouped
clusters compact.
