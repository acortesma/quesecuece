# Needs the jar in target/, built with: ./mvnw package

FROM eclipse-temurin:25-jre AS extractor
WORKDIR /extractor
COPY target/*.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:25-jre
RUN useradd --system --no-create-home app
WORKDIR /application

# From the least to the most frequently changed, so a new version reuses the dependencies
# already uploaded. The AOT cache below changes with every version.
COPY --from=extractor /extractor/extracted/dependencies/ ./
COPY --from=extractor /extractor/extracted/spring-boot-loader/ ./
COPY --from=extractor /extractor/extracted/snapshot-dependencies/ ./
COPY --from=extractor /extractor/extracted/application/ ./

# Set here so that the training run uses the same JVM settings as the real one.
ENV JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -XX:MaxRAMPercentage=50"

# Training run that records the AOT cache. There is no database while the image is built,
# so these properties keep Flyway and Hibernate from connecting. They only apply here.
RUN java -XX:AOTCacheOutput=application.aot \
    -Dspring.context.exit=onRefresh \
    -Dspring.flyway.enabled=false \
    -Dspring.jpa.hibernate.ddl-auto=none \
    -Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
    -Dspring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect \
    -Dspring.datasource.url=jdbc:postgresql://localhost/training \
    -jar application.jar

USER app
ENTRYPOINT ["java", "-XX:AOTCache=application.aot", "-jar", "application.jar"]
