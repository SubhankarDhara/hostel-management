# Build stage
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

# Runtime stage (tuned for 512MB free-tier containers)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8020
ENTRYPOINT ["sh", "-c", "java -XX:+UseSerialGC -Xms128m -Xmx384m -Dserver.port=${PORT:-8020} -jar app.jar"]
