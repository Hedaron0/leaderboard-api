# step 1: build the jar
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN sh gradlew bootJar --no-daemon

# step 2: only Java and the jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar
CMD ["java", "-jar", "app.jar"]
