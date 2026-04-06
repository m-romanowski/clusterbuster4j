package dev.marcinromanowski.mapviewer.places.dto;

public record PlaceMarkerDto(
    int clusterSize,
    GeoLocationDto coords,
    String placeName
) {

}
