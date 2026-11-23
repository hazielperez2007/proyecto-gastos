package modelo;

import java.time.LocalDate;

// Gasto base: guarda los datos comunes de cualquier gasto
public class Gasto {
    private int id;
    private String nombre;
    private double monto;
    private LocalDate fecha;
    private String categoria;

    public Gasto(int id, String nombre, double monto, LocalDate fecha, String categoria) {
        this.id = id;
        this.nombre = nombre;
        this.monto = monto;
        this.fecha = fecha;
        this.categoria = categoria;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    // Un gasto es programado si su fecha todavía no llega
    public boolean esProgramado(LocalDate hoy) {
        return fecha.isAfter(hoy);
    }

    // Las clases hijas devuelven su tipo
    public String getTipo() {
        return "Gasto";
    }
}
