# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q package -DskipTests

# ---- Run stage ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/helpdesk-0.1.0.jar app.jar

# Render(등 대부분의 클라우드 호스팅)이 PORT 환경변수를 주입하면 application.yml의
# server.port: ${PORT:8090} 설정이 이를 그대로 사용한다.
EXPOSE 8090
ENTRYPOINT ["java", "-jar", "app.jar"]
