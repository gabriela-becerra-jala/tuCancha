package tucancha;

public class CalculadoraTarifa {

    public static double calcularTotal(int horaInicio, int duracion) {
        if (duracion < 1 || duracion > 4) {
            throw new IllegalArgumentException("Duración inválida");
        }
        double tarifa = (horaInicio > 17) ? 150 : 100;
        double total = tarifa * duracion;
        if (duracion > 3) {
            total = total * 0.90;
        }
        return total;
    }
}
