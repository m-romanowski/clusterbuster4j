package dev.marcinromanowski.mapviewer.places;

import com.querydsl.sql.SQLQueryFactory;
import dev.marcinromanowski.clusterbuster4j.spring.SpringSqlQueryFactory;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class PlacesConfiguration {

  @Bean
  SQLQueryFactory sqlQueryFactory(DataSource dataSource) {
    return new SpringSqlQueryFactory(dataSource);
  }

  @Bean
  PlacesRepository placesRepository(SQLQueryFactory queryFactory) {
    return new PlacesQueryRepository(queryFactory);
  }

  @Bean
  PlacesFacade placesFacade(PlacesRepository placesRepository) {
    return new PlacesFacade(placesRepository);
  }

}
