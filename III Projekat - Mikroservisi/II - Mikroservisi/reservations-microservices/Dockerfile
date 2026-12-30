# syntax=docker/dockerfile:1
#
# Jedan Dockerfile za svih pet aplikacija. Koju aplikaciju pravimo bira se argumentom SERVICE:
#
#   docker build --build-arg SERVICE=catalog-service -t reservations/catalog-service:1.0 .
#
# docker-compose.yml ga koristi pet puta, po jednom za svaki servis i gateway.
# Na tvom računaru ne trebaju ni Maven ni JDK: kod se kompajlira unutar Docker-a.

# ---------- 1. faza: kompajliranje (Maven + JDK 21) ----------
FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE
WORKDIR /src
COPY . .
# -pl = samo ovaj modul, -am = i ono od čega zavisi (platform-common).
# Keš za Maven biblioteke: preuzimaju se samo prvi put. sharing=locked: servisi se ne
# kompajliraju istovremeno nad istim kešom (to bi moglo da ošteti preuzete fajlove).
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -B -q -pl ${SERVICE} -am package -DskipTests

# ---------- 2. faza: samo ono što treba za pokretanje (JRE + jar) ----------
FROM eclipse-temurin:21-jre
ARG SERVICE
WORKDIR /app
COPY --from=build /src/${SERVICE}/target/${SERVICE}-1.0.0.jar app.jar
# Aplikacija ne radi kao root (OpenShift to i zahteva).
USER 1001
ENTRYPOINT ["java", "-jar", "app.jar"]
