# TuCancha

Aplicación web para reservar canchas de fútbol. Es el caso de práctica de la guía de preparación.

## Requisitos

- JDK 17 o superior
- Maven 3.8 o superior
- Internet la primera vez, para descargar las dependencias

## Uso

Abre una terminal en esta carpeta:

| Acción | Comando |
| --- | --- |
| Iniciar la aplicación | `mvn compile exec:java` |
| Ejecutar las pruebas | `mvn test` |
| Detener la aplicación | `Ctrl + C` |

- Aplicación: http://localhost:8081
- Base de datos: http://localhost:8082

Para entrar a la base de datos usa la URL JDBC `jdbc:h2:mem:tucancha`, el usuario `sa` y la contraseña vacía.

Los datos están en memoria: al reiniciar la aplicación vuelven a su estado inicial.

## Estructura

- `src/main/resources/frontend`: front end (HTML, CSS y JavaScript)
- `src/main/java/tucancha`: back end (API, reglas y acceso a datos)
- `src/main/resources/datos.sql`: tabla y datos iniciales
- `src/test/java/tucancha`: pruebas unitarias
