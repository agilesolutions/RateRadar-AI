FROM gradle:9.1.0-jdk25 AS build
WORKDIR /src
COPY . .
RUN gradle --no-daemon clean bootJar
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /src/build/libs/*.jar app.jar
USER 10001
EXPOSE 8084
ENTRYPOINT ["java","-jar","/app/app.jar"]
