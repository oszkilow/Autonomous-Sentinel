# Usamos una imagen ligera de OpenJDK
FROM openjdk:17-jdk-slim
# Copiamos el JAR que genera Maven
COPY target/*.jar app.jar
# Exponemos el puerto de tu aplicación
EXPOSE 8081
# Comando para ejecutar la app
ENTRYPOINT ["java", "-jar", "/app.jar"]