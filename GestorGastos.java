package negocio;

import java.time.LocalDate;
import java.util.ArrayList;
import modelo.Gasto;
import modelo.GastoRecurrente;
import modelo.GastoUnico;
import modelo.Usuario;

// Módulo 2: Gastos (RF3, RF4 y RF5)
public class GestorGastos {
    private Usuario usuario;
    private LocalDate hoy;
    private int siguienteId;
    private int siguienteSerie;

    public GestorGastos(Usuario usuario, LocalDate hoy) {
        this.usuario = usuario;
        this.hoy = hoy;
        this.siguienteId = 1;
        this.siguienteSerie = 1;
    }

    // ---------- Apoyo ----------

    public int getDiasDelMes() {
        return hoy.lengthOfMonth();
    }

    public String categoriaPorOpcion(int opcion) {
        if (opcion == 1) {
            return "transporte";
        } else if (opcion == 2) {
            return "comida";
        } else if (opcion == 3) {
            return "estudios";
        } else if (opcion == 4) {
            return "ocio";
        } else if (opcion == 5) {
            return "otros";
        } else {
            return "";
        }
    }

    public boolean esProgramado(Gasto g) {
        return g.esProgramado(hoy);
    }

    private boolean nombreVacio(String nombre) {
        return nombre == null || nombre.trim().equals("");
    }

    private boolean diaValido(int dia) {
        return dia >= 1 && dia <= hoy.lengthOfMonth();
    }

    private LocalDate fechaDelMes(int dia) {
        return LocalDate.of(hoy.getYear(), hoy.getMonth(), dia);
    }

    // Inserta el gasto manteniendo la lista ordenada por fecha
    private void insertarOrdenado(Gasto nuevo) {
        ArrayList<Gasto> lista = usuario.getGastos();
        int posicion = lista.size();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getFecha().isAfter(nuevo.getFecha())) {
                posicion = i;
                break;
            }
        }
        lista.add(posicion, nuevo);
    }

    private boolean posicionValida(int posicion) {
        return posicion >= 0 && posicion < usuario.getGastos().size();
    }

    // ---------- RF3: gasto único ----------

    public String registrarGastoUnico(String nombre, double monto, int dia, String categoria) {
        if (nombreVacio(nombre)) {
            return "Error: el nombre no puede estar vacío.";
        }
        if (monto <= 0) {
            return "Error: el monto debe ser mayor a cero.";
        }
        if (!diaValido(dia)) {
            return "Error: la fecha debe estar dentro del mes actual.";
        }
        GastoUnico gasto = new GastoUnico(siguienteId, nombre.trim(), monto, fechaDelMes(dia), categoria);
        siguienteId++;
        insertarOrdenado(gasto);
        return "Gasto registrado correctamente.";
    }

    // ---------- RF4: gasto recurrente ----------

    // diasSemana: 1 = lunes ... 7 = domingo
    public String registrarGastoRecurrente(String nombre, double monto, int diaInicio,
                                           ArrayList<Integer> diasSemana, String categoria) {
        if (nombreVacio(nombre)) {
            return "Error: el nombre no puede estar vacío.";
        }
        if (diasSemana.size() == 0) {
            return "Error: debes seleccionar al menos un día de la semana.";
        }
        if (monto <= 0) {
            return "Error: el monto debe ser mayor a cero.";
        }
        if (!diaValido(diaInicio)) {
            return "Error: la fecha debe estar dentro del mes actual.";
        }
        int cantidad = 0;
        double total = 0;
        // Regla de negocio: un gasto por cada día que coincide hasta fin de mes
        for (int dia = diaInicio; dia <= hoy.lengthOfMonth(); dia++) {
            LocalDate fecha = fechaDelMes(dia);
            int diaSemana = fecha.getDayOfWeek().getValue();
            if (diasSemana.contains(diaSemana)) {
                GastoRecurrente gasto = new GastoRecurrente(siguienteId, nombre.trim(), monto,
                        fecha, categoria, siguienteSerie);
                siguienteId++;
                insertarOrdenado(gasto);
                cantidad++;
                total = total + monto;
            }
        }
        if (cantidad == 0) {
            return "Error: no hay días que coincidan en lo que resta del mes.";
        }
        siguienteSerie++;
        return String.format("Gasto recurrente registrado. Se generaron %d gastos por un total de $%.2f.",
                cantidad, total);
    }

    // ---------- RF5: consultar, editar y eliminar ----------

    public ArrayList<Gasto> obtenerGastos() {
        return usuario.getGastos();
    }

    public double totalRegistrado() {
        double total = 0;
        for (Gasto g : usuario.getGastos()) {
            total = total + g.getMonto();
        }
        return total;
    }

    // Edita solo el gasto seleccionado (posicion empieza en 0)
    public String editarGasto(int posicion, String nombre, double monto, int dia, String categoria) {
        if (!posicionValida(posicion)) {
            return "Error: el gasto seleccionado no existe.";
        }
        if (nombreVacio(nombre)) {
            return "Error: el nombre no puede estar vacío.";
        }
        if (monto <= 0) {
            return "Error: el monto debe ser mayor a cero.";
        }
        if (!diaValido(dia)) {
            return "Error: la fecha debe estar dentro del mes actual.";
        }
        Gasto gasto = usuario.getGastos().get(posicion);
        gasto.setNombre(nombre.trim());
        gasto.setMonto(monto);
        gasto.setCategoria(categoria);
        gasto.setFecha(fechaDelMes(dia));
        // Se saca y se vuelve a insertar para mantener el orden por fecha
        usuario.getGastos().remove(posicion);
        insertarOrdenado(gasto);
        return "Gasto actualizado correctamente.";
    }

    // Edita el gasto seleccionado y los siguientes de su misma serie.
    // Los anteriores no cambian porque ya ocurrieron con otros datos.
    public String editarSerie(int posicion, String nombre, double monto, String categoria) {
        if (!posicionValida(posicion)) {
            return "Error: el gasto seleccionado no existe.";
        }
        Gasto seleccionado = usuario.getGastos().get(posicion);
        if (!(seleccionado instanceof GastoRecurrente)) {
            return "Error: el gasto seleccionado no pertenece a una serie recurrente.";
        }
        if (nombreVacio(nombre)) {
            return "Error: el nombre no puede estar vacío.";
        }
        if (monto <= 0) {
            return "Error: el monto debe ser mayor a cero.";
        }
        int idSerie = ((GastoRecurrente) seleccionado).getIdSerie();
        int cambiados = 0;
        for (Gasto g : usuario.getGastos()) {
            if (g instanceof GastoRecurrente) {
                GastoRecurrente r = (GastoRecurrente) g;
                if (r.getIdSerie() == idSerie && !r.getFecha().isBefore(seleccionado.getFecha())) {
                    r.setNombre(nombre.trim());
                    r.setMonto(monto);
                    r.setCategoria(categoria);
                    cambiados++;
                }
            }
        }
        return "Serie actualizada correctamente. Se modificaron " + cambiados + " gastos.";
    }

    public String eliminarGasto(int posicion) {
        if (!posicionValida(posicion)) {
            return "Error: el gasto seleccionado no existe.";
        }
        usuario.getGastos().remove(posicion);
        return "Gasto eliminado correctamente.";
    }

    // Elimina el gasto seleccionado y los siguientes de su misma serie
    public String eliminarSerie(int posicion) {
        if (!posicionValida(posicion)) {
            return "Error: el gasto seleccionado no existe.";
        }
        Gasto seleccionado = usuario.getGastos().get(posicion);
        if (!(seleccionado instanceof GastoRecurrente)) {
            return "Error: el gasto seleccionado no pertenece a una serie recurrente.";
        }
        int idSerie = ((GastoRecurrente) seleccionado).getIdSerie();
        int eliminados = 0;
        // Se recorre al revés para no saltar elementos al eliminar
        for (int i = usuario.getGastos().size() - 1; i >= 0; i--) {
            Gasto g = usuario.getGastos().get(i);
            if (g instanceof GastoRecurrente) {
                GastoRecurrente r = (GastoRecurrente) g;
                if (r.getIdSerie() == idSerie && !r.getFecha().isBefore(seleccionado.getFecha())) {
                    usuario.getGastos().remove(i);
                    eliminados++;
                }
            }
        }
        return "Gastos eliminados correctamente. Se eliminaron " + eliminados + " gastos de la serie.";
    }
}
