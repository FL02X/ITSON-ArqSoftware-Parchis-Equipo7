package parchis.interfaces;

/** Error de negocio del subsistema Reglas; el flujo dice que alterno del caso de uso ocurrio. */
public class ReglasParchisException extends Exception {

    private static final long serialVersionUID = 1L;

    /** Flujos alternos de CU-03, CU-04 y CU-05. */
    public enum Flujo {
        CU03_NO_ES_SU_TURNO,
        CU03_PARTIDA_NO_INICIADA,
        CU03_DEBE_MOVER_FICHA,
        CU03_DEBE_LANZAR_DADO,
        CU03_MOVIMIENTO_INVALIDO,
        CU04_YA_ABANDONO,
        CU05_PARTIDA_TERMINADA,
        CU05_ERROR_ESTADISTICAS
    }

    private final Flujo flujo;

    public ReglasParchisException(Flujo flujo, String mensaje) {
        super(mensaje);
        this.flujo = flujo;
    }

    public Flujo getFlujo() {
        return flujo;
    }
}
