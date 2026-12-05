package parchis.reglas;

import java.util.Random;

/**
 * Los dos dados de seis caras. Solo lanza la computadora del jugador en turno; los valores
 * viajan en el mensaje DADO y las demas computadoras los aplican sin volver a lanzar.
 */
public class Dado {

    private final Random random = new Random();
    private volatile int forzado1;
    private volatile int forzado2;

    Tirada lanzar() {
        if (forzado1 >= 1 && forzado1 <= 6 && forzado2 >= 1 && forzado2 <= 6) {
            Tirada t = new Tirada(forzado1, forzado2);
            forzado1 = 0;
            forzado2 = 0;
            return t;
        }
        return new Tirada(random.nextInt(6) + 1, random.nextInt(6) + 1);
    }

    /**
     * Modo prueba: el siguiente lanzamiento saldra con estos valores. Solo se usa cuando el juego
     * se arranca con -Dparchis.modoPrueba=true, para preparar los casos de prueba con evidencia.
     */
    public void forzarSiguiente(int dado1, int dado2) {
        this.forzado1 = dado1;
        this.forzado2 = dado2;
    }
}
