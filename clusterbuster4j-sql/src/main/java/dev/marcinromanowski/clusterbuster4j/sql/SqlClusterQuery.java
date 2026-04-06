package dev.marcinromanowski.clusterbuster4j.sql;

import com.querydsl.sql.ProjectableSQLQuery;

record SqlClusterQuery<T>(ProjectableSQLQuery<T, ?> get) implements ClusterQuery<T> {

}
