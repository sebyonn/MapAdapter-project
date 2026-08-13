package myTest;

import myAdapter.HMap;
import myAdapter.HSet;
import myAdapter.HIterator;
import myAdapter.MapAdapter;
import myAdapter.HUnsupportedOperationException;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * - <b>Test Suite Name</b>: MapKeySetTest
 * <p>
 * - <b>Descrizione Generale</b>: Test Suite dedicata alla verifica strutturale e comportamentale della 
 *   vista di tipo Set restituita dal metodo {@code keySet()} della classe {@link myAdapter.MapAdapter}. 
 *   La suite valuta l'aderenza al contratto dell'interfaccia {@link myAdapter.HSet}, ponendo 
 *   particolare enfasi sul meccanismo di <i>backing</i> (sincronizzazione bidirezionale in tempo reale 
 *   tra la vista e la mappa di origine), sulla corretta inibizione delle operazioni di scrittura 
 *   non concesse (add, addAll) e sul corretto iteramento delle chiavi tramite l'interfaccia 
 *   {@link myAdapter.HIterator}.
 * <p>
 * - <b>Test Suite Design</b>: Il design dei test si basa sull'applicazione di strategie 
 *   di Black-Box testing, partizionamento in classi di equivalenza e analisi dei valori limite (Edge Cases). 
 *   Ogni test è isolato tramite la reinizializzazione nel metodo {@code setUp()}, garantendo determinismo 
 *   anche su collezioni non ordinate. Sono coperti in modo esaustivo i flussi normali, 
 *   le condizioni logiche di confine e i flussi d'errore.
 */
public class MapKeySetTest
{
    /**
     * Costruttore pubblico di default.
     * <p>
     * Invocato implicitamente prima di ogni sessione di test, al fine di instanziare la classe.
     */
    public MapKeySetTest()
    {
        //Costruttore vuoto
    }

    /** {@link myAdapter.HMap} di supporto per istanziare il {@code KeySet} da testare. */
    private HMap map;

    /**
     * La vista alla {@code HMap} di tipo KeySet su cui avvengono i test.
     */
    private HSet keySet;

    /**
     * Metodo di setup invocato prima di ogni test singolo.
     * <p>
     * Popola una nuova istanza di {@link myAdapter.MapAdapter} con due associazioni <i>chiave</i>-<i>valore</i> 
     * distinte e ne estrae la vista tramite il metodo {@code map.keySet()}. Questo garantisce di testare 
     * un'istanza reale e strettamente collegata alla {@code HMap} di origine, assicurando che ogni 
     * test operi su uno stato iniziale pulito, deterministico e indipendente per valutare correttamente
     * <i>chiavi</i> e <i>valori</i>.
     */
    @Before
    public void setUp()
    {
        map = new MapAdapter();
        map.put("testKey1", "testValue1");
        map.put("testKey2", "testValue2");

        keySet = map.keySet();
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#add(Object o)} non sia supportato 
     *   dalla vista {@code keySet}.
     * <p>
     * - <b>Test Case Design</b>: Test focalizzato sulla gestione delle eccezioni per operazioni di 
     *   scrittura dirette non consentite sulle viste. L'inserimento diretto di una <i>chiave</i> in un Set derivato è proibito.
     * <p>
     * - <b>Test Description</b>: Si tenta di aggiungere direttamente una nuova <i>chiave</i> al {@code keySet} 
     *   invocando il metodo {@code add}.
     * <p>
     * - <b>Pre-Condition</b>: Il {@code keySet} è inizializzato e contiene le <i>chiavi</i> di base.
     * <p>
     * - <b>Post-Condition</b>: Lo stato del {@code keySet} e della mappa associata (<i>chiavi</i> e <i>valori</i>) non subisce variazioni.
     * <p>
     * - <b>Expected Results</b>: Il metodo lancia obbligatoriamente una {@code HUnsupportedOperationException}.
     */
    @Test(expected = HUnsupportedOperationException.class)
    public void testAdd()
    {
        keySet.add("newKey");
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#addAll(myAdapter.HCollection c)} non sia 
     *   supportato dalla vista {@code keySet}.
     * <p>
     * - <b>Test Case Design</b>: Test focalizzato sulla gestione delle eccezioni per operazioni massive 
     *   di scrittura non consentite sulle viste.
     * <p>
     * - <b>Test Description</b>: Si istanzia una collezione secondaria contenente una nuova <i>chiave</i> e un nuovo <i>valore</i>, e si tenta 
     *   di aggiungerla alla vista tramite {@code addAll}.
     * <p>
     * - <b>Pre-Condition</b>: Il {@code keySet} originale è popolato. La collezione argomento non è {@code null}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna nuova <i>chiave</i> viene inserita. La dimensione e il contenuto del set rimangono intatti.
     * <p>
     * - <b>Expected Results</b>: Il metodo lancia obbligatoriamente una {@code HUnsupportedOperationException}.
     */
    @Test(expected = HUnsupportedOperationException.class)
    public void testAddAll()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("newKey1", "newValue1");
        HSet utilitySet = utilityMap.keySet();

        keySet.addAll(utilitySet);
    }

    /**
     * - <b>Summary</b>: Verifica la corretta esecuzione del metodo {@link myAdapter.HSet#clear()} 
     *   e la conseguente propagazione dello svuotamento alla mappa madre.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale di modifica distruttiva dello stato interno con verifica rigida del backing.
     * <p>
     * - <b>Test Description</b>: Si invoca il metodo {@code clear()} sul {@code keySet}. Successivamente, si esamina la dimensione 
     *   e lo stato di vuoto sia della vista che della mappa originale per confermare che tutte le <i>chiavi</i> e i rispettivi 
     *   <i>valori</i> siano stati eliminati.
     * <p>
     * - <b>Pre-Condition</b>: Sia la mappa madre che la vista {@code keySet} contengono almeno una <i>chiave</i> e un <i>valore</i>.
     * <p>
     * - <b>Post-Condition</b>: La collezione vista e la mappa originale sono completamente prive di <i>chiavi</i> e di <i>valori</i> 
     *   (dimensione pari a 0).
     * <p>
     * - <b>Expected Results</b>: Le chiamate a {@code size()} su entrambe le strutture ritornano {@code 0}. 
     *   Le chiamate a {@code isEmpty()} ritornano {@code true}.
     */
    @Test
    public void testClear()
    {
        keySet.clear();

        assertEquals("Il keySet DEVE essere completamente vuoto a seguito di una chiamata a clear()", 0, keySet.size());
        assertTrue("Il metodo isEmpty() del keySet DEVE ritornare true dopo aver chiamato clear()", keySet.isEmpty());
        
        assertEquals("La rimozione di tutte le chiavi deve propagarsi anche sulla mappa di cui è vista", 0, map.size());
        assertTrue("Il metodo isEmpty() della mappa madre DEVE ritornare true dopo che la vista è stata svuotata", map.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica la corretta esecuzione del metodo {@link myAdapter.HSet#contains(Object o)}.
     * <p>
     * - <b>Test Case Design</b>: Si analizzano scenari logici differenti: una <i>chiave</i> effettivamente presente, 
     *  una <i>chiave</i> palesemente assente e un argomento di tipo non compatibile per simulare l'assenza assoluta.
     * <p>
     * - <b>Test Description</b>: Il metodo {@code contains} viene interrogato in tre casistiche distinte per verificare che 
     *   l'identificazione della <i>chiave</i> operi nel rispetto dell'uguaglianza logica.
     * <p>
     * - <b>Pre-Condition</b>: Il {@code keySet} contiene una <i>chiave</i> specifica ("testKey1").
     * <p>
     * - <b>Post-Condition</b>: Lo stato interno delle <i>chiavi</i> e della vista rimane rigorosamente immutato 
     *   in quanto operazione di sola lettura.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce {@code true} solo per la <i>chiave</i> confermata, 
     *   e {@code false} per la <i>chiave</i> inesistente o l'oggetto estraneo.
     */
    @Test
    public void testContains()
    {
        assertTrue("Il keySet DEVE contenere una chiave presente nella mappa", keySet.contains("testKey1"));
        assertFalse("Il keySet NON DEVE contenere una chiave non inserita", keySet.contains("missingKey"));
        assertFalse("Il metodo contains DEVE restituire false se l'oggetto passato è di tipo inatteso e non presente", keySet.contains(12345));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#contains(Object o)} gestisca 
     *   correttamente il passaggio di argomenti {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Test sui limiti (i.e. argomento {@code null}) e controllo difensivo dei parametri 
     *   per operazione di ricerca.
     * <p>
     * - <b>Test Description</b>: Si invoca il metodo {@code contains} passando esplicitamente il valore {@code null}.
     * <p>
     * - <b>Pre-Condition</b>: Il set è valido e istanziato secondo {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Il set delle <i>chiavi</i> rimane invariato.
     * <p>
     * - <b>Expected Results</b>: Il metodo lancia obbligatoriamente una {@code NullPointerException}
     *   poiché {@code null} non è supportato.
     */
    @Test(expected = NullPointerException.class)
    public void testContainsNullArgumentException()
    {
        keySet.contains(null);
    }

    /**
     * - <b>Summary</b>: Verifica la corretta esecuzione del metodo {@link myAdapter.HSet#containsAll(myAdapter.HCollection c)}.
     * <p>
     * - <b>Test Case Design</b>: Si valida l'operazione su partizioni molteplici: identità, uguaglianza, sottoinsieme mancante 
     *   (presenza di una <i>chiave</i> estranea) e ispezione con un insieme vuoto.
     * <p>
     * - <b>Test Description</b>: Viene testata la capacità del {@code keySet} di riconoscere se stesso, un'altra vista contenente
     *   le medesime <i>chiavi</i>, un set adulterato con una <i>chiave</i> extra, e un set privato di elementi.
     * <p>
     * - <b>Pre-Condition</b>: Il {@code keySet} e le collezioni di confronto sono correttamente inizializzati e privi di valori 
     *   {@code null}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna <i>chiave</i> o <i>valore</i> viene modificato nel sistema.
     * <p>
     * - <b>Expected Results</b>: {@code true} per la verifica con se stesso, con un set identico o con uno vuoto.
     *   {@code false} se la collezione fornita presenta anche solo una <i>chiave</i> mancante nell'originale.
     */
    @Test
    public void testContainsAll()
    {
        assertTrue("Un keySet DEVE sempre contenere tutti gli elementi di se stesso", keySet.containsAll(keySet));

        HMap utilityMap = new MapAdapter();
        utilityMap.put("testKey1", "testValue1");
        utilityMap.put("testKey2", "testValue2");
        HSet utilitySet = utilityMap.keySet();
        
        assertTrue("Il keySet DEVE contenere tutti gli elementi di un Set avente le stesse chiavi", keySet.containsAll(utilitySet));

        utilityMap.put("diffKey", "diffValue");
        assertFalse("Il keySet NON DEVE contenere la collezione se include chiavi estranee", keySet.containsAll(utilitySet));

        utilityMap.clear();
        assertTrue("Un keySet DEVE sempre contenere un insieme vuoto", keySet.containsAll(utilitySet));
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#containsAll(myAdapter.HCollection c)} respinga un parametro 
     *   rappresentante una collezione {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Test sui limiti strutturali, verifica la robustezza del metodo per input invalidi (i.e. argomento {@code null}).
     * <p>
     * - <b>Test Description</b>: Invocazione della ricerca trasmettendo il riferimento {@code null} anziché una collezione valida.
     * <p>
     * - <b>Pre-Condition</b>: keySet è istanziato secondo i parametri di {@code setUp()}
     * <p>
     * - <b>Post-Condition</b>: L'operazione fallisce senza modificare in alcun modo il keySet.
     * <p>
     * - <b>Expected Results</b>: Viene lanciata una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testContainsAllNullArgumentException()
    {
        keySet.containsAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#containsAll(myAdapter.HCollection c)} reagisca propriamente se
     *   la collezione in input include elementi {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Verifica della gestione di una collezione valida che però contiene al suo interno un elemento
     *  {@code null}, da considerarsi invalido.
     * <p>
     * - <b>Test Description</b>: Tramite una classe Mock, si forza l'immissione di una <i>chiave</i> settata a {@code null}
     *   per poi interrogarne la presenza tramite {@code containsAll}.
     * <p>
     * - <b>Pre-Condition</b>: Esiste una mappa Mock in grado di generare una vista popolata con almeno un elemento {@code null}.
     *   Il keySet è istanziato correttamente secondo i parametri di {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Il test non causa corruzione dei dati nel target originale, che rimane invariato.
     * <p>
     * - <b>Expected Results</b>: Il metodo target lancia una {@code NullPointerException} a causa 
     *   della <i>chiave</i> invalida analizzata.
     */
    @Test(expected = NullPointerException.class)
    public void testContainsAllNullElementsInCollectionException()
    {
        HMap nullMap = new NullMapMock(NullMapMock.NULL_KEY); 
        keySet.containsAll(nullMap.keySet());
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#equals(Object o)} restituisca {@code true} per set
     *   che contengono esattamente le medesime <i>chiavi</i>.
     * <p>
     * - <b>Test Case Design</b>: Verifica del contratto di equivalenza logica (riflessività e simmetria) su una struttura Set.
     * <p>
     * - <b>Test Description</b>: Si confronta il {@code keySet} con se stesso e con un Set derivato da un'altra mappa contenente
     *   le esatte medesime <i>chiavi</i> (a prescindere dai <i>valori</i>). Si vuole verificare che il metodo ritorni
     *   {@code true} correttamente anche se le viste si riferiscono a mappe diverse, purché contengano le stesse <i>chiavi</i>
     *   al loro interno.
     * <p>
     * - <b>Pre-Condition</b>: Il {@code keySet} target e il Set secondario possiedono una dimensione identica e lo stesso identico
     *   pool di <i>chiavi</i>, coincidente con quello istanziato dal metodo {@code setUp}
     * <p>
     * - <b>Post-Condition</b>: Il processo di verifica non muta le entità in esame.
     * <p>
     * - <b>Expected Results</b>: Tutte le asserzioni di equivalenza restituiscono {@code true}.
     */
    @Test
    public void testEqualsEquality()
    {
        assertTrue("Un keySet DEVE essere uguale a se stesso", keySet.equals(keySet));

        HMap identicalMap = new MapAdapter();
        identicalMap.put("testKey1", "testValue1");
        identicalMap.put("testKey2", "testValue2");
        HSet identicalSet = identicalMap.keySet();

        assertTrue("Il keySet DEVE essere uguale a un set contenente le sue identiche chiavi", keySet.equals(identicalSet));
        assertTrue("La simmetria di equals DEVE essere rispettata", identicalSet.equals(keySet));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#equals(Object o)} restituisca {@code false}
     *   qualora l'insieme di <i>chiavi</i> differisca in termini di dimensione o contenuto.
     * <p>
     * - <b>Test Case Design</b>: Validazione delle regole di non-equivalenza analizzando differenze in dimensione degli entrySet
     *   e nei riferimenti esatti delle <i>chiavi</i>.
     * <p>
     * - <b>Test Description</b>: Si confronta il {@code keySet} con un set con dimensione inferiore e successivamente
     *   con un set di pari dimensione ma contenente almeno una <i>chiave</i> diversa, controllando tramite asserzione che
     *   {@code equals()} consideri entrambi i casi quali {@code false}.
     * <p>
     * - <b>Pre-Condition</b>: Il {@code keySet} principale è istanziato secondo {@code setUp()}. Una seconda mappa da cui estrarre
     *   un differentKeySet è istanziata, avente differenze rispetto all'originale.
     * <p>
     * - <b>Post-Condition</b>: {@code keySet} non altera il suo contenuto. {@code differentKeySet} contiene un elemento in comune
     *   ("testKey1"), e un elemento NON in comune ("wrongKey").
     * <p>
     * - <b>Expected Results</b>: Entrambi i confronti restituiscono {@code false}.
     */
    @Test
    public void testEqualsDisequality()
    {
        HMap differentMap = new MapAdapter();
        
        differentMap.put("testKey1", "testValue1");
        assertFalse("Il keySet NON DEVE risultare uguale a un set di dimensione diversa", keySet.equals(differentMap.keySet()));

        differentMap.put("wrongKey", "testValue2");
        assertFalse("Il keySet NON DEVE risultare uguale a un set con chiavi diverse pur con stessa size", keySet.equals(differentMap.keySet()));
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento difensivo di {@link myAdapter.HSet#equals(Object o)} contro argomenti
     *   limite come {@code null} o tipi estranei.
     * <p>
     * - <b>Test Case Design</b>: Verifica di robustezza: l'operazione non deve mai bloccarsi o lanciare eccezioni inattese
     *   se stimolata con entità eterogenee.
     * <p>
     * - <b>Test Description</b>: Il target subisce un test di uguaglianza contro {@code null}, contro una stringa qualunque e contro
     *   un'entità EntrySet estrapolata dalla stessa mappa (che raggruppa accoppiate di <i>chiavi</i> e <i>valori</i>, non compatibile con un puro
     *   set di <i>chiavi</i>). Il test vuole assicurarsi che in nessuno dei seguenti casi venga lanciata un'eccezione, bensì verifica
     *   che un semplice {@code false} sia restituito dall'invocazione a {@code equals}.
     * <p>
     * - <b>Pre-Condition</b>: {@code keySet} istanziato e popolato secondo {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna modifica di stato o interruzione del flusso. {@code keySet} rimane invariato
     * <p>
     * - <b>Expected Results</b>: Ritorna sempre {@code false} senza produrre alcun errore in runtime.
     */
    @Test
    public void testEqualsEdgeCases()
    {
        assertFalse("equals DEVE restituire false se l'argomento è null", keySet.equals(null));
        assertFalse("equals DEVE restituire false se confrontato con tipo incompatibile", keySet.equals("notKeySet"));
        assertFalse("Il keySet NON DEVE essere considerato uguale all'entrySet della stessa mappa", keySet.equals(map.entrySet()));
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#hashCode()} generi un valore coerente, deterministico e invariante
     *   in assenza di alterazioni strutturali.
     * <p>
     * - <b>Test Case Design</b>: Valutazione matematica dell'hashcode in base al contratto generale del Set: Set vuoto, 
     *   Set equivalenti (medesime <i>chiavi</i>), e disuguaglianza per Set diversi.
     * <p>
     * - <b>Test Description</b>: Calcola e paragona l'hash per un set appena nato, aspettandosi 0 come valore di ritorno.
     *   Quindi, per due set che racchiudono le stesse <i>chiavi</i>, controlla che l'{@code hashCode} sia lo stesso. 
     *   Al contrario, dopo aver mutato un set tramite inserimento direttamente sulla mappa d'appoggio (verificandone, quindi,
     *   anche il corretto funzionamento del backing), si accerta che l'{@code hashCode} di due diversi KeySet sia
     *   disuguale. Dunque, salvando l'{@code hashCode} dell'entrySet su opportuna variabile intera, controlla che l'invarianza
     *   temporale su oggetti non subenti modifiche venga rispettata (il calcolo DEVE essere deterministico e restituire sempre
     *   lo stesso valore).
     * <p>
     * - <b>Pre-Condition</b>: Ill {@code keySet} viene istanziato secondo {@code setUp}. Una seconda mappa vuota viene fornita, 
     *   da poter manipolare in seguito per eseguire i vari test.
     * <p>
     * - <b>Post-Condition</b>: Dopo le varie ispezioni, {@code keySet} rimane invariato. La mappa d'appoggio, invece, contiene 
     *   due entry, <i>"testKey1" - "testValue1"</i> e <i>"differentKey" - "differentValue"</i>.
     * <p>
     * - <b>Expected Results</b>: L'hash di un set vuoto è 0. Due set contenenti gli stessi elementi producono un hash coincidente. 
     *   Se un set è differente, l'hash deve essere diverso. L'hash non si svaluta nel tempo, garantendo il determinismo matematico
     *   del suo calcolo.
     */
    @Test
    public void testHashCode()
    {
        HMap utilityMap = new MapAdapter();
        HSet utilitySet = utilityMap.keySet();
        assertEquals("L'hashCode di un keySet vuoto DEVE essere 0", 0, utilitySet.hashCode());

        utilityMap.put("testKey1", "testValue1");
        utilityMap.put("testKey2", "testValue2");
        
        assertEquals("L'hashCode calcolato su due keySet identici deve essere lo stesso", keySet.hashCode(), utilitySet.hashCode());

        utilityMap.remove("testKey2");
        utilityMap.put("differentKey", "testValue2");
        assertNotEquals("L'hashCode di due keySet che differiscono DEVE essere diverso", keySet.hashCode(), utilitySet.hashCode());

        int hashCode = keySet.hashCode();
        assertEquals("Se il keySet non riceve modifiche, l'hashCode calcolato DEVE restare lo stesso", hashCode, keySet.hashCode());
    }

    /**
     * - <b>Summary</b>: Verifica il riscontro diagnostico del metodo {@link myAdapter.HSet#isEmpty()}.
     * <p>
     * - <b>Test Case Design</b>: Test logico sui rami di stato del contenitore: popolato, interamente svuotato e nuovamente popolato.
     * <p>
     * - <b>Test Description</b>: Interroga {@code isEmpty} sul set originale (popolato), aspettandosi {@code true} come ritorno.
     *   Dunque, invoca {@code clear()} sulla mappa madre per esaminare l'impatto sul backing, controllando che {@code isEmpty()} ritorni
     *   {@code false}, accertando il mutuo svuotamento di mappa e keySet. Infine, immette una nuova associazione di <i>chiavi</i>
     *   e <i>valori</i> per l'ultimo riscontro, che deve essere {@code true}.
     * <p>
     * - <b>Pre-Condition</b>: Il set comincia popolato secondo le specifice di {@code setUp}.
     * <p>
     * - <b>Post-Condition</b>: La mappa madre ospita un singolo elemento, non presente inizialmente (i.e. "someKey" - "someValue").
     * <p>
     * - <b>Expected Results</b>: Risponde {@code false} su un set non vuoto, {@code true} per uno popolato.
     */    
    @Test
    public void testIsEmpty()
    {
        assertFalse("Un keySet popolato DEVE ritornare false", keySet.isEmpty());

        map.clear();
        assertTrue("Il keySet associato a una mappa svuotata DEVE ritornare true", keySet.isEmpty());

        map.put("someKey", "someValue");
        assertFalse("Se la mappa aggiunge un elemento, isEmpty DEVE ritornare false", keySet.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica il corretto preavviso dell'iteratore tramite {@link myAdapter.HIterator#hasNext()} al mutare
     *   del ciclo vitale della collezione.
     * <p>
     * - <b>Test Case Design</b>: Ispezione del cursore dell'iteratore per accertare che i limiti logici delle
     *   <i>chiavi</i> siano riconosciuti in scenari molteplici.
     * <p>
     * - <b>Test Description</b>: Si istanzia un iteratore sul set integro, un altro dopo lo svuotamento della mappa, un altro
     *   a seguito di una immissione fresca e l'ultimo dopo che l'unica <i>chiave</i> presente è stata superata tramite cursore.
     *   {@code true} o {@code false} devono correttamente essere ritornati, a seconda che l'iteratore veda o meno un elemento
     *   successivo diverso presente nella mappa d'origine.
     * <p>
     * - <b>Pre-Condition</b>: Un iteratore viene istanziato sull'entrySet popolato secondo {@code setUp}
     * <p>
     * - <b>Post-Condition</b>: Il cursore iterativo avanza esaurendo gli elementi esaminabili. Si trova alla fine del set.
     * <p>
     * - <b>Expected Results</b>: Il preavviso restituisce fedelmente lo stato potenziale di attraversamento:
     *   {@code true} se ci sono <i>chiavi</i> davanti al cursore, {@code false} in caso contrario.
     */
    @Test
    public void testIteratorHasNext()
    {
        HIterator it = keySet.iterator();
        assertTrue("Se il keySet è popolato, hasNext() deve ritornare true", it.hasNext());

        map.clear();
        it = keySet.iterator();
        assertFalse("Se la mappa è svuotata, hasNext() DEVE ritornare false", it.hasNext());

        map.put("someKey", "someValue");
        it = keySet.iterator();
        assertTrue("Con un nuovo inserimento, hasNext() DEVE ritornare true", it.hasNext());

        it.next();
        assertFalse("Se l'iteratore punta alla fine, hasNext() deve ritornare false", it.hasNext());
    }

    /**
     * - <b>Summary</b>: Verifica l'estrazione effettiva dell'elemento puntato tramite {@link myAdapter.HIterator#next()}.
     * <p>
     * - <b>Test Case Design</b>: Asserzione dell'uguaglianza materiale dell'elemento estratto quando si è in presenza di un unico bersaglio noto.
     *   La mappa viene mantenuta a un solo elemento per ovviare alla non determinabilità dell'ordine di ritorno di un iteratore
     *   su di essa.
     * <p>
     * - <b>Test Description</b>: Si modifica la mappa lasciando in vita solo una specifica <i>chiave</i>. L'iteratore invocato 
     *   dovrebbe necessariamente raccogliere quest'ultima, e se ne accerta dunque l'uguaglianza. 
     * <p>
     * - <b>Pre-Condition</b>: Il set contiene una singola <i>chiave</i> identificabile.
     * <p>
     * - <b>Post-Condition</b>: Cursore dell'iteratore avanzato. Collezione intatta.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce esattamente l'istanza della <i>chiave</i> sopravvissuta.
     */
    @Test
    public void testIteratorNext()
    {
        map.remove("testKey2");
        HIterator it = keySet.iterator();
        assertEquals("next() deve ritornare la chiave rimanente", "testKey1", it.next());
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HIterator#next()} non degeneri in errori inattesi se sollecitato 
     *   oltre il termine degli elementi.
     * <p>
     * - <b>Test Case Design</b>: Test delle tolleranze di fine-ciclo.
     * <p>
     * - <b>Test Description</b>: Si azzera volontariamente la mappa (e di riflesso le <i>chiavi</i> del Set), per poi generare
     *   l'iteratore e forzare un passo su un dominio vuoto. 
     * <p>
     * - <b>Pre-Condition</b>: La collezione di base è stata privata di tutte le sue <i>chiavi</i> e relativi <i>valori</i>.
     * <p>
     * - <b>Post-Condition</b>: Il sistema è invariato ma interrotto dall'eccezione. Dunque mappa e KeySet sono vuoti.
     * <p>
     * - <b>Expected Results</b>: Fallimento protetto con sollevamento immediato di una {@code NoSuchElementException}.
     */
    @Test(expected = java.util.NoSuchElementException.class)
    public void testIteratorNextNoNextElementException()
    {
        map.clear();
        HIterator it = keySet.iterator();
        it.next();
    }

    /**
     * - <b>Summary</b>: Verifica la capacità di {@link myAdapter.HIterator#remove()} di eliminare progressivamente gli oggetti 
     *   esaminati nel rispetto del backing.
     * <p>
     * - <b>Test Case Design</b>: Controllo funzionale di estrazione simultaneo in una iterazione attiva, confermando
     *   l'eliminazione sia nella vista che nel genitore.
     * <p>
     * - <b>Test Description</b>: Le attuali dimensioni di mappa e keySet vengono regolarmente salvate in delle variabili intere
     *   di appoggio. L'iteratore inquadra una <i>chiave</i>, la raccoglie tramite next(), e quindi procede ad eliminarla.
     *   Si convalida successivamente la dimensione ridotta sia della mappa madre che del keySet.
     *   Si verifica anche l'assenza verificabile nella vista e nella mappa di tale <i>chiave</i> (e per la mappa si perderà 
     *   quindi anche il suo <i>valore</i>).
     * <p>
     * - <b>Pre-Condition</b>: {@code keySet} istanziato tramite {@code setUp}, iteratore su di esso fornito.
     * <p>
     * - <b>Post-Condition</b>: Sia il keySet che la mappa perdono una <i>chiave</i> (non determinabile).
     *   La mappa e il keySet si restringono di una unità.
     * <p>
     * - <b>Expected Results</b>: {@code remove()} finalizza la cancellazione senza eccezioni, 
     *   l'assenza viene comprovata dalle {@code size} diminuite di uno e dalle verifiche negative di {@code contains}.
     */
    @Test
    public void testIteratorRemove()
    {
        int oldKeySize = keySet.size();
        int oldMapSize = map.size();

        HIterator it = keySet.iterator();
        Object key = it.next();

        it.remove();
        assertFalse("La chiave rimossa NON deve più essere presente nel keySet", keySet.contains(key));
        assertEquals("La dimensione del keySet DEVE diminuire di 1", oldKeySize - 1, keySet.size());
        assertFalse("La rimozione della chiave deve avvenire anche nella mappa associata", map.containsKey(key));
        assertEquals("Anche la dimensione della mappa deve diminuire di uno", oldMapSize - 1, map.size());
    }

    /**
     * - <b>Summary</b>: Verifica il blocco di sicurezza di {@link myAdapter.HIterator#remove()} in caso di invocazione precoce.
     * <p>
     * - <b>Test Case Design</b>: Valutazione della macchina a stati interna dell'iteratore.
     * <p>
     * - <b>Test Description</b>: Si apre un iteratore ma si omette il richiamo obbligatorio a {@code next()}
     *   tentando un'eliminazione prematura a vuoto.
     * <p>
     * - <b>Pre-Condition</b>: Iteratore istanziato su {@code keySet} popolato da {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: L'insieme delle <i>chiavi</i> rimane invariato.
     * <p>
     * - <b>Expected Results</b>: Lancio istantaneo di una {@code IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveNoNextCallException()
    {
        HIterator it = keySet.iterator();
        it.remove();
    }

    /**
     * - <b>Summary</b>: Verifica la limitazione a chiamata singola di {@link myAdapter.HIterator#remove()} per un dato
     *   step iterativo.
     * <p>
     * - <b>Test Case Design</b>: Controllo della violazione delle regole di successione nella macchina a stati dell'iteratore.
     * <p>
     * - <b>Test Description</b>: In seguito all'acquisizione di una <i>chiave</i>, il cursore prova a cancellarla abusivamente
     *   per due volte di seguito senza riposizionarsi. Una prima chiamata a {@code HIterator.remove()} va effettivamente a buon termine,
     *   mentre la seconda successiva lancia eccezione.
     * <p>
     * - <b>Pre-Condition</b>: Iteratore istanziato su {@code keySet} popolato da {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: La prima rimozione elimina un elemento (non determinabile): mappa e keySet diminuiscono di una unità.
     * <p>
     * - <b>Expected Results</b>: Il primo step rimuove correttamente, ma il secondo scontra una {@code IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testIteratorMultipleRemovesException()
    {
        HIterator it = keySet.iterator();
        it.next();
        it.remove();
        it.remove();
    }

    /**
     * - <b>Summary</b>: Verifica la competenza del metodo {@link myAdapter.HSet#remove(Object o)} di asportare selettivamente un nodo
     *   e allertare le interfacce connesse.
     * <p>
     * - <b>Test Case Design</b>: Partizionamento standard della rimozione: elemento non contemplato, elemento autentico e tentativo reiterato 
     *   su elemento già scartato.
     * <p>
     * - <b>Test Description</b>: Tentativo a vuoto su un riferimento non presente, con ritorno {@code false}. Rimozione effettiva
     *   sulla <i>chiave</i> "testKey1", con verifica successiva di backing positivo. Tentativo di rimozione doppia di questa stessa chiave, con
     *   riscontro {@code false}, non essendo più presente nel keySet.
     * <p>
     * - <b>Pre-Condition</b>: La <i>chiave</i> "testKey1" appartiene alla mappa ed è visibile nel set.
     * <p>
     * - <b>Post-Condition</b>: Il keySet non possiede più la suddetta <i>chiave</i>. La mappa non possiede più nemmeno il <i>valore</i> ad essa associato.
     * <p>
     * - <b>Expected Results</b>: Resa logica {@code false} per elementi non presenti; resa logica {@code true} con rimozione confermata
     *   su vista e mappa madre in caso di successo.
     */
    @Test
    public void testRemove()
    {
        assertFalse("Rimuovere un oggetto estraneo DEVE ritornare false", keySet.remove("randomObject"));

        assertTrue("La rimozione di una chiave presente deve andare a buon fine", keySet.remove("testKey1"));
        assertFalse("La chiave rimossa non deve più essere nel keySet", keySet.contains("testKey1"));
        assertFalse("La chiave rimossa DEVE venire tolta anche dalla mappa", map.containsKey("testKey1"));

        assertFalse("La rimozione di un elemento non presente DEVE ritornare false", keySet.remove("testKey1"));
    }

    /**
     * - <b>Summary</b>: Verifica la tolleranza al {@code null} del metodo {@link myAdapter.HSet#remove(Object o)}.
     * <p>
     * - <b>Test Case Design</b>: Ispezione della gestione dei limiti in input (i.e. argomento {@code null}) per procedure manipolative di base.
     * <p>
     * - <b>Test Description</b>: Si fornisce volontariamente il puntatore {@code null} per tentare una rimozione invalida.
     * <p>
     * - <b>Pre-Condition</b>: {@code keySet} istanziato da {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Sistema bloccato in sicurezza. Nessuna modifica al {@code keySet}
     * <p>
     * - <b>Expected Results</b>: Lancio di una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRemoveNullArgumentException()
    {
        keySet.remove(null);
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento inerte di {@link myAdapter.HSet#removeAll(myAdapter.HCollection c)} in presenza
     *   di un set da eliminare completamente vuoto.
     * <p>
     * - <b>Test Case Design</b>: Testa il corretto riscontro nullo sulla tentata rimozione di un Set completamente vuoto 
     *   dall'interno dell'entrySet di test
     * <p>
     * - <b>Test Description</b>: Passaggio di una collezione priva di <i>chiavi</i> per innescare una potenziale modifica 
     *   sull'entrySet. Si salva su opportuna variabile intera il valore della dimensione precedente alla tentata rimozione.
     *   Dunque, si accerta l'assenza di qualunque tipo di modifica, sia al keySet che alla mappa di cui è vista.
     * <p>
     * - <b>Pre-Condition</b>: Strutture regolarmente istanziate e distinte grazie a {@code setUp}. Viene fornito anche un Set d'appoggio
     *   completamente vuoto.
     * <p>
     * - <b>Post-Condition</b>: Dimensioni invariate, sia della vista delle <i>chiavi</i> sia della mappa di appartenenza.
     * <p>
     * - <b>Expected Results</b>: Il metodo riporta {@code false} senza produrre variazioni.
     */
    @Test
    public void testRemoveAllEmptySet()
    {
        HMap emptyMap = new MapAdapter();
        HSet emptySet = emptyMap.keySet();

        int oldSize = keySet.size();

        assertFalse("La rimozione di una collection vuota DEVE ritornare false", keySet.removeAll(emptySet));
        assertEquals("Rimuovere una collection vuota NON deve modificare il keySet", oldSize, keySet.size());
        assertEquals("La mappa d'appoggio NON deve modificarsi", oldSize, map.size());
    }

    /**
     * - <b>Summary</b>: Verifica la corretta rimozione avvenuta tramite metodo {@link myAdapter.HSet#removeAll(myAdapter.HCollection c)} passando una collezione non vuota,
     *   contenente elementi in comune con il {@code keySet}.
     * <p>
     * - <b>Test Case Design</b>: Cancellazione raggruppata calcolata solo sull'intersezione degli insiemi, verificandone rigorosamente 
     *   la specularità tra {@code keySet} e rispettiva mappa di cui è vista.
     * <p>
     * - <b>Test Description</b>: Una collezione artificiale contenente una <i>chiave</i> in comune e una estranea viene usata come collezione volta a
     *   essere rimossa dall'{@code entrySet}. Si assicura che solo la <i>chiave</i> intersecata sia rimossa, calando di conseguenza la dimensione di mappa
     *   e keySet di una sola unità. Infine, tramite {@code contains(...)} su entrambe le strutture, si verifica che tale <i>chiave</i> rimossa NON sia 
     *   più presente in entrambe.
     * <p>
     * - <b>Pre-Condition</b>: il {@code keySet} viene istanziato regolarmente da {@code setUp()}. Esiste un altro keySet d'appoggio avente un solo
     *   elemento in comune con quello attuale di test.
     * <p>
     * - <b>Post-Condition</b>: Il set target e la mappa madre hanno perso soltanto la <i>chiave</i> condivisa e il suo relativo <i>valore</i>.
     * <p>
     * - <b>Expected Results</b>: Si riceve {@code true} come conferma dell'alterazione. La dimensione di mappa e {@code keySet} diminuiscono di una unità.
     *   La <i>chiave</i> rimossa e la sua associazione non sono più presenti nella mappa e nel {@code keySet}.
     */
    @Test
    public void testRemoveAllNonEmptyKeySet()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("testKey1", "testValue1");
        utilityMap.put("diffKey", "diffValue");

        int oldSize = keySet.size();
        HSet utilitySet = utilityMap.keySet();

        assertTrue("La rimozione di un set con chiavi in comune deve ritornare true", keySet.removeAll(utilitySet));
        assertEquals("La dimensione del keySet DEVE diminuire opportunamente", oldSize - 1, keySet.size());
        assertEquals("La rimozione DEVE propagarsi alla mappa d'origine", oldSize - 1, map.size());

        assertFalse("La chiave condivisa NON deve più esistere", keySet.contains("testKey1"));
        assertFalse("La mappa madre NON deve contenere la chiave espulsa", map.containsKey("testKey1"));
    }

    /**
     * - <b>Summary</b>: Verifica il blindaggio di sicurezza per {@link myAdapter.HSet#removeAll(myAdapter.HCollection c)} contro argomenti {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Viene testato il corretto lancio d'eccezione in presenza di argomenti invalidi (i.e. {@code null}).
     * <p>
     * - <b>Test Description</b>: Un argomento {@code null} viene immediatamente passato al metodo, permettendo il repentino lancio dell'opportuna
     *   eccezione.
     * <p>
     * - <b>Pre-Condition</b>: Il sistema istanzia correttamente il {@code keySet} tramite {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Modifica bloccata in favore del lancio tempestivo dell'errore.
     * <p>
     * - <b>Expected Results</b>: Un lancio a {@code NullPointerException} interrompe l'esecuzione.
     */
    @Test(expected = NullPointerException.class)
    public void testRemoveAllNullArgumentException()
    {
        keySet.removeAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica l'interazione logica dettata da {@link myAdapter.HSet#retainAll(myAdapter.HCollection c)} con Collezione
     *   passata come argomento vuota.
     * <p>
     * - <b>Test Case Design</b>: Testa il corretto svuotamento totale del {@code keySet} a seguito dell'intersezione logica con una collezione vuota.
     *   {@code retainAll()}, infatti, mantiene solo gli elementi in comune tra i due Set, e, non essendoci, tale operazione deve logicamente
     *   eliminare qualunque elemento nel {@code keySet} (e, come conseguenza a un backing funzionante, alla mappa cui fa da vista).
     * <p>
     * - <b>Test Description</b>: Viene creata inizialmente una mappa completamente vuota, da cui si estrae il relativo keySet "emptySet".
     *   Viene dunque richiesto al {@code keySet}, tramite {@code retainAll(emptySet)}, di mantenere solo gli elementi presenti in emptySet.
     *   Non essendocene alcuno, dunque, come conseguenza logica testa lo svuotamento totale non solo del {@code keySet}, ma anche della sua mappa
     *   madre. Avvenendo, tra le altre cose, una modifica interna al {@code keySet}, un'asserzione controlla che venga correttamente ritornato
     *   {@code true} dal metodo.
     * <p>
     * - <b>Pre-Condition</b>: Il {@code keySet} viene istanziato dal {@code setUp()}. Un emptySet vuoto d'appoggio viene estratto da una mappa priva
     *   di associazioni.
     * <p>
     * - <b>Post-Condition</b>: Le <i>chiavi</i> vengono del tutto eliminate dal {@code keySet}, assieme ai loro <i>valori</i> associati nella mappa madre.
     * <p>
     * - <b>Expected Results</b>: {@code true} viene restituito come indicatore di modifica effettuata, e sia vista che mappa risultano svuotate.
     */
    @Test
    public void testRetainAllEmptyCollection()
    {
        HMap emptyMap = new myAdapter.MapAdapter();
        HSet emptySet = emptyMap.keySet();
        
        assertTrue("Il metodo DEVE ritornare true poichè la collezione è modificata", keySet.retainAll(emptySet));
        assertTrue("Il keySet DEVE essere vuoto", keySet.isEmpty());
        assertTrue("La mappa madre DEVE essere vuota tramite backing", map.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#retainAll(myAdapter.HCollection c)} non modifichi in alcun modo il {@code keySet} qualora
     *   venga passato un argomento contenente tutti gli elementi in comune a esso.
     * <p>
     * - <b>Test Case Design</b>: Viene testato che il passaggio di una collezione avente gli stessi elementi del {@code keySet} non modifichi quest'ultimo.
     *   Dunque, controlla anche che la dimensione di {@code keySet} e mappa madre rimanga invariata.
     * <p>
     * - <b>Test Description</b>: Un set d'appoggio viene estratto da una mappa contenente, rispetto al {@code keySet}, le stesse <i>chiavi</i>, 
     *   ma non neccessariamente gli stessi <i>valori</i> associati. Dunque, la chiamata a {@code retainAll()} verifica che il ritorno sia effettivamente
     *   {@code false}, non dovendo esserci modifiche interne. Lo stesso controllo avviene confrontando la dimensione di {@code keySet} e mappa madre
     *   con una variabile intera contenente le loro dimensioni antecedenti all'invocazione dell'operazione soggetta a questo test.
     * <p>
     * - <b>Pre-Condition</b>: Vengono forniti due set di <i>chiavi</i> contenenti esattamente gli stessi elementi dettati dal {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: L'insieme originale resta invariato in dimensione e allocazione.
     * <p>
     * - <b>Expected Results</b>: Il metodo deve ritornare {@code false}, causa assenza di modifiche al {@code keySet}.
     */
    @Test
    public void testRetainAllNoChange()
    {
        HMap identicalMap = new MapAdapter();
        identicalMap.put("testKey1", "testValue1"); 
        identicalMap.put("testKey2", "diffValue");
        
        int oldSize = keySet.size();

        assertFalse("Il metodo deve ritornare false poichè non ci sono state rimozioni", keySet.retainAll(identicalMap.keySet()));
        assertEquals("La size del keySet non deve cambiare", oldSize, keySet.size());
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#retainAll(myAdapter.HCollection c)} mantenga nel {@code keySet} solo gli elementi della
     *   sua intersezione con la Collezione passata in argomento.
     * <p>
     * - <b>Test Case Design</b>: Test volto alla verifica sistemica del corretto funzionamento di una chiamata generica a {@code retainAll}. Si vuole dimostrare
     *   che le uniche <i>chiavi</i> a essere mantenute nel Set sono quelle in comune al Set passato come argomento. 
     *   Tutti gli elementi non in comune devono essere espulsi dalla struttura dati, e, come conseguenza, anche dalla mappa di cui è una vista.
     *   Modifiche al Set <i>devono</i> essere appurate da un booleano {@code true} di ritorno del metodo
     * <p>
     * - <b>Test Description</b>: Vengono confrontati un set originario e un filtro estratto da una mappa che ha al suo interno una sola <i>chiave</i> in comune e una ignota.
     *   Il <i>valore</i> associato alla <i>chiave</i> in comune differisce, per confermare l'indipendenza da esso per quanto inerme il funzionamento di un EntrySet. 
     *   La direttiva di ritenere le <i>chiavi</i> note esige la rimozione di tutti quegli elementi che, invece, non sono in comune tra i due Set.
     *   Dunque, tali controlli avvengono tramite controllo delle nuove dimensioni di {@code keySet} e della mappa madre, in aggiunta alla chiamata
     *   duplice di map.{@code containsKey(...)}: questa ulteriore verifica conferma che l'associazione con <i>chiave</i> in comune sia rimasta nella mappa,
     *   e che quella con <i>chiave</i> differita sia stata rimossa.
     * <p>
     * - <b>Pre-Condition</b>: Il {@code keySet} è istanziato regolarmente dal {@code setUp()}. Un set di appoggio viene estratto da una mappa che contiene due <i>chiavi</i>,
     *   di cui una sola in comune.
     * <p>
     * - <b>Post-Condition</b>: Si salva solo la <i>chiave</i> in comune, mentre l'altra viene eliminata da {@code keySet} e mappa madre.
     * <p>
     * - <b>Expected Results</b>: Viene ritornato {@code true} a seguito della modifica. La ricerca nella mappa madre dell'elemento ritenuto deve riportare
     *   {@code true}, mentre {@code false} è per la ricerca degli elementi eliminati.
     */
    @Test
    public void testRetainAllPartialIntersection()
    {
        HMap partialMap = new myAdapter.MapAdapter();
        partialMap.put("testKey1", "testValueX");
        partialMap.put("diffKey", "diffValue");
        
        assertTrue("Il set è stato modificato, deve tornare true", keySet.retainAll(partialMap.keySet()));
        assertEquals("Deve rimanere solo 1 elemento nel keySet", 1, keySet.size());
        assertEquals("Deve rimanere solo 1 elemento nella mappa madre", 1, map.size());
        
        assertTrue("La mappa madre deve aver mantenuto l'elemento in comune", map.containsKey("testKey1"));
        assertFalse("La mappa madre deve aver perso gli altri elementi", map.containsKey("testKey2"));
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#retainAll(myAdapter.HCollection c)} inibisca la chiamata con argomento {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Testa il corretto lancio dell'eccezione qualora l'argomento passato sia {@code null}, evitando comportamenti
     *   inaspettati che prescindono dal contratto del MapAdapter.
     * <p>
     * - <b>Test Description</b>: Sollecita il metodo indicando come argomento un riferimento {@code null}, aspettandosi il lancio
     *   di un'adeguata eccezione.
     * <p>
     * - <b>Pre-Condition</b>: {@code keySet} correttamente istanziato da {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna modifica applicata grazie all'eccezione, <i>chiavi</i> salve.
     * <p>
     * - <b>Expected Results</b>: Lancio immediato di una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRetainAllNullArgumentException()
    {
        keySet.retainAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#size()} riporti la corretta dimensione del {@code keySet} a seguito di
     *   modifiche avvenute sulla mappa madre.
     * <p>
     * - <b>Test Case Design</b>: Testa che la dimensione del {@code keySet} evolva coerentemente alle modifiche che avvengono sulla mappa madre.
     *   Viene dunque convalidato il corretto funzionamento di <i>vista</i>, e non di contenitore di copia. 
     * <p>
     * - <b>Test Description</b>: Inizialmente, viene verificato il corretto funzionamento logico del metodo, convalidando che il valore di ritorno
     *   sia esattamente quello della dimensione della mappa madre (non potendo esserci chiavi duplicate). Dunque, viene aggiunta un'associazione
     *   a tale mappa, per assicurarsi che la dimensione venga modificata <i>anche</i> nel {@code keySet}. Infine, la mappa madre viene svuotata
     *   per mezzo di map.{@code clear()}, dando una conferma finale che {@code keySet.size()} ritorni la dimensione della modifica, che dev'essere
     *   coincidente a 0.
     * <p>
     * - <b>Pre-Condition</b>: La mappa madre è istanziata con le due associazioni dettate da {@code setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Mappa madre e rispettivo {@code keySet} vengono svuotati del tutto, risultando vuoti.
     * <p>
     * - <b>Expected Results</b>: La dimensione del {@code keySet} deve strettamente dipendere da quella della sua mappa madre, aggiornandosi coerentemente
     *   alle modifiche che vi vengono apportate.
     */
    @Test
    public void testSizeDynamicUpdate()
    {
        int oldSize = map.size();
        assertEquals("La size del keySet DEVE coincidere esattamente con la mappa", oldSize, keySet.size());
        
        map.put("anotherKey", "anotherValue");
        assertEquals("La size del keySet deve incrementare automaticamente", oldSize + 1, keySet.size());
        
        map.clear();
        assertEquals("Dopo un clear, la size del keySet DEVE essere 0", 0, keySet.size());
    }

    /**
     * - <b>Summary</b>: Verifica la solidità dell'esportatore basilare {@link myAdapter.HSet#toArray()} su orizzonti vuoti.
     * <p>
     * - <b>Test Case Design</b>: Verifica formale dell'output privo di entità in canali Array tradizionali.
     * <p>
     * - <b>Test Description</b>: Il set viene drenato completamente delle sue <i>chiavi</i> per poi innescare il conio di un array generico.
     * <p>
     * - <b>Pre-Condition</b>: Mappa e Set sono vuoti.
     * <p>
     * - <b>Post-Condition</b>: La collezione non cambia, ma sorge un'allocazione logica staccata di memoria.
     * <p>
     * - <b>Expected Results</b>: Ritornato un array rigido, non valutabile a {@code null}, con estensione fisica quantificata a 0 elementi.
     */
    @Test
    public void testToArrayEmptySet()
    {
        map.clear();
        Object[] array = keySet.toArray();

        assertNotNull("L'array restituito NON deve essere null", array);
        assertEquals("La lunghezza dell'array DEVE essere 0", 0, array.length);
    }

    /**
     * - <b>Summary</b>: Verifica la validità e l'integrità strutturale dell'array clonato originato da {@link myAdapter.HSet#toArray()} su un set colmo.
     * <p>
     * - <b>Test Case Design</b>: Verifica d'ingegneria del ribaltamento in una struttura monodimensionale di un set popolato di <i>chiavi</i>.
     * <p>
     * - <b>Test Description</b>: Dopo l'estrazione statica dell'array nativo, questo viene misurato contro il set madre per verificare
     *   che nessuna singola <i>chiave</i> sia stata dispersa nel procedimento.
     * <p>
     * - <b>Pre-Condition</b>: Esistono <i>chiavi</i> immagazzinate rintracciabili dal sistema.
     * <p>
     * - <b>Post-Condition</b>: Nessun impatto di mutazione sulle interfacce principali. Esiste ora un distaccamento grezzo in memoria.
     * <p>
     * - <b>Expected Results</b>: Array perfettamente dimensionato contenente le stesse <i>chiavi</i> del {@code keySet} sorgente.
     */
    @Test
    public void testToArrayPopulatedSet()
    {
        Object[] array = keySet.toArray();

        assertNotNull("L'array restituito NON deve essere null", array);
        assertEquals("La dimensione dell'array DEVE coincidere", keySet.size(), array.length);

        for (int i = 0; i < array.length; i++)
        {
            assertTrue("Ogni chiave dell'array DEVE essere presente nel keySet", keySet.contains(array[i]));
        }
    }

    /**
     * - <b>Summary</b>: Verifica l'aggancio diretto su canali pre-preparati calibrati in {@link myAdapter.HSet#toArray(Object[] a)}.
     * <p>
     * - <b>Test Case Design</b>: Ispezione per riutilizzo istanziale di matrici di eguale capienza.
     * <p>
     * - <b>Test Description</b>: Viene fornito un array ausiliario misurato alla precisione. L'algoritmo vi fluirà tutte le sue <i>chiavi</i>
     *   risputando il medesimo ponte di comunicazione.
     * <p>
     * - <b>Pre-Condition</b>: Vi è perfetta armonia numerica tra le entità da sbarcare e i seggi dell'array offerto.
     * <p>
     * - <b>Post-Condition</b>: Il contenitore matrice in ingresso ospita fisicamente e stabilmente tutte le <i>chiavi</i> presenti.
     * <p>
     * - <b>Expected Results</b>: Indirizzo di memoria della restituzione parificato all'argomento. Ispezione logica confermante lo sbarco integrale
     *   dei nodi.
     */
    @Test
    public void testToArrayWithArrayEqualSize()
    {
        Object[] equalSizeArray = new Object[keySet.size()];
        Object[] result = keySet.toArray(equalSizeArray);

        assertSame("Il metodo DEVE ritornare l'istanza originale se la size è identica", equalSizeArray, result);
        
        for (int i = 0; i < result.length; i++)
        {
            assertTrue("Gli elementi riversati DEVONO corrispondere a quelli del keySet", keySet.contains(result[i]));
        }
    }

    /**
     * - <b>Summary</b>: Verifica l'interposizione dell'elemento di terminazione e la tutela della coda in {@link myAdapter.HSet#toArray(Object[] a)} 
     *   per vettori esuberanti.
     * <p>
     * - <b>Test Case Design</b>: Protocollo contrattuale per array sovradimensionati e il posizionamento del tappo logico.
     * <p>
     * - <b>Test Description</b>: Un vettore volutamente allungato da un surplus di posizioni (numerate con dei placeholder) riceve il fiotto
     *   di <i>chiavi</i>. Al limite quantitativo versato, l'algoritmo marchierà il segmento con un indicatore vuoto.
     * <p>
     * - <b>Pre-Condition</b>: Il vettore supera abbondantemente lo spazio richiesto per travasare le <i>chiavi</i>. I seggi liberi sono occupati 
     *   preventivamente da segnaposto.
     * <p>
     * - <b>Post-Condition</b>: Vettore parzialmente mutato. Prime posizioni sovrascritte dalle <i>chiavi</i>. Postazione tappo obliterata.
     * <p>
     * - <b>Expected Results</b>: Ritorna il medesimo blocco passatogli. L'immediato elemento post-popolamento risulta strettamente {@code null},
     *   blindando però il salvataggio dei segnaposti pregressi collocati successivamente ad esso.
     */
    @Test
    public void testToArrayWithArrayLargerSize()
    {
        int setSize = keySet.size();
        Object[] largerArray = new Object[setSize + 2];
        for (int i = 0; i < largerArray.length; i++)
        {
            largerArray[i] = "Placeholder";
        }

        Object[] result = keySet.toArray(largerArray);

        assertSame("Il metodo DEVE ritornare l'istanza passata per argomento", largerArray, result);
        assertNull("L'elemento allocato all'indice size() DEVE essere null", result[setSize]);
        assertEquals("La coda NON DEVE subire modifiche", "Placeholder", result[setSize + 1]);
    }

    /**
     * - <b>Summary</b>: Verifica la reazione punitiva per deficienze strutturali imputabili all'utente per vettori troppo limitati
     *   in {@link myAdapter.HSet#toArray(Object[] a)}.
     * <p>
     * - <b>Test Case Design</b>: Test sui confini inferiori dei vettori, forzando la non allocabilità e la restituzione nativa standard 
     *   di array alternativi, o - nell'implementazione specifica - il rifiuto logico e blocco di allocazione.
     * <p>
     * - <b>Test Description</b>: Fornitura consapevole di una stiva palesemente sotto i volumi minimi richiesti per la
     *   migrazione delle <i>chiavi</i>.
     * <p>
     * - <b>Pre-Condition</b>: Le <i>chiavi</i> da sbarcare sono quantitativamente dominanti sullo spazio disponibile.
     * <p>
     * - <b>Post-Condition</b>: Il travaso è negato per preservare coerenza.
     * <p>
     * - <b>Expected Results</b>: La discordanza innesca una chiara {@code IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testToArrayWithArraySmallerSizeException()
    {
        Object[] smallerArray = new Object[keySet.size() - 1];
        keySet.toArray(smallerArray);
    }

    /**
     * - <b>Summary</b>: Verifica la ribellione della Java Virtual Machine per incongruità di discendenza durante 
     *   {@link myAdapter.HSet#toArray(Object[] a)}.
     * <p>
     * - <b>Test Case Design</b>: Stress-test architetturale forzando le maglie di tipizzazione del cast degli Object in matrice originaria.
     * <p>
     * - <b>Test Description</b>: Tentativo di far confluire le <i>chiavi</i> tipizzate genericamente (che sottotraccia sono stringhe) 
     *   all'interno di un catino incapsulatore pesantemente vincolato (matrice di Integer).
     * <p>
     * - <b>Pre-Condition</b>: Disallineamento incolmabile tra le identità fisse a basso livello.
     * <p>
     * - <b>Post-Condition</b>: Crollo indotto del runtime. Il Set è protetto.
     * <p>
     * - <b>Expected Results</b>: Irruenta intercettazione scaturita tramite il sollevamento di una {@code ArrayStoreException}.
     */
    @Test(expected = ArrayStoreException.class)
    public void testToArrayWithArrayIncompatibleTypeException()
    {
        Integer[] wrongTypeArray = new Integer[keySet.size()]; // Forza un tipo non compatibile per sollevare eccezione
        keySet.toArray(wrongTypeArray);
    }

    /**
     * - <b>Summary</b>: Verifica la resilienza di {@link myAdapter.HSet#toArray(Object[] a)} al sabotaggio tramite entità nulle.
     * <p>
     * - <b>Test Case Design</b>: Verifica base della sanità dei canali passivi.
     * <p>
     * - <b>Test Description</b>: L'imputazione volontaria del marcatore {@code null} anziché un effettivo spazio ospitante su memoria.
     * <p>
     * - <b>Pre-Condition</b>: Esecuzione in contesto stabile.
     * <p>
     * - <b>Post-Condition</b>: Il tentativo abortisce mantenendo l'ecologia del Set illibata.
     * <p>
     * - <b>Expected Results</b>: Palesa in maniera standard una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToArrayWithArrayNullArgumentException()
    {
        keySet.toArray(null);
    }
}

