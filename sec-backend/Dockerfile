FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY gradlew gradlew
COPY build.gradle settings.gradle ./
COPY gradle gradle
COPY src src

RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app

RUN addgroup --system appgroup && adduser --system --ingroup appgroup appuser

COPY --from=build /workspace/build/libs/*.jar /app/app.jar

USER appuser:appgroup
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
