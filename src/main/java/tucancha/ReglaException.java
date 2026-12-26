package tucancha;

/** La operación no cumple una regla del negocio. */
public class ReglaException extends RuntimeException {
    public ReglaException(String mensaje) {
        super(mensaje);
    }
}
