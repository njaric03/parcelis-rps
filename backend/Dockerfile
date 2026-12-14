FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -DskipTests package

FROM eclipse-temurin:21-jre-noble
COPY --from=build /app/target/backend.jar /app/backend.jar
CMD ["java", "-jar", "/app/backend.jar"]
