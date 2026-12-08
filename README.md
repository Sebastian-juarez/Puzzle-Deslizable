# Puzzle en Java (MVC)

Juego de puzzle deslizable desarrollado en Java con interfaz gráfica en Swing. Surgió como un proyecto de práctica para trabajar con matrices bidimensionales (`Pieza[][]`) y empezar a organizar el código bajo el patrón **Modelo - Vista - Controlador (MVC)**.

## Estructura del proyecto

- `src/model/`: contiene `Pieza` y `Puzzle`. Maneja el estado del tablero, los casilleros vacíos, el mezclado de fichas, los movimientos válidos y la condición de victoria.
- `src/view/`: contiene `PuzzleGUUI`, encargado de dibujar la grilla con `JButton`, mostrar el contador de movimientos, cambiar colores según la dificultad y abrir el selector de dirección cuando hay más de un espacio vacío adyacente.
- `src/controller/`: contiene `PuzzleController`, que coordina las acciones de movimiento entre la vista y el modelo y evalúa cuándo termina la partida (victoria o límite de movimientos).

## Cómo funciona la lógica

- **Tablero y piezas:** el tablero se representa como una matriz de `Pieza` de tamaño configurable (por defecto `4x4`), donde los espacios libres se modelan como `null`.
- **Dificultades:**
  - **Fácil:** 2 casilleros vacíos y movimientos ilimitados. Si una ficha tiene más de un espacio vacío pegado, permite elegir hacia qué dirección moverla.
  - **Normal:** 1 casillero vacío y movimientos ilimitados.
  - **Difícil:** 1 casillero vacío y un límite máximo de movimientos calculado según el tamaño del tablero.
- **Victoria:** se comprueba recorriendo la matriz y verificando que las fichas queden en orden correlativo y los casilleros vacíos queden en las posiciones finales correspondientes.

## Cómo ejecutarlo

1. Cloná el repositorio y abrilo en VS Code, IntelliJ o tu IDE preferido con Java (JDK 17 o superior).
2. Ejecutá la clase `view.PuzzleGUUI` (`main`).
3. Elegí la dificultad inicial y jugá desde la ventana.
