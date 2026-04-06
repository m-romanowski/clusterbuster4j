FROM eclipse-temurin:21-jdk AS build

WORKDIR /workspace

COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY clusterbuster4j-sql clusterbuster4j-sql
COPY clusterbuster4j-spring clusterbuster4j-spring
COPY clusterbuster4j-examples clusterbuster4j-examples

RUN chmod +x mvnw
RUN ./mvnw -pl clusterbuster4j-examples/map-viewer/back-end -am clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /workspace/clusterbuster4j-examples/map-viewer/back-end/target/map-viewer-*.jar /app/map-viewer.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/map-viewer.jar"]
