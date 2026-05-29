# Paso 1: Compilar la aplicación con Maven y Java 17
FROM maven:3.8.5-openjdk-17 AS build
COPY . .
RUN mvn clean package -DskipTests

# Paso 2: Ejecutar la aplicación en un contenedor ligero
FROM openjdk:17-jdk-slim
COPY --from=build /target/carrito-0.0.1-SNAPSHOT.jar carrito.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "carrito.jar"]
