package parchis.reglas;

/**
 * Solo avanzan las fichas que estan en el anillo o en el pasillo. Con dos dados no se pide
 * numero exacto para la meta: si la suma alcanza la meta, la ficha entra (casilla 71).
 */
class FichaEnJuego implements ReglaMovimiento {

    @Override
    public boolean permite(Partida partida, Ficha ficha, int pasos) {
        return !ficha.enCasa() && !ficha.enMeta();
    }
}
