# Needs the jar in target/, built with: ./mvnw package
#
# Only the last stage becomes the image. All of them share the base, so the AOT cache is
# recorded with the exact Java that will use it. The base has no shell: RUN needs the JSON form.
ARG BASE=gcr.io/distroless/java25-debian13:nonroot

# Splits the jar into dependencies and our own code.
FROM ${BASE} AS extractor
USER root
WORKDIR /extractor
COPY target/*.jar application.jar
RUN ["java", "-Djarmode=tools", "-jar", "application.jar", "extract", "--layers", "--destination", "extracted"]

# The application without the cache. From the least to the most frequently changed files,
# so a new version reuses the dependencies already uploaded.
FROM ${BASE} AS application
WORKDIR /application
COPY --from=extractor /extractor/extracted/dependencies/ ./
COPY --from=extractor /extractor/extracted/spring-boot-loader/ ./
COPY --from=extractor /extractor/extracted/snapshot-dependencies/ ./
COPY --from=extractor /extractor/extracted/application/ ./
ENV JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -XX:MaxRAMPercentage=50"

# Starts the application once to record the AOT cache. There is no database while the image
# is built, so these properties keep Flyway and Hibernate from connecting. They only apply here.
FROM application AS trainer
USER root
RUN ["java", \
    "-XX:AOTCacheOutput=application.aot", \
    "-Dspring.context.exit=onRefresh", \
    "-Dspring.flyway.enabled=false", \
    "-Dspring.jpa.hibernate.ddl-auto=none", \
    "-Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false", \
    "-Dspring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect", \
    "-Dspring.datasource.url=jdbc:postgresql://localhost/training", \
    "-jar", "application.jar"]

FROM application
COPY --from=trainer /application/application.aot ./
ENTRYPOINT ["java", "-XX:AOTCache=application.aot", "-jar", "application.jar"]
