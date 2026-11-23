package negocio;

import java.time.LocalDate;
import modelo.Gasto;
import modelo.Usuario;

// Módulo 3: Proyección (RF6 y RF7)
public class GestorProyeccion {
    private Usuario usuario;
    private LocalDate hoy;

    public GestorProyeccion(Usuario usuario, LocalDate hoy) {
        this.usuario = usuario;
        this.hoy = hoy;
    }

    // Gastos que ya ocurrieron (hasta hoy, incluido)
    public double totalRealizados() {
        double total = 0;
        for (Gasto g : usuario.getGastos()) {
            if (!g.esProgramado(hoy)) {
                total = total + g.getMonto();
            }
        }
        return total;
    }

    // Gastos con fecha futura que todavía no ocurren
    public double totalProgramados() {
        double total = 0;
        for (Gasto g : usuario.getGastos()) {
            if (g.esProgramado(hoy)) {
                total = total + g.getMonto();
            }
        }
        return total;
    }

    // Dinero que tiene hoy: mesada menos lo ya gastado
    public double saldoDisponible() {
        return usuario.getMesada() - totalRealizados();
    }

    // Dinero que quedará a fin de mes: descuenta también lo programado
    public double saldoProyectado() {
        return usuario.getMesada() - totalRealizados() - totalProgramados();
    }

    // Días que quedan del mes, contando hoy
    public int diasRestantes() {
        return hoy.lengthOfMonth() - hoy.getDayOfMonth() + 1;
    }

    // Si no hay saldo o no quedan días, el presupuesto diario es 0 (evita divisiones inválidas)
    public double presupuestoDiario() {
        double saldo = saldoProyectado();
        int dias = diasRestantes();
        if (saldo <= 0 || dias <= 0) {
            return 0;
        }
        return saldo / dias;
    }

    // RF6: mensaje del saldo proyectado y el presupuesto diario
    public String mensajeProyeccion() {
        if (usuario.getMesada() <= 0) {
            return "Error: primero debes registrar tu mesada.";
        }
        double saldo = saldoProyectado();
        String mensaje = String.format("Saldo proyectado a fin de mes: $%.2f. Puedes gastar hasta $%.2f por día.",
                saldo, presupuestoDiario());
        if (diasRestantes() <= 0) {
            mensaje = mensaje + " El mes ya terminó, no quedan días para repartir el saldo.";
        } else if (saldo < 0) {
            mensaje = mensaje + " Tu presupuesto no alcanza para cubrir los gastos del mes.";
        }
        return mensaje;
    }

    // RF7: alerta según el estado del saldo proyectado
    public String mensajeAlerta() {
        if (usuario.getMesada() <= 0) {
            return "Error: primero debes registrar tu mesada.";
        }
        double saldo = saldoProyectado();
        if (saldo < 0) {
            return String.format("ALERTA: a este ritmo te faltarán $%.2f a fin de mes.", -saldo);
        } else if (saldo < usuario.getMesada() * 0.10) {
            return "ADVERTENCIA: te quedará muy poco dinero a fin de mes.";
        } else {
            return "Vas bien, mantén el ritmo.";
        }
    }
}
