# Build the jar first: ./mvnw package (from the project root)
FROM eclipse-temurin:21-jre
COPY target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "/app.jar"]
