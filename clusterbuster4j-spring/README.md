# clusterbuster4j-spring

`clusterbuster4j-spring` provides Spring-oriented wiring for the SQL module.

## What It Contains

- [SpringSqlQueryFactory](./src/main/java/dev/marcinromanowski/clusterbuster4j/spring/SpringSqlQueryFactory.java), a
  small `SQLQueryFactory` variant backed by Spring's `DataSource` handling
- a default constructor that uses the PostGIS Querydsl configuration used by the core clustering module
- an overload for supplying a custom Querydsl `Configuration` when needed

## Dependency

```xml
<dependency>
    <groupId>dev.marcinromanowski</groupId>
    <artifactId>clusterbuster4j-spring</artifactId>
    <version>${clusterbuster4j.version}</version>
</dependency>
```

## Usage Example

```java
@Bean
SpringSqlQueryFactory sqlQueryFactory(DataSource dataSource) {
    return new SpringSqlQueryFactory(dataSource);
}
```

Use the explicit constructor when you need a custom Querydsl `Configuration`:

```java
@Bean
SpringSqlQueryFactory sqlQueryFactory(DataSource dataSource) {
    return new SpringSqlQueryFactory(customConfiguration(), dataSource);
}
```
