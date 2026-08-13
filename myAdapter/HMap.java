package myAdapter;

/**
 * Un oggetto che mappa delle <i>chiavi</i> a dei <i>valori</i>. Una mappa NON può contenere 
 * doppioni di chiavi. Ogni chiave può AL PIÙ mappare un solo valore.
 * <p>
 * L'interfaccia {@code HMap} provvede tre <i>collection views</i>, che permette la vista dei
 * suoi componenti come:
 * <ul>
 * <li>{@code HSet}        di <i>chiavi</i>;</li>
 * <li>{@code HCollection} di <i>valori</i>;</li>
 * <li>{@code HSet}        di mappature <i>chiave-valore</i>;</li>
 * </ul>
 * L'<i>ordine</i> di una mappa è definito dall'ordine con cui gli iteratori sulle suddette 
 * <i>collection views</i> ritornano i propri elementi. Non tutte le implementazioni
 * garantiscono un determinato ordine.
 * <p>
 * <b>Attenzione!</b> Particolare attenzione va fornita qualora oggetti mutabili venissero
 * utilizzati in veste di <i>chiave</i>. Il comportamento di una {@code HMap} non è ben definito
 * se il valore di un oggetto-<i>chiave</i> viene modificato in maniera tale da compromettere il confronto
 * tramite {@code equals}.
 * In particolar modo, è proibito l'utilizzo della stessa {@code HMap} come <i>chiave</i>.
 * È, invece, ammesso che una {@code HMap} contenga se stessa come <i>valore</i>, nonostante
 * i metodi {@code hashCode} e {@code equals} non siano più ben definiti a seguito di tale
 * aggiunta.
 * <p>
 * <i>Ogni</i> implementazione di una {@code HMap} dovrebbe implementare due costruttori standard:
 * <ul>
 * <li><b>Void Constructor</b>: costruisce una {@code HMap} vuota;</li>
 * <li><b>HMap Constructor</b>: crea una nuova {@code HMap} con le <i>stesse coppie chiave-valore</i> di
 * quella fornita come parametro;</li>
 * </ul>
 * <p>
 * Se la specifica {@code HMap} che si vuole implementare NON supporta operazioni che la modificano, 
 * quest'ultime devono lanciare {@code UnsupportedOperationException}. Allo stesso modo, quest'eccezione
 * <i>potrebbe</i> essere lanciata qualora l'operazione richiesta NON modificasse la {@code HMap} per qualsivoglia 
 * motivo.
 * <p>
 * Le varie implementazioni della {@code HMap} potrebbero limitare i tipi di <i>chiave</i> o <i>valore</i> accettati. 
 * Potrebbero, per esempio, essere vietati gli elementi {@code null}, così come anche elementi di un determinato tipo.
 * Il tentativo di inserire suddetti elementi proibiti deve lanciare un'eccezione, come potrebbero essere
 * {@code NullPointerException} o {@code ClassCastException}. 
 * Allo stesso modo, la ricerca di un elemento non accetto dalla {@code HMap} potrebbe lanciare un'eccezione,
 * OPPURE semplicemente ritornare il valore booleano {@code false}.
 */
public interface HMap
{
    /**
     * Rimuove tutte le coppie <i>chiave-valore</i> di questa {@code HMap}.
     * 
     * @throws UnsupportedOperationException se {@code clear()} non è supportato da questa {@code HMap};
     */
    void clear();

    /**
     * Ritorna {@code true} se questa {@code HMap} contiene un'associazione alla <i>chiave</i> specificata. Può al più
     * esserci una sola istanza per chiave nella {@code HMap}.
     * 
     * @param key la <i>chiave</i> di cui si vuole testare la presenza nella {@code HMap};
     * @return {@code true} se la <i>chiave</i> è presente nella {@code HMap}, {@code false} altrimenti;
     * @throws ClassCastException   se la <i>chiave</i> è di un tipo non ammesso da questa {@code HMap};
     * @throws NullPointerException se la <i>chiave</i> è {@code null} e questa {@code HMap} non ammette <i>chiavi</i> di tipo {@code null};
     */
    boolean containsKey(Object key);

    /**
     * Ritorna {@code true} se questa {@code HMap} associa una o più <i>chiavi</i> al <i>valore</i> specificato. Più <i>chiavi</i> possono,
     * potenzialmente, essere associate allo stesso <i>valore</i>.
     * 
     * @param value il <i>valore</i> di cui si vuole testare la presenza nella {@code HMap};
     * @return {@code true} se il <i>valore</i> è presente nella {@code HMap}, {@code false} altrimenti;
     * @throws ClassCastException   se il <i>valore</i> è di un tipo non ammesso da questa {@code HMap};
     * @throws NullPointerException se il <i>valore</i> è {@code null} e questa {@code HMap} non ammette <i>valori</i> di tipo {@code null};     * 
     */
    boolean containsValue(Object value);

    /**
     * Ritorna una vista di tipo {@link HSet} delle associazioni <i>chiave-valore</i> di questa {@code HMap}. Ogni elemento dell'{@code HSet} ritornato
     * DEVE essere una {@link HMap.HEntry} di questa {@code HMap}. Qualunque tipo di modifica a questa {@code HMap} DEVE modificare l'{@code HSet},
     * e VICEVERSA. Se questa {@code HMap} viene modificata <i>durante</i> un'iterazione sull'{@code HSet}, i risultati di tale iterazione
     * diventano indefiniti. L'{@code HSet} ritornato supporta la rimozione degli elementi tramite {@code Iterator.remove}, {@code Set.remove},
     * {@code removeAll(...)}, {@code retainAll(...)} e {@code clear()}, rimuovendo a sua volta l'associazione corrispondente nella {@code HMap}.
     * NON sono supportate le operazioni {@code add(...)} e {@code addAll(...)}.
     * 
     * @return una vista di tipo {@code HSet} delle associazioni <i>chiave-valore</i> di questa {@code HMap};
     */
    HSet entrySet();

    /**
     * Compara l'oggetto specificato con questa {@code HMap} per constatarne l'uguaglianza. Ritorna {@code true} se l'oggetto specificato
     * è anch'esso una {@code HMap} E se entrambe le {@code HMap} rappresentano le <i>stesse</i> associazioni <i>chiave-valore</i>.
     * In particolar modo, due {@code HMap} sono uguali <i>SE E SOLO SE</i> {@code m1.entrySet().equals(m2.entrySet())}.
     * 
     * @param o l'oggetto da comparare per accertarne l'uguaglianza;
     * @return {@code true} se l'oggetto specificato è uguale a questa {@code HMap};
     */
    boolean equals(Object o);

    /**
     * Ritorna il <i>valore</i> associato alla <i>chiave</i> specificata, se presente, {@code null} altrimenti.
     * Un valore di ritorno {@code null} potrebbe anche indicare l'effettivo <i>valore</i> associato a tale <i>chiave</i>, 
     * sempre che questa implementazione di {@code HMap} lo permetta.
     * L'utilizzo di {@link HMap#containsKey(Object key)} può essere d'aiuto per verificare il significato di un eventuale
     * {@code null} di ritorno.
     * 
     * @param key la <i>chiave</i> di cui si vuole sapere il <i>valore</i> associato;
     * @return il <i>valore</i> associato alla data <i>chiave</i> se presente nella mappa, {@code null} altrimenti;
     * @throws ClassCastException   se la <i>chiave</i> data è di un tipo inappropriato per questa {@code HMap};
     * @throws NullPointerException se la <i>chiave</i> è {@code null} e questa {@code HMap} non accetta <i>chiavi</i> {@code null};
     */
    Object get(Object key);

    /**
     * Ritorna il valore di {@code hashCode} di questa {@code HMap}. L'{@code hashCode} di una {@code HMap} è definito dalla somma degli
     * {@code hashCode} di ogni entry della {@code EntrySet} associata.
     * 
     * @return il valore di {@code hashCode} di questa {@code HMap};
     */
    int hashCode();

    /**
     * Ritorna {@code true} se questa {@code HMap} non contiene alcuna coppia <i>chiave-valore</i>.
     * 
     * @return {@code true} se la mappa è vuota;
     */
    boolean isEmpty();

    /**
     * Ritorna una vista di tipo {@link HSet} delle <i>chiavi</i> di questa {@code HMap}. Modifiche alla backing {@code HMap} <i>devono</i> essere
     * riflettute sull'{@code HSet} ritornato da questo metodo, e viceversa. Se questa {@code HMap} viene modificata mentre è
     * in corso un'iterazione sull'{@code HSet}, il comportamento di tale iterazione diventa indefinito.
     * L'{@code HSet} ritornato supporta le operazioni di rimozione tramite {@code HIterator.remove()} e {@code HSet.remove() / removeAll() / retainAll() / clear()}.
     * <i>NON</i> sono supportate, invece, le operazioni di aggiunta di elementi.
     * 
     * @return una vista tramite {@code HSet} delle <i>chiavi</i> di questa {@code HMap};
     */
    HSet keySet();

    /**
     * Associa il <i>valore</i> specificato alla <i>chiave</i> specificata all'interno della mappa. Qualora la 
     * <i>chiave k</i> fosse già presente all'interno della mappa, il vecchio <i>valore</i> associato a essa viene
     * sostituito con quello attualmente specificato (questo accade SE E SOLO SE {@link containsKey(Object key)}
     * ritorna {@code true}).
     * 
     * @param key   la <i>chiave</i> a cui deve essere associato il <i>valore</i> specificato;
     * @param value il <i>valore</i> da associare alla <i>chiave</i> specificata;
     * @return il precedente <i>valore</i> associato alla <i>chiave</i> specificata, oppure {@code null} se non ve 
     * n'era alcuno. {@code null} potrebbe anche essere il valore associato in precedenza, qualora la mappa implementata
     * li accettasse.
     * @throws UnsupportedOperationException se {@code put(Object key, Object value)} non è supportata da questa mappa;
     * @throws ClassCastException            se la classe della <i>chiave</i> o del <i>valore</i> specificati ne impedisce l'inserimento;
     * @throws IllegalArgumentException      se un qualunque altro aspetto di <i>chiave</i> o <i>valore</i> specificati ne impedisce l'inserimento;
     * @throws NullPointerException          se <i>chiave</i> o <i>valore</i> sono di tipo {@code null} e questa mappa NON li accetta;
     */
    Object put(Object key, Object value);

    /**
     * Copia in questa {@code HMap} tutte le associazioni <i>chiave-valore</i> di quella specificata come argomento. L'effetto della chiamata
     * a questo metodo equivale all'invocazione di {@code put(Object key, Object value)} per ogni singola associazione <i>chiave-valore</i>
     * della {@code HMap} passata come parametro.
     * Qualora la {@code HMap} specificata venisse modificata durante il corso di questa operazione, essa diventerà indefinita.
     * 
     * @param t la {@code HMap} di cui si vogliono aggiungere le associazioni <i>chiave-valore</i>;
     * @throws UnsupportedOperationException se {@code putAll(HMap t)} non è supportata da questa mappa;
     * @throws ClassCastException            se la classe di una <i>chiave</i> o di un <i>valore</i> nella {@code HMap} specificata ne impediscono l'inserimento;
     * @throws IllegalArgumentException      se un qualunque altro aspetto di una <i>chiave</i> o <i>valore</i> nella {@code HMap} specificata ne impedisce l'inserimento;
     * @throws NullPointerException          se una <i>chiave</i> o <i>valore</i> nella {@code HMap} specificata sono di tipo {@code null} e questa mappa NON li accetta, OPPURE se la {@code HMap} specificata è {@code null}; 
     */
    void putAll(HMap t);

    /**
     * Rimuove l'associazione della <i>chiave</i> specificata da questa {@code HMap}, se presente. Ritorna il <i>valore</i> che era
     * precedentemente associato alla <i>chiave</i>, o {@code null} qualora non vi fosse presente. Si noti che,
     * qualora fosse accettato dall'implementazione della {@code HMap}, un valore {@code null} di ritorno potrebbe anche
     * significare che il <i>valore</i> associato alla <i>chiave</i> fosse proprio {@code null}.
     * 
     * @param key la <i>chiave</i> di cui si vuole eliminare l'associazione, se presente;
     * @return il vecchio <i>valore</i> associato alla <i>chiave</i> specificata, se presente, {@code null} altrimenti;
     * @throws ClassCastException            se la <i>chiave</i> specificata è di un tipo inappropriato per questa {@code HMap};
     * @throws NullPointerException          se la <i>chiave</i> specificata è {@code null} e questa {@code HMap} non accetta <i>chiavi</i> di tipo {@code null};
     * @throws UnsupportedOperationException se questa {@code HMap} non supporta l'operazione {@code remove(Object key)};
     */
    Object remove(Object key);

    /**
     * Ritorna il numero di associazioni <i>chiave-valore</i> in questa {@code HMap}. Se ne contiene più di
     * Integer.MAX_VALUE, ritorna Integer.MAX_VALUE.
     * 
     * @return il numero di associazioni <i>chiave-valore</i> in questa {@code HMap};
     */
    int size();

    /**
     * Ritorna una vista di tipo {@link HCollection} dei <i>valori</i> di questa {@code HMap}. L'{@code HCollection} ritornata è strettamente legata
     * a questa {@code HMap}, pertanto, modifiche su una delle due strutture dati <i>devono</i> essere riportate anche all'altra.
     * Se la {@code HMap} viene modificata mentre è in corso un'iterazione sulla {@code HCollection} dei <i>valori</i>, il comportamento di tale
     * iterazione diventa indefinito. Sono supportate le operazioni di rimozione, quali {@code HIterator.remove()} e {@code HCollection.remove() / removeAll()
     *  / retainAll() / clear()}. <i>NON</i> sono supportate, invece, le operazioni di aggiunta di elementi.
     * 
     * @return una vista di tipo {@code HCollection} dei <i>valori</i> di questa {@code HMap};
     */
    HCollection values();

    /**
     * Una entry della {@code HMap}, i.e. un'associazione <i>chiave-valore</i>. Il metodo {@link HMap#entrySet()} ritorna una vista della {@code HMap}
     * contenente proprio questi elementi. L'<i>unico</i> modo di ottenere un riferimento a una entry è proprio attraverso l'iterazione lungo la
     * suddetta vista. Di conseguenza, le {@code HMap.HEntry} sono valide soltanto durante tale iterazione.
     * Nello specifico, il comportamento di una {@code HMap.HEntry} diventai invalido se la {@code HMap} viene modificata <i>dopo</i> che la entry
     * è stata ritornata dall'iteratore, A MENO CHE non venga usata l'operazione {@code remove()} dell'iteratore stesso, <i>oppure</i> tramite
     * l'operazione {@code setValue()} su una entry ritornata da quello stesso iteratore.
     */
    public interface HEntry
    {
        /**
         * Compara questa entry con l'oggetto specificato per garantirne l'uguaglianza. Ritorna {@code true} se l'oggetto specificato è anch'esso una
         * entry e se rappresenta la stessa associazione <i>chiave-valore</i> di questa entry.
         * 
         * @param o l'oggetto da comparare per garantire l'uguaglianza;
         * @return {@code true} se l'oggetto specificato è uguale a questa entry;
         */
        boolean equals(Object o);

        /**
         * Ritorna la <i>chiave</i> corrispondente a questa entry. 
         * 
         * @return la <i>chiave</i> corrispondente a questa entry;
         */
        Object getKey();

        /**
         * Ritorna il <i>valore</i> corrispondente a questa entry. Se l'associazione è stata rimossa dalla {@code HMap}, il risultato di questa operazione
         * sarà indefinito.
         * 
         * @return il <i>valore</i> corrispondente a questa entry.
         */
        Object getValue();

        /**
         * Ritorna il valore dell'{@code hashCode} di questa entry. L'hashcode di una entry è dato da:
         * <b>Hash Code</b> = (e.getKey()==null   ? 0 : e.getKey().hashCode()) ^ (e.getValue()==null ? 0 : e.getValue().hashCode())
         * 
         * @return il valore dell'{@code hashCode} di questa entry;
         */
        int hashCode();

        /**
         * Rimpiazza il <i>valore</i> di questa entry con quello specificato, modificandolo anche nella {@code HMap}.
         * Il comportamento di questa chiamata diventa indefinito qualora l'associazione corrispondente a questa entry venisse rimossa
         * dalla {@code HMap}.
         * 
         * @param value il nuovo <i>valore</i> con cui sostituire quello attuale della entry;
         * @return il <i>valore</i> precedente di questa entry;
         * @throws UnsupportedOperationException se l'operazione {@code put(Object key, Object value)} non è supportata dalla {@code HMap} di appoggio;
         * @throws ClassCastException            se la classe del <i>valore</i> specificato ne impedisce l'aggiunta alla {@code HMap};
         * @throws IllegalArgumentException      se qualunque altro aspetto del <i>valore</i> specificato ne impedisce l'aggiunta alla {@code HMap};
         * @throws NullPointerException          se il <i>valore</i> specificato è {@code null} e la {@code HMap} d'appoggio non accetta <i>valori</i> {@code null};
         */
        Object setValue(Object value);
    }
}
