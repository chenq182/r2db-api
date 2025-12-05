FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY target/r2db-api-0.0.1.jar /app/
COPY ssl.truststore.jks /app/

ENV SPRING_PROFILES_ACTIVE=prod

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "r2db-api-0.0.1.jar"]