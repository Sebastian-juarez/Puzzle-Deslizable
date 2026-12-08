package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Puzzle {

    public enum Dificultad {
        FACIL,
        NORMAL,
        DIFICIL
    }

    private Pieza[][] piezas;
    private int tamaño;
    private Dificultad dificultad;
    private int maxMovimientos; // -1 = sin límite
    private Random rand = new Random();

    public Puzzle(int tamaño) {
        this(tamaño, Dificultad.NORMAL);
    }

    public Puzzle(int tamaño, Dificultad dificultad) {
        if (tamaño <= 1) {
            throw new IllegalArgumentException("El tamaño debe ser mayor que 1.");
        }
        this.tamaño = tamaño;
        this.dificultad = (dificultad != null) ? dificultad : Dificultad.NORMAL;
        this.maxMovimientos = calcularLimiteMovimientos(tamaño, this.dificultad);
        this.piezas = new Pieza[tamaño][tamaño];

        inicializarPuzzle();
        mezclarPuzzle();
    }

    private int calcularLimiteMovimientos(int tamaño, Dificultad dif) {
        if (dif == Dificultad.DIFICIL) {
            return tamaño * tamaño * 6;
        }
        return -1;
    }

    public int getCantidadVacios() {
        return (dificultad == Dificultad.FACIL) ? 2 : 1;
    }

    public int getMaxMovimientos() {
        return maxMovimientos;
    }

    public boolean tieneLimiteMovimientos() {
        return maxMovimientos > 0;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    private void inicializarPuzzle() {
        int totalCeldas = tamaño * tamaño;
        int cantidadVacios = getCantidadVacios();
        int cantidadPiezas = totalCeldas - cantidadVacios;
        int contador = 1;

        for (int i = 0; i < tamaño; i++) {
            for (int j = 0; j < tamaño; j++) {
                int indiceLineal = i * tamaño + j;
                if (indiceLineal < cantidadPiezas) {
                    piezas[i][j] = new Pieza(contador++, i, j);
                } else {
                    piezas[i][j] = null; // Casillero vacío
                }
            }
        }
    }

    // Busca casilleros vacíos pegados a (x, y)
    public List<Object[]> obtenerVaciosAdyacentes(int x, int y) {
        List<Object[]> vacios = new ArrayList<>();
        if (x < 0 || x >= tamaño || y < 0 || y >= tamaño || piezas[x][y] == null) {
            return vacios;
        }

        int[][] direcciones = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
        };
        String[] nombres = {"Arriba", "Abajo", "Izquierda", "Derecha"};

        for (int i = 0; i < direcciones.length; i++) {
            int nx = x + direcciones[i][0];
            int ny = y + direcciones[i][1];
            if (nx >= 0 && nx < tamaño && ny >= 0 && ny < tamaño && piezas[nx][ny] == null) {
                vacios.add(new Object[]{nombres[i], nx, ny});
            }
        }
        return vacios;
    }

    public boolean moverPiezaHacia(int x, int y, int destinoX, int destinoY) {
        if (x < 0 || x >= tamaño || y < 0 || y >= tamaño) {
            return false;
        }
        if (destinoX < 0 || destinoX >= tamaño || destinoY < 0 || destinoY >= tamaño) {
            return false;
        }
        if (piezas[x][y] == null || piezas[destinoX][destinoY] != null) {
            return false;
        }

        int distanciaManhattan = Math.abs(destinoX - x) + Math.abs(destinoY - y);
        if (distanciaManhattan != 1) {
            return false;
        }

        Pieza piezaMovida = piezas[x][y];
        piezas[destinoX][destinoY] = piezaMovida;
        piezaMovida.setPosicion(destinoX, destinoY);
        piezas[x][y] = null;
        return true;
    }

    public boolean moverPieza(int x, int y) {
        List<Object[]> vacios = obtenerVaciosAdyacentes(x, y);
        if (vacios.isEmpty()) {
            return false;
        }
        Object[] primero = vacios.get(0);
        return moverPiezaHacia(x, y, (int) primero[1], (int) primero[2]);
    }

    public boolean verificarVictoria() {
        int totalCeldas = tamaño * tamaño;
        int cantidadVacios = getCantidadVacios();
        int cantidadPiezas = totalCeldas - cantidadVacios;
        int valorEsperado = 1;

        for (int i = 0; i < tamaño; i++) {
            for (int j = 0; j < tamaño; j++) {
                int indiceLineal = i * tamaño + j;
                if (indiceLineal < cantidadPiezas) {
                    if (piezas[i][j] == null || piezas[i][j].getValor() != valorEsperado) {
                        return false;
                    }
                    valorEsperado++;
                } else {
                    if (piezas[i][j] != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public Pieza[][] getPiezas() {
        return piezas;
    }

    public int getTamaño() {
        return tamaño;
    }

    // Mezcla moviendo piezas hacia algún vacío
    private void mezclarPuzzle() {
        int pasos = (dificultad == Dificultad.DIFICIL) ? 1400 : 1000;
        int[][] direcciones = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };

        for (int paso = 0; paso < pasos; paso++) {
            List<int[]> vacios = new ArrayList<>();
            for (int i = 0; i < tamaño; i++) {
                for (int j = 0; j < tamaño; j++) {
                    if (piezas[i][j] == null) {
                        vacios.add(new int[]{i, j});
                    }
                }
            }
            if (vacios.isEmpty()) break;

            int[] vacio = vacios.get(rand.nextInt(vacios.size()));
            int vx = vacio[0];
            int vy = vacio[1];

            int[] dir = direcciones[rand.nextInt(direcciones.length)];
            int px = vx + dir[0];
            int py = vy + dir[1];

            if (px >= 0 && px < tamaño && py >= 0 && py < tamaño && piezas[px][py] != null) {
                moverPiezaHacia(px, py, vx, vy);
            }
        }
    }
}