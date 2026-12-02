import java.util.ArrayList;
import java.util.Random;

public class Tablero {
    public static final int TAM = 10;

    public static final char AGUA = '~';
    public static final char BARCO = 'B';
    public static final char TOCADO = 'X';
    public static final char FALLO = 'O';

    private char[][] celdas = new char[TAM][TAM];
    private Barco[][] mapa = new Barco[TAM][TAM];
    private ArrayList<Barco> barcos = new ArrayList<>();

    public Tablero() {
        for (int f = 0; f < TAM; f++) {
            for (int c = 0; c < TAM; c++) {
                celdas[f][c] = AGUA;
            }
        }
    }


    public void colocarBarco(Barco barco, ArrayList<int[]> posiciones) {
        if (posiciones.size() != barco.getTamano()) {
            throw new IllegalArgumentException("El barco " + barco.getNombre() + " debe tener "
                    + barco.getTamano() + " celdas, escribiste " + posiciones.size() + ".");
        }

        for (int i = 0; i < posiciones.size(); i++) {
            int f = posiciones.get(i)[0];
            int c = posiciones.get(i)[1];

            if (mapa[f][c] != null) {
                throw new IllegalArgumentException("La celda " + coordenadaATexto(f, c) + " ya está ocupada.");
            }
            for (int j = i + 1; j < posiciones.size(); j++) {
                if (posiciones.get(j)[0] == f && posiciones.get(j)[1] == c) {
                    throw new IllegalArgumentException("Repetiste la celda " + coordenadaATexto(f, c) + ".");
                }
            }
        }

        if (!estanConectadas(posiciones)) {
            throw new IllegalArgumentException("Las celdas deben estar unidas (arriba, abajo, izquierda o derecha).");
        }

        for (int[] p : posiciones) {
            celdas[p[0]][p[1]] = BARCO;
            mapa[p[0]][p[1]] = barco;
            barco.agregarCelda(p[0], p[1]);
        }
        barcos.add(barco);
    }

    private boolean estanConectadas(ArrayList<int[]> posiciones) {
        boolean[] visitada = new boolean[posiciones.size()];
        ArrayList<Integer> pendientes = new ArrayList<>();
        pendientes.add(0);
        visitada[0] = true;
        int contador = 1;

        while (!pendientes.isEmpty()) {
            int[] actual = posiciones.get(pendientes.remove(0));
            for (int i = 0; i < posiciones.size(); i++) {
                if (!visitada[i] && sonVecinas(actual, posiciones.get(i))) {
                    visitada[i] = true;
                    pendientes.add(i);
                    contador++;
                }
            }
        }
        return contador == posiciones.size();
    }

    private boolean sonVecinas(int[] a, int[] b) {
        return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) == 1;
    }

    public void colocarAleatorio(Barco barco, Random random) {
        int[][] direcciones = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (true) {
            ArrayList<int[]> forma = new ArrayList<>();
            int f = random.nextInt(TAM);
            int c = random.nextInt(TAM);
            if (mapa[f][c] != null) continue;
            forma.add(new int[]{f, c});

            while (forma.size() < barco.getTamano()) {
                ArrayList<int[]> opciones = new ArrayList<>();
                for (int[] celda : forma) {
                    for (int[] d : direcciones) {
                        int nf = celda[0] + d[0];
                        int nc = celda[1] + d[1];
                        if (dentro(nf, nc) && mapa[nf][nc] == null && !contiene(forma, nf, nc)) {
                            opciones.add(new int[]{nf, nc});
                        }
                    }
                }
                if (opciones.isEmpty()) break;
                forma.add(opciones.get(random.nextInt(opciones.size())));
            }

            if (forma.size() == barco.getTamano()) {
                colocarBarco(barco, forma);
                return;
            }
        }
    }

    private boolean contiene(ArrayList<int[]> lista, int f, int c) {
        for (int[] p : lista) {
            if (p[0] == f && p[1] == c) return true;
        }
        return false;
    }

    private boolean dentro(int f, int c) {
        return f >= 0 && f < TAM && c >= 0 && c < TAM;
    }


    public String disparar(int f, int c) {
        if (celdas[f][c] == TOCADO || celdas[f][c] == FALLO) {
            throw new IllegalArgumentException("Ya disparaste a " + coordenadaATexto(f, c) + ". Elige otra.");
        }

        if (mapa[f][c] == null) {
            celdas[f][c] = FALLO;
            return "Agua... no le diste a nada.";
        }

        celdas[f][c] = TOCADO;
        Barco barco = mapa[f][c];
        barco.recibirImpacto();
        if (barco.estaHundido()) {
            return "¡HUNDIDO! Destruiste el barco " + barco.getNombre() + ".";
        }
        return "¡Tocado!";
    }

    public boolean todosHundidos() {
        for (Barco b : barcos) {
            if (!b.estaHundido()) return false;
        }
        return true;
    }

    public int barcosRestantes() {
        int n = 0;
        for (Barco b : barcos) {
            if (!b.estaHundido()) n++;
        }
        return n;
    }


    public void imprimir(boolean mostrarBarcos) {
        System.out.print("   ");
        for (int c = 1; c <= TAM; c++) {
            System.out.printf("%3d", c);
        }
        System.out.println();

        for (int f = 0; f < TAM; f++) {
            System.out.print(" " + (char) ('A' + f) + " ");
            for (int c = 0; c < TAM; c++) {
                char simbolo = celdas[f][c];
                if (!mostrarBarcos && simbolo == BARCO) {
                    simbolo = AGUA;
                }
                System.out.printf("%3c", simbolo);
            }
            System.out.println();
        }
    }


    public static int[] leerCoordenada(String texto) {
        texto = texto.trim().toUpperCase();
        if (texto.length() < 2) {
            throw new IllegalArgumentException("Coordenada inválida: " + texto + " (ejemplo: B7).");
        }

        int fila = texto.charAt(0) - 'A';
        int col;
        try {
            col = Integer.parseInt(texto.substring(1)) - 1;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Coordenada inválida: " + texto + " (ejemplo: B7).");
        }

        if (fila < 0 || fila >= TAM || col < 0 || col >= TAM) {
            throw new IllegalArgumentException("La coordenada " + texto + " está fuera del tablero (A-J, 1-10).");
        }
        return new int[]{fila, col};
    }

    public static String coordenadaATexto(int f, int c) {
        return "" + (char) ('A' + f) + (c + 1);
    }
}
