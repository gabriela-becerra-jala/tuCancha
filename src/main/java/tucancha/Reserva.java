package tucancha;

import java.time.LocalDate;

public record Reserva(int id, int cancha, LocalDate fecha, int horaInicio,
                      int duracion, double total, String estado) {
}
