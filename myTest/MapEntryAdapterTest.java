package myTest;

import myAdapter.HMap;
import myAdapter.HMap.HEntry;
import myAdapter.HSet;
import myAdapter.HIterator;
import myAdapter.MapAdapter;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * - <b>Test Suite Name</b>: MapEntryAdapterTest
 * <p>
 * - <b>Descrizione Generale</b>: Test Suite dedicata alla verifica strutturale, logica e comportamentale 
 *   della classe {@code MapEntryAdapter} che implementa l'interfaccia {@link myAdapter.HMap.HEntry}. 
 *   La suite si concentra sulla validazione delle operazioni fondamentali di consultazione e modifica di una 
 *   singola associazione <i>chiave-valore</i>, con un focus critico sulla corretta sincronizzazione bidirezionale 
 *   (backing) con la mappa madre di provenienza.
 * <p>
 * - <b>Test Suite Design</b>: La suite è progettata applicando criteri di partizionamento in classi di equivalenza 
 *   e analisi dei valori limite. Vengono testati in modo isolato e deterministico i metodi di lettura dei dati 
 *   ({@code getKey}, {@code getValue}), i metodi di confronto semantico ({@code equals}, {@code hashCode}) 
 *   e la scrittura dello stato ({@code setValue}). Per quest'ultimo scenario, viene validata sia la corretta 
 *   notifica del valore precedente, sia l'effettivo aggiornamento in tempo reale del <i>valore</i> associato all'interno 
 *   della mappa originale.
 */
public class MapEntryAdapterTest
{
    /**
     * Costruttore pubblico di default.
     * <p>
     * Invocato implicitamente prima di ogni sessione di test, al fine di instanziare la classe.
     */
    public MapEntryAdapterTest()
    {
        //Costruttore vuoto
    }

    /**
     * Metodo di setup invocato prima di ogni test singolo.
     * <p>
     * Popola una nuova istanza di {@link myAdapter.MapAdapter} con una singola associazione <i>chiave-valore</i> e ne estrae al relativa
     * {@code HEntry} grazie alla vista {@code entrySet} e al suo iteratore. Questo garantisce di testare un'istanza reale
     * e collegata alla {@code HMap} di origine.
     */
    @Before
    public void setUp()
    {
        map = new MapAdapter();
        map.put("testKey", "testValue");

        HSet entrySet = map.entrySet();
        HIterator it = entrySet.iterator();
        entry = (HEntry) it.next();
    }

    /** {@link myAdapter.HMap} di supporto per istanziare la {@code HEntry} da testare. */
    private HMap map;

    /** L'istanza principale dell'associazione <i>chiave-valore</i> sottoposta ai vari test. */
    private HEntry entry;

    /**
     * - <b>Summary</b>: Verifica il corretto funzionamento dell'inizializzazione di {@link myAdapter.MapEntryAdapter}.
     * <p>
     * - <b>Test Case Design</b>: Nel rispetto del testing Black-Box, si verifica che l'entry generata 
     *   dinamicamente dalla mappa (tramite l'iteratore della vista entrySet) venga istanziata 
     *   correttamente con i valori attesi.
     * <p>
     * - <b>Test Description</b>: Si utilizza l'entry precedentemente estratta nel metodo di {@code setUp()} 
     *   (che internamente ha invocato il costruttore di MapEntryAdapter) e si verifica che lo stato 
     *   interno corrisponda all'associazione inserita nella mappa originaria.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è istanziata e l'entry è stata estratta con successo.
     * <p>
     * - <b>Post-Condition</b>: Lo stato dell'entry è coerente.
     * <p>
     * - <b>Expected Results</b>: {@code getKey()} e {@code getValue()} restituiscono i valori corretti.
     */
    @Test
    public void testConstructorViaIterator()
    {
        // L'entry è già stata creata e popolata nel setUp() tramite it.next()
        assertEquals("La chiave memorizzata deve corrispondere all'inserimento originario", "testKey", entry.getKey());
        assertEquals("Il valore memorizzato deve corrispondere all'inserimento originario", "testValue", entry.getValue());
    }

    /**
     * - <b>Summary</b>: Verifica la corretta implementazione della relazione di uguaglianza semantica di 
     *   {@link myAdapter.HMap.HEntry#equals(Object o)}.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale basato sul rispetto delle proprietà di riflessività e 
     *   simmetria del metodo {@code equals}.
     * <p>
     * - <b>Test Description</b>: Verifica che una entry sia uguale a se stessa. Dopodiché, crea una entry con
     *   <i>chiave</i> e <i>valore</i> uguali a quella di test, verificando che, anche se appartenenti a mappe differenti, 
     *   poiché contengono la medesima associazione <i>chiave-valore</i>, siano considerate equivalenti.
     *   Viene infine verificata la proprietà di simmetria: entry.equals(toComp) -> toComp.equals(entry).
     * <p>
     * - <b>Pre-Condition</b>: Esistono due istanze di {@code HEntry} con stessa associazione disponibili.
     * <p>
     * - <b>Post-Condition</b>: Le due entry sono rimaste immutate a seguito dei vari controlli d'uguaglianza: entrambe contengono
     *   l'associazione <i>"testKey" - "testValue"</i>.
     * <p>
     * - <b>Expected Results</b>: {@code equals} restituisce {@code true} in entrambi i casi di verifica.
     */
    @Test
    public void testEqualsEquality()
    {
        assertTrue("Una entry DEVE necessariamente essere uguale a se stessa", entry.equals(entry));

        HMap utilityMap = new MapAdapter();
        utilityMap.put("testKey", "testValue");
        HSet utilitySet = utilityMap.entrySet();
        HIterator utilityIt = utilitySet.iterator();

        HEntry toComp = (HEntry) utilityIt.next();
        assertTrue("Anche se appartenenti a mappe diverse, due entry con stessa associazione chiave e valore DEVONO essere uguali", entry.equals(toComp));
        assertTrue("L'operazione equals DEVE essere simmetrica: a.equals(b) -> b.equals(a)", toComp.equals(entry));
    }

    /**
     * - <b>Summary</b>: Verifica la robustezza e l'accuratezza del metodo {@link myAdapter.HMap.HEntry#equals(Object o)} nel discriminare 
     *   entry non equivalenti.
     * <p>
     * - <b>Test Case Design</b>: Test esaustivo di partizionamento basato su classi di equivalenza che 
     *   identificano condizioni di "falso". Si analizzano sistematicamente tutti gli scenari in cui due 
     *   entry non possono essere considerate uguali. Ogni volta che viene aggiunto un elemento tramite iteratore alla mappa
     *   d'appoggio, viene rimosso a fine asserzione, essendo l'ordine di ritorno non definito. Viene dunque garantito
     *   che il valore ritornato da ogni istanza dell'iteratore sia quello corretto. 
     * <p>
     * - <b>Test Description</b>: Viene inizialmente creata, come punto d'inizio, una entry equivalente a quella di test,
     *   associata a una mappa diversa. Constatata la loro uguaglianza, viene modificato il <i>valore</i> della entry d'appoggio,
     *   verificando che a <i>chiavi</i> uguali e <i>valori</i> diversi {@code equals} ritorni il valore {@code false}.
     *   Viene dunque sostituita la entry d'appoggio con una nuova associazione tale da avere <i>chiave</i> diversa dalla entry di test,
     *   ma <i>valore</i> medesimo. Si accerta nuovamente che {@code equals} ritorni {@code false}. Infine, la entry viene 
     *   per un'ultima volta sostituita da un'associazione <i>chiave-valore</i> totalmente differente da quella di test,
     *   per confermare che anche il caso più basilare ritorni {@code false}.
     * <p>
     * - <b>Pre-Condition</b>: Ho due entry con stessa <i>chiave</i> e stesso <i>valore</i>, associate a mappe diverse.
     * <p>
     * - <b>Post-Condition</b>: La entry di test rimane invariata, mentre la seconda ha ora <i>chiave</i> e <i>valore</i> completamente
     *   differenti.
     * <p>
     * - <b>Expected Results</b>: {@code equals} deve restituire {@code false} per ogni coppia di entry che 
     *   presenti almeno un attributo (<i>chiave</i> o <i>valore</i>) differente.
     */
    @Test
    public void testEqualsDisequality()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("testKey", "testValue");

        HSet utilitySet = utilityMap.entrySet();
        HIterator utilityIt = utilitySet.iterator();

        HEntry toComp = (HEntry) utilityIt.next();

        //check preventivo per garantire la pre-condition che le due entry sono identiche
        assertTrue("Le due entries dovrebbero essere uguali: check preventivo", entry.equals(toComp));

        toComp.setValue("diffValue");
        assertFalse("Anche se la chiave è la stessa, se il valore differisce, due entries DEVONO essere diverse", entry.equals(toComp));
        utilityMap.remove("testKey");

        utilityMap.put("diffKey", "testValue");
        utilityIt = utilitySet.iterator();

        toComp = (HEntry) utilityIt.next();
        assertFalse("Anche se il valore è lo stesso, se la chiave differisce, due entries DEVONO essere diverse", entry.equals(toComp));
        utilityMap.remove("diffKey");

        utilityMap.put("key2", "value2");
        utilityIt = utilitySet.iterator();

        toComp = (HEntry) utilityIt.next();
        assertFalse("Due entries con chiave e valore differenti DEVONO essere diverse", entry.equals(toComp));
    }

     /**
     * - <b>Summary</b>: Verifica la resilienza del metodo {@link myAdapter.HMap.HEntry#equals(Object o)} a fronte di input eterogenei o non validi.
     * <p>
     * - <b>Test Case Design</b>: Test di robustezza orientato alla gestione delle eccezioni e dei tipi. 
     *   Valida che il metodo non sollevi {@code NullPointerException} o {@code ClassCastException} 
     *   in scenari in cui l'input sia {@code null} o appartenga a una gerarchia di tipi diversa 
     *   rispetto a {@link myAdapter.HMap.HEntry}.
     * <p>
     * - <b>Test Description</b>: Il test esegue tre verifiche critiche: 
     *   1. Verifica che {@code equals(null)} ritorni correttamente {@code false} senza produrre errori.
     *   2. Verifica che il confronto tra una {@code HEntry} e la sua sola {@code key} (di tipo {@code Object}) 
     *      ritorni {@code false}, garantendo il rispetto del contratto che impone l'appartenenza allo 
     *      stesso tipo per l'uguaglianza.
     *   3. Verifica analoga per il {@code value}, assicurando che l'adapter non confonda l'identità 
     *      dell'associazione con quella dei suoi singoli componenti.
     * <p>
     * - <b>Pre-Condition</b>: Istanze valide di {@code HEntry} disponibili nel contesto di test.
     * <p>
     * - <b>Post-Condition</b>: La entry di test non riceve alcuna variazione.
     * <p>
     * - <b>Expected Results</b>: Il metodo deve restituire {@code false} in tutti i casi citati, 
     *   mantenendo l'integrità del sistema senza eccezioni impreviste.
     */
    @Test
    public void testEqualsEdgeCases()
    {
        assertFalse("null non è istanza di HEntry; DEVE dunque ritornare false, e non lanciare eccezione", entry.equals(null));

        assertFalse("Se si compara la sola chiave della entry con la entry stessa, DEVE essere ritornato il valore false", entry.equals(entry.getKey()));
        assertFalse("Se si compara il solo valore della entry con la entry stessa, DEVE essere ritornato il valore false", entry.equals(entry.getValue()));
    }

    /**
     * - <b>Summary</b>: Verifica la corretta funzionalità del metodo {@link myAdapter.HMap.HEntry#getKey()}.
     * <p>
     * - <b>Test Case Design</b>: Verifica funzionale dell'accesso in lettura all'attributo chiave dell'entry.
     * <p>
     * - <b>Test Description</b>: Il test convalida che il metodo restituisca esattamente la chiave 
     *   associata durante l'inizializzazione dell'adapter. Si assicura che il valore immutabile 
     *   (relativamente al ciclo di vita dell'entry) sia mantenuto correttamente e non soggetto a 
     *   alterazioni indesiderate durante la consultazione.
     * <p>
     * - <b>Pre-Condition</b>: {@code MapEntryAdapter} correttamente istanziato e popolato con una coppia nota.
     * <p>
     * - <b>Post-Condition</b>: Conferma dell'integrità del dato in fase di recupero.
     * <p>
     * - <b>Expected Results</b>: Il valore restituito deve corrispondere esattamente alla chiave definita 
     *   in fase di setup (es. "testKey").
     */
    @Test
    public void testGetKey()
    {
        assertEquals("La chiave ritornata DEVE essere \"testKey\"", "testKey", entry.getKey());
    }

    /**
     * - <b>Summary</b>: Verifica la corretta funzionalità del metodo {@link myAdapter.HMap.HEntry#getValue()}.
     * <p>
     * - <b>Test Case Design</b>: Verifica funzionale dell'accesso in lettura all'attributo valore dell'entry.
     * <p>
     * - <b>Test Description</b>: Il test convalida che il metodo restituisca il valore attualmente 
     *   associato alla chiave nell'istanza di entry. Si assicura che il valore recuperato sia 
     *   coerente con l'ultimo stato noto della {@code MapAdapter} di riferimento, confermando che 
     *   l'adapter esponga correttamente il dato puntato.
     * <p>
     * - <b>Pre-Condition</b>: {@code MapEntryAdapter} correttamente istanziato e popolato con una coppia nota.
     * <p>
     * - <b>Post-Condition</b>: Conferma dell'integrità del valore in fase di recupero.
     * <p>
     * - <b>Expected Results</b>: Il valore restituito deve corrispondere esattamente al valore definito 
     *   in fase di setup (es. "testValue").
     */
    @Test
    public void testGetValue()
    {
        assertEquals("Il valore ritornato DEVE essere \"testValue\"", "testValue", entry.getValue());
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap.HEntry#hashCode()} calcoli in modo coerente il valore di {@code hashCode}
     *   di una entry.
     * <p>
     * - <b>Test Case Design</b>: Il test si assicura che il calcolo dell'{@code hashCode} di una {@code HEntry} sia deterministico, e che quindi
     *   rimanga invariato se la chiamata al metodo avviene su due entry che, comparandole, risultano uguali.
     *   Allo stesso modo, si assicura che molteplici chiamate su una entry (rimasta, nel mentre, invariata) non ne modifichino il valore.
     *   Infine, viene accertata la modifica di valore di {@code hashCode} a seguito di una modifica qualsiasi alla entry.
     * <p>
     * - <b>Test Description</b>: Una seconda entry viene istanziata, avente la stessa <i>chiave</i> e lo stesso <i>valore</i> di quella di test, ma una mappa
     *   associata differente. Dunque, le due entry risultano uguali secondo {@code equals(...)}. Un'asserzione verifica, in seguito, che gli {@code hashCode}
     *   calcolati su due entry uguali siano prettamente identici. Viene poi salvato su una variabile intera l'attuale valore dell'{@code hashCode} della
     *   entry di test. Questo permette a una successiva asserzione di verificare che successive chiamate al metodo {@code hashCode()} su una stessa entry non
     *   modificate ritornino un valore coerente e immutato. Infine, tramite {@code setValue("diffValue")} viene modificato il <i>valore</i> della entry di test,
     *   al fine di accertare che anche l'{@code hashCode} cambi a seguito di una modifica. Lo stesso test avviene modificandone la <i>chiave</i>, ma mantenendone il
     *   <i>valore</i>.
     * <p>
     * - <b>Pre-Condition</b>: Esistono due entry uguali, con la stessa associazione <i>"testKey" - "testValue"</i>, ma associate a mappe diverse.
     * <p>
     * - <b>Post-Condition</b>: A seguito dei vari test, le due entry hanno <i>chiavi</i> diverse (i.e. "testKey" e "diffKey"), 
     *   ma <i>valore</i> identico (i.e. "sameValue").
     * <p>
     * - <b>Expected Results</b>: L'hashCode di due entry identiche deve essere uguale. Deve essere uguale anche se calcolato più volte sulla stessa entry.
     *   Al contrario, se anche solo un attributo di una delle due entry è diverso, l'hashCode deve a sua volta essere differente.
     */
    @Test
    public void testHashCode()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("testKey", "testValue");

        HSet utilitySet = utilityMap.entrySet();
        HIterator utilityIt = utilitySet.iterator();

        HEntry toComp = (HEntry) utilityIt.next();

        //check preventivo per garantire la pre-condition che le due entry sono identiche
        assertTrue("Le due entries dovrebbero essere uguali: check preventivo", entry.equals(toComp));

        assertEquals("l'hashCode di due entry uguali DEVE essere uguale", entry.hashCode(), toComp.hashCode());

        int hashCode = entry.hashCode();
        assertEquals("L''hashCode calcolato deve essere immutabile nel tempo, a meno che l'entry non venga modificata", hashCode, entry.hashCode());

        entry.setValue("diffValue");
        assertNotEquals("L'hashCode deve cambiare se muta il valore della entry", hashCode, entry.hashCode());

        utilityMap.remove("testKey");
        utilityMap.put("diffKey", "sameValue");

        utilityIt = utilitySet.iterator();
        toComp = (HEntry) utilityIt.next();

        entry.setValue("sameValue");

        assertNotEquals("L'hashCode deve cambiare se muta la chiave dela entry", entry.hashCode(), toComp.hashCode());
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap.HEntry#setValue(Object value)} setti correttamente il valore specificato
     *   sia per la entry, sia per la mappa cui essa è associata.
     * <p>
     * - <b>Test Case Design</b>: Il test controlla che l'operazione modifichi effettivamente il <i>valore</i> della entry e della mappa a cui essa è legata,
     *   accertandosi, inoltre, che il metodo ritorni coerentemente il <i>valore</i> che era presente prima della modifica.
     *   Si vuole inoltre accertare che il settaggio del <i>valore</i> corrente quale nuovo <i>valore</i> non crei modifiche o side-effect indesiderati
     *   tra mappa ed entry.
     * <p>
     * - <b>Test Description</b>: Si accerta, tramite asserzione di uguaglianza, che la chiamata a {@code setValue("diffValue")} con <i>valore</i> differente
     *   rispetto a quello attuale ritorni correttamente il precedente <i>valore</i> della entry (i.e. "testValue"). Dunque, si controlla tramite i metodi 
     *   {@code HEntry.getValue()} e {@code HMap.get(Object key)} che il <i>valore</i> dell'associazione sia stato modificato coerentemente all'argomento
     *   passato (i.e. "diffValue"). Quindi, una variabile {@code Object value} salva il <i>valore</i> "diffValue", per permettere al test di verificare che
     *   una chiamata a {@code setValue(value)} vada a buon fine, SENZA tuttavia modificare in alcun modo entry o mappa cui essa è associata.
     *   Al fine di questa verifica, viene sfruttata l'asserzione {@code assertSame}, che uguaglia gli indirizzi in memoria, e non il contenuto.
     * <p>
     * - <b>Pre-Condition</b>: La entry è istanziata secondo le specifiche di {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: La entry e la mappa cui essa è associata hanno ora salvato "diffValue" come <i>valore</i> accoppiato alla chiave <i>"testKey"</i>.
     * <p>
     * - <b>Expected Results</b>: L'oggetto ritornato da una chiamata a {@code setValue(...)} è quello del precedente <i>valore</i> associato alla entry.
     *   La modifica del <i>valore</i> avviene correttamente e si propaga alla mappa di appoggio.
     */
    @Test
    public void testSetValue()
    {
        assertEquals("Il valore ritornato in caso di avvenuto settaggio DEVE essere quello precedente all'operazione", "testValue", entry.setValue("diffValue"));
        
        assertEquals("Il valore DEVE effettivamente venire modificato se l'operazione va a buon fine", "diffValue", entry.getValue());
        assertEquals("La modifica del valore DEVE propagarsi anche sulla mappa cui si appoggia la entry", "diffValue", map.get(entry.getKey()));

        Object value = entry.getValue();
        entry.setValue(value);
        //Same e non Equals per controllare che l'oggetto sia EFFETTIVAMENTE lo stesso di prima
        assertSame("Il tentativo di settare un nuovo valore uguale a quello precedente deve andare a buon fine, lasciando tuttavia intoccato tale valore", value, entry.getValue());
        assertSame("Il tentativo di settare un nuovo valore uguale a quello precedente deve andare a buon fine anche nella mappa d'appoggio", value, map.get(entry.getKey()));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap.HEntry#setValue(Object value)} rifiuti il settaggio di un <i>valore</i> se 
     *   quest'ultimo è {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Il test controlla la gestione delle eccezioni per settaggi di <i>valori</i> non validi (i.e. {@code null}).
     * <p>
     * - <b>Test Description</b>: Viene effettuata un'invocazione a entry.{@code setValue(null)}, assicurandosi che venga correttamente lanciata
     *   la {@code NullPointerException}.
     * <p>
     * - <b>Pre-Condition</b>: La entry è istanziata secondo le specifiche di {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Il setting del <i>valore</i> {@code null} non va a buon fine, pertanto la entry rimane inalterata.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testSetValueNullArgumentException()
    {
        entry.setValue(null);
    }
}
