# --- Giai đoạn 1: Build Stage ---
# Sử dụng base image bạn yêu cầu (Maven + Amazon Corretto 24)
FROM maven:3.9.9-amazoncorretto-24 AS build

# Đặt thư mục làm việc
WORKDIR /app

# Copy file pom.xml và thư mục .mvn (nếu có) từ ngữ cảnh build (đã là 'backend')
COPY .mvn* .mvn/
COPY pom.xml .

# Tải tất cả dependencies (tận dụng Docker layer caching)
RUN mvn dependency:go-offline -B

# Copy toàn bộ mã nguồn từ ngữ cảnh build ('backend') vào /app
COPY src ./src

RUN mvn package -Pprod -DskipTests

# --- Giai đoạn 2: Runtime Stage ---
# Sử dụng base image Java 17 JRE để chạy (như dự định ban đầu)
FROM eclipse-temurin:17-jre-jammy

# Đặt một số biến môi trường làm placeholder
ENV SPRING_DATASOURCE_URL=""
ENV SPRING_DATASOURCE_USERNAME=""
ENV SPRING_DATASOURCE_PASSWORD=""
ENV SPRING_JPA_DATABASE_PLATFORM="org.hibernate.dialect.PostgreSQLDialect"
ENV AI_API_KEY=""
ENV AI_API_URL=""
ENV APP_JWT_SECRET=""
ENV SPRING_FLYWAY_URL=""
ENV SPRING_FLYWAY_USER=""
ENV SPRING_FLYWAY_PASSWORD=""

# Tạo thư mục làm việc
WORKDIR /app

# Copy file JAR đã được build ở Giai đoạn 1 vào image cuối cùng
# Đường dẫn giờ đây sẽ là /app/target/...
COPY --from=build /app/target/backendSpringBoot-0.0.1-SNAPSHOT.jar app.jar

# Chỉ định port
EXPOSE 8080

# Lệnh để chạy ứng dụng khi container khởi động
ENTRYPOINT ["java", "-jar", "/app/app.jar"]