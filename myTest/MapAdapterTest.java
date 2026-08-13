package myTest;

import myAdapter.HMap;
import myAdapter.HSet;
import myAdapter.HCollection;
import myAdapter.HIterator;
import myAdapter.MapAdapter;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * - <b>Test Suite Name</b>: MapAdapterTest
 * <p>
 * - <b>Descrizione Generale</b>: Test Suite complessiva dedicata a verificare la correttezza logica e l'integrità 
 *   strutturale della classe {@link myAdapter.MapAdapter} a fronte di modifiche allo stato, inserimenti e rimozioni. 
 *   Sono escluse da questa suite le verifiche specifiche sulle sub-collezioni (viste), che sono demandate 
 *   a suite di test dedicate per favorire la modularità.
 * <p>
 * - <b>Test Suite Design</b>: La suite implementa test unitari funzionali (black-box) che coprono l'intero ciclo di vita 
 *   della mappa. Include scenari di inserimento singolo e massivo ({@code put}, {@code putAll}), rimozione ({@code remove}, 
 *   {@code clear}), ricerca di chiavi e valori ({@code containsKey}, {@code containsValue}), oltre alla gestione 
 *   della robustezza del sistema tramite test mirati sulle eccezioni (lancio di {@code NullPointerException} su input non validi).
 *   Viene volutamente ignorato il il comportamento delle viste (Sub-collections), le quali sono demandate a Test Suite
 *   separate per garantire un maggiore isolamento.
 */
public class MapAdapterTest 
{   
    /**
     * Costruttore pubblico di default.
     * <p>
     * Istanzia la classe prima di ogni sessione di test
     */
    public MapAdapterTest()
    {
        // Costruttore vuoto
    }

    /**
     * L'istanza principale della mappa sottoposta ai vari test che seguono.
     * <p>
     * Il metodo {@link #setUp()} la istanzia come mappa vuota prima dell'esecuzione di ogni singolo test, garantendone 
     * la giusta coerenza. Si evitano così side-effect dovuti a eventuali dati rimasti a seguito dei test. 
     */
    private HMap map;

    /**
     * Metodo di setup invocato automaticamente dal framework JUnit prima di ogni singolo metodo di test.
     * <p>
     * Istanzia un nuovo oggetto {@link myAdapter.MapAdapter} vuoto e lo assegna alla variabile d'istanza {@code map}.
     * Questo passaggio è cruciale per rispettare il principio di indipendenza e isolamento 
     * tipico del Test Driven Development: ogni test deve partire dalle medesime condizioni iniziali per garantire 
     * risultati deterministici e affidabili.
     */
    @Before
    public void setUp()
    {
        map = new MapAdapter();
    }

    /**
     * - <b>Summary</b>: Verifica il corretto funzionamento del costruttore di copia {@link myAdapter.MapAdapter#MapAdapter(HMap)}.
     * <p>
     * - <b>Test Case Design</b>: Il test verifica che il costruttore generi una nuova istanza distinta dalla mappa 
     *   originale, ma che ne contenga esattamente le stesse associazioni <i>chiave-valore</i>. Viene inoltre testata 
     *   l'indipendenza strutturale: modificando la copia, l'originale deve rimanere inalterato.
     * <p>
     * - <b>Test Description</b>: Si istanzia una mappa {@code originalMap} popolandola con due associazioni. 
     *   Successivamente si crea {@code copyMap} passando l'originale al costruttore di copia. Tramite asserzioni, 
     *   si controlla che le mappe abbiano la stessa dimensione e che siano logicamente uguali (tramite {@code equals}). 
     *   Inoltre, si verifica con {@code assertNotSame} che i riferimenti in memoria siano differenti. Infine, 
     *   si aggiunge un elemento a {@code copyMap} per accertarsi che la dimensione di {@code originalMap} resti invariata, 
     *   a dimostrazione che i backing delle due mappe sono separati.
     * <p>
     * - <b>Pre-Condition</b>: La mappa originale è correttamente istanziata e possiede elementi al suo interno.
     * <p>
     * - <b>Post-Condition</b>: Esistono due oggetti {@code MapAdapter} distinti, strutturalmente e operativamente indipendenti.
     * <p>
     * - <b>Expected Results</b>: La copia risulta logicamente uguale all'originale alla creazione. Modifiche successive 
     *   alla copia si riflettono solo sulla copia stessa e non sull'originale.
     */
    @Test
    public void testCopyConstructor()
    {
        HMap originalMap = new MapAdapter();
        originalMap.put("key1", "value1");
        originalMap.put("key2", "value2");

        HMap copyMap = new MapAdapter(originalMap);

        assertEquals("La mappa copiata DEVE avere la stessa dimensione dell'originale", originalMap.size(), copyMap.size());
        assertTrue("La mappa copiata DEVE essere logicamente uguale all'originale", originalMap.equals(copyMap));
        assertNotSame("La mappa copiata DEVE essere un'istanza diversa in memoria rispetto all'originale", originalMap, copyMap);

        // Verifica dell'indipendenza strutturale
        copyMap.put("key3", "value3");
        assertEquals("L'aggiunta di un elemento alla copia NON deve alterare la mappa originale", 2, originalMap.size());
        assertEquals("La copia ora DEVE avere dimensione 3", 3, copyMap.size());
        assertFalse("Dopo la modifica della copia, le mappe NON devono più essere considerate uguali", originalMap.equals(copyMap));
    }

    /**
     * - <b>Summary</b>: Verifica che il costruttore di copia {@link myAdapter.MapAdapter#MapAdapter(HMap)} 
     *   lanci un'eccezione se l'argomento passato è {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Il test accerta l'aderenza ai vincoli di integrità del costruttore, verificando 
     *   che venga bloccato sul nascere qualsiasi tentativo di istanziare un adapter a partire da un riferimento vuoto.
     * <p>
     * - <b>Test Description</b>: Viene invocato il costruttore passando esplicitamente {@code null} come parametro 
     *   di inizializzazione. L'esito positivo del test si basa sulla cattura dell'eccezione attesa da parte 
     *   del framework JUnit.
     * <p>
     * - <b>Pre-Condition</b>: L'ambiente di test è configurato.
     * <p>
     * - <b>Post-Condition</b>: L'istanziazione fallisce immediatamente, nessun oggetto viene allocato e restituito.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testCopyConstructorNullArgumentException()
    {
        new MapAdapter(null);
    }

    /**
     * - <b>Summary</b>: Verifica il corretto funzionamento del metodo {@link myAdapter.HMap#clear()}.
     *   L'operazione <i>deve</i> rimuovere tutte le mappature <i>chiave-valore</i>.
     * <p>
     * - <b>Test Case Design</b>: Il test prevede l'inserimento di elementi noti all'interno della mappa tramite
     *   il metodo {@link myAdapter.HMap#put(Object key, Object value)}, per invocare a seguito
     *   {@code clear()} e verificare lo svuotamento totale della struttura dati.
     * <p>
     * - <b>Test Description</b>: La mappa viene inizialmente popolata con due coppie chiave-valore. Viene poi
     *   verificato che non sia vuota. Viene così invocato il metodo {@code clear()}. Infine, si verifica tramite
     *   asserzioni che la dimensione della mappa sia scesa a zero e che, come richiesto da documentazione, il
     *   metodo {@link myAdapter.HMap#isEmpty()} ritorni {@code true}.
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter è istanziato, non è {@code null}, e contiene almeno un elemento
     *   al suo interno.
     * <p>
     * - <b>Post-Condition</b>: La mappa è completamente vuota. Non vi è più alcun riferimento alle chiavi e ai valori
     *   inseriti in precedenza.
     * <p>
     * - <b>Expected Results</b>: L'invocazione di map.{@code size()} deve ritornare 0.  L'invocazione di map.{@code isEmpty()}
     *   deve ritornare {@code true}.
     */
    @Test
    public void testClear()
    {
        map.put("key1", "value1");
        map.put("key2", "value2");

        assertFalse("Prima di chiamare clear() la mappa NON deve essere vuota", map.isEmpty());
        assertEquals("La mappa deve contenere esattamente 2 elementi", 2, map.size());

        map.clear();

        assertEquals("Dopo clear(), map.size() DEVE ritornare 0", 0, map.size());
        assertTrue("Dopo clear(), map.isEmpty() DEVE ritornare true", map.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#containsKey(Object key)} determini correttamente la presenza o l'assenza di una <i>chiave</i>
     *   all'interno della mappa.
     * <p>
     * - <b>Test Case Design</b>: Il test verifica il comportamento del metodo sia su mappa inizialmente vuota (testando il caso negativo) che su mappa popolata
     *   (testando il caso positivo), assicurandosi che il valore booleano restituito sia coerente.
     * <p>
     * - <b>Test Description</b>: Si verifica inizialmente che map.{@code containsKey(Object key)} ritorni {@code false} su una mappa vuota. 
     *   Successivamente, la mappa viene popolata tramite {@link myAdapter.HMap#put(Object key, Object value)} e si verifica che il metodo ritorni {@code true} per 
     *   la chiave appena inserita.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è istanziata e vuota.
     * <p>
     * - <b>Post-Condition</b>: La mappa contiene una coppia <i>chiave-valore</i> e lo stato logico è coerente con le operazioni effettuate.
     * <p>
     * - <b>Expected Results</b>: Il metodo deve ritornare {@code false} se la <i>chiave</i> non è presente e {@code true} se la chiave è presente.
     */

    @Test 
    public void testContainsKey()
    {
        assertFalse("Una ricerca di una qualunque chiave non-null su una mappa vuota DEVE ritornare false", map.containsKey("key1"));

        map.put("key1", "value1");

        assertTrue("La chiave è ora presente nella mappa, DEVE essere ritornato il valore true", map.containsKey("key1"));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#containsKey(Object key)} rifiuti la ricerca se la <i>chiave</i> passata è {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Il test controlla la gestione delle eccezioni per ricerche improprie, popolando prima la mappa con una coppia 
     *   <i>chiave-valore</i> valida, per poi ricercare la presenza di una <i>chiave</i> {@code null} NON valida.
     * <p>
     * - <b>Test Description</b>: Un'invocazione singola a map.{@link myAdapter.HMap#put(Object key, Object value)} popola la mappa con un'associazione valida.
     *   In seguito, la chiamata a map.{@code containsKey(null)} si assicura che venga lanciata un'eccezione per ricerca invalida anziché ritornare
     *   un valore booleano.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è istanziata e popolata con 1 sola coppia <i>chiave-valore</i>;
     * <p>
     * - <b>Post-Condition</b>: La ricerca non va a buon fine, pertanto alcun valore booleano viene ritornato, e la mappa rimane immutata;
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException};
     */    
    @Test(expected = NullPointerException.class)
    public void testContainsKeyNullThrowsException()
    {
        map.put("validKey", "validValue");
        map.containsKey(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#containsValue(Object value)} determini correttamente la presenza o l'assenza di 
     *   un <i>valore</i> all'interno della mappa.
     * <p>
     * - <b>Test Case Design</b>: Il test verifica il comportamento del metodo sia su mappa inizialmente vuota (testando il caso negativo) che su 
     *   mappa popolata (testando il caso positivo), assicurandosi che il valore booleano restituito sia coerente.
     * <p>
     * - <b>Test Description</b>: Si verifica inizialmente che {@code containsValue} ritorni {@code false} su una mappa vuota. 
     *   Successivamente, la mappa viene popolata inserendo una coppia <i>chiave-valore</i> tramite {@link myAdapter.HMap#put(Object key, Object value)} e 
     *   si verifica che il metodo ritorni {@code true} per il <i>valore</i> appena inserito.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è istanziata e vuota.
     * <p>
     * - <b>Post-Condition</b>: La mappa contiene una coppia <i>chiave-valore</i> e lo stato logico è coerente con le operazioni effettuate.
     * <p>
     * - <b>Expected Results</b>: Il metodo deve ritornare {@code false} se il <i>valore</i> non è presente e {@code true} se il <i>valore</i> è presente.
     */

    @Test
    public void testContainsValue()
    {
        assertFalse("Una ricerca di un qualunque valore non-null su una mappa vuota DEVE ritornare false", map.containsValue("value1"));

        map.put("key1", "value1");

        assertTrue("il valore è ora presente nella mappa, DEVE essere ritornato il valore true", map.containsValue("value1"));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#containsValue(Object value)} rifiuti la ricerca se il <i>valore</i> passato è {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Il test controlla la gestione delle eccezioni per ricerche improprie, popolando prima la mappa con una coppia 
     *   <i>chiave-valore</i> valida, per poi ricercare la presenza di un <i>valore</i> {@code null} NON valido.
     * <p>
     * - <b>Test Description</b>: Un'invocazione singola a map.{@link myAdapter.HMap#put(Object key, Object value)} popola la mappa con un'associazione valida.
     *   In seguito, la chiamata a map.{@code containsValue(null)} si assicura che venga lanciata un'eccezione per ricerca invalida anziché ritornare
     *   un valore booleano.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è istanziata e popolata con 1 sola coppia <i>chiave-valore</i>;
     * <p>
     * - <b>Post-Condition</b>: La ricerca non va a buon fine, pertanto alcun valore booleano viene ritornato, e la mappa rimane immutata;
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException};
     */  
    @Test(expected = NullPointerException.class)
    public void testContainsValueNullThrowsException()
    {
        map.put("validKey", "validValue");
        map.containsValue(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.MapAdapter#equals(Object o)} rispetti le proprietà 
     *   di uguaglianza, riflessività e simmetria su mappe di uguale dimensione ed elementi.
     * <p>
     * - <b>Test Case Design</b>: Il test valida il contratto di uguaglianza confrontando la mappa con se stessa (riflessività) 
     *   e con un'altra istanza di mappa inizialmente vuota. Successivamente, le mappe vengono popolate con gli stessi 
     *   elementi ma in ordine di inserimento inverso, per accertare che l'uguaglianza dipenda esclusivamente dal contenuto 
     *   logico (i.e. i Set sottostanti) e non dall'ordinamento interno, verificando infine la proprietà di simmetria.
     * <p>
     * - <b>Test Description</b>: Viene invocato {@code map.equals(map)} aspettandosi {@code true}. Viene creata {@code toComp} 
     *   vuota e confrontata con {@code map}. Vengono inserite le stesse coppie <i>chiave-valore</i> in entrambe le mappe 
     *   in ordine sfasato. Infine, si effettuano controlli incrociati {@code map.equals(toComp)} e {@code toComp.equals(map)} 
     *   per validare la simmetria del metodo.
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter è inizializzato e vuoto, così come la mappa di confronto.
     * <p>
     * - <b>Post-Condition</b>: Entrambe le mappe contengono due elementi identici. Nessuna operazione di lettura e 
     *   confronto altera il loro stato interno.
     * <p>
     * - <b>Expected Results</b>: Tutte le asserzioni restituiscono {@code true}, confermando la perfetta uguaglianza 
     *   tra mappe con lo stesso contenuto.
     */
    @Test
    public void testEqualsEquality()
    {
        assertTrue("Anche se vuota, la mappa DEVE essere uguale a se stessa", map.equals(map));

        HMap toComp = new MapAdapter();
        assertTrue("Due mappe vuote DEVONO comunque essere uguali", map.equals(toComp));

        map.put("key1", "value1");
        map.put("key2", "value2");

        toComp.put("key2", "value2");
        toComp.put("key1", "value1");

        assertTrue("Due mappe, se contengono gli stessi elementi, DEVONO essere uguali, a prescindere dal loro ordine interno", map.equals(toComp));
        assertTrue("DEVE valere la proprietà di simmetria (i.e. a.equals(b) -> b.equals(a)", toComp.equals(map));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.MapAdapter#equals(Object o)} rilevi correttamente 
     *   le disuguaglianze logiche tra due mappe, restituendo {@code false}.
     * <p>
     * - <b>Test Case Design</b>: Il test esamina i tre scenari di disuguaglianza sistematici: mappe di dimensione diversa, 
     *   mappe di uguale dimensione ma con discordanza sulle <i>chiavi</i> a parità di <i>valori</i>, e mappe di uguale 
     *   dimensione con discordanza sui <i>valori</i> a parità di <i>chiavi</i>.
     * <p>
     * - <b>Test Description</b>: Si istanzia una mappa di confronto {@code notEqual} popolandola. Si inserisce un solo 
     *   elemento in {@code map} e si verifica l'assenza di uguaglianza dovuta alla differenza di dimensione. 
     *   Si pareggiano le dimensioni inserendo in {@code map} una <i>chiave</i> diversa ("key2" vs "key1") con stesso <i>valore</i>, 
     *   aspettandosi {@code false}. Si istanzia infine una mappa {@code notEqualValues} per verificare il fallimento 
     *   dell'uguaglianza con <i>chiavi</i> identiche ma <i>valori</i> discordanti.
     * <p>
     * - <b>Pre-Condition</b>: Le mappe sono regolarmente istanziate e popolate come segue: notEqual ha 2 entries, map ne ha 1.
     * <p>
     * - <b>Post-Condition</b>: Le mappe differiscono in via definitiva per dimensione, per <i>chiavi</i> o per <i>valori</i>. 
     *   Lo stato delle collezioni rimane immutato in seguito ai confronti: map ha 2 elementi, notEqual ha 2 elementi, notEqualValues ha 2 elementi.
     * <p>
     * - <b>Expected Results</b>: Tutti i controlli di uguaglianza restituiscono inequivocabilmente {@code false}.
     */
    @Test
    public void testEqualsDisequality()
    {
        HMap notEqual = new MapAdapter();
        notEqual.put("EqualKey", "EqualValue");
        notEqual.put("key1", "value1");

        map.put("EqualKey", "EqualValue");

        assertFalse("Se differiscono di dimensione, due mappe DEVONO essere diverse", map.equals(notEqual));

        map.put("key2", "value2");
        assertFalse("Anche se hanno dimensione uguale, se differiscono di almeno un elemento due mappe DEVONO essere diverse", map.equals(notEqual));

        map.put("key2", "value1");
        assertFalse("Anche se i valori sono uguali, se le chiavi differiscono, le mappe DEVONO essere diverse", map.equals(notEqual));

        HMap notEqualValues = new MapAdapter();
        notEqualValues.put("EqualKey", "EqualValue");
        map.put("key2", "diffValue");
        assertFalse("Anche se le chiavi sono uguali, se i valori differiscono, le mappe DEVONO essere diverse", map.equals(notEqualValues));
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento del metodo {@link myAdapter.MapAdapter#equals(Object o)} di fronte 
     *   a parametri in input non validi o di tipi non compatibili con l'interfaccia.
     * <p>
     * - <b>Test Case Design</b>: Il test assicura che il metodo risponda in modo robusto, senza sollevare eccezioni 
     *   inaspettate (quali {@code NullPointerException} o {@code ClassCastException}), quando confrontato con un riferimento 
     *   nullo o con un oggetto che racchiude logicamente gli stessi dati ma appartiene a un'interfaccia differente (un {@code HSet}).
     * <p>
     * - <b>Test Description</b>: La mappa viene inizialmente popolata. Si verifica tramite un'asserzione che l'invocazione 
     *   di {@code map.equals(null)} restituisca {@code false}. Successivamente, si estrae l'{@code entrySet()} della mappa stessa 
     *   e lo si passa come parametro al metodo {@code equals()}, assicurandosi che il fallimento del controllo di istanza 
     *   (in quanto {@code HSet} non è {@code HMap}) venga gestito correttamente e ritorni {@code false}.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è popolata con almeno esattamente 2 associazioni <i>chiave-valore</i>.
     * <p>
     * - <b>Post-Condition</b>: La mappa originaria e il relativo Set estratto non subiscono alcuna modifica: hanno entrambi dimensione 2.
     * <p>
     * - <b>Expected Results</b>: Il metodo intercetta i tipi incompatibili e restituisce {@code false} in entrambi 
     *   gli scenari limite proposti, mantenendo stabile l'esecuzione.
     */
    @Test
    public void testEqualsEdgeCases()
    {
        map.put("key1", "value1");
        map.put("key2", "value2");

        assertFalse("null non è istanza di HMap, pertanto il confronto dovrebbe ritornare false", map.equals(null));

        HSet set = map.entrySet();
        assertFalse("HSet non è istanza di una HMap, nonostante sia una vista alle sue stesse entry, pertanto dovrebbe ritornare false", map.equals(set));
    }

    /**
     * - <b>Summary</b>: Verifica il corretto funzionamento del metodo {@link myAdapter.MapAdapter#get(Object)} per il recupero di un <i>valore</i> 
     *   associato a una specifica <i>chiave</i>.
     * <p>
     * - <b>Test Case Design</b>: Il test è progettato per validare le operazioni di lettura standard. Vengono coperti tutti i casi d'uso principali: 
     *   ricerca su una mappa vuota, ricerca di una <i>chiave</i> precedentemente inserita (hit) e ricerca di una <i>chiave</i> non presente
     *   in una mappa popolata (miss). Infine, si verifica l'assenza di side-effect controllando l'immutabilità dello stato della mappa a seguito 
     *   dell'operazione.
     * <p>
     * - <b>Test Description</b>: Inizialmente, si esegue una ricerca per una <i>chiave</i> su una mappa vuota, aspettandosi {@code null}. La mappa 
     *   viene poi popolata con due distinte associazioni <i>chiave-valore</i>. Si procede quindi a invocare {@code get} per le <i>chiavi</i>
     *   appena inserite, verificando che il ritorno corrisponda all'esatto <i>valore</i> immesso. Successivamente, si ricerca una <i>chiave</i>
     *   fittizia ("notKey") per accertare che ritorni {@code null}. Come ultimo step, si controlla tramite {@code size()} che la dimensione della mappa 
     *   sia rimasta coerente con il numero di inserimenti effettuati.
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter è correttamente istanziato ed è inizialmente vuoto.
     * <p>
     * - <b>Post-Condition</b>: La mappa mantiene invariato il proprio stato e la propria dimensione (pari a 2) dopo le operazioni di lettura;
     *   nessuna entry viene accidentalmente rimossa.
     * <p>
     * - <b>Expected Results</b>: Le ricerche su mappa vuota o per <i>chiavi</i> inesistenti restituiscono {@code null}. 
     *   Le ricerche per <i>chiavi</i> valide restituiscono il corretto <i>valore</i> associato. La dimensione della mappa non subisce variazioni.
     */
    @Test
    public void testGet()
    {
        assertNull("La ricerca di una qualunque associazione tramite get(Object key) su una mappa vuota DEVE ritornare null", map.get("key 1"));

        map.put("key1", "value1");
        map.put("key2", "value2");

        assertEquals("Alla chiave \"key1\" DEVE essere associato il valore \"value1\"", "value1", map.get("key1"));
        assertEquals("Alla chiave \"key2\" DEVE essere associato il valore \"value2\"", "value2", map.get("key2"));
        assertNull("La ricerca di un valore associato a una chiave non presente nella mappa DEVE ritornare null", map.get("notKey"));

        assertEquals("La chiamata a get(Object key) NON deve rimuovere le entry dalla mappa, non modificandone dunque la dimensione", 2, map.size());
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.MapAdapter#hashCode()} rispetti il contratto di uguaglianza.
     * <p>
     * - <b>Test Case Design</b>: Il test verifica che l'hashcode di una mappa vuota sia 0, che mappe contenenti le 
     *   medesime associazioni producano hashcode identici indipendentemente dall'ordine di inserimento, e che la 
     *   modifica di un valore alteri il risultato dell'hashcode. Si verifica inoltre la persistenza del valore 
     *   calcolato a parità di stato della mappa.
     * <p>
     * - <b>Test Description</b>: Si parte dal caso base (mappa vuota = 0). Si popolano due mappe con stesse chiavi e valori 
     *   in ordine diverso, confrontando i loro hashcode. Si modifica un valore in una delle due per forzare una 
     *   differenza di hashcode. Infine, si memorizza l'hashcode in una variabile locale per verificare che rimanga 
     *   costante finché la mappa non viene alterata.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è istanziata e inizialmente vuota.
     * <p>
     * - <b>Post-Condition</b>: Lo stato della mappa rimane coerente con le modifiche apportate durante il test (i.e. ha 2 elementi, come la mappa
     *   d'appoggio toComp).
     * <p>
     * - <b>Expected Results</b>: Il valore di ritorno deve essere 0 per la mappa vuota; deve essere identico per mappe 
     *   uguali e diverso per mappe che differiscono anche solo per un valore associato.
     */

    @Test
    public void testHashCode()
    {
        assertEquals("L'hashCode di una mappa vuota DEVE esssere 0", 0, map.hashCode());

        map.put("key1", "value1");
        map.put("key2", "value2");

        HMap toComp = new MapAdapter();
        toComp.put("key2", "value2");
        toComp.put("key1", "value1");

        assertEquals("L'hashCode di due mappe uguali DEVE essere uguale", map.hashCode(), toComp.hashCode());

        toComp.put("key1", "diffValue");
        assertNotEquals("L'hashCode di due mappe diverse DEVE essere diverso", map.hashCode(), toComp.hashCode());

        int hashCode = map.hashCode();
        assertEquals("L'hashCode DEVE essere sempre uguale se la mappa non viene modificato, anche se calcolato in istanti diversi di tempo", hashCode, map.hashCode());
    }    

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#get(Object key)} rifiuti la ricerca di un <i>valore</i> associato
     *   se la <i>chiave</i> passata è {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Il test controlla la gestione delle eccezioni per ricerche di <i>valori</i> associati a <i>chiavi</i>
     *   non valide (i.e. <i>chiave</i> {@code null}), inserendo in principio una coppia <i>chiave-valore</i> valida per non avere una mappa vuota.
     * <p>
     * - <b>Test Description</b>: Viene effettuata un'invocazione a map.{@code put("validKey", "validValue")}. Dunque viene effettuata la ricerca
     *   di un eventuale associazione a una <i>chiave</i> {@code null} nella mappa, assicurandosi che venga correttamente lanciata
     *   la {@code NullPointerException}.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è istanziata e popolata da 1 sola associazione <i>chiave-valore</i>.
     * <p>
     * - <b>Post-Condition</b>: La ricerca dell'associazione alla <i>chiave</i> {@code null} non va a buon fine, pertanto lo stato e la dimensione 
     *   della mappa rimangono inalterati.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testGetNullException()
    {
        map.put("validKey", "validValue");
        map.get(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#isEmpty()} ritorni il valore booleano
     *   corretto. Il valore ritornato <i>deve</i> coincidere con la presenza o meno di coppie <i>chiave-valore</i>
     *   nella mappa.
     * <p>
     * - <b>Test Case Design</b>: Il test prevede la verifica che la mappa sia effettivamente vuota prima che una qualunque
     *   coppia <i>chiave-valore</i> vi sia inserita al suo interno. Viene, inseguito, inserita una entry per mezzo del
     *   metodo {@link myAdapter.HMap#put(Object key, Object value)}, potendo cosi controllare che una mappa dotata di coppie
     *   <i>chiave-valore</i> al suo interno non risulti vuota.
     *   Infine, una chiamata a {@link myAdapter.HMap#clear()} svuota la mappa, per favorire un ulteriore controllo sul
     *   corretto funzionamento di {@code isEmpty()} su una mappa senza entries, ma precedentemente modificata.
     * <p>
     * - <b>Test Description</b>: La mappa è vuota, dunque viene invocato {@code isEmpty()} su di essa per controllare
     *   che il valore ritornato sia {@code true}. Dunque, una coppia <i>chiave-valore</i> viene aggiunta alla mappa, con ulteriore
     *   chiamata a {@code isEmpty()} per, questa volta, assicurarsi che il valore ritornato sia {@code false}.
     *   Infine, una chiamata a {@code clear()} svuota la mappa, e un'ultima invocazione a {@code isEmpty()} controlla che
     *   non vi siano più effettive entries al suo interno, ritornando, auspicabilmente, il valore {@code true}.
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter è istanziato, non è {@code null}, e non contiene nessuna coppia
     *   <i>chiave-valore</i> al suo interno;
     * <p>
     * - <b>Post-Condition</b>: La mappa è nuovamente vuota, qualunque chiave o valore precedentemente inserito non vi
     *   ha più alcun riferimento al suo interno;
     * <p>
     * - <b>Expected Results</b>: L'invocazione di map.{@code isEmpty()} deve ritornare {@code true} quando la mappa NON ha
     *   coppie <i>chiave-valore</i> al suo interno, {@code false altrimenti};
     */
    @Test
    public void testIsEmpty()
    {
        assertTrue("Una mappa appena creata col costruttore di default DEVE essere vuota", map.isEmpty());

        map.put("key1", "value1");

        assertFalse("Una mappa contenente almeno una coppia chiave-valore NON deve essere considerata vuota", map.isEmpty());

        map.clear();
        assertTrue("Dopo esser stata svuotata, map.isEmpty() DEVE risultare true", map.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#put(Object key, Object value)} aggiunga correttamente gli
     *   elementi non-{@code null} alla mappa. Il valore di ritorno <i>deve</i> essere null se la <i>chiave</i> specificata NON era
     *   già presente nella mappa in precedenza, il <i>valore</i> della precedente associazione altrimenti.
     * <p>
     * - <b>Test Case Design</b>: Il test prevede il popolamento di una mappa inizialmente <i>vuota</i> tramite metodo {@code put(Object key, Object value)},
     *   controllando che il valore di ritorno sia, di fatto, {@code null}, non potendo esserci in precedenza alcuna associazione con le chiavi
     *   specificate. Viene successivamente controllata l'effettiva presenza nella mappa degli elementi appena inseriti.
     *   Dunque, viene inserito un nuovo valore a una chiave già presente nella mappa, controllando tramite {@code size()} che la mappa non cambi
     *   di dimensione. Inoltre, viene verificato che il valore ritornato sia quello della precedente associazione a tale chiave.
     *   Dunque, tramite {@link myAdapter.HMap#get(Object key)} si controlla che la nuova associazione sia avvenuta correttamente e, tramite
     *   {@link myAdapter.HMap#containsValue(Object value)}, che lo scorso valore associato a tale chiave non sia più presente nella mappa.
     * <p>
     * - <b>Test Description</b>: Una chiamata a {@link myAdapter.MapAdapter#isEmpty()} controlla che la mappa sia inizialmente vuota. La mappa viene dunque
     *   popolata con esattamente 2 coppie <i>chiave-valore</i>, testando che il valore ritornato tramite inserimento di una <i>chiave</i> non presente
     *   nella mappa sia {@code null}. Dunque, un'invocazione a map.{@code size()} controlla che la dimensione della mappa sia effettivamente aumentata
     *   a 2 a seguito delle chiamate a map.{@code put(...)}. Dunque, map.{@link myAdapter.HMap#containsKey(Object key)} e map.{@code containsValue(Object value)}
     *   controllano che <i>chiave</i> e <i>valore</i> inseriti siano effettivamente presenti nella mappa.
     *   Un nuovo <i>valore</i> viene poi inserito al posto di quello precedentemente associato alla "key2" della mappa, controllando che il valore ritornato
     *   sia uguale alla precedente associazione. Dunque, map.{@code size()} si assicura che la dimensione non sia cambiata, non essendo stata inserita alcuna
     *   nuova coppia. Tramite map.{@code get(Object key)} si controlla quindi che la nuova associazione sia avvenuta correttamente e, infine, un'invocazione
     *   a map.{@code containsValue("value2")} assicura che il <i>valore</i> della precedente associazione non sia più presente nella mappa.
     * <p>
     * - <b>Pre-Condition</b>: La mappa istanziata è completamente vuota prima di poter essere popolata tramite map.{@code put(Object key, Object value)};
     * <p>
     * - <b>Post-Condition</b>: La mappa contiene due coppie <i>chiave-valore</i>, una mai modificata post-inserimento, l'altra con un nuovo <i>valore</i>
     *   associato rispetto a quello iniziale. La dimensione della mappa è 2;
     * <p>
     * - <b>Expected Results</b>: La mappa deve ritornare {@code null} se la <i>chiave</i> specificata non era presente al suo interno, il vecchio <i>valore</i> associato
     *   altrimenti. Inoltre, la sua dimensione deve modificarsi SOLTANTO se la <i>chiave</i> inserita è nuova e, pertanto, una nuova coppia viene creata al suo
     *   interno.
     */
    @Test
    public void testPut()
    {
        assertTrue("La mappa, inizialmente, deve essere vuota", map.isEmpty());
        
        assertNull("Il valore ritornato da map.put(Object key, Object value) DEVE essere null se la chiave non era già presente nella mappa", map.put("key1", "value1"));
        map.put("key2", "value2");
        assertEquals("La mappa deve contenere esattamente 2 elementi", 2, map.size());

        assertTrue("La mappa DEVE contenere le chiavi inserite tramite map.put(Object key, Object value)", map.containsKey("key1"));
        assertTrue("La mappa DEVE contenere i valori inseriti tramite map.put(Object key, Object value)", map.containsValue("value1"));

        assertEquals("map.put(Object key, Object value) DEVE ritornare lo scorso valore associato se la chiave associata era già presente nella mappa", "value2", map.put("key2", "newVal"));
        assertEquals("La mappa NON deve cambiare dimensione se la chiave dell'associazione specificata con put era già presente nella mappa", 2, map.size());

        assertEquals("Il precedente valore associato alla \"key2\" DEVE ora essere \"newVal\"", "newVal", map.get("key2"));
        assertFalse("Lo scorso valore associato a \"key2\" NON deve più essere presente nella mappa", map.containsValue("value2"));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#put(Object key, Object value)} rifiuti l'inserimento se il <i>valore</i> passato è {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Il test controlla la gestione delle eccezioni per inserimenti non validi, tentando di popolare la mappa con una <i>chiave</i> valida 
     *   associata a un <i>valore</i> {@code null}.
     * <p>
     * - <b>Test Description</b>: Viene effettuata un'invocazione a map.{@code put("chiaveDiTest", null)}. La verifica del risultato è delegata all'annotazione di test 
     *   che si aspetta la cattura dell'eccezione corrispondente.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è istanziata.
     * <p>
     * - <b>Post-Condition</b>: L'inserimento non va a buon fine, pertanto lo stato e la dimensione della mappa rimangono inalterati.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testPutNullValueThrowsException() 
    {
        map.put("chiaveDiTest", null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#put(Object key, Object value)} rifiuti l'inserimento se la <i>chiave</i> passata è {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Il test controlla la gestione delle eccezioni per inserimenti non validi, tentando di popolare la mappa con una <i>chiave</i> 
     *   {@code null} associata a un <i>valore</i> valido.
     * <p>
     * - <b>Test Description</b>: Viene effettuata un'invocazione a map.{@code put(null, "valoreDiTest")}. La verifica del risultato è delegata all'annotazione di test 
     *   che si aspetta la cattura dell'eccezione corrispondente.
     * <p>
     * - <b>Pre-Condition</b>: La mappa è istanziata.
     * <p>
     * - <b>Post-Condition</b>: L'inserimento non va a buon fine, pertanto lo stato e la dimensione della mappa rimangono inalterati.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testPutNullKeyThrowsException()
    {
        map.put(null, "valoreDiTest");
    }

    /**
     * - <b>Summary</b>: Verifica il corretto funzionamento del metodo {@link myAdapter.HMap#putAll(HMap t)}, 
     *   assicurando che tutte le mappature della mappa specificata vengano copiate correttamente.
     * <p>
     * - <b>Test Case Design</b>: Il test esamina sequenzialmente i quattro scenari cardine dell'operazione: 
     *   copia di una mappa popolata in una mappa vuota, inserimento di una mappa vuota, inserimento di chiavi 
     *   completamente nuove (disgiunte) e inserimento di chiavi parzialmente sovrapposte per testare 
     *   l'aggiornamento (overwriting) dei valori già esistenti.
     * <p>
     * - <b>Test Description</b>: Inizialmente si istanzia una mappa {@code t} con una associazione e la si riversa 
     *   in {@code map} (inizialmente vuota), verificando tramite {@code equals} che diventino logicamente identiche. 
     *   Si svuota poi {@code t} invocando {@code t.clear()} e la si inserisce nuovamente in {@code map}, assicurandosi 
     *   che la dimensione di quest'ultima resti 1. Successivamente, {@code t} viene popolata con due nuove associazioni 
     *   ("key2", "key3") e si invoca {@code putAll}, verificando che la dimensione diventi 3. Infine, in {@code t} 
     *   vengono inserite chiavi in parte già note a {@code map} (con valori differenti, es. "diffValue" per "key2") 
     *   e chiavi nuove ("key4"). L'ultima chiamata a {@code putAll} assicura che la dimensione cresca coerentemente a 4 
     *   e che il vecchio valore di "key2" sia stato sovrascritto con "diffValue".
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter {@code map} è istanziato ed è inizialmente vuoto.
     * <p>
     * - <b>Post-Condition</b>: La mappa {@code map} racchiude l'unione logica degli elementi inseriti iterativamente. 
     *   La sua dimensione finale è 4, con le chiavi sovrapposte aggiornate ai valori più recenti.
     * <p>
     * - <b>Expected Results</b>: La dimensione di {@code map} scala progressivamente in base agli elementi univoci aggiunti 
     *   (1, poi 3, poi 4). Il valore associato a "key2" dopo l'ultima copia deve essere "diffValue".
     */
    @Test
    public void testPutAll()
    {
        HMap t = new MapAdapter();
        t.put("key1", "value1");

        map.putAll(t);
        assertTrue("A seguito di una chiamata putAll(t) su una mappa vuota, tale mappa e t DEVONO essere uguali", map.equals(t));

        t.clear();
        map.putAll(t);
        assertEquals("L'aggiunta di una mappa vuota tramite putAll(t) NON dovrebbe modificare in alcun modo la mappa", 1, map.size());

        t.put("key2", "value2");
        t.put("key3", "value3");

        map.putAll(t);

        assertEquals("A seguito della chiamata a putAll(t), la dimensione della mappa deve aumentare di tanto quanti erano gli elementi di t", 3, map.size());

        t.put("key2", "diffValue");
        t.put("key1", "value1");        
        t.put("key4", "value4");

        map.putAll(t);
        assertEquals("A seguito di putAll(t), la dimensione della mappa DEVE aumentare di tante quante erano le chiavi NON in comune con t", 4, map.size());
        assertEquals("Se t ha una chiave in comune alla mappa, ma valore diverso, la chiamata a putAll(t) DEVE cambiare il valore associato a tale chiave nella mappa", "diffValue", map.get("key2"));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#putAll(HMap t)} rifiuti l'operazione 
     *   qualora il riferimento alla mappa specificata sia {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Il test verifica l'aderenza al contratto dell'interfaccia focalizzandosi 
     *   sulla gestione delle eccezioni e sulla robustezza del metodo a fronte di un passaggio di parametri scorretto.
     * <p>
     * - <b>Test Description</b>: Viene effettuata un'invocazione diretta al metodo {@code map.putAll(null)}. 
     *   Il test non richiede asserzioni manuali, poiché si affida all'annotazione di test che prevede 
     *   e cattura esplicitamente l'eccezione lanciata.
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter è correttamente istanziato.
     * <p>
     * - <b>Post-Condition</b>: L'operazione si interrompe immediatamente, lasciando lo stato e la dimensione 
     *   della mappa del tutto inalterati.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testPutAllNullArgumentException()
    {
        map.putAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#putAll(HMap)} lanci un'eccezione 
     *   se una delle entry restituite dall'iteratore della mappa sorgente è {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Si utilizza il mock {@link NullMapMock} configurato con lo scenario 
     *   {@code NULL_ENTRY}. Questo garantisce che al primo ciclo di iterazione interna a {@code putAll}, 
     *   il metodo {@code next()} fornisca un riferimento {@code null} anziché un oggetto di tipo {@code HEntry}.
     * <p>
     * - <b>Test Description</b>: Viene invocata la chiamata {@code map.putAll(mock)}. Il blocco di codice 
     *   interno cercherà di fare il cast dell'oggetto nullo o di invocarvi metodi, innescando l'eccezione prevista.
     * <p>
     * - <b>Pre-Condition</b>: La classe MapAdapter è correttamente istanziata e vuota. È disponibile l'istanza 
     *   del mock configurata con {@code NULL_ENTRY}.
     * <p>
     * - <b>Post-Condition</b>: L'operazione fallisce immediatamente. Lo stato e la dimensione di {@code map} 
     *   non subiscono alcuna alterazione.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testPutAllWithNullEntryThrowsException()
    {
        HMap mock = new NullMapMock(NullMapMock.NULL_ENTRY);
        map.putAll(mock);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#putAll(HMap)} si interrompa lanciando 
     *   un'eccezione se la mappa specificata contiene una entry con chiave pari a {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Si impiega il mock {@link NullMapMock} configurato con lo scenario 
     *   {@code NULL_KEY}. La mappa fittizia espone una singola entry valida il cui metodo {@code getKey()} 
     *   restituisce deliberatamente {@code null}.
     * <p>
     * - <b>Test Description</b>: Viene effettuata la chiamata {@code map.putAll(mock)}. Il metodo estrarrà 
     *   la chiave {@code null} e tenterà di inserirla nella mappa chiamante tramite {@code put}, delegando 
     *   all'adapter il lancio della corretta eccezione legata ai vincoli di CLDC 1.1.
     * <p>
     * - <b>Pre-Condition</b>: La mappa sotto test è istanziata. Il mock è configurato per restituire una chiave nulla.
     * <p>
     * - <b>Post-Condition</b>: L'inserimento viene bloccato a monte. La mappa non subisce modifiche strutturali.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testPutAllWithNullKeyThrowsException()
    {
        HMap mock = new NullMapMock(NullMapMock.NULL_KEY);
        map.putAll(mock);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap#putAll(HMap)} rifiuti l'inserimento 
     *   e lanci un'eccezione se la mappa passata come parametro contiene una entry con valore {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Si adotta il mock {@link NullMapMock} configurato con lo scenario 
     *   {@code NULL_VALUE}. La mappa fittizia fornisce una entry il cui metodo {@code getValue()} 
     *   ritorna un riferimento nullo.
     * <p>
     * - <b>Test Description</b>: Viene invocato {@code map.putAll(mock)}. Il flusso tenta di inserire 
     *   il valore nullo tramite il metodo {@code put}, costringendo il sistema a rilevare la violazione 
     *   e a interrompere l'esecuzione sollevando l'eccezione corrispondente.
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter è istanziato. Il mock è configurato per restituire un valore nullo.
     * <p>
     * - <b>Post-Condition</b>: Nessun elemento viene memorizzato. Lo stato interno di {@code map} rimane intatto.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testPutAllWithNullValueThrowsException()
    {
        HMap mock = new NullMapMock(NullMapMock.NULL_VALUE);
        map.putAll(mock);
    }

    /**
     * - <b>Summary</b>: Verifica il corretto funzionamento del metodo {@link myAdapter.MapAdapter#remove(Object key)} 
     *   per la rimozione di una mappatura a partire dalla sua chiave.
     * <p>
     * - <b>Test Case Design</b>: Il test è strutturato in modo da analizzare tre scenari operativi sequenziali: 
     *   il tentativo di rimozione da mappa vuota (caso limite), la rimozione di una chiave non presente su mappa 
     *   popolata (operazione neutra) e, infine, la rimozione con successo di una chiave esistente.
     * <p>
     * - <b>Test Description</b>: Viene inizialmente invocato {@code remove("notThere")} su mappa vuota, verificando 
     *   che ritorni {@code null}. La mappa viene poi popolata con due associazioni. Si tenta nuovamente di rimuovere 
     *   una chiave inesistente, accertando che restituisca ancora {@code null} e che la dimensione della mappa rimanga 
     *   stabile a 2. Infine, si invoca la rimozione della chiave valida "key1", controllando che il metodo restituisca 
     *   il valore associato "value1" e che la dimensione scenda coerentemente a 1.
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter è correttamente istanziato e inizialmente vuoto.
     * <p>
     * - <b>Post-Condition</b>: La mappa contiene soltanto la mappatura non rimossa ("key2" associata a "value2"). 
     *   La dimensione finale della mappa è pari a 1.
     * <p>
     * - <b>Expected Results</b>: Le rimozioni di chiavi inesistenti o su mappa vuota devono restituire {@code null} 
     *   senza alterare la struttura dati. La rimozione di una chiave valida deve restituire il valore associato 
     *   e decrementare la dimensione della mappa di esattamente un'unità.
     */
    @Test
    public void testRemove()
    {
        assertNull("Tentare di rimuovere una qualunque associazione da una mappa vuota DEVE ritornare null", map.remove("notThere"));

        map.put("key1", "value1");
        map.put("key2", "value2");

        assertNull("Se la chiave specificata in remove(key) non è presente nella mappa, DEVE essere ritornato null", map.remove("notThere"));

        map.remove("notThere");
        assertEquals("La chiamata a remove(key) con key non presente nella mappa, NON ne deve modificare la dimensione", 2, map.size());

        assertEquals("La chiamata a remove(key) DEVE ritornare il valore associato a key qualora sia presente nella mappa", "value1", map.remove("key1"));
        assertEquals("Se l'operazione remove(key) ha avuto successo, la dimensione della mappa DEVE diminuire", 1, map.size());
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.MapAdapter#remove(Object key)} rifiuti il tentativo 
     *   di rimozione qualora la chiave passata come argomento sia {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Il test verifica la robustezza dell'adapter e l'aderenza ai vincoli dell'ambiente 
     *   CLDC 1.1 (che non supporta elementi nulli) concentrandosi sulla corretta gestione delle eccezioni.
     * <p>
     * - <b>Test Description</b>: Viene effettuata una chiamata diretta a {@code map.remove(null)}. L'esito positivo 
     *   del test è legato alla corretta intercettazione dell'eccezione tramite l'apposita annotazione JUnit.
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter è istanziato e pronto all'uso.
     * <p>
     * - <b>Post-Condition</b>: L'esecuzione si interrompe istantaneamente al momento della chiamata, lasciando 
     *   lo stato della mappa del tutto immutato.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRemoveNullArgumentException()
    {
        map.remove(null);
    }

    /**
     * - <b>Summary</b>: Verifica il corretto funzionamento del metodo {@link myAdapter.MapAdapter#size()} per il conteggio delle associazioni <i>chiave-valore</i> presenti.
     * <p>
     * - <b>Test Case Design</b>: Il test verifica che la dimensione riportata dal metodo rifletta accuratamente il numero di entry presenti all'interno della mappa
     *   in due scenari fondamentali: la mappa appena istanziata (vuota) e la mappa popolata tramite molteplici inserimenti.
     * <p>
     * - <b>Test Description</b>: Inizialmente viene verificato tramite assert che l'invocazione di {@code size()} su una mappa nuova restituisca 0.
     *   Successivamente, si procede a popolare la mappa inserendo tre distinte coppie <i>chiave-valore</i> avvalendosi del metodo {@link myAdapter.HMap#put(Object key, Object value)}.
     *   Infine, si effettua una nuova chiamata a {@code size()}, assicurandosi che il valore ritornato sia esattamente 3.
     * <p>
     * - <b>Pre-Condition</b>: L'oggetto MapAdapter è correttamente istanziato e privo di elementi.
     * <p>
     * - <b>Post-Condition</b>: L'invocazione di {@code size()} non produce alcun side-effect; le associazioni <i>chiave-valore</i> contenute nella mappa rimangono inalterate.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce 0 quando la mappa è vuota e 3 in seguito all'inserimento delle tre entry.
     */        
    @Test
    public void testSize()
    {
        assertEquals("La dimensione di una mappa vuota DEVE essere 0", 0, map.size());

        map.put("key1", "value1");
        map.put("key2", "value2");
        map.put("key3", "value3");
        
        assertEquals("La dimensione della mappa DEVE essere uguale al numero di elementi inseriti tramite put(...), i.e. 3", 3, map.size());
    }
}

/**
 * Classe Mock di utilità per il testing, progettata per implementare l'interfaccia {@link HMap}.
 * <p>
 * Questa classe simula una mappa contenente una singola associazione (entry) configurabile 
 * per riprodurre tre diversi scenari d'errore (elemento null, chiave nulla o valore nullo). 
 * Viene utilizzata per forzare i rami di errore all'interno del metodo {@code putAll} di 
 * {@link MapAdapter} e garantire la massima copertura del codice (code coverage).
 */
class NullMapMock implements HMap
{
    /** Identificativo dello scenario in cui l'iteratore restituisce direttamente un elemento null. */
    public static final int NULL_ENTRY = 0;
    /** Identificativo dello scenario in cui la entry restituita contiene una chiave null. */
    public static final int NULL_KEY = 1;
    /** Identificativo dello scenario in cui la entry restituita contiene un valore null. */
    public static final int NULL_VALUE = 2;

    /**
     * Lo scenario che si sta analizzando.
     */
    private final int scenario;

    /**
     * Costruisce una nuova istanza di NullMapMock configurata per uno specifico scenario di errore.
     * 
     * @param scenario uno dei flag tra {@code NULL_ENTRY}, {@code NULL_KEY} o {@code NULL_VALUE}.
     */
    public NullMapMock(int scenario)
    {
        this.scenario = scenario;
    }

    /**
     * Ritorna una vista sotto forma di {@link HSet} contenente una singola entry fittizia 
     * o nulla, in base allo scenario configurato.
     * 
     * @return un {@code HSet} contenente la configurazione di errore selezionata.
     */
    public HSet entrySet()
    {
        return new HSet()
        {
            public HIterator iterator()
            {
                return new HIterator()
                {
                    private boolean hasNext = true;

                    public boolean hasNext()
                    {
                        return hasNext;
                    }

                    public Object next()
                    {
                        if (!hasNext)
                        {
                            throw new java.util.NoSuchElementException();
                        }
                        hasNext = false;

                        // Scenario 0: L'iteratore della collezione restituisce un oggetto null
                        if (scenario == NULL_ENTRY)
                        {
                            return null;
                        }

                        // Scenari 1 e 2: L'iteratore restituisce una entry con chiave o valore null
                        return new HMap.HEntry()
                        {
                            public Object getKey()
                            {
                                return (scenario == NULL_KEY) ? null : "validKey";
                            }

                            public Object getValue()
                            {
                                return (scenario == NULL_VALUE) ? null : "validValue";
                            }

                            public Object setValue(Object value)
                            {
                                return null;
                            }

                            public boolean equals(Object o)
                            {
                                return false;
                            }

                            public int hashCode()
                            {
                                return 0;
                            }
                        };
                    }

                    public void remove()
                    {
                        throw new myAdapter.HUnsupportedOperationException("");
                    }
                };
            }

            // Stub minimi richiesti dal contratto dell'interfaccia HSet
            public int size() { return 1; }
            public boolean isEmpty() { return false; }
            public boolean contains(Object o) { return false; }
            public Object[] toArray() { return null; }
            public Object[] toArray(Object[] a) { return null; }
            public boolean add(Object o) { return false; }
            public boolean remove(Object o) { return false; }
            public boolean containsAll(HCollection c) { return false; }
            public boolean addAll(HCollection c) { return false; }
            public boolean retainAll(HCollection c) { return false; }
            public boolean removeAll(HCollection c) { return false; }
            public void clear() {}
        };
    }

    // Stub minimi richiesti dal contratto dell'interfaccia HMap
    public int size() { return 1; }
    public boolean isEmpty() { return false; }
    public boolean containsKey(Object key) { return false; }
    public boolean containsValue(Object value) { return false; }
    public Object get(Object key) { return null; }
    public Object put(Object key, Object value) { return null; }
    public Object remove(Object key) { return null; }
    public void putAll(HMap t) {}
    public void clear() {}
    public HSet keySet() { return null; }
    public HCollection values() { return null; }
}