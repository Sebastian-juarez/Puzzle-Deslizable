package view;

import controller.PuzzleController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import model.Pieza;
import model.Puzzle;
import model.Puzzle.Dificultad;

public class PuzzleGUUI {

    private JFrame frame;
    private JPanel panelSuperior;
    private JPanel panelPuzzle;
    private JButton[][] botones;
    private Puzzle puzzle;
    private PuzzleController controller;
    private JLabel movimientosLabel;
    private JComboBox<Dificultad> comboDificultad;
    private int movimientos;
    private int tamaño;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    Dificultad elegida = pedirDificultadInicial();
                    PuzzleGUUI window = new PuzzleGUUI(4, elegida);
                    window.frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private static Dificultad pedirDificultadInicial() {
        String[] opciones = {"Fácil (2 vacíos)", "Normal (1 vacío)", "Difícil (Límite de mov.)"};
        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Elegí la dificultad del puzzle:",
                "Seleccionar dificultad",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[1]
        );
        if (seleccion == 0) return Dificultad.FACIL;
        if (seleccion == 2) return Dificultad.DIFICIL;
        return Dificultad.NORMAL;
    }

    public PuzzleGUUI(int tamaño) {
        this(tamaño, Dificultad.NORMAL);
    }

    public PuzzleGUUI(int tamaño, Dificultad dificultadInicial) {
        if (tamaño <= 1) {
            throw new IllegalArgumentException("El tamaño debe ser mayor que 1.");
        }
        this.tamaño = tamaño;
        this.puzzle = new Puzzle(tamaño, dificultadInicial);
        this.controller = new PuzzleController(this.puzzle, this);
        this.movimientos = 0;

        initialize(tamaño);
        aplicarEstilosDificultad(this.puzzle.getDificultad());
        actualizarGUI();
    }

    private void initialize(int tamaño) {
        frame = new JFrame("Puzzle - Dificultad");
        frame.setBounds(100, 100, 620, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(new BorderLayout(0, 0));

        crearBarraMenu();

        panelSuperior = new JPanel(new BorderLayout(10, 0));
        frame.getContentPane().add(panelSuperior, BorderLayout.NORTH);

        movimientosLabel = new JLabel(textoMovimientos());
        movimientosLabel.setFont(new Font("Times New Roman", Font.BOLD, 20));
        movimientosLabel.setHorizontalAlignment(JLabel.CENTER);
        panelSuperior.add(movimientosLabel, BorderLayout.CENTER);

        JPanel panelControles = new JPanel();
        comboDificultad = new JComboBox<>(Dificultad.values());
        comboDificultad.setSelectedItem(puzzle.getDificultad());
        comboDificultad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Dificultad nuevaDif = (Dificultad) comboDificultad.getSelectedItem();
                reiniciarConDificultad(nuevaDif);
            }
        });

        JButton btnReiniciar = new JButton("Reiniciar");
        btnReiniciar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Dificultad difActual = (Dificultad) comboDificultad.getSelectedItem();
                reiniciarConDificultad(difActual);
            }
        });

        panelControles.add(new JLabel("Dificultad:"));
        panelControles.add(comboDificultad);
        panelControles.add(btnReiniciar);
        panelSuperior.add(panelControles, BorderLayout.EAST);

        panelPuzzle = new JPanel();
        frame.getContentPane().add(panelPuzzle, BorderLayout.CENTER);
        panelPuzzle.setLayout(new GridLayout(tamaño, tamaño, 4, 4));

        botones = new JButton[tamaño][tamaño];
        for (int i = 0; i < tamaño; i++) {
            for (int j = 0; j < tamaño; j++) {
                final int fila = i;
                final int columna = j;
                botones[i][j] = new JButton("");
                botones[i][j].setFont(new Font("Arial", Font.BOLD, 24));
                botones[i][j].setFocusPainted(false);
                botones[i][j].addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        manejarClickPieza(fila, columna, botones[fila][columna]);
                    }
                });
                panelPuzzle.add(botones[i][j]);
            }
        }
    }

    // Pregunta dirección solo si hay más de un vacío al lado
    private void manejarClickPieza(int fila, int columna, JButton boton) {
        List<Object[]> vacios = puzzle.obtenerVaciosAdyacentes(fila, columna);
        if (vacios.isEmpty()) {
            return;
        }

        if (vacios.size() == 1) {
            Object[] unico = vacios.get(0);
            controller.moverPiezaHacia(fila, columna, (int) unico[1], (int) unico[2]);
            return;
        }

        JPopupMenu menuDirecciones = new JPopupMenu();
        for (Object[] opcion : vacios) {
            String direccion = (String) opcion[0];
            int destX = (int) opcion[1];
            int destY = (int) opcion[2];

            JMenuItem item = new JMenuItem("Mover " + direccion.toLowerCase());
            item.addActionListener(ev -> controller.moverPiezaHacia(fila, columna, destX, destY));
            menuDirecciones.add(item);
        }
        menuDirecciones.show(boton, boton.getWidth() / 2, boton.getHeight() / 2);
    }

    private void crearBarraMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menuJuego = new JMenu("Dificultad");

        JMenuItem itemFacil = new JMenuItem("Fácil (2 vacíos - Ilimitado)");
        itemFacil.addActionListener(e -> seleccionarDesdeMenu(Dificultad.FACIL));

        JMenuItem itemNormal = new JMenuItem("Normal (1 vacío - Ilimitado)");
        itemNormal.addActionListener(e -> seleccionarDesdeMenu(Dificultad.NORMAL));

        JMenuItem itemDificil = new JMenuItem("Difícil (1 vacío - Límite mov.)");
        itemDificil.addActionListener(e -> seleccionarDesdeMenu(Dificultad.DIFICIL));

        menuJuego.add(itemFacil);
        menuJuego.add(itemNormal);
        menuJuego.add(itemDificil);
        menuBar.add(menuJuego);
        frame.setJMenuBar(menuBar);
    }

    private void seleccionarDesdeMenu(Dificultad dif) {
        comboDificultad.setSelectedItem(dif);
        reiniciarConDificultad(dif);
    }

    public void reiniciarConDificultad(Dificultad nuevaDificultad) {
        this.puzzle = new Puzzle(this.tamaño, nuevaDificultad);
        this.controller.setPuzzle(this.puzzle);
        this.movimientos = 0;
        aplicarEstilosDificultad(nuevaDificultad);
        actualizarGUI();
    }

    // Cambia colores según dificultad
    private void aplicarEstilosDificultad(Dificultad dif) {
        Color fondoPanel;
        Color colorBoton;
        Color colorVacio;
        String tituloDif;

        switch (dif) {
            case FACIL:
                fondoPanel = new Color(214, 245, 224);
                colorBoton = new Color(168, 230, 190);
                colorVacio = new Color(235, 250, 240);
                tituloDif = "Fácil";
                break;
            case DIFICIL:
                fondoPanel = new Color(252, 220, 220);
                colorBoton = new Color(245, 175, 175);
                colorVacio = new Color(255, 238, 238);
                tituloDif = "Difícil";
                break;
            case NORMAL:
            default:
                fondoPanel = new Color(220, 235, 252);
                colorBoton = new Color(180, 210, 248);
                colorVacio = new Color(240, 246, 255);
                tituloDif = "Normal";
                break;
        }

        frame.setTitle("Puzzle - " + tituloDif);
        panelPuzzle.setBackground(fondoPanel);
        panelSuperior.setBackground(fondoPanel);

        for (int i = 0; i < tamaño; i++) {
            for (int j = 0; j < tamaño; j++) {
                botones[i][j].putClientProperty("colorBoton", colorBoton);
                botones[i][j].putClientProperty("colorVacio", colorVacio);
            }
        }
    }

    private String textoMovimientos() {
        if (puzzle.tieneLimiteMovimientos()) {
            return "Movimientos: " + movimientos + " / " + puzzle.getMaxMovimientos();
        }
        return "Movimientos: " + movimientos;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public void incrementarMovimientos() {
        movimientos++;
        movimientosLabel.setText(textoMovimientos());
    }

    public void actualizarGUI() {
        movimientosLabel.setText(textoMovimientos());
        Pieza[][] piezas = puzzle.getPiezas();
        for (int i = 0; i < puzzle.getTamaño(); i++) {
            for (int j = 0; j < puzzle.getTamaño(); j++) {
                Color colorBoton = (Color) botones[i][j].getClientProperty("colorBoton");
                Color colorVacio = (Color) botones[i][j].getClientProperty("colorVacio");

                if (piezas[i][j] != null) {
                    botones[i][j].setText(String.valueOf(piezas[i][j].getValor()));
                    botones[i][j].setBackground(colorBoton != null ? colorBoton : Color.LIGHT_GRAY);
                    botones[i][j].setEnabled(true);
                } else {
                    botones[i][j].setText("");
                    botones[i][j].setBackground(colorVacio != null ? colorVacio : Color.WHITE);
                    botones[i][j].setEnabled(false);
                }
            }
        }
    }

    public void mostrarMensajeVictoria() {
        JOptionPane.showMessageDialog(frame, "¡Felicidades, completaste el puzzle en " + movimientos + " movimientos!");
        desactivarBotones();
    }

    public void mostrarMensajeSinMovimientos() {
        JOptionPane.showMessageDialog(
                frame,
                "Te quedaste sin movimientos (" + puzzle.getMaxMovimientos() + "). ¡Probá reiniciar o bajar la dificultad!"
        );
        desactivarBotones();
    }

    private void desactivarBotones() {
        for (int i = 0; i < puzzle.getTamaño(); i++) {
            for (int j = 0; j < puzzle.getTamaño(); j++) {
                botones[i][j].setEnabled(false);
            }
        }
    }
}