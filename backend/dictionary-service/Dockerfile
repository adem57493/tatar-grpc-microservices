# Dictionary Service Dockerfile
FROM eclipse-temurin:17-jdk-alpine as builder

WORKDIR /app

# Maven wrapper ve pom.xml kopyala
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Bağımlılıkları indir (cache için)
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Kaynak kodları kopyala
COPY src src

# Uygulamayı derle
RUN ./mvnw package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# JAR dosyasını kopyala
COPY --from=builder /app/target/*.jar app.jar

# Port expose
EXPOSE 8081 9090

# Uygulama başlat
ENTRYPOINT ["java", "-jar", "app.jar"]







