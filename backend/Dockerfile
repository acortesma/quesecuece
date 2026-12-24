# Needs the jar in target/, built with: ./mvnw package
#
# Both stages share the base, so the AOT cache is recorded with the exact Java that will use it.
# The base has no shell: RUN needs the JSON form.
ARG BASE=gcr.io/distroless/java25-debian13:nonroot

FROM ${BASE} AS builder
USER root
WORKDIR /application
COPY target/*.jar /build/application.jar

# Splits the jar into dependencies and our own code.
RUN ["java", "-Djarmode=tools", "-jar", "/build/application.jar", "extract", "--destination", "/application"]

# Starts the application once to record the AOT cache. There is no database while the image
# is built, so these properties keep Flyway and Hibernate from connecting. They only apply here.
RUN ["java", \
    "-XX:+UseSerialGC", \
    "-XX:AOTCacheOutput=application.aot", \
    "-Dspring.context.exit=onRefresh", \
    "-Dspring.flyway.enabled=false", \
    "-Dspring.jpa.hibernate.ddl-auto=none", \
    "-Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false", \
    "-Dspring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect", \
    "-Dspring.datasource.url=jdbc:postgresql://localhost/training", \
    "-jar", "application.jar"]

# The image. Dependencies go first: they rarely change, so a new version reuses that layer.
# The path must be the one used to record the cache.
FROM ${BASE}
WORKDIR /application
COPY --from=builder /application/lib ./lib
COPY --from=builder /application/application.jar /application/application.aot ./
ENTRYPOINT ["java", "-XX:+UseSerialGC", "-XX:MaxRAMPercentage=50", "-XX:AOTCache=application.aot", "-jar", "application.jar"]
