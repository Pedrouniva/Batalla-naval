import java.util.ArrayList;

public class Barco {
    private String nombre;
    private int tamano;
    private ArrayList<int[]> celdas = new ArrayList<>();
    private int impactos = 0;

    public Barco(String nombre, int tamano) {
        this.nombre = nombre;
        this.tamano = tamano;
    }

    public String getNombre() {
        return nombre;
    }

    public int getTamano() {
        return tamano;
    }

    public ArrayList<int[]> getCeldas() {
        return celdas;
    }

    public void agregarCelda(int fila, int col) {
        celdas.add(new int[]{fila, col});
    }

    public void recibirImpacto() {
        impactos++;
    }

    public boolean estaHundido() {
        return impactos >= tamano;
    }
}
