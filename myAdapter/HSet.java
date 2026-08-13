package myAdapter;

/**
 * Una {@code HCollection} che NON contiene elementi duplicati. L'interfaccia vuole modellare l'idea astratta di <i>insieme matematico</i>.
 * <p>
 * Rispetto al contratto di {@code HCollection}, {@code HSet} aggiunge specifiche aggiuntive a:
 * <ul>
 * <li><b>Costruttori</b>: devono creare un {@code HSet} che non contiene duplicati;</li>
 * <li><b>add - equals - hashCode</b>: ulteriori specifiche nei contratti stessi dei metodi</li>
 * </ul>
 * <p>
 * <b>Attenzione!</b> Usare cautela se si inseriscono elementi mutabili all'interno dell'{@code HSet}. Il comportamento dell'{@code HSet} diventa
 * indefinito qualora un suo oggetto venisse modificato in maniera tale da alterare le uguaglianze tramite <i>equals</i>.
 * In particolar modo, è <i>proibito</i> l'aggiunta dello stesso {@code HSet} come elemento di se stesso.
 * <p>
 * Le varie implementazioni dell'{@code HSet} potrebbero avere restrizioni specifiche sul tipo di elementi accettati al proprio interno.
 * Per esempio, gli oggetti {@code null} potrebbero essere proibiti, così come anche altri oggetti di un tipo specifico.
 * L'aggiunta di un elemento non supportato lancerà un'eccezione adatta, come {@code NullPointerException} o {@code ClassCastException}.
 * La ricerca di un dato elemento non supportato dall'{@code HSet} potrebbe sia lanciare suddette eccezioni, sia ritornare il valore
 * booleano {@code false}, a seconda delle decisioni implementative.
 */
public interface HSet extends HCollection
{
    /**
     * {@inheritDoc}
     * <p>
     * Se l'{@code HSet} contiene già l'elemento specificato, il valore di ritorno sarà {@code false}, onde evitare duplicati al suo interno.
     * 
     * @return {@code true} se l'elemento specificato non era già presente all'interno dell'{@code HSet};
     * @throws UnsupportedOperationException se {@code add(Object o)} non è supportata da questo {@code HSet};
     * @throws ClassCastException            se la classe dell'elemento specificato impedisce la sua aggiunta all'{@code HSet};
     * @throws NullPointerException          se l'elemento specificato è {@code null} e questo {@code HSet} non lo supporta;
     * @throws IllegalArgumentException      se un qualunque altro aspetto dell'elemento specificato ne impedisce l'aggiunta all'{@code HSet};     * 
     */
    boolean add(Object o);

    /**
     * {@inheritDoc}
     * <p>
     * Gli elementi vengono aggiunti <i>solo se</i> non sono già presenti all'interno di questo {@code HSet}, onde evitare duplicati.
     * @throws UnsupportedOperationException se {@code addAll(HCollection c)} non è supportata da questo {@code HSet};
     * @throws ClassCastException            se la classe dell'elemento specificato impedisce la sua aggiunta all'{@code HSet};
     * @throws NullPointerException          se la {@code HCollection} specificata contiene almeno un elemento {@code null} e questo {@code HSet} non lo supporta;
     * @throws IllegalArgumentException      se un qualunque altro aspetto di un elemento della {@code HCollection} specificata ne impedisce l'aggiunta a questo {@code HSet};      * 
     */
    boolean addAll(HCollection c);

    /**
     * {@inheritDoc}
     * <p>
     * L'uguaglianza, per un {@code HSet}, è valida <i>solo se</i> anche l'oggetto specificato è un {@code HSet}, se hanno la stessa dimensione,
     * e se questo {@code HSet} contiene OGNI elemento di quello specificato.
     */
    boolean equals(Object o);

    /**
     * {@inheritDoc}
     * <p>
     * L'{@code hashCode} di un {@code HSet} è definito dalla somma degli {@code hashCode} di tutti gli elementi dell'{@code HSet}, che
     * vale zero qualora si trattasse di un {@code null}.
     */
    int hashCode();
}
