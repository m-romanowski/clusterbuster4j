package dev.marcinromanowski.mapviewer.places.infrastructure;

import dev.marcinromanowski.clusterbuster4j.sql.spatial.BoundingBox;
import dev.marcinromanowski.clusterbuster4j.sql.spatial.LatLng;
import dev.marcinromanowski.mapviewer.places.PlacesFacade;
import dev.marcinromanowski.mapviewer.places.dto.GetPlacesQuery;
import dev.marcinromanowski.mapviewer.places.dto.PlaceMarkerDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/places")
class PlacesController {

  private final PlacesFacade facade;

  @GetMapping
  List<PlaceMarkerDto> getPlaces(
      @RequestParam("zoom") int zoom,
      @RequestParam("north") double north,
      @RequestParam("east") double east,
      @RequestParam("south") double south,
      @RequestParam("west") double west
  ) {
    val query = new GetPlacesQuery(
        zoom,
        new BoundingBox(new LatLng(north, east), new LatLng(south, west))
    );
    return facade.get(query);
  }

}
