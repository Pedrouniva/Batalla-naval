import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class BatallaNaval {
    static Scanner sc = new Scanner(System.in);
    static Random random = new Random();

    public static void main(String[] args) {
        System.out.println("===== BATTLESHIP - BATALLA NAVAL =====");

        System.out.print("Nombre del equipo 1: ");
        Jugador j1 = new Jugador(sc.nextLine());
        System.out.print("Nombre del equipo 2: ");
        Jugador j2 = new Jugador(sc.nextLine());

        configurarBarcos(j1);
        limpiarPantalla();
        configurarBarcos(j2);
        limpiarPantalla();

        Jugador atacante = j1;
        Jugador defensor = j2;

        while (true) {
            System.out.println("Turno de " + atacante.getNombre() + ". Presiona Enter cuando estés listo...");
            sc.nextLine();

            System.out.println("\n--- TU TABLERO ---");
            atacante.getTablero().imprimir(true);
            System.out.println("\n--- TABLERO DE " + defensor.getNombre().toUpperCase() + " ---");
            defensor.getTablero().imprimir(false);
            System.out.println("(~ agua   X tocado   O fallo)");

            String resultado = pedirDisparo(defensor);
            System.out.println(resultado);

            if (defensor.getTablero().todosHundidos()) {
                System.out.println("\n¡¡" + atacante.getNombre() + " GANA!! Hundió toda la flota enemiga.");
                break;
            }
            System.out.println("A " + defensor.getNombre() + " le quedan "
                    + defensor.getTablero().barcosRestantes() + " barcos.");

            System.out.println("Presiona Enter para pasar el turno...");
            sc.nextLine();
            limpiarPantalla();

            Jugador temp = atacante;
            atacante = defensor;
            defensor = temp;
        }
    }

    static Barco[] crearFlota() {
        return new Barco[]{
                new Barco("Grande 1", 5),
                new Barco("Grande 2", 4),
                new Barco("Mediano 1", 3),
                new Barco("Mediano 2", 3),
                new Barco("Pequeño", 2)
        };
    }

    static void configurarBarcos(Jugador jugador) {
        System.out.println("\n===== " + jugador.getNombre() + ": configura tus barcos =====");
        System.out.println("El otro equipo no debe ver la pantalla.");
        System.out.println("1) Colocarlos yo   2) Aleatorio");
        int opcion = leerOpcion();

        Tablero tablero = jugador.getTablero();
        for (Barco barco : crearFlota()) {
            if (opcion == 2) {
                tablero.colocarAleatorio(barco, random);
                continue;
            }

            boolean colocado = false;
            while (!colocado) {
                System.out.println();
                tablero.imprimir(true);
                System.out.println("Coloca el barco " + barco.getNombre() + " (" + barco.getTamano() + " celdas).");
                System.out.println("Escribe las celdas separadas por espacio. Puede tener cualquier forma");
                System.out.println("mientras las celdas estén unidas. Ejemplo: A1 A2 B2");
                System.out.print("> ");
                String[] partes = sc.nextLine().trim().split("\\s+");

                try {
                    ArrayList<int[]> posiciones = new ArrayList<>();
                    for (String p : partes) {
                        posiciones.add(Tablero.leerCoordenada(p));
                    }
                    tablero.colocarBarco(barco, posiciones);
                    colocado = true;
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }

        System.out.println("\nAsí quedó tu flota:");
        tablero.imprimir(true);
        System.out.println("Presiona Enter para continuar...");
        sc.nextLine();
    }

    static String pedirDisparo(Jugador defensor) {
        while (true) {
            System.out.print("¿A dónde disparas? (ej. B7): ");
            try {
                int[] coord = Tablero.leerCoordenada(sc.nextLine());
                return defensor.getTablero().disparar(coord[0], coord[1]);
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static int leerOpcion() {
        while (true) {
            System.out.print("> ");
            String texto = sc.nextLine().trim();
            if (texto.equals("1") || texto.equals("2")) {
                return Integer.parseInt(texto);
            }
            System.out.println("Escribe 1 o 2.");
        }
    }

    static void limpiarPantalla() {
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }
}
