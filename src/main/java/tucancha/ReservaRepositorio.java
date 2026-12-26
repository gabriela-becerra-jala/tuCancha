package tucancha;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.h2.tools.RunScript;

/** Acceso a la tabla reservas. */
public class ReservaRepositorio {

    private final String url;

    public ReservaRepositorio(String nombreBase) {
        this.url = "jdbc:h2:mem:" + nombreBase + ";DB_CLOSE_DELAY=-1";
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, "sa", "");
    }

    /** Crea la tabla y carga los datos iniciales. */
    public void iniciar() throws SQLException {
        try (Connection c = conectar()) {
            RunScript.execute(c, new InputStreamReader(
                    ReservaRepositorio.class.getResourceAsStream("/datos.sql"), StandardCharsets.UTF_8));
        }
    }

    public List<Reserva> listar() throws SQLException {
        List<Reserva> lista = new ArrayList<>();
        try (Connection c = conectar();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM reservas ORDER BY id")) {
            while (r.next()) {
                lista.add(leer(r));
            }
        }
        return lista;
    }

    public Optional<Reserva> buscar(int id) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement p = c.prepareStatement("SELECT * FROM reservas WHERE id = ?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? Optional.of(leer(r)) : Optional.empty();
            }
        }
    }

    public boolean estaOcupada(int cancha, LocalDate fecha, int horaInicio, int duracion) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reservas"
                + " WHERE estado = 'CONFIRMADA' AND cancha = ? AND fecha = ?"
                + " AND hora_inicio = ?";
        try (Connection c = conectar();
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, cancha);
            p.setDate(2, Date.valueOf(fecha));
            p.setInt(3, horaInicio);
            try (ResultSet r = p.executeQuery()) {
                r.next();
                return r.getInt(1) > 0;
            }
        }
    }

    public Reserva guardar(int cancha, LocalDate fecha, int horaInicio, int duracion, double total)
            throws SQLException {
        String sql = "INSERT INTO reservas (cancha, fecha, hora_inicio, duracion, total, estado)"
                + " VALUES (?, ?, ?, ?, ?, 'CONFIRMADA')";
        try (Connection c = conectar();
             PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setInt(1, cancha);
            p.setDate(2, Date.valueOf(fecha));
            p.setInt(3, horaInicio);
            p.setInt(4, duracion);
            p.setDouble(5, total);
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) {
                r.next();
                return new Reserva(r.getInt(1), cancha, fecha, horaInicio, duracion, total, "CONFIRMADA");
            }
        }
    }

    public void cancelar(int id) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement p = c.prepareStatement(
                     "UPDATE reservas SET estado = 'CANCELADA' WHERE id = ?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }

    private Reserva leer(ResultSet r) throws SQLException {
        return new Reserva(r.getInt("id"), r.getInt("cancha"), r.getDate("fecha").toLocalDate(),
                r.getInt("hora_inicio"), r.getInt("duracion"), r.getDouble("total"), r.getString("estado"));
    }
}
