FROM maven:3.9.5-eclipse-temurin-17 AS build

WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Install wget for health checks
RUN apk add --no-cache wget

RUN mkdir -p /app/logs
RUN addgroup -g 1001 -S databank && adduser -S databank -u 1001

COPY --from=build /app/target/Databank-1.0-SNAPSHOT.jar app.jar
RUN chown -R databank:databank /app

USER databank
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

CMD ["java", "-Xmx512m", "-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-production}", "-jar", "app.jar"]