package modelo;

import java.time.LocalDate;

// Gasto que ocurre una sola vez (ej: un libro)
public class GastoUnico extends Gasto {

    public GastoUnico(int id, String nombre, double monto, LocalDate fecha, String categoria) {
        super(id, nombre, monto, fecha, categoria);
    }

    @Override
    public String getTipo() {
        return "Único";
    }
}
