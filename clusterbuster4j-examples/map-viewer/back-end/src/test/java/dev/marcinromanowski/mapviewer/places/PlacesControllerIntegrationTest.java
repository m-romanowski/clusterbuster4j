package dev.marcinromanowski.mapviewer.places;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.marcinromanowski.mapviewer.places.dto.PlaceMarkerDto;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class PlacesControllerIntegrationTest {

  @Container
  private static final PostgreSQLContainer POSTGRESQL = new PostgreSQLContainer(
      DockerImageName.parse("postgis/postgis:17-3.6-alpine")
          .asCompatibleSubstituteFor("postgres")
  )
      .withDatabaseName("test")
      .withUsername("test")
      .withPassword("test");

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @DynamicPropertySource
  static void configureDatasource(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRESQL::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRESQL::getUsername);
    registry.add("spring.datasource.password", POSTGRESQL::getPassword);
  }

  @Test
  void shouldReturnClusterCountsAndSingletonDetails() throws Exception {
    // expect
    final List<PlaceMarkerDto> broadResults = performRequest(11);
    assertThat(broadResults)
        .anySatisfy(marker -> {
          assertThat(marker.clusterSize()).isGreaterThan(1);
          assertThat(marker.placeName()).isNull();
        });

    final List<PlaceMarkerDto> detailedResults = performRequest(16);
    assertThat(detailedResults)
        .anySatisfy(marker -> {
          assertThat(marker.clusterSize()).isEqualTo(1);
          assertThat(marker.placeName()).isNotBlank();
        });
  }

  private List<PlaceMarkerDto> performRequest(int zoom) throws Exception {
    final var response = mockMvc.perform(get("/api/v1/places")
            .param("zoom", String.valueOf(zoom))
            .param("north", "51.57")
            .param("east", "0.03")
            .param("south", "51.46")
            .param("west", "-0.16"))
        .andExpect(status().isOk())
        .andReturn()
        .getResponse()
        .getContentAsByteArray();
    return objectMapper.readValue(response, new TypeReference<>() {});
  }

}
