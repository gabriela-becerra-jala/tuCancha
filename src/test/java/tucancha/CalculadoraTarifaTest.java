package tucancha;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CalculadoraTarifaTest {

    @Test
    void calculaDosHorasEnLaManana() {
        assertEquals(200.0, CalculadoraTarifa.calcularTotal(10, 2), 0.001);
    }

    // Agrega aquí tus pruebas (ejercicio P4)
}
