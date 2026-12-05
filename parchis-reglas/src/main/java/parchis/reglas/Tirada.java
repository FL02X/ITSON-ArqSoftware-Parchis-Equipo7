package parchis.reglas;

/** Resultado de lanzar los dos dados (CU-03). */
final class Tirada {

    private final int dado1;
    private final int dado2;

    Tirada(int dado1, int dado2) {
        this.dado1 = dado1;
        this.dado2 = dado2;
    }

    int getDado1() {
        return dado1;
    }

    int getDado2() {
        return dado2;
    }

    /** Las casillas que se avanzan: la suma de los dos dados. */
    int pasos() {
        return dado1 + dado2;
    }

    /** Dobles: el jugador vuelve a lanzar y, si tiene barrera, debe abrirla. */
    boolean dobles() {
        return dado1 == dado2;
    }

    /** Se saca una ficha de casa si un dado es 5 o si suman 5. */
    boolean permiteSalir() {
        return dado1 == Tablero.SALIR_CON || dado2 == Tablero.SALIR_CON || pasos() == Tablero.SALIR_CON;
    }

    /** Ambos dados en un entero para el mensaje DADO: 7 y 2 viajan como 72. */
    int codigo() {
        return dado1 * 10 + dado2;
    }

    static Tirada deCodigo(int codigo) {
        int d1 = codigo / 10;
        int d2 = codigo % 10;
        if (d1 < 1 || d1 > 6 || d2 < 1 || d2 > 6) {
            return null;
        }
        return new Tirada(d1, d2);
    }

    @Override
    public String toString() {
        return dado1 + " y " + dado2;
    }
}
