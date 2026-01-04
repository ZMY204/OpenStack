FROM eclipse-temurin:17-jre-jammy
ARG JAR_FILE=target/*.jar
WORKDIR /app
COPY ${JAR_FILE} /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-Xms256m","-Xmx1024m","-jar","/app/app.jar","--spring.profiles.active=prod"]
