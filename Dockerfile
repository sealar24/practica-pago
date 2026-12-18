# Compilar la tienda y reunir sus librerías
FROM maven:3.9-eclipse-temurin-17 AS construccion
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package dependency:copy-dependencies -DincludeScope=runtime

# Preparar la caja final solo con lo necesario para ejecutar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=construccion /app/target/classes ./classes
COPY --from=construccion /app/target/dependency ./dependency
EXPOSE 8080
CMD ["java", "-cp", "classes:dependency/*", "com.practica.pago.Main"]
