package dev.marcinromanowski.mapviewer.places;

import dev.marcinromanowski.mapviewer.places.dto.GetPlacesQuery;
import dev.marcinromanowski.mapviewer.places.dto.PlaceMarkerDto;
import java.util.List;

@FunctionalInterface
interface PlacesRepository {
  List<PlaceMarkerDto> findAllBy(GetPlacesQuery query);
}
