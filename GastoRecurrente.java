package modelo;

import java.time.LocalDate;

// Gasto generado por una regla que se repite (ej: pasaje de lunes a viernes)
public class GastoRecurrente extends Gasto {
    private int idSerie; // todos los gastos de una misma regla comparten la serie

    public GastoRecurrente(int id, String nombre, double monto, LocalDate fecha,
                           String categoria, int idSerie) {
        super(id, nombre, monto, fecha, categoria);
        this.idSerie = idSerie;
    }

    public int getIdSerie() {
        return idSerie;
    }

    @Override
    public String getTipo() {
        return "Recurrente";
    }
}
