package interfaz;

import java.util.Scanner;

// Lee datos del teclado y repite la pregunta si el dato no es válido
public class Lector {
    private Scanner scanner;

    public Lector() {
        this.scanner = new Scanner(System.in);
    }

    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine();
    }

    public int leerEntero(String mensaje) {
        int numero = 0;
        boolean valido = false;
        for (; !valido; ) {
            String texto = leerTexto(mensaje).trim();
            try {
                numero = Integer.parseInt(texto);
                valido = true;
            } catch (NumberFormatException e) {
                System.out.println("Error: ingresa un número entero válido.");
            }
        }
        return numero;
    }

    public double leerDecimal(String mensaje) {
        double numero = 0;
        boolean valido = false;
        for (; !valido; ) {
            // Se acepta coma o punto como separador decimal
            String texto = leerTexto(mensaje).trim().replace(",", ".");
            try {
                numero = Double.parseDouble(texto);
                valido = true;
            } catch (NumberFormatException e) {
                System.out.println("Error: ingresa un número válido (ejemplo: 25.50).");
            }
        }
        return numero;
    }

    public boolean leerSiNo(String mensaje) {
        boolean respuesta = false;
        boolean valido = false;
        for (; !valido; ) {
            String texto = leerTexto(mensaje + " (s/n): ").trim().toLowerCase();
            if (texto.equals("s")) {
                respuesta = true;
                valido = true;
            } else if (texto.equals("n")) {
                respuesta = false;
                valido = true;
            } else {
                System.out.println("Error: responde con s o n.");
            }
        }
        return respuesta;
    }
}
