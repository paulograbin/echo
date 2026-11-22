# ---- build stage ----
FROM maven:3.10-eclipse-temurin-27 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# ---- runtime stage ----
FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /app/target/echo.jar ./echo.jar

ENV PORT=7000
EXPOSE 7000

ENTRYPOINT ["java", "-jar", "echo.jar"]
