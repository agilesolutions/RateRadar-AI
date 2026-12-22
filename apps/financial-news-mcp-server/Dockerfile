FROM gradle:9-jdk25 AS build
WORKDIR /workspace
COPY . .
RUN gradle bootJar --no-daemon
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar app.jar
USER 10001
EXPOSE 8085
ENTRYPOINT ["java","-jar","/app/app.jar"]
