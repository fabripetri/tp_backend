# Usa una imagen base con Java 21
FROM eclipse-temurin:21-jdk-jammy


# Establece el directorio de trabajo dentro del contenedor
WORKDIR /app

# Copia el archivo JAR ejecutable desde la carpeta target al contenedor
# El archivo JAR se crea cuando ejecutas "mvn package"
COPY target/solicitudes-service-1.0.0.jar app.jar

# Expone el puerto en el que se ejecutará la aplicación
EXPOSE 8082

# Comando para ejecutar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
