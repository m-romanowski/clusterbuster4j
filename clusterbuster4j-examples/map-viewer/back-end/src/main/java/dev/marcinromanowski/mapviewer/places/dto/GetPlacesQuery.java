package dev.marcinromanowski.mapviewer.places.dto;

import dev.marcinromanowski.clusterbuster4j.sql.spatial.BoundingBox;
import lombok.NonNull;

public record GetPlacesQuery(
    int zoom,
    @NonNull
    BoundingBox bbox
) {

  public GetPlacesQuery {
    if (zoom < 0) {
      throw new IllegalArgumentException("Zoom must be greater than or equal to 0");
    }
  }

}
