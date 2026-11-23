package negocio;

import modelo.Gasto;
import modelo.GastoRecurrente;
import modelo.Usuario;

// Módulo 1: Presupuesto (RF1 y RF2)
public class GestorPresupuesto {
    private Usuario usuario;

    public GestorPresupuesto(Usuario usuario) {
        this.usuario = usuario;
    }

    // RF1: registrar o actualizar nombre y mesada
    public String registrarDatos(String nombre, double mesada) {
        if (nombre == null || nombre.trim().equals("")) {
            return "Error: el nombre no puede estar vacío.";
        }
        if (mesada <= 0) {
            return "Error: la mesada debe ser un número mayor a cero.";
        }
        usuario.setNombre(nombre.trim());
        usuario.setMesada(mesada);
        return "Datos registrados correctamente.";
    }

    // Indica si el estudiante ya registró su mesada
    public boolean tieneDatos() {
        return usuario.getMesada() > 0;
    }

    // Suma de los gastos recurrentes (los gastos fijos del mes)
    public double totalGastosFijos() {
        double total = 0;
        for (Gasto g : usuario.getGastos()) {
            if (g instanceof GastoRecurrente) {
                total = total + g.getMonto();
            }
        }
        return total;
    }

    // RF2: clasificar el perfil según el porcentaje de gastos fijos
    public String clasificarPerfil() {
        if (usuario.getMesada() <= 0) {
            return "Perfil sin clasificar: aún no registras tu mesada.";
        }
        double fijos = totalGastosFijos();
        if (fijos == 0) {
            return "Perfil sin clasificar: aún no registras gastos recurrentes.";
        }
        double porcentaje = fijos / usuario.getMesada() * 100;
        if (porcentaje < 50) {
            return "Perfil: HOLGADO. Tus gastos fijos dejan buen margen.";
        } else if (porcentaje <= 80) {
            return "Perfil: AJUSTADO. Tus gastos fijos ocupan buena parte de tu mesada.";
        } else {
            return "Perfil: EN RIESGO. Tus gastos fijos casi agotan tu mesada.";
        }
    }
}
