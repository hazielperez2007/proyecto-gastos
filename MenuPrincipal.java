package interfaz;

import java.time.LocalDate;
import java.util.ArrayList;
import modelo.Gasto;
import modelo.GastoRecurrente;
import modelo.Usuario;
import negocio.GestorGastos;
import negocio.GestorPresupuesto;
import negocio.GestorProyeccion;

// Menú principal por consola: conecta al usuario con los tres módulos
public class MenuPrincipal {
    private Lector lector;
    private Usuario usuario;
    private GestorPresupuesto presupuesto;
    private GestorGastos gastos;
    private GestorProyeccion proyeccion;

    public MenuPrincipal(LocalDate hoy) {
        this.lector = new Lector();
        this.usuario = new Usuario();
        this.presupuesto = new GestorPresupuesto(usuario);
        this.gastos = new GestorGastos(usuario, hoy);
        this.proyeccion = new GestorProyeccion(usuario, hoy);
    }

    public void iniciar() {
        System.out.println("=== Sistema de control y proyección de gastos estudiantiles ===");
        // Sin mesada no se puede calcular nada, por eso se pide primero
        for (; !presupuesto.tieneDatos(); ) {
            System.out.println("Primero registra tus datos.");
            pedirDatos();
        }
        for (boolean salir = false; !salir; ) {
            mostrarMenu();
            int opcion = lector.leerEntero("Elige una opción: ");
            if (opcion == 1) {
                pedirDatos();
            } else if (opcion == 2) {
                registrarGastoUnico();
            } else if (opcion == 3) {
                registrarGastoRecurrente();
            } else if (opcion == 4) {
                gestionarGastos();
            } else if (opcion == 5) {
                verProyeccion();
            } else if (opcion == 0) {
                System.out.println("Hasta pronto.");
                salir = true;
            } else {
                System.out.println("Error: opción no válida.");
            }
        }
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("--- Menú principal ---");
        System.out.println("Estudiante: " + usuario.getNombre()
                + " | Mesada: $" + String.format("%.2f", usuario.getMesada()));
        System.out.println(presupuesto.clasificarPerfil());
        System.out.println("1. Configuración (nombre y mesada)");
        System.out.println("2. Registrar gasto único");
        System.out.println("3. Registrar gasto recurrente");
        System.out.println("4. Consultar, editar o eliminar gastos");
        System.out.println("5. Ver proyección del mes");
        System.out.println("0. Salir");
    }

    // ---------- Módulo 1: Presupuesto ----------

    private void pedirDatos() {
        String nombre = lector.leerTexto("Nombre del estudiante: ");
        double mesada = lector.leerDecimal("Mesada mensual (en dólares): ");
        System.out.println(presupuesto.registrarDatos(nombre, mesada));
    }

    // ---------- Módulo 2: Gastos ----------

    private String pedirCategoria() {
        System.out.println("Categoría: 1. Transporte  2. Comida  3. Estudios  4. Ocio  5. Otros");
        String categoria = "";
        for (; categoria.equals(""); ) {
            categoria = gastos.categoriaPorOpcion(lector.leerEntero("Elige la categoría (1-5): "));
            if (categoria.equals("")) {
                System.out.println("Error: elige una categoría entre 1 y 5.");
            }
        }
        return categoria;
    }

    private void registrarGastoUnico() {
        System.out.println("--- Registrar gasto único ---");
        String nombre = lector.leerTexto("Nombre del gasto: ");
        double monto = lector.leerDecimal("Monto: ");
        int dia = lector.leerEntero("Día del mes (1-" + gastos.getDiasDelMes() + "): ");
        String categoria = pedirCategoria();
        System.out.println(gastos.registrarGastoUnico(nombre, monto, dia, categoria));
    }

    private void registrarGastoRecurrente() {
        System.out.println("--- Registrar gasto recurrente ---");
        String nombre = lector.leerTexto("Nombre del gasto: ");
        double monto = lector.leerDecimal("Monto por día: ");
        int diaInicio = lector.leerEntero("Día de inicio (1-" + gastos.getDiasDelMes() + "): ");
        ArrayList<String> nombresDias = new ArrayList<>();
        nombresDias.add("lunes");
        nombresDias.add("martes");
        nombresDias.add("miércoles");
        nombresDias.add("jueves");
        nombresDias.add("viernes");
        nombresDias.add("sábado");
        nombresDias.add("domingo");
        ArrayList<Integer> dias = new ArrayList<>();
        for (int i = 0; i < nombresDias.size(); i++) {
            if (lector.leerSiNo("¿Se repite el " + nombresDias.get(i) + "?")) {
                dias.add(i + 1); // 1 = lunes ... 7 = domingo
            }
        }
        String categoria = pedirCategoria();
        System.out.println(gastos.registrarGastoRecurrente(nombre, monto, diaInicio, dias, categoria));
    }

    private void mostrarLista(ArrayList<Gasto> lista) {
        System.out.println("N°  Nombre               Monto      Fecha  Categoría   Tipo        Estado");
        for (int i = 0; i < lista.size(); i++) {
            Gasto g = lista.get(i);
            String estado = "Realizado";
            if (gastos.esProgramado(g)) {
                estado = "Programado";
            }
            String fecha = g.getFecha().getDayOfMonth() + "/" + g.getFecha().getMonthValue();
            System.out.println(String.format("%-3d %-20s $%8.2f  %-6s %-11s %-11s %s",
                    i + 1, g.getNombre(), g.getMonto(), fecha, g.getCategoria(), g.getTipo(), estado));
        }
        System.out.println(String.format("Total registrado: $%.2f (%d gastos)",
                gastos.totalRegistrado(), lista.size()));
    }

    private void gestionarGastos() {
        System.out.println("--- Gastos del mes ---");
        ArrayList<Gasto> lista = gastos.obtenerGastos();
        if (lista.size() == 0) {
            System.out.println("No hay gastos registrados aún.");
            return;
        }
        mostrarLista(lista);
        int numero = lector.leerEntero("Número del gasto a modificar (0 para volver): ");
        if (numero == 0) {
            return;
        }
        if (numero < 1 || numero > lista.size()) {
            System.out.println("Error: el gasto seleccionado no existe.");
            return;
        }
        int posicion = numero - 1;
        System.out.println("1. Editar  2. Eliminar  0. Volver");
        int accion = lector.leerEntero("Elige una opción: ");
        if (accion != 1 && accion != 2) {
            return;
        }
        // Si es recurrente, se pregunta si el cambio afecta a toda la serie
        boolean serie = false;
        if (lista.get(posicion) instanceof GastoRecurrente) {
            System.out.println("Este gasto es recurrente.");
            System.out.println("1. Solo este gasto");
            System.out.println("2. Este y los siguientes de la serie");
            int alcance = lector.leerEntero("Elige una opción: ");
            if (alcance == 2) {
                serie = true;
            } else if (alcance != 1) {
                System.out.println("Error: opción no válida.");
                return;
            }
        }
        if (accion == 1) {
            editar(posicion, serie);
        } else {
            if (serie) {
                System.out.println(gastos.eliminarSerie(posicion));
            } else {
                System.out.println(gastos.eliminarGasto(posicion));
            }
        }
    }

    private void editar(int posicion, boolean serie) {
        String nombre = lector.leerTexto("Nuevo nombre: ");
        double monto = lector.leerDecimal("Nuevo monto: ");
        if (serie) {
            // En una serie no se cambian las fechas, solo los datos del gasto
            String categoria = pedirCategoria();
            System.out.println(gastos.editarSerie(posicion, nombre, monto, categoria));
        } else {
            int dia = lector.leerEntero("Nuevo día del mes (1-" + gastos.getDiasDelMes() + "): ");
            String categoria = pedirCategoria();
            System.out.println(gastos.editarGasto(posicion, nombre, monto, dia, categoria));
        }
    }

    // ---------- Módulo 3: Proyección ----------

    private void verProyeccion() {
        System.out.println("--- Proyección del mes ---");
        String mensaje = proyeccion.mensajeProyeccion();
        if (mensaje.startsWith("Error")) {
            System.out.println(mensaje);
            return;
        }
        System.out.println(String.format("Mesada: $%.2f", usuario.getMesada()));
        System.out.println(String.format("Gastos realizados: $%.2f", proyeccion.totalRealizados()));
        System.out.println(String.format("Gastos programados: $%.2f", proyeccion.totalProgramados()));
        System.out.println(String.format("Saldo disponible hoy: $%.2f", proyeccion.saldoDisponible()));
        System.out.println("Días restantes del mes (contando hoy): " + proyeccion.diasRestantes());
        System.out.println(mensaje);
        System.out.println(proyeccion.mensajeAlerta());
    }
}
