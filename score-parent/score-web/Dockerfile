FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/score-web-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
