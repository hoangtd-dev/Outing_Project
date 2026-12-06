# syntax=docker/dockerfile:1
# Build context: backend/ (needs root Gradle build + common). Example:
#   docker build -f services/identity-service/Dockerfile -t outingco/identity-service .

FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle.kts build.gradle.kts ./
COPY gradle gradle
COPY common/build.gradle.kts common/
COPY services/identity-service/build.gradle.kts services/identity-service/
COPY services/client-service/build.gradle.kts services/client-service/
COPY services/venue-service/build.gradle.kts services/venue-service/
COPY services/outing-service/build.gradle.kts services/outing-service/
COPY services/transport-service/build.gradle.kts services/transport-service/
COPY services/notification-service/build.gradle.kts services/notification-service/
RUN --mount=type=cache,target=/root/.gradle ./gradlew :services:identity-service:dependencies --no-daemon -q > /dev/null || true
COPY common/src common/src
COPY services/identity-service/src services/identity-service/src
RUN --mount=type=cache,target=/root/.gradle ./gradlew :services:identity-service:bootJar -x test --no-daemon

FROM eclipse-temurin:21-jre-alpine AS runtime
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build --chown=app:app /workspace/services/identity-service/build/libs/identity-service.jar app.jar
USER app
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=docker \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
