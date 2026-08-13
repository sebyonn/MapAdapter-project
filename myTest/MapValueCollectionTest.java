package myTest;

import myAdapter.HMap;
import myAdapter.HCollection;
import myAdapter.HIterator;
import myAdapter.MapAdapter;
import myAdapter.HUnsupportedOperationException;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * - <b>Test Suite Name</b>: MapValueCollectionTest
 * <p>
 * - <b>Descrizione Generale</b>: Test Suite dedicata alla verifica strutturale e comportamentale della 
 *   vista di tipo Collection restituita dal metodo {@code values()} della classe {@link myAdapter.MapAdapter}. 
 *   La suite valuta l'aderenza al contratto dell'interfaccia {@link myAdapter.HCollection}, ponendo 
 *   un accento marcato sul meccanismo di <i>backing</i> (sincronizzazione in tempo reale con la mappa d'origine).
 *   A differenza del Set, questa vista ammette <i>valori</i> duplicati: i test riflettono l'impatto di 
 *   queste molteplicità su operazioni di estrazione, ricerca e rimozione.
 * <p>
 * - <b>Test Suite Design</b>: Basato su tecniche di Black-Box testing, analisi degli edge cases e partizionamento 
 *   delle classi d'equivalenza. Ogni metodo è isolato nel proprio stato tramite il {@code setUp()}. Sono 
 *   state sondate condizioni standard, casi limite (gestione del {@code null}) ed eccezioni.
 *   I metodi {@code equals} e {@code hashCode} vengono <i>volutamente</i> ignorati dai test, non essendo dal contratto
 *   di {@code HCollection} richiesta una loro particolare implementazione.
 */
public class MapValueCollectionTest
{
    /**
     * Costruttore di default.
     * <p>
     * Invocato implicitamente prima di ogni test.
     */
    public MapValueCollectionTest()
    {
        // Costruttore vuoto
    }

    /** Mappa di supporto utilizzata per generare la collection dei valori. */
    private HMap map;

    /**
     * Collection contenente i valori della mappa, oggetto principale dei test.
     */
    private HCollection valueCollection;

    /**
     * Metodo di setup eseguito prima di ogni test.
     * <p>
     * Inizializza una nuova istanza di {@link myAdapter.MapAdapter} e inserisce tre elementi.
     * Vengono inserite due chiavi distinte associate allo stesso valore ("testValue1") per 
     * verificare la gestione dei valori duplicati. Successivamente, estrae la collection tramite {@code map.values()}.
     */
    @Before
    public void setUp()
    {
        map = new MapAdapter();
        map.put("testKey1", "testValue1"); // Valore duplicato
        map.put("testKey2", "testValue1"); // Valore duplicato
        map.put("testKey3", "testValue2"); // Valore singolo

        valueCollection = map.values();
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HCollection#add(Object o)} non sia supportato.
     * <p>
     * - <b>Test Case Design</b>: Test negativo per operazioni di scrittura non consentite sulla vista.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca il metodo {@code add} sulla collection dei valori passando una nuova stringa.
     * <p>
     * - <b>Pre-Condition</b>: Collection dei valori inizializzata e popolata.
     * <p>
     * - <b>Post-Condition</b>: Nessuna modifica apportata alla collection o alla mappa d'origine.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code HUnsupportedOperationException}.
     */
    @Test(expected = HUnsupportedOperationException.class)
    public void testAdd()
    {
        valueCollection.add("newValue");
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HCollection#addAll(myAdapter.HCollection c)} non sia supportato.
     * <p>
     * - <b>Test Case Design</b>: Test negativo per operazioni di inserimento massivo non consentite.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si crea una mappa temporanea contenente un nuovo elemento.
     *   2. Si estrae la collection dei valori da quest'ultima.
     *   3. Si invoca {@code addAll} sulla collection principale passando la nuova collection.
     * <p>
     * - <b>Pre-Condition</b>: Collection principale stabile; argomento di inserimento valido.
     * <p>
     * - <b>Post-Condition</b>: Nessun elemento aggiunto.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code HUnsupportedOperationException}.
     */
    @Test(expected = HUnsupportedOperationException.class)
    public void testAddAll()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("newKey", "newValue");
        HCollection utilityCollection = utilityMap.values();

        valueCollection.addAll(utilityCollection);
    }

    /**
     * - <b>Summary</b>: Verifica l'esecuzione del metodo {@link myAdapter.HCollection#clear()} e l'aggiornamento della mappa d'origine.
     * <p>
     * - <b>Test Case Design</b>: Verifica della rimozione totale degli elementi e del corretto funzionamento del backing.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca il metodo {@code clear()} sulla collection dei valori.
     *   2. Si verifica che la dimensione della collection sia 0.
     *   3. Si verifica che la collection risulti vuota.
     *   4. Si verifica che la dimensione della mappa madre sia 0.
     *   5. Si verifica che la mappa madre risulti vuota.
     * <p>
     * - <b>Pre-Condition</b>: Collection contenente gli elementi iniziali.
     * <p>
     * - <b>Post-Condition</b>: Collection e mappa d'origine prive di elementi.
     * <p>
     * - <b>Expected Results</b>: Entrambe le strutture restituiscono dimensione 0 e {@code isEmpty()} pari a {@code true}.
     */
    @Test
    public void testClear()
    {
        valueCollection.clear();

        assertEquals("La collection dei valori DEVE collassare a size 0 dopo clear()", 0, valueCollection.size());
        assertTrue("Il metodo isEmpty() DEVE ritornare true", valueCollection.isEmpty());
        
        assertEquals("Svuotare i valori DEVE estirpare anche le relative chiavi nella mappa madre", 0, map.size());
        assertTrue("La mappa madre DEVE ritornare true a isEmpty()", map.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica il funzionamento del metodo {@link myAdapter.HCollection#contains(Object o)}.
     * <p>
     * - <b>Test Case Design</b>: Test su elementi presenti, elementi assenti e tipi di dato non compatibili.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si verifica la presenza di un valore inserito ("testValue1").
     *   2. Si verifica la presenza di un altro valore inserito ("testValue2").
     *   3. Si verifica l'assenza di un valore non presente ("ghostValue").
     *   4. Si verifica il comportamento inserendo un parametro di tipo diverso (numero intero).
     * <p>
     * - <b>Pre-Condition</b>: Collection popolata con tre elementi.
     * <p>
     * - <b>Post-Condition</b>: Stato della collection inalterato.
     * <p>
     * - <b>Expected Results</b>: Ritorna {@code true} per i valori presenti, {@code false} per elementi assenti e tipi di dato errati.
     */
    @Test
    public void testContains()
    {
        assertTrue("La collection DEVE trovare un valore effettivo inserito", valueCollection.contains("testValue1"));
        assertTrue("La collection DEVE trovare il secondo valore inserito", valueCollection.contains("testValue2"));
        assertFalse("La collection NON DEVE approvare un valore inesistente", valueCollection.contains("ghostValue"));
        assertFalse("Il contains DEVE gestire tipi sballati ritornando false", valueCollection.contains(999));
    }

    /**
     * - <b>Summary</b>: Verifica la gestione degli argomenti nulli in {@link myAdapter.HCollection#contains(Object o)}.
     * <p>
     * - <b>Test Case Design</b>: Test di validazione degli argomenti in ingresso.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca {@code contains} passando {@code null} come argomento.
     * <p>
     * - <b>Pre-Condition</b>: Collection popolata con elementi validi.
     * <p>
     * - <b>Post-Condition</b>: Esecuzione interrotta senza modifiche alla struttura.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testContainsNullArgumentException()
    {
        valueCollection.contains(null);
    }

    /**
     * - <b>Summary</b>: Verifica il funzionamento del metodo {@link myAdapter.HCollection#containsAll(myAdapter.HCollection c)}.
     * <p>
     * - <b>Test Case Design</b>: Verifica di sottoinsiemi validi, sottoinsiemi con elementi estranei e collection vuote.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca {@code containsAll} passando la collection stessa come argomento.
     *   2. Si crea una collection secondaria contenente un sottoinsieme valido di elementi e si effettua il controllo.
     *   3. Si aggiunge un elemento non presente alla collection secondaria e si ripete il controllo.
     *   4. Si svuota la collection secondaria e si verifica nuovamente il contenimento.
     * <p>
     * - <b>Pre-Condition</b>: Collection principale popolata correttamente.
     * <p>
     * - <b>Post-Condition</b>: Stato della collection principale inalterato.
     * <p>
     * - <b>Expected Results</b>: Ritorna {@code true} per se stessa, per sottoinsiemi validi e collection vuote; ritorna {@code false} se vi è almeno un elemento estraneo.
     */
    @Test
    public void testContainsAll()
    {
        assertTrue("Una collection DEVE contenere se stessa", valueCollection.containsAll(valueCollection));

        HMap utilityMap = new MapAdapter();
        utilityMap.put("k1", "testValue1"); // Subset lecito
        
        assertTrue("DEVE contenere un subset di valori leciti", valueCollection.containsAll(utilityMap.values()));

        utilityMap.put("k2", "foreignValue");
        assertFalse("NON DEVE contenere la collection se c'è un valore intruso", valueCollection.containsAll(utilityMap.values()));

        utilityMap.clear();
        assertTrue("Il contenimento di una collection vuota è sempre true", valueCollection.containsAll(utilityMap.values()));
    }

    /**
     * - <b>Summary</b>: Verifica la gestione degli argomenti nulli in {@link myAdapter.HCollection#containsAll(myAdapter.HCollection c)}.
     * <p>
     * - <b>Test Case Design</b>: Test di validazione per argomenti invalidi passati a metodi di verifica multipla.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca {@code containsAll} passando {@code null}.
     * <p>
     * - <b>Pre-Condition</b>: Collection inizializzata e popolata.
     * <p>
     * - <b>Post-Condition</b>: Stato della collection inalterato.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testContainsAllNullArgumentException()
    {
        valueCollection.containsAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HCollection#containsAll(myAdapter.HCollection c)}
     *   gestisca in modo rigoroso la presenza di elementi {@code null} all'interno della collezione passata.
     * <p>
     * - <b>Test Case Design</b>: Test orientato alla gestione dei valori limite e delle eccezioni.
     *   Sfrutta la classe di utility package-private {@link myTest.NullMapMock} configurata nello scenario
     *   {@code NULL_VALUE} per simulare in modo deterministico e isolato una collezione il cui iteratore
     *   restituisce un elemento nullo.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Viene istanziata una {@code NullMapMock} configurata con lo scenario {@code NullMapMock.NULL_VALUE}.
     *   2. Si estrae la sua vista {@code values()} (che agisce come collezione contenente un elemento {@code null}) 
     *      e la si passa come parametro al metodo {@code containsAll} della collection dei valori sotto esame.
     * <p>
     * - <b>Pre-Condition</b>: La collection dei valori di test è regolarmente istanziata tramite {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna variazione strutturale applicata alla collection.
     * <p>
     * - <b>Expected Results</b>: L'incontro dell'elemento nullo durante l'ispezione della collezione
     *   lancia obbligatoriamente una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testContainsAllNullElementsInCollectionException()
    {
        HMap nullMap = new NullMapMock(NullMapMock.NULL_VALUE);
        valueCollection.containsAll(nullMap.values());
    }

    /**
     * - <b>Summary</b>: Verifica il funzionamento del metodo {@link myAdapter.HCollection#isEmpty()}.
     * <p>
     * - <b>Test Case Design</b>: Controllo dello stato su una collection popolata, successivamente svuotata, e infine ripopolata parzialmente.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si verifica che la collection inizialmente non sia vuota.
     *   2. Si invoca {@code clear()} sulla mappa madre.
     *   3. Si verifica che la collection risulti ora vuota.
     *   4. Si inserisce un nuovo elemento nella mappa madre.
     *   5. Si verifica che la collection non risulti più vuota.
     * <p>
     * - <b>Pre-Condition</b>: Collection popolata con tre elementi.
     * <p>
     * - <b>Post-Condition</b>: Collection contenente un solo elemento.
     * <p>
     * - <b>Expected Results</b>: Transizione dei valori restituiti da {@code false}, a {@code true}, nuovamente a {@code false}.
     */
    @Test
    public void testIsEmpty()
    {
        assertFalse("Con 3 valori dentro, NON DEVE essere empty", valueCollection.isEmpty());

        map.clear();
        assertTrue("Se la mappa d'origine è nuclearizzata, i valori DEVONO risultare empty", valueCollection.isEmpty());

        map.put("resurrectionKey", "resurrectionValue");
        assertFalse("Al ritorno di un valore, isEmpty DEVE smentirsi a false", valueCollection.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica il funzionamento del metodo {@link myAdapter.HIterator#hasNext()}.
     * <p>
     * - <b>Test Case Design</b>: Test del cursore dell'iteratore in condizioni di collection popolata, vuota e al raggiungimento della fine degli elementi.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si richiede l'iteratore sulla collection iniziale e si verifica la presenza di elementi successivi.
     *   2. Si svuota la mappa d'origine, si richiede un nuovo iteratore e si verifica l'assenza di elementi.
     *   3. Si inserisce un singolo elemento nella mappa, si richiede l'iteratore, si avanza di una posizione e si verifica l'assenza di ulteriori elementi.
     * <p>
     * - <b>Pre-Condition</b>: Collection popolata con tre elementi.
     * <p>
     * - <b>Post-Condition</b>: Collection contenente un singolo elemento, iteratore giunto a fine corsa.
     * <p>
     * - <b>Expected Results</b>: {@code true} se esistono elementi successivi, {@code false} altrimenti.
     */
    @Test
    public void testIteratorHasNext()
    {
        HIterator it = valueCollection.iterator();
        assertTrue("Iteratore fresco su map popolata DEVE avere hasNext() a true", it.hasNext());

        map.clear();
        it = valueCollection.iterator();
        assertFalse("Su mappa purgata, non ci sono valori da scorrere", it.hasNext());

        map.put("k", "v");
        it = valueCollection.iterator();
        it.next(); // Avvicina il cursore al limite
        assertFalse("Se abbiamo letto l'unico elemento, non DEVE esserci un prossimo", it.hasNext());
    }

    /**
     * - <b>Summary</b>: Verifica il corretto recupero degli elementi tramite {@link myAdapter.HIterator#next()}.
     * <p>
     * - <b>Test Case Design</b>: Verifica dell'estrazione di un singolo elemento per confermarne l'identità.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si svuota la mappa madre.
     *   2. Si inserisce un unico elemento specifico ("loneValue").
     *   3. Si richiede l'iteratore sulla collection.
     *   4. Si invoca {@code next()} e si confronta l'oggetto restituito con quello atteso.
     * <p>
     * - <b>Pre-Condition</b>: Mappa madre modificata per contenere esattamente un elemento.
     * <p>
     * - <b>Post-Condition</b>: Stato strutturale inalterato.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce esattamente il valore atteso inserito.
     */
    @Test
    public void testIteratorNext()
    {
        map.clear();
        map.put("loneKey", "loneValue");
        
        HIterator it = valueCollection.iterator();
        assertEquals("next() DEVE pescare esattamente l'unico valore superstite", "loneValue", it.next());
    }

    /**
     * - <b>Summary</b>: Verifica la gestione degli errori per chiamate fuori limite a {@link myAdapter.HIterator#next()}.
     * <p>
     * - <b>Test Case Design</b>: Invocazione del metodo di avanzamento su un iteratore privo di elementi disponibili.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si svuota completamente la mappa d'origine.
     *   2. Si richiede l'iteratore sulla collection vuota.
     *   3. Si invoca il metodo {@code next()}.
     * <p>
     * - <b>Pre-Condition</b>: Collection priva di elementi.
     * <p>
     * - <b>Post-Condition</b>: Nessuna modifica di stato; esecuzione interrotta.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code java.util.NoSuchElementException}.
     */
    @Test(expected = java.util.NoSuchElementException.class)
    public void testIteratorNextNoNextElementException()
    {
        map.clear();
        HIterator it = valueCollection.iterator();
        it.next();
    }

    /**
     * - <b>Summary</b>: Verifica il funzionamento della rimozione tramite {@link myAdapter.HIterator#remove()}.
     * <p>
     * - <b>Test Case Design</b>: Rimozione di un singolo elemento durante l'iterazione e verifica degli aggiornamenti concorrenti.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si memorizza la dimensione iniziale della collection.
     *   2. Si richiede un iteratore e si avanza di una posizione chiamando {@code next()}.
     *   3. Si invoca {@code remove()} tramite l'iteratore.
     *   4. Si verifica che la dimensione della collection sia diminuita di 1.
     *   5. Si verifica che la dimensione della mappa d'origine sia anch'essa diminuita di 1.
     * <p>
     * - <b>Pre-Condition</b>: Collection popolata con tre elementi.
     * <p>
     * - <b>Post-Condition</b>: Collection e mappa d'origine ridotte a due elementi.
     * <p>
     * - <b>Expected Results</b>: Le dimensioni decrescono correttamente; il backing si conferma coerente.
     */
    @Test
    public void testIteratorRemove()
    {
        int startingSize = valueCollection.size();

        HIterator it = valueCollection.iterator();
        it.next(); // Saltiamo sul primo valore capitato
        it.remove();

        assertEquals("La size della collection DEVE scendere di un gradino logico", startingSize - 1, valueCollection.size());
        assertEquals("Anche la size della mappa genitrice DEVE perentoriamente allinearsi calando di 1", startingSize - 1, map.size());
    }

    /**
     * - <b>Summary</b>: Verifica la gestione degli errori per l'invocazione di {@link myAdapter.HIterator#remove()} in uno stato non valido.
     * <p>
     * - <b>Test Case Design</b>: Chiamata del metodo di rimozione prima di aver avanzato il cursore.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si ottiene un iteratore sulla collection.
     *   2. Si invoca immediatamente {@code remove()} senza aver precedentemente invocato {@code next()}.
     * <p>
     * - <b>Pre-Condition</b>: Iteratore inizializzato.
     * <p>
     * - <b>Post-Condition</b>: Stato inalterato; interruzione dell'esecuzione.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveNoNextCallException()
    {
        HIterator it = valueCollection.iterator();
        it.remove();
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento del metodo {@link myAdapter.HCollection#remove(Object o)} con valori singoli e duplicati.
     * <p>
     * - <b>Test Case Design</b>: Verifica della rimozione di un elemento non presente e di una singola occorrenza di un elemento duplicato.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si tenta la rimozione di un valore non presente, verificando il risultato.
     *   2. Si memorizza la dimensione attuale.
     *   3. Si invoca la rimozione per un valore duplicato ("testValue1") e si verifica il risultato positivo.
     *   4. Si verifica che la dimensione della collection e della mappa sia diminuita esattamente di 1.
     *   5. Si verifica che il secondo elemento duplicato ("testValue1") sia ancora presente nella collection.
     * <p>
     * - <b>Pre-Condition</b>: Collection contenente tre elementi, di cui due hanno lo stesso valore ("testValue1").
     * <p>
     * - <b>Post-Condition</b>: Un'istanza dell'elemento è rimossa; la dimensione totale passa da 3 a 2.
     * <p>
     * - <b>Expected Results</b>: Ritorna {@code false} se l'elemento è assente, {@code true} se rimosso. La rimozione elimina una singola occorrenza del duplicato.
     */
    @Test
    public void testRemove()
    {
        assertFalse("Tentare di rimuovere un oggetto fantasma DEVE dare false", valueCollection.remove("notAValue"));

        int startingSize = valueCollection.size();
        
        assertTrue("La rimozione di un valore presente DEVE notificare con un true", valueCollection.remove("testValue1"));
        assertEquals("La collection deve perdere UN SOLO e preciso valore, passando da 3 a 2", startingSize - 1, valueCollection.size());
        assertEquals("Il cordone ombelicale del backing DEVE ridurre la mappa speculare", startingSize - 1, map.size());
        
        assertTrue("Pur avendone rimosso uno, l'altro gemello testValue1 DEVE essere rimasto aggrappato", valueCollection.contains("testValue1"));
    }

    /**
     * - <b>Summary</b>: Verifica la gestione degli argomenti nulli in {@link myAdapter.HCollection#remove(Object o)}.
     * <p>
     * - <b>Test Case Design</b>: Controllo della risposta a parametri non validi.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca {@code remove} passando {@code null}.
     * <p>
     * - <b>Pre-Condition</b>: Collection stabile e popolata.
     * <p>
     * - <b>Post-Condition</b>: Esecuzione interrotta senza modifiche alla struttura.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRemoveNullArgumentException()
    {
        valueCollection.remove(null);
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento di {@link myAdapter.HCollection#removeAll(myAdapter.HCollection c)} passando una collection vuota.
     * <p>
     * - <b>Test Case Design</b>: Verifica che la rimozione di un set vuoto non alteri gli elementi correnti.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si crea una collection secondaria priva di elementi.
     *   2. Si memorizza la dimensione attuale della collection principale.
     *   3. Si invoca {@code removeAll} passandovi la collection vuota.
     *   4. Si verifica che la dimensione sia rimasta invariata.
     * <p>
     * - <b>Pre-Condition</b>: Collection principale popolata.
     * <p>
     * - <b>Post-Condition</b>: Stato e dimensione invariati.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce {@code false} e nessuna modifica viene effettuata.
     */
    @Test
    public void testRemoveAllEmptyCollection()
    {
        HMap emptyMap = new MapAdapter();
        
        int oldSize = valueCollection.size();
        assertFalse("Rimuovere un set vuoto NON DEVE sortire effetti reali", valueCollection.removeAll(emptyMap.values()));
        assertEquals("Le trincee dei valori restano guarnite senza perdite", oldSize, valueCollection.size());
    }

    /**
     * - <b>Summary</b>: Verifica la rimozione massiva operata da {@link myAdapter.HCollection#removeAll(myAdapter.HCollection c)}.
     * <p>
     * - <b>Test Case Design</b>: Verifica che tutte le occorrenze dei valori indicati vengano eliminate (inclusi i duplicati).
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si istanzia una collection secondaria inserendo unicamente il valore "testValue1".
     *   2. Si invoca {@code removeAll} sulla collection principale, passando quella secondaria.
     *   3. Si verifica che la dimensione della collection principale passi da 3 a 1 (due occorrenze eliminate).
     *   4. Si verifica lo stesso allineamento per la mappa d'origine.
     *   5. Si verifica l'assenza totale del valore rimosso e la presenza del valore superstite.
     * <p>
     * - <b>Pre-Condition</b>: Collection principale contenente tre elementi, di cui due istanze di "testValue1".
     * <p>
     * - <b>Post-Condition</b>: Le due occorrenze di "testValue1" sono rimosse; rimane un solo elemento.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce {@code true}; dimensione pari a 1 per entrambe le strutture.
     */
    @Test
    public void testRemoveAllNonEmptyCollection()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("killOrder", "testValue1"); 

        assertTrue("La mattanza massiva DEVE notificare la sua riuscita", valueCollection.removeAll(utilityMap.values()));
        
        assertEquals("TUTTI i valori testValue1 DEVONO essere rasi al suolo (2 rimossi), la size crolla a 1", 1, valueCollection.size());
        assertEquals("La mappa DEVE incassare il colpo e restare con 1 sola associazione", 1, map.size());
        
        assertFalse("Ogni traccia di testValue1 DEVE essere estirpata", valueCollection.contains("testValue1"));
        assertTrue("L'innocente testValue2 DEVE sopravvivere immune", valueCollection.contains("testValue2"));
    }

    /**
     * - <b>Summary</b>: Verifica la gestione degli argomenti nulli in {@link myAdapter.HCollection#removeAll(myAdapter.HCollection c)}.
     * <p>
     * - <b>Test Case Design</b>: Validazione dell'input per operazioni massive di cancellazione.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca {@code removeAll} passando {@code null}.
     * <p>
     * - <b>Pre-Condition</b>: Collection stabile e popolata.
     * <p>
     * - <b>Post-Condition</b>: Esecuzione interrotta; strutture inalterate.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRemoveAllNullArgumentException()
    {
        valueCollection.removeAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HCollection#removeAll(myAdapter.HCollection c)}
     *   gestisca in modo rigoroso la presenza di elementi {@code null} all'interno della collezione passata.
     * <p>
     * - <b>Test Case Design</b>: Test orientato alla gestione dei valori limite e delle eccezioni.
     *   Sfrutta la classe di utility package-private {@link myTest.NullMapMock} configurata nello scenario
     *   {@code NULL_VALUE} per simulare in modo deterministico e isolato una collezione il cui iteratore
     *   restituisce un elemento nullo.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Viene istanziata una {@code NullMapMock} configurata con lo scenario {@code NullMapMock.NULL_VALUE}.
     *   2. Si estrae la sua vista {@code values()} e la si passa come parametro al metodo {@code removeAll} 
     *      della collection dei valori sotto esame.
     * <p>
     * - <b>Pre-Condition</b>: La collection dei valori di test è regolarmente istanziata tramite {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna variazione strutturale applicata alla collection.
     * <p>
     * - <b>Expected Results</b>: L'incontro dell'elemento nullo durante l'ispezione della collezione
     *   lancia obbligatoriamente una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRemoveAllNullElementsInCollectionException()
    {
        HMap nullMap = new NullMapMock(NullMapMock.NULL_VALUE);
        valueCollection.removeAll(nullMap.values());
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento di {@link myAdapter.HCollection#retainAll(myAdapter.HCollection c)} applicato con un parametro vuoto.
     * <p>
     * - <b>Test Case Design</b>: Trattenere elementi di una collection vuota equivale a svuotare completamente la collection principale.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si istanzia una collection secondaria priva di elementi.
     *   2. Si invoca {@code retainAll} passando tale collection.
     *   3. Si verifica che la collection principale risulti vuota.
     *   4. Si verifica che anche la mappa d'origine risulti vuota.
     * <p>
     * - <b>Pre-Condition</b>: Collection principale popolata con tre elementi.
     * <p>
     * - <b>Post-Condition</b>: Collection principale e mappa d'origine prive di elementi.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce {@code true}; {@code isEmpty()} pari a {@code true} per entrambe le strutture.
     */
    @Test
    public void testRetainAllEmptyCollection()
    {
        HMap emptyMap = new MapAdapter();
        
        assertTrue("Il filtraggio distruttivo DEVE avvisare dell'accaduto con un bel true", valueCollection.retainAll(emptyMap.values()));
        assertTrue("I valori DEVONO risultare disintegrati", valueCollection.isEmpty());
        assertTrue("La mappa madre DEVE specchiarsi nel vuoto", map.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica l'isolamento degli elementi tramite {@link myAdapter.HCollection#retainAll(myAdapter.HCollection c)}.
     * <p>
     * - <b>Test Case Design</b>: Verifica della corretta eliminazione di tutti gli elementi non presenti nella collection parametro.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si crea una collection secondaria popolata con un unico valore ("testValue2").
     *   2. Si invoca {@code retainAll} passando la collection secondaria.
     *   3. Si verifica che la dimensione sia scesa da 3 a 1, eliminando le occorrenze del valore estraneo.
     *   4. Si verifica la medesima riduzione sulla mappa d'origine.
     *   5. Si conferma la presenza del valore atteso e l'assenza definitiva di quello scartato.
     * <p>
     * - <b>Pre-Condition</b>: Collection principale con tre elementi ("testValue1" x2, "testValue2" x1).
     * <p>
     * - <b>Post-Condition</b>: Il sistema è ridotto all'unico elemento trattenuto ("testValue2").
     * <p>
     * - <b>Expected Results</b>: Ritorna {@code true}. Dimensione pari a 1 per collection e mappa.
     */
    @Test
    public void testRetainAllPartialIntersection()
    {
        HMap filterMap = new MapAdapter();
        filterMap.put("salvation", "testValue2");

        assertTrue("La modifica drastica è avvenuta, DEVE dire true", valueCollection.retainAll(filterMap.values()));
        
        assertEquals("Dei tre valori originali, ne DEVE reggere solamente 1", 1, valueCollection.size());
        assertEquals("Stessa lugubre sorte tocca alla mappa madre", 1, map.size());
        
        assertTrue("Il graziato testValue2 DEVE essere l'ultimo in piedi", valueCollection.contains("testValue2"));
        assertFalse("Il defunto testValue1 NON DEVE più farsi vedere", valueCollection.contains("testValue1"));
    }

    /**
     * - <b>Summary</b>: Verifica la gestione degli argomenti nulli in {@link myAdapter.HCollection#retainAll(myAdapter.HCollection c)}.
     * <p>
     * - <b>Test Case Design</b>: Validazione dell'input per operazioni di trattenimento (intersezione).
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca {@code retainAll} passando {@code null}.
     * <p>
     * - <b>Pre-Condition</b>: Collection popolata e stabile.
     * <p>
     * - <b>Post-Condition</b>: Esecuzione interrotta, nessuna modifica agli elementi.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRetainAllNullArgumentException()
    {
        valueCollection.retainAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HCollection#retainAll(myAdapter.HCollection c)}
     *   gestisca in modo rigoroso la presenza di elementi {@code null} all'interno della collezione passata.
     * <p>
     * - <b>Test Case Design</b>: Test orientato alla gestione dei valori limite e delle eccezioni.
     *   Sfrutta la classe di utility package-private {@link myTest.NullMapMock} configurata nello scenario
     *   {@code NULL_VALUE} per simulare in modo deterministico e isolato una collezione il cui iteratore
     *   restituisce un elemento nullo.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Viene istanziata una {@code NullMapMock} configurata con lo scenario {@code NullMapMock.NULL_VALUE}.
     *   2. Si estrae la sua vista {@code values()} e la si passa come parametro al metodo {@code retainAll} 
     *      della collection dei valori sotto esame.
     * <p>
     * - <b>Pre-Condition</b>: La collection dei valori di test è regolarmente istanziata tramite {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna variazione strutturale applicata alla collection.
     * <p>
     * - <b>Expected Results</b>: L'incontro dell'elemento nullo durante l'ispezione della collezione
     *   lancia obbligatoriamente una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRetainAllNullElementsInCollectionException()
    {
        HMap nullMap = new NullMapMock(NullMapMock.NULL_VALUE);
        valueCollection.retainAll(nullMap.values());
    }

    /**
     * - <b>Summary</b>: Verifica la corretta sincronizzazione del metodo {@link myAdapter.HCollection#size()} rispetto alla mappa madre.
     * <p>
     * - <b>Test Case Design</b>: Accertamento del comportamento di backing dinamico su aggiunta e rimozione indiretta di elementi.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si verifica che la dimensione iniziale della collection corrisponda a quella della mappa.
     *   2. Si inseriscono due nuove chiavi con relativi valori nella mappa d'origine.
     *   3. Si verifica che la dimensione della collection sia incrementata di 2.
     *   4. Si esegue un {@code clear()} sulla mappa.
     *   5. Si verifica che la dimensione della collection sia immediatamente pari a 0.
     * <p>
     * - <b>Pre-Condition</b>: Sistema allineato su 3 elementi iniziali.
     * <p>
     * - <b>Post-Condition</b>: Collection e mappa svuotate.
     * <p>
     * - <b>Expected Results</b>: Il metodo {@code size()} restituisce valori dinamicamente allineati alle operazioni della mappa d'origine.
     */
    @Test
    public void testSizeDynamicUpdate()
    {
        int startingSize = map.size();
        assertEquals("I valori DEVONO nascere in simbiosi numerica con la mappa", startingSize, valueCollection.size());
        
        map.put("extra1", "valueExtra1");
        map.put("extra2", "valueExtra2");
        
        assertEquals("Rigonfiando la mappa, i valori DEVONO lievitare docilmente", startingSize + 2, valueCollection.size());
        
        map.clear();
        assertEquals("Reciso l'albero d'origine, i valori DEVONO decadere a zero istantaneamente", 0, valueCollection.size());
    }

    /**
     * - <b>Summary</b>: Verifica l'esecuzione del metodo {@link myAdapter.HCollection#toArray()} su una collection priva di elementi.
     * <p>
     * - <b>Test Case Design</b>: Verifica della creazione di un array generico da un contenitore vuoto.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si svuota completamente la mappa d'origine.
     *   2. Si invoca {@code toArray()} sulla collection dei valori.
     *   3. Si verifica che il riferimento all'array non sia nullo.
     *   4. Si verifica che la lunghezza dell'array generato sia 0.
     * <p>
     * - <b>Pre-Condition</b>: Nessun elemento presente.
     * <p>
     * - <b>Post-Condition</b>: Collection inalterata; un nuovo array creato in memoria.
     * <p>
     * - <b>Expected Results</b>: Viene restituito un array vuoto (lunghezza pari a 0) e non {@code null}.
     */
    @Test
    public void testToArrayEmptySet()
    {
        map.clear();
        Object[] array = valueCollection.toArray();

        assertNotNull("La fabbrica NON DEVE MAI sputare un banalissimo null, pure col vuoto", array);
        assertEquals("Lo scheletro generato DEVE avere capienza zero", 0, array.length);
    }

    /**
     * - <b>Summary</b>: Verifica l'esportazione degli elementi tramite {@link myAdapter.HCollection#toArray()} per una collection popolata.
     * <p>
     * - <b>Test Case Design</b>: Controllo che la dimensione dell'array corrisponda alla collection e che i contenuti siano equivalenti.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca {@code toArray()} sulla collection popolata.
     *   2. Si verifica che l'array non sia nullo e che la lunghezza sia pari alla dimensione della collection.
     *   3. Si itera sull'array, verificando che ogni suo elemento sia riscontrabile nella collection originale.
     * <p>
     * - <b>Pre-Condition</b>: Collection con i tre elementi di configurazione iniziale.
     * <p>
     * - <b>Post-Condition</b>: Collection inalterata; un array contenente i valori è stato creato e popolato.
     * <p>
     * - <b>Expected Results</b>: Array di lunghezza pari a 3, contenente gli stessi elementi della collection.
     */
    @Test
    public void testToArrayPopulatedSet()
    {
        Object[] array = valueCollection.toArray();

        assertNotNull("L'array sdoganato non è roba da null", array);
        assertEquals("Le misure DEVONO collimare perfettamente con la collection", valueCollection.size(), array.length);

        for (int i = 0; i < array.length; i++)
        {
            assertTrue("Ogni singolo valore travasato DEVE esistere in origine", valueCollection.contains(array[i]));
        }
    }

    /**
     * - <b>Summary</b>: Verifica il corretto riempimento di un array di destinazione tramite {@link myAdapter.HCollection#toArray(Object[] a)}.
     * <p>
     * - <b>Test Case Design</b>: Test su un array fornito come parametro avente capienza esattamente identica alla dimensione della collection.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si inizializza un array di tipo Object di dimensione pari a quella della collection.
     *   2. Si invoca {@code toArray} passando l'array.
     *   3. Si verifica che l'oggetto restituito coincida con l'istanza originale passata.
     *   4. Si verifica che ogni elemento dell'array sia contenuto nella collection originale.
     * <p>
     * - <b>Pre-Condition</b>: Collection popolata; array vuoto di dimensione corrispondente predisposto.
     * <p>
     * - <b>Post-Condition</b>: L'array in ingresso è stato riempito.
     * <p>
     * - <b>Expected Results</b>: Ritorna il medesimo array, contenente la totalità degli elementi previsti.
     */
    @Test
    public void testToArrayWithArrayEqualSize()
    {
        Object[] equalSizeArray = new Object[valueCollection.size()];
        Object[] result = valueCollection.toArray(equalSizeArray);

        assertSame("Se gli passo una botte grande il giusto, DEVE restituirmi la STESSA botte e non una nuova", equalSizeArray, result);
        
        for (int i = 0; i < result.length; i++)
        {
            assertTrue("Il contenuto spiaggiato nell'array DEVE rispecchiare i valori", valueCollection.contains(result[i]));
        }
    }

    /**
     * - <b>Summary</b>: Verifica l'apposizione del terminatore nullo per array sovradimensionati in {@link myAdapter.HCollection#toArray(Object[] a)}.
     * <p>
     * - <b>Test Case Design</b>: Controllo della terminazione dell'inserimento tramite l'apposizione di un marcatore {@code null} e verifica che le posizioni eccedenti non vengano alterate.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si inizializza un array con lunghezza superiore a quella della collection e lo si riempie di stringhe "Placeholder".
     *   2. Si invoca {@code toArray} passando questo array.
     *   3. Si verifica l'identità dell'array restituito rispetto all'originale.
     *   4. Si verifica che all'indice pari alla dimensione della collection sia stato inserito il valore {@code null}.
     *   5. Si verifica che all'indice successivo il valore "Placeholder" originario sia rimasto invariato.
     * <p>
     * - <b>Pre-Condition</b>: Collection popolata; array di destinazione sovradimensionato e precompilato.
     * <p>
     * - <b>Post-Condition</b>: Gli elementi della collection sono copiati; il terminatore è posizionato; le restanti celle rimangono inalterate.
     * <p>
     * - <b>Expected Results</b>: Array riempito fino a {@code size - 1}, seguito da un {@code null}, seguito dai dati preesistenti.
     */
    @Test
    public void testToArrayWithArrayLargerSize()
    {
        int collectionSize = valueCollection.size();
        Object[] largerArray = new Object[collectionSize + 2];
        for (int i = 0; i < largerArray.length; i++)
        {
            largerArray[i] = "Placeholder";
        }

        Object[] result = valueCollection.toArray(largerArray);

        assertSame("Il metodo DEVE onorare l'uso dell'array originale oversize fornito", largerArray, result);
        assertNull("All'indice corrispondente al capolinea size() DEVE palesarsi l'abisso (null)", result[collectionSize]);
        assertEquals("La preesistente coda del vettore NON DEVE MAI venire usurpata", "Placeholder", result[collectionSize + 1]);
    }

    /**
     * - <b>Summary</b>: Verifica la gestione degli errori per array passati come parametro con dimensione insufficiente in {@link myAdapter.HCollection#toArray(Object[] a)}.
     * <p>
     * - <b>Test Case Design</b>: Verifica della risposta strutturale a una capienza inferiore al necessario.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si instanzia un array con dimensione inferiore (size - 1) a quella della collection.
     *   2. Si invoca {@code toArray} passando l'array limitato.
     * <p>
     * - <b>Pre-Condition</b>: Array in input di dimensione ridotta.
     * <p>
     * - <b>Post-Condition</b>: Esecuzione interrotta senza versamento parziale di dati.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testToArrayWithArraySmallerSizeException()
    {
        Object[] smallerArray = new Object[valueCollection.size() - 1];
        valueCollection.toArray(smallerArray);
    }

    /**
     * - <b>Summary</b>: Verifica la gestione degli argomenti nulli per {@link myAdapter.HCollection#toArray(Object[] a)}.
     * <p>
     * - <b>Test Case Design</b>: Validazione dell'input nullo nel metodo di conversione con destinazione.
     * <p>
     * - <b>Test Description</b>: 
     *   1. Si invoca il metodo {@code toArray} passando un riferimento {@code null}.
     * <p>
     * - <b>Pre-Condition</b>: Collection stabile e popolata.
     * <p>
     * - <b>Post-Condition</b>: Esecuzione interrotta.
     * <p>
     * - <b>Expected Results</b>: Sollevamento dell'eccezione {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToArrayWithArrayNullArgumentException()
    {
        valueCollection.toArray(null);
    }
}