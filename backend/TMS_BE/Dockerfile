# ---------- Build stage: Maven + JDK 8 ----------
FROM maven:3.9.9-eclipse-temurin-8 AS build
WORKDIR /app
# Cache dependency trước (tận dụng layer cache khi chỉ đổi source)
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Runtime stage: JRE 8 ----------
FROM eclipse-temurin:8-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 11080
# Cấu hình DB/MinIO truyền qua biến môi trường (xem docker-compose.yml)
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
