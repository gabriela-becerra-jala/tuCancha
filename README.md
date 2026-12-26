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

## Mas detalles

Desde una sola pantalla, el usuario puede:

Reservar: elige una de tres canchas, la fecha, la hora de inicio y la duración, de 1 a 4 horas, entre las 08:00 y las 23:00.
Ver el total: la hora cuesta Bs 100 si la reserva empieza antes de las 17:00 y Bs 150 desde las 17:00. Con 3 horas o más hay 10 % de descuento.
Consultar las reservas: ve una lista con cancha, fecha, horario, total y estado.
Cancelar: se devuelve el 100 % con 24 horas o más de anticipación, y el 50 % con menos.

Según las reglas, también debe rechazar las reservas que se superponen y mostrar el motivo de cada rechazo.

Por dentro tiene un front end en HTML, CSS y JavaScript, un back end en Java y una base de datos H2 en memoria, que vuelve a sus datos iniciales al reiniciar. Se compila y se prueba con Maven y JUnit.
