FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/catalog-service-1.0.0.jar app.jar
USER 1001
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
