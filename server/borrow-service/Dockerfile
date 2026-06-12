FROM eclipse-temurin:8-jre-alpine
ENV LANG=C.UTF-8
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-jar", "app.jar"]
