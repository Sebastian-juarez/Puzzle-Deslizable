package model;

public class Pieza {
    private int valor;
    private int posicionX;
    private int posicionY;

    public Pieza(int valor, int x, int y) {
        this.valor = valor;
        this.posicionX = x;
        this.posicionY = y;
    }

    public int getValor() {
        return valor;
    }

    public int getPosicionX() {
        return posicionX;
    }

    public int getPosicionY() {
        return posicionY;
    }

    public void setPosicion(int x, int y) {
        this.posicionX = x;
        this.posicionY = y;
    }
}