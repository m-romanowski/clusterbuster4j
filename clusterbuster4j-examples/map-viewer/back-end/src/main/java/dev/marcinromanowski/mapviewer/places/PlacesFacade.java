package dev.marcinromanowski.mapviewer.places;

import dev.marcinromanowski.mapviewer.places.dto.GetPlacesQuery;
import dev.marcinromanowski.mapviewer.places.dto.PlaceMarkerDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class PlacesFacade {

  private final PlacesRepository placesRepository;

  @Transactional(readOnly = true)
  public List<PlaceMarkerDto> get(GetPlacesQuery query) {
    return placesRepository.findAllBy(query);
  }

}
