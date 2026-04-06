package dev.marcinromanowski.clusterbuster4j.sql;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.SimplePath;
import com.querydsl.sql.Configuration;
import com.querydsl.sql.SQLQuery;
import com.querydsl.sql.SQLQueryFactory;
import dev.marcinromanowski.clusterbuster4j.base.BaseIntegrationTest;
import dev.marcinromanowski.clusterbuster4j.sql.extension.PostGISTemplateExtension;
import dev.marcinromanowski.clusterbuster4j.sql.spatial.BoundingBox;
import dev.marcinromanowski.clusterbuster4j.sql.spatial.LatLng;
import org.assertj.core.api.Assertions;
import org.geolatte.geom.Geometry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

class ClusterQueryAcceptanceIntegrationTest extends BaseIntegrationTest {

    @BeforeEach
    void setUp() throws SQLException {
        try (final Connection connection = getJdbcConnection()) {
            deleteLocations(connection);
        }
    }

    @Test
    @SuppressWarnings("rawtypes")
    void shouldExecuteClusterUsingRawTupleProjection() throws SQLException {
        // given
        int zoom = 12;
        double swLat = 52.94136;
        double swLng = 18.35364;
        double neLat = 54.10656;
        double neLng = 18.78838;

        final Connection connection = getJdbcConnection();
        final SQLQueryFactory queryFactory = sqlQueryFactory(connection);
        final SimplePath<Geometry> locationExpr = Expressions.path(Geometry.class, "location");
        final SQLQuery<Tuple> baseQuery = new SQLQuery<>()
            .select(
                Expressions.path(String.class, "name"),
                locationExpr
            )
            .from(Expressions.path(String.class, "places"));

        // when
        BoundingBox bbox = new BoundingBox(new LatLng(neLat, neLng), new LatLng(swLat, swLng));
        ClusterQueryBuilder clusterQueryBuilder = ClusterQueryBuilder.builder(queryFactory)
            .withBaseQuery(baseQuery)
            .withZoom(zoom)
            .withMinZoom(6)
            .withMaxZoom(20)
            .withBoundingBox(bbox)
            .withGeometryExpression(locationExpr);
        ClusterQuery<Tuple> clusterQuery = clusterQueryBuilder
            .build();

        // then
        assertThat(clusterQuery.get().fetchCount())
            .isZero();

        // when
        createLocation(connection, "First location", 18.65329, 53.00274);
        createLocation(connection, "Second location", 18.37992, 53.02172);

        // then
        List<Tuple> queryResult = clusterQuery.get()
            .fetch();
        assertThat(queryResult)
            .hasSize(2);

        final Tuple firstLocation = findExactlyOnce(queryResult, tuple -> tuple.size() > 3 && "First location".equals(tuple.get(3, String.class)));
        assertThat(firstLocation)
            .matches(tuple -> Integer.valueOf(1).equals(tuple.get(0, Integer.class))
                && Double.valueOf(18.65329).equals(tuple.get(1, Double.class))
                && Double.valueOf(53.00274).equals(tuple.get(2, Double.class))
            );

        final Tuple secondLocation = findExactlyOnce(queryResult, tuple -> tuple.size() > 3 && "Second location".equals(tuple.get(3, String.class)));
        assertThat(secondLocation)
            .matches(tuple -> Integer.valueOf(1).equals(tuple.get(0, Integer.class))
                && Double.valueOf(18.37992).equals(tuple.get(1, Double.class))
                && Double.valueOf(53.02172).equals(tuple.get(2, Double.class))
            );

        // when
        zoom = 6;
        swLat = 57.43215;
        swLng = 30.53739;
        neLat = 46.69343;
        neLng = 9.11405;
        bbox = new BoundingBox(new LatLng(neLat, neLng), new LatLng(swLat, swLng));
        clusterQueryBuilder = clusterQueryBuilder.withZoom(zoom)
            .withBoundingBox(bbox);
        clusterQuery = clusterQueryBuilder.build();

        // then
        queryResult = clusterQuery.get()
            .fetch();

        assertThat(queryResult)
            .hasSize(1)
            .matches(tuples -> tuples.getFirst().size() == 5
                && Integer.valueOf(2).equals(tuples.getFirst().get(0, Integer.class))
                && Double.valueOf(18.516605).equals(tuples.getFirst().get(1, Double.class))
                && Double.valueOf(53.01223).equals(tuples.getFirst().get(2, Double.class))
                && tuples.getFirst().get(3, Object.class) == null
                && tuples.getFirst().get(4, Object.class) == null
            );

        // when
        createLocation(connection, "Third location", 18.65329, 53.00274);

        // and
        zoom = 12;
        swLat = 54.10656;
        swLng = 18.78838;
        neLat = 52.94136;
        neLng = 18.35364;
        bbox = new BoundingBox(new LatLng(neLat, neLng), new LatLng(swLat, swLng));
        clusterQueryBuilder = clusterQueryBuilder.withZoom(zoom)
            .withBoundingBox(bbox);
        clusterQuery = clusterQueryBuilder.build();

        // then
        queryResult = clusterQuery.get()
            .fetch();
        assertThat(queryResult)
            .hasSize(2);

        final Tuple firstCluster = findExactlyOnce(queryResult, tuple -> Integer.valueOf(2).equals(tuple.get(0, Integer.class)));
        assertThat(firstCluster)
            .matches(tuple -> tuple.size() == 5
                && Double.valueOf(18.65329).equals(tuple.get(1, Double.class))
                && Double.valueOf(53.00274).equals(tuple.get(2, Double.class))
                && tuple.get(3, Object.class) == null
                && tuple.get(4, Object.class) == null
            );

        final Tuple secondCluster = findExactlyOnce(queryResult, tuple -> Integer.valueOf(1).equals(tuple.get(0, Integer.class)));
        assertThat(secondCluster)
            .matches(tuple -> tuple.size() == 5
                && Integer.valueOf(1).equals(tuple.get(0, Integer.class))
                && Double.valueOf(18.37992).equals(tuple.get(1, Double.class))
                && Double.valueOf(53.02172).equals(tuple.get(2, Double.class))
                && "Second location".equals(tuple.get(3, String.class))
            );
    }

    @Test
    @SuppressWarnings("rawtypes")
    void shouldExecuteConstructorProjection() throws SQLException {
        // given
        final Connection connection = getJdbcConnection();
        createLocation(connection, "Grouped one", 18.65329, 53.00274);
        createLocation(connection, "Grouped two", 18.65330, 53.00275);
        createLocation(connection, "Standalone", 18.37992, 53.02172);

        final SQLQueryFactory queryFactory = sqlQueryFactory(connection);
        final SimplePath<Geometry> locationExpr = Expressions.path(Geometry.class, "location");
        final SQLQuery<?> baseQuery = new SQLQuery<>()
            .select(
                Projections.constructor(
                    ConstructorProjectionFixture.class,
                    Expressions.path(String.class, "name"),
                    Expressions.stringTemplate("upper({0})", Expressions.path(String.class, "name"))
                        .as("display_name"),
                    locationExpr.as("projected_location")
                )
            )
            .from(Expressions.path(String.class, "places"));

        final ClusterQuery<Tuple> clusterQuery = ClusterQueryBuilder.builder(queryFactory)
            .withBaseQuery(baseQuery)
            .withZoom(12)
            .withMinZoom(6)
            .withMaxZoom(20)
            .withBoundingBox(new BoundingBox(new LatLng(54.10656, 18.78838), new LatLng(52.94136, 18.35364)))
            .withGeometryExpression(locationExpr.as("projected_location"))
            .build();

        // when
        final List<Tuple> queryResult = clusterQuery.get()
            .fetch();

        // then
        assertThat(queryResult)
            .hasSize(2);

        final Tuple groupedCluster = findExactlyOnce(queryResult, tuple -> Integer.valueOf(2).equals(tuple.get(0, Integer.class)));
        assertThat(groupedCluster)
            .matches(tuple -> tuple.size() == 6
                && tuple.get(3, Object.class) == null
                && tuple.get(4, Object.class) == null
                && tuple.get(5, Object.class) == null
            );

        final Tuple singletonCluster = findExactlyOnce(queryResult, tuple -> Integer.valueOf(1).equals(tuple.get(0, Integer.class)));
        assertThat(singletonCluster)
            .matches(tuple -> tuple.size() == 6
                && "Standalone".equals(tuple.get(3, String.class))
                && "STANDALONE".equals(tuple.get(4, String.class))
                && tuple.get(5, Object.class) != null
            );
    }

    @Test
    @SuppressWarnings("rawtypes")
    void shouldExecuteTypedClusterProjection() throws SQLException {
        // given
        final Connection connection = getJdbcConnection();
        createLocation(connection, "Grouped one", 18.65329, 53.00274);
        createLocation(connection, "Grouped two", 18.65330, 53.00275);
        createLocation(connection, "Standalone", 18.37992, 53.02172);

        final SQLQueryFactory queryFactory = sqlQueryFactory(connection);
        final SimplePath<Geometry> locationExpr = Expressions.path(Geometry.class, "location");
        final SQLQuery<?> baseQuery = new SQLQuery<>()
            .select(
                Projections.constructor(
                    ConstructorProjectionFixture.class,
                    Expressions.path(String.class, "name"),
                    Expressions.stringTemplate("upper({0})", Expressions.path(String.class, "name"))
                        .as("display_name"),
                    locationExpr.as("projected_location")
                )
            )
            .from(Expressions.path(String.class, "places"));

        final ClusterQuery<Cluster<ConstructorProjectionFixture>> clusterQuery = ClusterQueryBuilder.builder(queryFactory)
            .withBaseQuery(baseQuery)
            .withZoom(12)
            .withMinZoom(6)
            .withMaxZoom(20)
            .withBoundingBox(new BoundingBox(new LatLng(54.10656, 18.78838), new LatLng(52.94136, 18.35364)))
            .withGeometryExpression(locationExpr.as("projected_location"))
            .build(
                Projections.constructor(
                    ConstructorProjectionFixture.class,
                    Expressions.path(String.class, "name"),
                    Expressions.path(String.class, "display_name"),
                    Expressions.path(Geometry.class, "projected_location")
                )
            );

        // when
        final List<Cluster<ConstructorProjectionFixture>> queryResult = clusterQuery.get()
            .fetch();

        // then
        assertThat(queryResult)
            .hasSize(2);

        final Cluster<ConstructorProjectionFixture> groupedCluster = findExactlyCluster(queryResult, cluster -> cluster.clusterSize() == 2);
        assertThat(groupedCluster.data())
            .isEmpty();

        final Cluster<ConstructorProjectionFixture> singletonCluster = findExactlyCluster(queryResult, cluster -> cluster.clusterSize() == 1);
        assertThat(singletonCluster.lng())
            .isEqualTo(18.37992);
        assertThat(singletonCluster.lat())
            .isEqualTo(53.02172);
        assertThat(singletonCluster.data())
            .isPresent()
            .satisfies(data -> {
                assertThat(data)
                    .isPresent();
                assertThat(data.get().name)
                    .isEqualTo("Standalone");
                assertThat(data.get().displayName)
                    .isEqualTo("STANDALONE");
                assertThat(data.get().location)
                    .isNotNull();
            });
    }

    private static Tuple findExactlyOnce(List<Tuple> queryResult, Predicate<Tuple> predicate) {
        final List<Tuple> results = queryResult.stream()
            .filter(predicate)
            .toList();
        if (results.size() != 1) {
            throw new IllegalStateException("Unable to find exactly one element");
        }
        return results.getFirst();
    }

    private static <T> T findExactlyCluster(List<T> queryResult, Predicate<T> predicate) {
        final List<T> results = queryResult.stream()
            .filter(predicate)
            .toList();
        if (results.size() != 1) {
            throw new IllegalStateException("Unable to find exactly one element");
        }
        return results.getFirst();
    }

    private SQLQueryFactory sqlQueryFactory(Connection connection) {
        return new SQLQueryFactory(new Configuration(new PostGISTemplateExtension()), () -> connection);
    }

    private void deleteLocations(Connection connection) {
        try {
            final PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM places");
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("SqlNoDataSourceInspection")
    private void createLocation(Connection connection, String name, double lng, double lat) {
        try {
            final PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO places (id, name, location) VALUES (?, ?, ST_SetSRID(ST_MakePoint(?, ?), 4326))");
            preparedStatement.setObject(1, UUID.randomUUID());
            preparedStatement.setString(2, name);
            preparedStatement.setDouble(3, lng);
            preparedStatement.setDouble(4, lat);
            final int result = preparedStatement.executeUpdate();
            Assertions.assertThat(result)
                .isEqualTo(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static class ConstructorProjectionFixture {

        public final String name;
        public final String displayName;
        public final Geometry location;

        public ConstructorProjectionFixture(String name, String displayName, Geometry location) {
            this.name = name;
            this.displayName = displayName;
            this.location = location;
        }

    }

}
