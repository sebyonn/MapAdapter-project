package myAdapter;

/**
 * Classe radice nella gerarchia delle {@code HCollection}. Una {@code HCollection} rappresenta
 * un gruppo di oggetti, definiti <i>elementi</i>. Alcune {@code HCollection} permettono l'inserimento
 * di duplicati, altre no, così come non tutte garantiscono l'ordinamento dei propri elementi.
 * Non vi è un'implementazione diretta di quest'interfaccia, bensì vi sono implementazioni indirette per mezzo
 * di altre sotto-interfacce più specifiche, come, per esempio, {@link HMap}.
 * Quest'interfaccia viene utilizzata qualora si volesse mantenere massima generalizzazione
 * nel passare come argomenti un qualsiasi tipo di {@code HCollection}.
 * <p>
 * <i>Ogni</i> sotto-interfaccia che implementa {@code HCollection} <b>deve</b> fornire due diversi costruttori:
 * <ul>
 * <li><b>Void Constructor</b>:        costruisce una {@code HCollection} vuota;</li>
 * <li><b>HCollection Constructor</b>: crea una nuova {@code HCollection} con gli <i>stessi elementi</i> di quella
 * fornita come parametro;</li>
 * </ul>
 * <p>
 * Se la specifica {@code HCollection} che si vuole implementare NON supporta operazioni che la modificano, 
 * quest'ultime devono lanciare {@code UnsupportedOperationException}. Allo stesso modo, quest'eccezione
 * <i>potrebbe</i> essere lanciata qualora l'operazione richiesta NON modificasse la {@code HCollection} per qualsivoglia 
 * motivo.
 * <p>
 * Le varie implementazioni della {@code HCollection} potrebbero limitare i tipi di elemento accettati. Potrebbero,
 * per esempio, essere vietati gli elementi {@code null}, così come anche elementi di un determinato tipo.
 * Il tentativo di inserire suddetti elementi proibiti deve lanciare un'eccezione, come potrebbero essere
 * {@code NullPointerException} o {@code ClassCastException}. 
 * Allo stesso modo, la ricerca di un elemento non accetto dalla {@code HCollection} potrebbe lanciare un'eccezione,
 * OPPURE semplicemente ritornare il valore booleano {@code false}.
 */
public interface HCollection
{
    /**
     * Controlla che questa {@code HCollection} contenga l'elemento specificato. Ritorna {@code true} solo se la
     * {@code HCollection} è cambiata come risultato della chiamata (i.e. se l'elemento è gia presente e non sono
     * validi i duplicati, il valore ritornato è {@code false}).
     * <p>
     * Le {@code HCollection} che supportano quest'operazione possono limitare la tipologia di elementi che possono
     * esservi aggiunti. Le classi che implementano una {@code HCollection} <b>devono</b> specificare chiaramente qualunque
     * tipo di restrizione sugli elementi che possono essere aggiunti.
     * <p>
     * Se una {@code HCollection} si rifiuta di aggiungere un elemento per qualunque ragione diversa dalla presenza di un
     * suo duplicato, <b>deve</b> lanciare un'eccezione, e NON ritornare {@code false}.
     * Viene dunque rispettato l'invariante "Una {@code HCollection} contiene sempre l'elemento specificato dopo aver ritornato
     * un valore booleano".
     * 
     * @param o l'elemento di cui si vuole certificare la presenza nella {@code HCollection};
     * @return {@code true} se questa {@code HCollection} è cambiata a seguito della chiamata al metodo;
     * @throws UnsupportedOperationException se {@code add(Object o)} non è supportata da questa {@code HCollection};
     * @throws ClassCastException            se la classe dell'elemento specificato impedisce la sua aggiunta alla {@code HCollection};
     * @throws NullPointerException          se l'elemento specificato è {@code null} e questa {@code HCollection} non lo supporta;
     * @throws IllegalArgumentException      se un qualunque altro aspetto dell'elemento specificato ne impedisce l'aggiunta alla {@code HCollection};
     */
    boolean add(Object o);

    /**
     * Aggiunge tutti gli elementi della {@code HCollection} specificata a questa {@code HCollection}. Se mentre questa operazione
     * sta avvenendo la {@code HCollection} specificata subisce modifiche, il comportamento diventa indefinito.
     * 
     * @param c la {@code HCollection} da aggiungere a questa {@code HCollection}
     * @return {@code true} se questa {@code HCollection} è cambiata a seguito della chiamata al metodo;
     * @throws UnsupportedOperationException se {@code addAll(HCollection c)} non è supportata da questa {@code HCollection};
     * @throws ClassCastException            se la classe dell'elemento specificato impedisce la sua aggiunta alla {@code HCollection};
     * @throws NullPointerException          se la {@code HCollection} specificata contiene almeno un elemento {@code null} e questa {@code HCollection} non lo supporta;
     * @throws IllegalArgumentException      se un qualunque altro aspetto di un elemento della {@code HCollection} specificata ne impedisce l'aggiunta a questa {@code HCollection};      
     */
    boolean addAll(HCollection c);

    /**
     * Rimuove <i>tutti</i> gli elementi da questa {@code HCollection}. Questa {@code HCollection} sarà vuota a seguito di questa chiamata,
     * a meno che non venga lanciata un'eccezione.
     * 
     * @throws UnsupportedOperationException se {@code clear()} non è supportada da questa {@code HCollection}.
     */
    void clear();

    /**
     * Ritorna {@code true} se la {@code HCollection} contiene l'elemento specificato.
     * 
     * @param o l'oggetto di cui ci si vuole accertare la presenza nella {@code HCollection};
     * @return {@code true} se l'elemento specificato è presente, {@code false} altrimenti;
     * @throws ClassCastException   se il tipo dell'elemento specificato è incompatibile con questa {@code HCollection};
     * @throws NullPointerException se l'elemento specificato è {@code null} e questa {@code HCollection} non supporta elementi {@code null};
     */
    boolean contains(Object o);

    /**
     * Ritorna {@code true} se questa {@code HCollection} contiene tutti gli elementi presenti in quella passata come argomento.
     * 
     * @param c La {@code HCollection} contenente gli elementi di cui si vuole confermare la presenza in questa {@code HCollection};
     * @return {@code true} se questa {@code HCollection} contiene tutti gli elementi di quella specificata, {@code false} altrimenti;
     * @throws ClassCastException   se la classe di uno qualsiasi degli elementi della {@code HCollection} specificata non è di un tipo accettato da questa {@code HCollection};
     * @throws NullPointerException se la {@code HCollection} contiene elementi {@code null} e questa {@code HCollection} non accetta elementi {@code null};
     * @throws NullPointerException se la {@code HCollection} specificata è {@code null};
     */
    boolean containsAll(HCollection c);

    /**
     * Compara l'oggetto specificato con questa {@code HCollection} per verificarne l'uguaglianza
     * Di base, viene ereditato {@code Object.equals}, dunque, qualora si volesse definire un comportamento specifico
     * per la propria {@code HCollection}, risulta <i>necessario</i> l'override di tale metodo.
     * <p>
     * <b>N.B.</b>: L'uguaglianza è simmetrica! a.equals(b) SE E SOLO SE b.equals(a);
     * 
     * @param o l'oggetto da comparare con questa {@code HCollection} per verificarne l'uguaglianza;
     * @return {@code true} se questa {@code HCollection} e l'oggetto specificato sono uguali, {@code false} altrimenti;
     */
    boolean equals(Object o);

    /**
     * Ritorna il valore di {@code hashCode} per questa {@code HCollection}. Il contratto di {@code HCollection} non richiede
     * una particolare implementazione di questo metodo, pertanto, a meno che non si voglia definire un comportamento specifico
     * per la propria implementazione di tale interfaccia, l'uso di {@code Object.hashCode()} è più che lecito.
     * <p>
     * <b>N.B.</b>: a.equals(b) SE E SOLO SE a.hashCode() == b.hashCode();
     * 
     * @return il valore di {@code hashCode} di questa {@code HCollection};
     */
    int hashCode();

    /**
     * Ritorna {@code true} se questa {@code HCollection} NON contiene elementi.
     * 
     * @return {@code true} se questa {@code HCollection} non contiene elementi;
     */
    boolean isEmpty();

    /**
     * Ritorna un {@link HIterator} che scorre gli elementi di questa {@code HCollection}. NON ci sono garanzie sull'ordine con cui
     * questo iteratore ritorna gli elementi.
     * 
     * @return un {@code HIterator} sugli elementi di questa {@code HCollection};
     */
    HIterator iterator();

    /**
     * Rimuove da questa {@code HCollection} una singola istanza dell'elemento specificato, se presente. Ritorna {@code true} se questa
     * {@code HCollection} risulta modificata a seguito della chiamata al metodo.
     * 
     * @param o l'oggetto che si vuole rimuovere da questa {@code HCollection}, se presente;
     * @return {@code true} se questa {@code HCollection} viene modificata come conseguenza della chiamata al metodo, {@code false} altrimenti;
     * @throws ClassCastException            se il tipo dell'oggetto specificato non è supportato da questa {@code HCollection};
     * @throws NullPointerException          se l'oggetto specificato è {@code null} e questa {@code HCollection} non supporta elementi {@code null};
     * @throws UnsupportedOperationException se questa {@code HCollection} non supporta il metodo {@code remove(Object o)};
     */
    boolean remove(Object o);

    /**
     * Rimuove da questa {@code HCollection} tutti gli elementi presenti anche in quella specificata. A fine chiamata, questa {@code HCollection} e
     * quella specificata non avranno più nessun elemento in comune.
     * 
     * @param c la {@code HCollection} i cui elementi voglion esser rimossi da questa {@code HCollection};
     * @return {@code true} se questa {@code HCollection} è stata modificata come conseguenza della chiamata al metodo, {@code false} altrimenti;
     * @throws UnsupportedOperationException se questa {@code HCollection} non supporta il metodo {@code removeAll(HCollection c)};     * 
     * @throws ClassCastException            se il tipo di almeno uno degli oggetti della {@code HCollection} specificata non è supportato da questa {@code HCollection};
     * @throws NullPointerException          se almeno uno degli oggetti di questa {@code HCollection} è {@code null} e la {@code HCollection} specificata non supporta elementi {@code null};
     * @throws NullPointerException          se la {@code HCollection} specificata è {@code null};
     */
    boolean removeAll(HCollection c);

    /**
     * Rimuove da questa {@code HCollection} tutti gli elementi NON presenti anche in quella specificata. A fine chiamata, questa {@code HCollection}
     * avrà solo elementi in comune con quella specificata.
     * 
     * @param c la {@code HCollection} i cui elementi voglion esser mantenuti in questa {@code HCollection};
     * @return {@code true} se questa {@code HCollection} è stata modificata come conseguenza della chiamata al metodo, {@code false} altrimenti;
     * @throws UnsupportedOperationException se questa {@code HCollection} non supporta il metodo {@code retainAll(HCollection c)};     * 
     * @throws ClassCastException            se il tipo di almeno uno degli oggetti della {@code HCollection} specificata non è supportato da questa {@code HCollection};
     * @throws NullPointerException          se almeno uno degli oggetti di questa {@code HCollection} è {@code null} e la {@code HCollection} specificata non supporta elementi {@code null};
     * @throws NullPointerException          se la {@code HCollection} specificata è {@code null};
     */    
    boolean retainAll(HCollection c);

    /**
     * Ritorna il numero di elementi di questa {@code HCollection}. Se questa {@code HCollection} contiene più di Integer.MAX_VALUE elementi,
     * ritorna Integer.MAX_VALUE.
     * 
     * @return il numero di elementi di questa {@code HCollection};
     */
    int size();

    /**
     * Ritorna un array contenente tutti gli elementi di questa {@code HCollection}. Se l'iteratore di questa {@code HCollection} garantisce un qualunque
     * tipo di ordine, allora gli elementi nell'array avranno quello stesso ordine.
     * <p>
     * Nessun riferimento alla {@code HCollection} originale verrà mantenuto in questo array; pertanto, una modifica all'array NON intaccherà
     * in alcun modo la {@code HCollection} originale, e viceversa.
     * 
     * @return un array contenente gli elementi di questa {@code HCollection};
     */
    Object[] toArray();
    
    /**
     * Ritorna un array del tipo specificato come argomento contenente gli elementi di questa {@code HCollection}. Se l'array specificato è abbastanza
     * grande da poter contenere tutti gli elementi, sarà lui stesso a essere ritornato.
     * Altrimenti, un nuovo array dello stesso <i>runtime type</i> di quello specificato verrà creato, avente la stessa dimensione di questa
     * {@code HCollection}.
     * <p>
     * Se nell'array specificato avanza spazio dopo aver aggiunto gli elementi di questa {@code HCollection}, la cella successiva all'ultimo elemento inserito
     * conterrà {@code null}, così da poterne determinare la dimensione qualora <i>non</i> vi fossero oggetti {@code null} nella {@code HCollection}
     * originale.
     * <p>
     * Qualora l'iteratore su questa {@code HCollection} garantisse in alcun modo qualche sorta di ordine, allora questo stesso ordine dovrà essere rispettato
     * dall'array ricevuto.
     * 
     * @param a l'array dove verranno contenuti gli elementi di questa {@code HCollection}, o comunque il tipo di array che dovrà essere ritornato;
     * @return un array del tipo specificato, contenente gli elementi di questa {@code HCollection};
     * @throws ArrayStoreException  se il runtime type dell'array specificato non è un super-tipo a runtime di ogni elemento di questa {@code HCollection};
     * @throws NullPointerException se l'array specificato è {@code null};
     */
    Object[] toArray(Object[] a);
}

