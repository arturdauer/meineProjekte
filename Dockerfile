FROM eclipse-temurin:21-jre

WORKDIR /migrationProzess

COPY target/*.war app.war

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.war"]