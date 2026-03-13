FROM eclipse-temurin:21-jdk-jammy

WORKDIR /app

COPY target/javaweb33_prj-0.0.1-SNAPSHOT.war app.war

EXPOSE 9090

ENTRYPOINT ["java","-jar","app.war"] 