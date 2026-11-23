package interfaz;

import java.time.LocalDate;

// Punto de entrada del programa
public class Main {
    public static void main(String[] args) {
        MenuPrincipal menu = new MenuPrincipal(LocalDate.now());
        menu.iniciar();
    }
}
