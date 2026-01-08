FROM gradle:8.5-jdk17 AS build
WORKDIR /app

# Leverage Docker layer cache:
# 1) copy only build scripts and resolve dependencies (cached between rebuilds)
COPY build.gradle.kts settings.gradle.kts ./
# RUN gradle --no-daemon --console=plain dependencies

# 2) copy sources and build the app (re-runs when src changes)
COPY src ./src
RUN gradle --no-daemon --console=plain build -x test

# NOTE: using gradle image as runtime to avoid pulling openjdk:17-jdk-slim (network/TLS timeouts)
FROM gradle:8.5-jdk17
WORKDIR /app

# Copy all jars and select the boot jar (exclude *-plain.jar), then rename to app.jar
COPY --from=build /app/build/libs/ /tmp/libs/
RUN set -eux; \
    JAR="$(ls -1 /tmp/libs/*.jar | grep -v -- '-plain.jar' | head -n 1)"; \
    cp "$JAR" /app/app.jar; \
    rm -rf /tmp/libs

ENTRYPOINT ["java", "-jar", "app.jar"]