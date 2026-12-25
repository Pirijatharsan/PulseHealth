FROM maven:3.9.5-eclipse-temurin-17-alpine AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S app && adduser -S -G app app && mkdir -p /app/data && chown -R app:app /app
WORKDIR /app
COPY --from=build --chown=app:app /build/target/notification-service-1.0.0.jar app.jar
USER app
EXPOSE 8085
ENTRYPOINT ["java","-XX:MaxRAMPercentage=65.0","-jar","app.jar"]
