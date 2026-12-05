package parchis.reglas;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Geometria del tablero clasico de 68 casillas.
 *
 * <p>Una ficha se mide por su avance desde su casilla de salida:
 * -1 en casa, 0 a 63 en el anillo (63 es la entrada a su pasillo), 64 a 70 en su pasillo
 * de 7 casillas y 71 en la meta.</p>
 */
final class Tablero {

    static final int CASILLAS = 68;
    static final int EN_CASA = -1;
    static final int ULTIMO_DEL_ANILLO = 63;
    static final int META = 71;
    static final int SALIR_CON = 5;
    static final int DOBLES_CASTIGO = 3;
    static final int PREMIO_COMER = 20;
    static final int PREMIO_META = 10;

    /** Orden de turno y de los colores en el tablero. */
    static final List<String> COLORES = Collections.unmodifiableList(
            Arrays.asList("Amarillo", "Azul", "Rojo", "Verde"));

    private static final int[] SALIDAS = {5, 22, 39, 56};
    private static final Set<Integer> SEGUROS = new HashSet<Integer>(
            Arrays.asList(5, 12, 17, 22, 29, 34, 39, 46, 51, 56, 63, 68));

    private Tablero() {
    }

    static boolean colorValido(String color) {
        return COLORES.contains(color);
    }

    static int salida(String color) {
        return SALIDAS[COLORES.indexOf(color)];
    }

    /** Casilla del anillo (1 a 68) para un avance de 0 a 63. */
    static int casilla(String color, int avance) {
        return ((salida(color) - 1 + avance) % CASILLAS) + 1;
    }

    static boolean esSeguro(int casilla) {
        return SEGUROS.contains(casilla);
    }

    static boolean enAnillo(int avance) {
        return avance >= 0 && avance <= ULTIMO_DEL_ANILLO;
    }

    static boolean enPasillo(int avance) {
        return avance > ULTIMO_DEL_ANILLO && avance < META;
    }
}
