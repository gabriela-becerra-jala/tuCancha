package tucancha;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Reglas para crear y cancelar reservas. */
public class ReservaServicio {

    private static final int APERTURA = 8;
    private static final int CIERRE = 23;

    private final ReservaRepositorio repositorio;
    private final Clock reloj;

    public ReservaServicio(ReservaRepositorio repositorio, Clock reloj) {
        this.repositorio = repositorio;
        this.reloj = reloj;
    }

    public List<Reserva> listar() throws SQLException {
        return repositorio.listar();
    }

    public synchronized Reserva crear(int cancha, LocalDate fecha, int horaInicio, int duracion)
            throws SQLException {
        if (cancha < 1 || cancha > 3) {
            throw new ReglaException("La cancha no existe");
        }
        if (duracion < 1 || duracion > 4) {
            throw new ReglaException("La duración debe ser de 1 a 4 horas");
        }
        if (horaInicio < APERTURA || horaInicio + duracion > CIERRE) {
            throw new ReglaException("El complejo atiende de 08:00 a 23:00");
        }
        if (repositorio.estaOcupada(cancha, fecha, horaInicio, duracion)) {
            throw new ReglaException("La cancha ya está reservada en ese horario");
        }
        double total = CalculadoraTarifa.calcularTotal(horaInicio, duracion);
        return repositorio.guardar(cancha, fecha, horaInicio, duracion, total);
    }

    /** Cancela la reserva y devuelve el monto que se reembolsa. */
    public synchronized double cancelar(int id) throws SQLException {
        Reserva reserva = repositorio.buscar(id)
                .orElseThrow(() -> new ReglaException("La reserva no existe"));
        if (reserva.estado().equals("CANCELADA")) {
            throw new ReglaException("La reserva ya estaba cancelada");
        }
        LocalDateTime inicio = reserva.fecha().atTime(reserva.horaInicio(), 0);
        Duration anticipacion = Duration.between(LocalDateTime.now(reloj), inicio);
        repositorio.cancelar(id);
        boolean conTiempo = anticipacion.compareTo(Duration.ofHours(24)) >= 0;
        return conTiempo ? reserva.total() : reserva.total() * 0.50;
    }
}
