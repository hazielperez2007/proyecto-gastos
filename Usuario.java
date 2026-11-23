package modelo;

import java.util.ArrayList;

// Estudiante que usa el sistema: guarda su mesada y sus propios gastos
public class Usuario {
    private String nombre;
    private double mesada;
    private ArrayList<Gasto> gastos;

    public Usuario() {
        this.nombre = "";
        this.mesada = 0;
        this.gastos = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getMesada() {
        return mesada;
    }

    public void setMesada(double mesada) {
        this.mesada = mesada;
    }

    public ArrayList<Gasto> getGastos() {
        return gastos;
    }
}
