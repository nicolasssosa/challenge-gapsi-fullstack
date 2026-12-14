FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace
COPY mvnw ./
COPY .mvn .mvn
COPY pom.xml ./
RUN chmod +x mvnw && ./mvnw -B dependency:go-offline
COPY src ./src
RUN ./mvnw -B package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S appuser && adduser -S appuser -G appuser
COPY --from=build /workspace/target/*.jar /app/app.jar
RUN chown appuser:appuser /app/app.jar
USER appuser
ENV PORT=8080 STORAGE_TYPE=firestore
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
