FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/demo-0.0.1-SNAPSHOT.jar app.jar
# Exposez le port interne de l'application (souvent 8080 par défaut)
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]