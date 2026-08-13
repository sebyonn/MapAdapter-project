package myAdapter;

/**
 * Un iteratore che scorre gli elementi di una {@link HCollection}. È l'evoluzione dei vecchi <i>Enumerstion</i>, differendo per:
 * <ul>
 * <li>presenza del metodo remove();</li>
 * <li>nomi dei metodi aggiornati;</li>
 * </ul>
 */
public interface HIterator 
{
    /**
     * Ritorna {@code true} se l'iteratore ha altri elementi.
     * 
     * @return {@code true} se l'iteratore possiede ulteriori elementi, {@code false} altrimenti;
     */
    boolean hasNext();

    /**
     * Ritorna il successivo elemento dell'iterazione, se presente.
     * 
     * @return il successivo elemento dell'iterazione, se presente;
     * @throws java.util.NoSuchElementException se non vi sono ulteriori elementi nell'iterazione;
     */
    Object next();

    /**
     * Rimuove dalla {@code HCollection} iterata l'ultimo elemento ritornato dall'iteratore. Questo metodo può essere chiamato
     * <i>una sola volta</i> per ogni invocazione a {@code next()}.
     * Se la {@code HCollection} viene modificata per via di qualunque mezzo al di fuori di questo metodo, il comportamento
     * dell'iteratore diventa indefinito.
     * 
     * @throws UnsupportedOperationException se questo iteratore non supporta {@code remove()};
     * @throws IllegalStateException         se {@code next()} non è ancora mai stato chiamato, o se {@code remove()} sta venendo eseguito più volte di fila;
     */
    void remove();
}
