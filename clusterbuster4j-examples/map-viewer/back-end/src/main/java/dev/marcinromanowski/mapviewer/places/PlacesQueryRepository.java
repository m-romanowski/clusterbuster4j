package dev.marcinromanowski.mapviewer.places;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.sql.SQLQuery;
import com.querydsl.sql.SQLQueryFactory;
import dev.marcinromanowski.clusterbuster4j.sql.ClusterQueryBuilder;
import dev.marcinromanowski.mapviewer.places.dto.GeoLocationDto;
import dev.marcinromanowski.mapviewer.places.dto.GetPlacesQuery;
import dev.marcinromanowski.mapviewer.places.dto.PlaceMarkerDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.geolatte.geom.Geometry;

@RequiredArgsConstructor
class PlacesQueryRepository implements PlacesRepository {

  private static final int MIN_ZOOM = 0;
  private static final int MAX_ZOOM = 20;
  private static final String PLACES_TABLE = "places";

  private final SQLQueryFactory queryFactory;

  @Override
  public List<PlaceMarkerDto> findAllBy(GetPlacesQuery query) {
    val namePath = Expressions.stringPath("name");
    val locationPath = Expressions.path(Geometry.class, "location");
    final SQLQuery<Tuple> baseQuery = new SQLQuery<>()
        .select(namePath, locationPath)
        .from(Expressions.path(String.class, PLACES_TABLE));
    val clusterQuery = ClusterQueryBuilder.builder(queryFactory)
        .withBaseQuery(baseQuery)
        .withZoom(query.zoom())
        .withMinZoom(MIN_ZOOM)
        .withMaxZoom(MAX_ZOOM)
        .withBoundingBox(query.bbox())
        .withGeometryExpression(locationPath)
        .build();
    return clusterQuery.get()
        .fetch()
        .stream()
        .map(this::toPlaceMarker)
        .toList();
  }

  private PlaceMarkerDto toPlaceMarker(Tuple tuple) {
    val clusterSize = tuple.get(0, Integer.class);
    val lng = tuple.get(1, Double.class);
    val lat = tuple.get(2, Double.class);
    val placeName = clusterSize == 1 ? tuple.get(3, String.class) : null;
    return new PlaceMarkerDto(
        clusterSize,
        new GeoLocationDto(lng, lat),
        placeName
    );
  }

}
