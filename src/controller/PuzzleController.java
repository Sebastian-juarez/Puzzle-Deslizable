package controller;

import model.Puzzle;
import view.PuzzleGUUI;

public class PuzzleController {
    private Puzzle puzzle;
    private PuzzleGUUI gui;

    public PuzzleController(Puzzle puzzle, PuzzleGUUI gui) {
        this.puzzle = puzzle;
        this.gui = gui;
    }

    public void setPuzzle(Puzzle puzzle) {
        this.puzzle = puzzle;
    }

    public void moverPieza(int x, int y) {
        if (puzzle.moverPieza(x, y)) {
            aplicarResultadoMovimiento();
        }
    }

    public void moverPiezaHacia(int x, int y, int destinoX, int destinoY) {
        if (puzzle.moverPiezaHacia(x, y, destinoX, destinoY)) {
            aplicarResultadoMovimiento();
        }
    }

    // Actualiza contador, tablero y revisa victoria o límite
    private void aplicarResultadoMovimiento() {
        gui.incrementarMovimientos();
        gui.actualizarGUI();

        if (puzzle.verificarVictoria()) {
            gui.mostrarMensajeVictoria();
        } else if (puzzle.tieneLimiteMovimientos() && gui.getMovimientos() >= puzzle.getMaxMovimientos()) {
            gui.mostrarMensajeSinMovimientos();
        }
    }
}