package dev.marcinromanowski.clusterbuster4j.sql;

import java.util.Objects;
import java.util.Optional;

public final class Cluster<T> {

    private final int clusterSize;
    private final double lng;
    private final double lat;
    private final T data;

    public Cluster(int clusterSize, double lng, double lat, T data) {
        this.clusterSize = clusterSize;
        this.lng = lng;
        this.lat = lat;
        this.data = data;
    }

    public Cluster(Integer clusterSize, Number lng, Number lat, T data) {
        this(clusterSize.intValue(), lng.doubleValue(), lat.doubleValue(), data);
    }

    public int clusterSize() {
        return clusterSize;
    }

    public double lng() {
        return lng;
    }

    public double lat() {
        return lat;
    }

    public Optional<T> data() {
        return Optional.ofNullable(data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(clusterSize, lng, lat, data);
    }

    @Override
    public String toString() {
        return "Cluster[" +
            "clusterSize=" + clusterSize +
            ", lng=" + lng +
            ", lat=" + lat +
            ", data=" + data() +
            ']';
    }

}
