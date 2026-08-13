package myTest;

import myAdapter.HMap;
import myAdapter.HMap.HEntry;
import myAdapter.HSet;
import myAdapter.HIterator;
import myAdapter.MapAdapter;
import myAdapter.HUnsupportedOperationException;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * - <b>Test Suite Name</b>: MapEntrySetTest
 * <p>
 * - <b>Descrizione Generale</b>: Test Suite dedicata alla verifica strutturale e comportamentale della 
 *   vista di tipo Set restituita dal metodo {@code entrySet()} della classe {@link myAdapter.MapAdapter}. 
 *   La suite valuta l'aderenza al contratto dell'interfaccia {@link myAdapter.HSet}, ponendo 
 *   particolare enfasi sul meccanismo di <i>backing</i> (sincronizzazione bidirezionale in tempo reale 
 *   tra la vista e la mappa di origine), sulla corretta inibizione delle operazioni di scrittura 
 *   non concesse (add, addAll) e sul corretto iteramento degli elementi tramite l'interfaccia 
 *   {@link myAdapter.HIterator}.
 * <p>
 * - <b>Test Suite Design</b>: Il design dei test si basa sull'applicazione di strategie 
 *   di Black-Box testing, partizionamento in classi di equivalenza e analisi dei valori limite (Edge Cases). 
 *   Ogni test è isolato tramite la reinizializzazione nel metodo {@code setUp()}, garantendo determinismo 
 *   anche su collezioni non ordinate. Sono coperti in modo esaustivo i flussi normali, 
 *   le condizioni logiche di confine (es. disallineamento tra chiave e valore durante le rimozioni) 
 *   e i flussi d'errore (gestione delle eccezioni obbligatorie come {@code NullPointerException} e 
 *   {@code HUnsupportedOperationException}).
 */
public class MapEntrySetTest
{
    /**
     * Costruttore pubblico di default.
     * <p>
     * Invocato implicitamente prima di ogni sessione di test, al fine di instanziare la classe.
     */
    public MapEntrySetTest()
    {
        //Costruttore vuoto
    }

    /** {@link myAdapter.HMap} di supporto per istanziare l'{@code EntrySet} da testare. */
    private HMap map;

    /**
     * La vista alla {@code HMap} di tipo EntrySet su cui avvengono i test.
     */
    private HSet entrySet;

    /**
     * Metodo di setup invocato prima di ogni test singolo.
     * <p>
     * Popola una nuova istanza di {@link myAdapter.MapAdapter} con due associazioni <i>chiave-valore</i> 
     * distinte e ne estrae la vista tramite il metodo {@code map.entrySet()}. Questo garantisce di testare 
     * un'istanza reale e strettamente collegata alla {@code HMap} di origine, assicurando che ogni 
     * test operi su uno stato iniziale pulito, deterministico e indipendente per scongiurare side-effect.
     */
    @Before
    public void setUp()
    {
        map = new MapAdapter();
        map.put("testKey1", "testValue1");
        map.put("testKey2", "testValue2");

        entrySet = map.entrySet();
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#add(Object o)} non sia supportato 
     *   dalla vista {@code entrySet}.
     * <p>
     * - <b>Test Case Design</b>: Test focalizzato sulla gestione delle eccezioni per operazioni di 
     *   scrittura non consentite sulle collezioni di tipo vista. Seguendo il contratto 
     *   dell'interfaccia Map, l'inserimento diretto in una vista di tipo Set non è concesso.
     * <p>
     * - <b>Test Description</b>: Viene creata una nuova entry fittizia (tramite l'uso di una mappa 
     *   di supporto) e si tenta di aggiungerla direttamente all'{@code entrySet} invocando il 
     *   metodo {@code add}. 
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} è stato istanziato e associato alla mappa di riferimento 
     *   tramite {@link #setUp()}. Esiste un oggetto di tipo {@code HEntry} pronto per l'inserimento.
     * <p>
     * - <b>Post-Condition</b>: L'inserimento viene respinto. La struttura dell'{@code entrySet} e 
     *   della mappa di origine rimangono totalmente inalterate.
     * <p>
     * - <b>Expected Results</b>: Il metodo lancia obbligatoriamente una {@code HUnsupportedOperationException}.
     */
    @Test(expected = HUnsupportedOperationException.class)
    public void testAdd()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("newKey", "newValue");
        HEntry newEntry = (HEntry) utilityMap.entrySet().iterator().next();

        entrySet.add(newEntry);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#addAll(myAdapter.HCollection c)} non sia 
     *   supportato dalla vista {@code entrySet}.
     * <p>
     * - <b>Test Case Design</b>: Test focalizzato sulla gestione delle eccezioni per operazioni massive 
     *   di scrittura non consentite. Analogamente al metodo {@code add}, l'inserimento in blocco 
     *   all'interno della vista deve essere bloccato a livello architetturale.
     * <p>
     * - <b>Test Description</b>: Viene istanziata una collezione di supporto (un secondo {@code entrySet}) 
     *   contenente molteplici associazioni valide. Si tenta poi di fonderla in blocco all'{@code entrySet} 
     *   in esame tramite l'invocazione di {@code addAll}. 
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} è configurato correttamente. È disponibile una seconda 
     *   collezione popolata con elementi compatibili al tipo gestito dal Set.
     * <p>
     * - <b>Post-Condition</b>: L'operazione viene interrotta istantaneamente. L'{@code entrySet} 
     *   sotto esame e la sua mappa madre mantengono inalterati la size e gli elementi interni.
     * <p>
     * - <b>Expected Results</b>: Il metodo lancia obbligatoriamente una {@code HUnsupportedOperationException}.
     */
    @Test(expected = HUnsupportedOperationException.class)
    public void testAddAll()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("newKey1", "newValue1");
        utilityMap.put("newKey2", "newValue2");
        HSet utilitySet = utilityMap.entrySet();

        entrySet.addAll(utilitySet);
    }

    /**
     * - <b>Summary</b>: Verifica la corretta esecuzione del metodo {@link myAdapter.HSet#clear()} 
     *   e la conseguente propagazione dello svuotamento alla mappa madre.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale di modifica dello stato interno. L'obiettivo è 
     *   garantire che l'operazione di pulizia agisca correttamente sul backing, eliminando 
     *   tutte le associazioni presenti sia nella vista (Set) che nella struttura dati originale (Map).
     * <p>
     * - <b>Test Description</b>: Si invoca il metodo {@code clear()} direttamente sull'{@code entrySet}. 
     *   Successivamente si accerta, tramite verifiche incrociate usando i metodi {@code size()} e 
     *   {@code isEmpty()}, che sia l'istanza del Set sia la mappa di riferimento risultino 
     *   completamente e coerentemente vuote.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} e la mappa di origine sono regolarmente istanziati 
     *   e popolati con le associazioni inserite durante la fase di {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Tutte le associazioni <i>chiave-valore</i> precedentemente allocate 
     *   sono state rimosse in modo definitivo e permanente da entrambe le strutture.
     * <p>
     * - <b>Expected Results</b>: Le chiamate a {@code size()} su entrambe le strutture devono 
     *   ritornare {@code 0}. Le chiamate a {@code isEmpty()} devono ritornare {@code true}.
     */
    @Test
    public void testClear()
    {
        entrySet.clear();

        assertEquals("L'entrySet deve essere completamente vuoto a seguito di una chiamata a clear()", 0, entrySet.size());
        assertTrue("Il metodo isEmpty() dell'entrySet DEVE ritornare true dopo aver chiamato clear()", entrySet.isEmpty());
        
        assertEquals("La rimozione di tutte le entry deve propagarsi anche sulla mappa di cui è vista", 0, map.size());
        assertTrue("Il metodo isEmpty() della mappa madre DEVE ritornare true dopo che la vista è stata svuotata", map.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica la corretta esecuzione del metodo {@link myAdapter.HSet#contains(Object o)} 
     *   nell'identificare la presenza o assenza di specifiche associazioni all'interno della vista.
     * <p>
     * - <b>Test Case Design</b>: Test di validazione basato sull'uso di una mappa diversa d'appoggio e corrispondente entrySet. 
     *   Si analizzano molteplici scenari logici: l'elemento cercato è presente (match esatto di chiave e valore); 
     *   la chiave coincide ma il valore differisce; il valore coincide ma la chiave differisce; l'elemento 
     *   è completamente assente; l'argomento fornito non è di tipo {@code HEntry}.
     * <p>
     * - <b>Test Description</b>: Per garantire il determinismo dell'iteratore, si utilizza una mappa di 
     *   appoggio ({@code utilityMap}) popolata con una singola associazione alla volta. Si estrae 
     *   la relativa {@code HEntry} e si sottopone al metodo {@code contains}. La mappa di appoggio viene 
     *   svuotata e riutilizzata per generare le entry necessarie per i successivi controlli (match esatto, 
     *   valore errato, chiave errata, associazione del tutto nuova). Infine, si verifica la resilienza 
     *   fornendo un tipo di dato non compatibile ({@code String}).
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test è inizializzato e contiene le associazioni di default 
     *   inserite nel {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Lo stato dell'{@code entrySet} e della mappa madre rimane inalterato.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce {@code true} solo in caso di corrispondenza esatta 
     *   tra l'entry fornita e una presente nel Set. Restituisce {@code false} in tutti gli altri casi.
     */
    @Test
    public void testContains()
    {
        HMap utilityMap = new MapAdapter();
        
        utilityMap.put("testKey1", "testValue1");
        HEntry targetEntry = (HEntry) utilityMap.entrySet().iterator().next();
        assertTrue("L'entrySet DEVE contenere l'entry corrispondente a una chiave e valore presenti nella mappa", entrySet.contains(targetEntry));

        utilityMap.clear();
        utilityMap.put("testKey1", "wrongValue");
        targetEntry = (HEntry) utilityMap.entrySet().iterator().next();
        assertFalse("L'entrySet NON DEVE contenere un'entry con chiave corretta ma valore diverso", entrySet.contains(targetEntry));

        utilityMap.clear();
        utilityMap.put("wrongKey", "testValue1");
        targetEntry = (HEntry) utilityMap.entrySet().iterator().next();
        assertFalse("L'entrySet NON DEVE contenere un'entry con valore corretto ma chiave diversa", entrySet.contains(targetEntry));

        utilityMap.clear();
        utilityMap.put("missingKey", "missingValue");
        targetEntry = (HEntry) utilityMap.entrySet().iterator().next();
        assertFalse("L'entrySet NON DEVE contenere un'entry totalmente estranea alla mappa", entrySet.contains(targetEntry));

        assertFalse("Il metodo contiene DEVE restituire false se l'oggetto passato non è di tipo HEntry", entrySet.contains("Oggetto Non Entry"));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#contains(Object o)} gestisca 
     *   correttamente il passaggio di argomenti non validi (i.e. {@code null}).
     * <p>
     * - <b>Test Case Design</b>: Test orientato alla gestione delle eccezioni. L'adattatore 
     *   richiede che vengano respinti valori {@code null} per ricerche nella vista, nel rispetto 
     *   dei vincoli progettuali scelti.
     * <p>
     * - <b>Test Description</b>: Si invoca il metodo {@code contains(null)} direttamente sull'istanza 
     *   {@code entrySet} sotto esame.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test è correttamente istanziato tramite {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Non vi è alcuna variazione strutturale.
     * <p>
     * - <b>Expected Results</b>: Il metodo lancia obbligatoriamente una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testContainsNullArgumentException()
    {
        entrySet.contains(null);
    }

    /**
     * - <b>Summary</b>: Verifica la corretta esecuzione del metodo {@link myAdapter.HSet#containsAll(myAdapter.HCollection c)} 
     *   nell'identificare se la vista corrente contiene tutti gli elementi di una collezione fornita.
     * <p>
     * - <b>Test Case Design</b>: Il test valida: l'identità (un set contiene se stesso), l'uguaglianza 
     *   (un set contiene un altro set con elementi uguali), l'assenza di un sottoinsieme a causa di 
     *   valori alterati (verificando contestualmente il backing) e il caso limite dell'insieme vuoto 
     *   (un set vuoto è sempre sottoinsieme di qualsiasi set).
     * <p>
     * - <b>Test Description</b>: Dapprima si verifica che {@code entrySet.containsAll(entrySet)} ritorni {@code true}. 
     *   Successivamente, viene creata una {@code utilityMap} identica alla mappa originaria e si verifica 
     *   che l'{@code entrySet} contenga tutti gli elementi del suo set derivato. Si procede alterando 
     *   il valore di una chiave nella {@code utilityMap} (sfruttando il backing dinamico) e accertandosi 
     *   che {@code containsAll} ritorni {@code false}. Infine, la mappa di appoggio viene svuotata 
     *   e si verifica che l'{@code entrySet} contenga l'insieme vuoto risultante.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test è inizializzato e contiene due associazioni 
     *   valide (inserite nel {@link #setUp()}).
     * <p>
     * - <b>Post-Condition</b>: Lo stato dell'{@code entrySet} sotto esame e della sua mappa madre rimane inalterato.
     * <p>
     * - <b>Expected Results</b>: {@code true} per la verifica con se stesso, con un set identico e con 
     *   un set vuoto. {@code false} non appena un elemento del set fornito cambia.
     */
    @Test
    public void testContainsAll()
    {
        assertTrue("Un entrySet DEVE sempre contenere tutti gli elementi di se stesso", entrySet.containsAll(entrySet));

        HMap utilityMap = new MapAdapter();
        utilityMap.put("testKey1", "testValue1");
        utilityMap.put("testKey2", "testValue2");
        HSet utilitySet = utilityMap.entrySet();
        
        assertTrue("L'entrySet DEVE contenere tutti gli elementi di un Set avente le stesse associazioni", entrySet.containsAll(utilitySet));

        utilityMap.put("testKey1", "wrongValue");
        assertFalse("L'entrySet NON DEVE contenere la collezione se un valore al suo interno è stato alterato", entrySet.containsAll(utilitySet));

        utilityMap.clear();
        assertTrue("Un entrySet DEVE sempre contenere un insieme vuoto", entrySet.containsAll(utilitySet));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#containsAll(myAdapter.HCollection c)} 
     *   gestisca correttamente il passaggio di una collezione {@code null} come argomento.
     * <p>
     * - <b>Test Case Design</b>: Test orientato alla gestione delle eccezioni. Si valida il rispetto del contratto
     *   dell'interfaccia che vieta il passaggio di collezioni non istanziate.
     * <p>
     * - <b>Test Description</b>: Si invoca il metodo {@code containsAll(null)} direttamente sull'istanza 
     *   {@code entrySet} sotto esame.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test è regolarmente istanziato.
     * <p>
     * - <b>Post-Condition</b>: Nessuna variazione strutturale applicata all'{@code entrySet}.
     * <p>
     * - <b>Expected Results</b>: Il metodo lancia obbligatoriamente una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testContainsAllNullArgumentException()
    {
        entrySet.containsAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#containsAll(myAdapter.HCollection c)} 
     *   gestisca in modo rigoroso la presenza di elementi {@code null} all'interno della collezione passata.
     * <p>
     * - <b>Test Case Design</b>: Test orientato alla gestione dei valori limite e delle eccezioni. 
     *   Sfrutta la classe di utility package-private {@link myTest.NullMapMock} configurata nello scenario 
     *   {@code NULL_ENTRY} per simulare in modo deterministico e isolato una collezione il cui iteratore 
     *   restituisce un elemento nullo.
     * <p>
     * - <b>Test Description</b>: Viene istanziata una {@code NullMapMock} configurata con lo scenario 
     *   {@code NullMapMock.NULL_ENTRY}. Si estrae la sua vista {@code entrySet()} (che agisce come 
     *   collezione contenente un elemento {@code null}) e la si passa come parametro al metodo 
     *   {@code containsAll} dell'{@code entrySet} sotto esame.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test è regolarmente istanziato tramite {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna variazione strutturale applicata all'{@code entrySet}.
     * <p>
     * - <b>Expected Results</b>: L'incontro dell'elemento nullo durante l'ispezione della collezione 
     *   lancia obbligatoriamente una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testContainsAllNullElementsInCollectionException()
    {
        HMap nullMap = new NullMapMock(NullMapMock.NULL_ENTRY);
        entrySet.containsAll(nullMap.entrySet());
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#equals(Object o)} restituisca 
     *   {@code true} quando confrontato con set considerati equivalenti.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale basato sul contratto di uguaglianza dei Set. 
     *   Due set sono definiti uguali se hanno la stessa dimensione e contengono gli stessi elementi. 
     *   Il test verifica la proprietà riflessiva (x.equals(x)) e la simmetria 
     *   (x.equals(y) -> y.equals(x)) con un set creato appositamente, avente le stesse associazioni.
     * <p>
     * - <b>Test Description</b>: Si verifica l'uguaglianza dell'{@code entrySet} con se stesso. 
     *   Successivamente si istanzia una nuova mappa, la si popola con le esatte chiavi e valori 
     *   della mappa originale, se ne estrae la vista e la si confronta in modo bidirezionale 
     *   con l'{@code entrySet} in esame.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test è inizializzato e popolato dal {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Lo stato delle strutture dati rimane inalterato, coerente al setup iniziale.
     * <p>
     * - <b>Expected Results</b>: Tutte le asserzioni devono restituire {@code true}.
     */
    @Test
    public void testEqualsEquality()
    {
        assertTrue("Un entrySet DEVE essere uguale a se stesso", entrySet.equals(entrySet));

        HMap identicalMap = new MapAdapter();
        identicalMap.put("testKey1", "testValue1");
        identicalMap.put("testKey2", "testValue2");
        HSet identicalSet = identicalMap.entrySet();

        assertTrue("L'entrySet DEVE essere uguale a un set contenente le sue identiche entry", entrySet.equals(identicalSet));
        assertTrue("La simmetria di equals DEVE essere rispettata", identicalSet.equals(entrySet));
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HSet#equals(Object o)} restituisca 
     *   {@code false} quando confrontato con set diversi in struttura o contenuto.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale di disuguaglianza. Si testano i casi in cui i set 
     *   differiscono per dimensione, per chiavi o per valori associati (a parità di chiavi e size).
     * <p>
     * - <b>Test Description</b>: Viene creata una mappa di appoggio. Viene prima testato il confronto 
     *   con un suo set di dimensione diversa (1 solo elemento). Successivamente la mappa viene allineata 
     *   alla size dell'{@code entrySet} (2 elementi) introducendo prima una chiave differente, e in un 
     *   secondo momento una chiave corretta ma con un valore sfalsato.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test è inizializzato e popolato dal {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Lo stato dell'{@code entrySet} originale rimane inalterato.
     * <p>
     * - <b>Expected Results</b>: Tutte le asserzioni di uguaglianza devono restituire {@code false}.
     */
    @Test
    public void testEqualsDisequality()
    {
        HMap differentMap = new MapAdapter();
        
        differentMap.put("testKey1", "testValue1");
        assertFalse("L'entrySet NON DEVE risultare uguale a un set di dimensione diversa", entrySet.equals(differentMap.entrySet()));

        differentMap.put("wrongKey", "testValue2");
        assertFalse("L'entrySet NON DEVE risultare uguale a un set con chiavi diverse", entrySet.equals(differentMap.entrySet()));

        differentMap.clear();
        differentMap.put("testKey1", "testValue1");
        differentMap.put("testKey2", "wrongValue");
        assertFalse("L'entrySet NON DEVE risultare uguale a un set con valori alterati", entrySet.equals(differentMap.entrySet()));
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento del metodo {@link myAdapter.HSet#equals(Object o)} 
     *   in scenari limite, garantendo la solidità contro parametri {@code null} o di tipo incompatibile.
     * <p>
     * - <b>Test Case Design</b>: Convalida il rispetto assoluto del contratto di 
     *   {@code Object.equals()}, il quale impone che il passaggio di un parametro {@code null} restituisca 
     *   {@code false} (senza lanciare eccezioni) e che il confronto con istanze di classi non appartenenti 
     *   alla gerarchia attesa (o viste di natura logica differente) fallisca senza eccezioni.
     * <p>
     * - <b>Test Description</b>: Si verifica l'output di {@code equals} passando: un riferimento {@code null}, 
     *   un oggetto non inerente alle collezioni (una Stringa), e infine altre due viste legittime della 
     *   stessa mappa madre ({@code keySet} e {@code values}) che condividono i dati sottostanti ma 
     *   differiscono per tipo e composizione logica.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} e la sua mappa madre sono regolarmente istanziati.
     * <p>
     * - <b>Post-Condition</b>: Nessun side-effect sulle strutture in esame.
     * <p>
     * - <b>Expected Results</b>: Tutte le chiamate restituiscono {@code false} senza lanciare alcuna eccezione.
     */
    @Test
    public void testEqualsEdgeCases()
    {
        assertFalse("Il metodo equals DEVE restituire false (e non lanciare eccezioni) se l'argomento è null", entrySet.equals(null));

        assertFalse("Il metodo equals DEVE restituire false se confrontato con un oggetto non di tipo Collection/Set", entrySet.equals("notEntrySet"));

        assertFalse("L'entrySet NON DEVE essere considerato uguale al keySet della stessa mappa", entrySet.equals(map.keySet()));
        assertFalse("L'entrySet NON DEVE essere considerato uguale alla collection values() della stessa mappa", entrySet.equals(map.values()));
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento del metodo {@link myAdapter.HSet#hashCode()}, assicurandosi che i valori
     *   ritornati siano deterministici e coerenti.
     * <p>
     * - <b>Test Case Design</b>: Assicura che l'{@code hashCode} di una mappa vuota sia zero. Dunque, si accerta che il valore
     *   calcolato rimanga invariato se la chiamata avviene su {@code EntrySet} equivalenti, benché associati a diverse {@code HMap}.
     *   Viene in seguito testato il differire dell'{@code hashCode} per {@code EntrySet} che differiscono anche solo per un attributo.
     *   Si verifica, dunque, il contratto dell'{@code hashCode} di una {@code HMap}, secondo il quale il valore calcolato deve dipendere
     *   strettamente da quello della sua vista di tipo {@code EntrySet}.
     *   Infine, si accerta l'invarianza temporale, ovverosia che l'{@code hashCode} calcolato sia prettamente deterministico, e che rimanga
     *   invariato se l'{@code EntrySet} non riceve modifiche nel mentre.
     * <p>
     * - <b>Test Description</b>: Si verifica che l'output di {@code hashCode()} invocato da un {@code EntrySet} appena creato e vuoto sia 0.
     *   Dunque, questo stesso {@code EntrySet}, chiamato <i>utilitySet</i>, viene popolato con le stesse associazioni del {@code setUp()} 
     *   dell'<i>entrySet</i> di test. Un'asserzione controlla dunque che l'{@code hashCode} dei due {@code EntrySet}, (che sono uguali secondo {@code
     *   equals()}) sia lo stesso. Tramite {@code put(...)} viene modificato il <i>valore</i> associato a una delle due <i>chiavi</i> dell'
     *   <i>utilitySet</i>, assicurandosi che, differendo ora dall'<i>entrySet</i> di test, anche il loro {@code hashCode} sia diverso.
     *   Viene quindi verificata la proprietà di simmetria tra l'<i>utilitySet</i> e la {@code HMap} cui è associato, <i>dovendo</i>, da contratto,
     *   essere uguali. Infine, una variabile intera salva l'{@code hashCode} dell'<i>utilitySet</i>, per poterne verificare l'invarianza temporale
     *   in assenza di modifiche.
     * <p>
     * - <b>Pre-Condition</b>: Vi sono due {@code EntrySet}: <i>entrySet</i> ha gli elementi dovuti al {@code setUp()}, <i>utilitySet</i> è vuoto.
     * <p>
     * - <b>Post-Condition</b>: <i>entrySet</i> rimane invariato, mentre <i>utilitySet</i> ha le sue stesse <i>chiavi</i>, ma un <i>valore</i> associato
     *   diverso (i.e. "anotherValue" al posto di "testValue2").
     * <p>
     * - <b>Expected Results</b>: L'{@code hashCode} di un entrySet vuoto deve essere 0. L'{@code hashCode} di due entrySet uguali deve essere lo stesso,
     *   mentre deve essere diverso se i due hanno anche solo un attributo non in comune. L'{@code hashCode} di un entrySet deve essere uguale a quello
     *   della mappa di cui è una vista. L'{@code hashCode} di un entrySet che non riceve modifiche non deve cambiare se calcolato più volte nel tempo.
     */
    @Test
    public void testHashCode()
    {
        HMap utilityMap = new MapAdapter();

        HSet utilitySet = utilityMap.entrySet();
        assertEquals("L'hashCode di una entrySet vuota DEVE essere 0", 0, utilitySet.hashCode());

        utilityMap.put("testKey1", "testValue1");
        utilityMap.put("testKey2", "testValue2");
        
        assertEquals("L'hashCode calcolato su due entrySet identici deve essere lo stesso", entrySet.hashCode(), utilitySet.hashCode());

        utilityMap.put("testKey2", "anotherValue");
        assertNotEquals("L'hashCode di due entrySet che differiscono anche di un solo elemento DEVE essere diverso", entrySet.hashCode(), utilitySet.hashCode());

        assertEquals("L'hashCode di un entrySet DEVE essere uguale a quello della mappa di cui è vista", utilitySet.hashCode(), utilityMap.hashCode());

        int hashCode = entrySet.hashCode();
        assertEquals("Se l'entrySet non riceve modifiche, l'hashCode calcolato DEVE essere sempre lo stesso", hashCode, entrySet.hashCode());
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento del metodo {@link myAdapter.HSet#isEmpty()}, assicurandosi che il valore booleano
     *   ritornato sia coerente al popolamento dell'{@code EntrySet}.
     * <p>
     * - <b>Test Case Design</b>: Si accerta che il metodo ritorni {@code true} se chiamato su un {@code EntrySet} contenente elementi. In seguito,
     *   verifica il corretto svuotamento di tale entrySet se viene invocato il metodo {@code clear()} direttamente sulla mappa associata.
     *   Il giusto comportamento di backing viene nuovamente testato aggiungendo un elemento a questa stessa mappa, assicurandosi che anche l'entrySet
     *   precedentemente vuoto sia ora popolato da almeno un elemento.
     * <p>
     * - <b>Test Description</b>: Un'asserzione verifica immediatamente che l'{@code entrySet} non sia considerato vuoto. Dunque, una chiamata a 
     *   map.{@code clear()} la svuota dalle sue due associazioni dovute al {@code setUp}. Un'altra asserzione può così verificare che il comportamento
     *   di mutuo backing funzioni come previsto, facendo effettivamente risultare vuoto l'{@code entrySet}.
     *   Sempre per verificare il corretto funzionamento quale <i>vista</i>, map.{@code put("someKey", "someValue")} aggiunge un elemento alla mappa.
     *   Dunque, un'asserzione verifica che entrySet.{@code isEmpty()} ritorni {@code true}, consolidando il corretto aggiornamento della <i>vista</i>
     *   stessa.
     * <p>
     * - <b>Pre-Condition</b>: L'entrySet contiene le associazioni dovute al {@code setUp}.
     * <p>
     * - <b>Post-Condition</b>: L'entrySet riceve le stesse modifiche che riceve map. Ha dunque al suo interno una sola associazione <i>"someKey" - "someValue"</i>.
     * <p>
     * - <b>Expected Results</b>: Un entrySet vuoto ritorna {@code true}, uno popolato ritorna {@code false}.
     */    
    @Test
    public void testIsEmpty()
    {
        assertFalse("Un entrySet popolato DEVE ritornare false come seguito a una chiamata a isEmpty", entrySet.isEmpty());

        map.clear();
        assertTrue("L'entrySet associato a una mappa svuotata DEVE ritornare true come seguito a una chiamata a isEmpty", entrySet.isEmpty());

        map.put("someKey", "someValue");
        assertFalse("Se la mappa cui è associato l'entrySet aggiunge un elemento, la chiamata a isEmpty DEVE ritornare false", entrySet.isEmpty());
    }

    /**
     * - <b>Summary</b>: Verifica il corretto comportamento del metodo {@link myAdapter.HIterator#hasNext()} 
     *   in base alle variazioni di stato della mappa sottostante.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale a tre stadi (stato popolato, svuotamento strutturale, 
     *   e reinserimento differito). L'obiettivo è accertare che lo stato di avanzamento dell'iteratore 
     *   rimanga fedele in tempo reale al reale contenuto della vista.
     * <p>
     * - <b>Test Description</b>: Il test istanzia un iteratore e verifica inizialmente che {@code hasNext()} 
     *   sia {@code true}. Successivamente svuota la mappa madre tramite {@code map.clear()}, istanzia un 
     *   nuovo iteratore e verifica che restituisca {@code false}. Dopodiché, aggiunge un elemento alla mappa 
     *   e valida che un nuovo iteratore rilevi correttamente la presenza dell'elemento inserito.
     *   Infine, una chiamata a {@code next()} sposta l'iteratore alla fine della mappa e accerta che 
     *   l'iteratore legga correttamente la situazione, ritornando {@code false}.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} contiene le due associazioni iniziali definite nel {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: La mappa madre e l'{@code entrySet} contengono una singola associazione 
     *   <i>"someKey" - "someValue"</i>.
     * <p>
     * - <b>Expected Results</b>: {@code hasNext()} restituisce {@code true} se la struttura è popolata, 
     *   {@code false} se è vuota o se l'iteratore è al limite.
     */
    @Test
    public void testIteratorHasNext()
    {
        HIterator it = entrySet.iterator();

        assertTrue("Se l'entrySet è popolato, un nuovo iteratore deve ritornare true a hasNext()", it.hasNext());

        map.clear();
        it = entrySet.iterator();
        assertFalse("Se la mappa cui fa riferimento l'entrySet e, dunque, anche il suo iteratore, hasNext() DEVE ritornare false", it.hasNext());

        map.put("someKey", "someValue");
        it = entrySet.iterator();
        assertTrue("se l'entrySet era vuoto, ma la mappa cui fa riferimento aggiunge un elemento al proprio interno, il rispettivo iteratore DEVE ritornare ture", it.hasNext());

        it.next();
        assertFalse("se l'iteratore punta alla fine della mappa, hasNext() deve ritornare false", it.hasNext());
    }

    /**
     * - <b>Summary</b>: Verifica la corretta restituzione dell'elemento corrente tramite il metodo 
     *   {@link myAdapter.HIterator#next()}.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale ad isolamento deterministico. Per ovviare alla natura 
     *   non ordinata del Set, la dimensione viene ridotta a un singolo elemento isolato, rendendo 
     *   l'output del metodo {@code next()} pienamente prevedibile e confrontabile senza ambiguità.
     * <p>
     * - <b>Test Description</b>: Viene creata una entry di controllo in una mappa di utilità. Nella mappa 
     *   di test viene rimossa la seconda chiave per isolare un unico elemento. Si invoca poi il metodo 
     *   {@code next()} sull'iteratore dell'{@code entrySet} e si verifica che l'oggetto restituito 
     *   sia semanticamente equivalente a quello atteso.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} viene ridotto a un solo elemento noto eliminando la seconda chiave.
     * <p>
     * - <b>Post-Condition</b>: Le strutture mantengono l'elemento isolato senza ulteriori mutazioni.
     * <p>
     * - <b>Expected Results</b>: Il metodo {@code next()} restituisce l'istanza di {@code HEntry} corretta.
     */
    @Test
    public void testIteratorNext()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("testKey1", "testValue1");

        HEntry utilityEntry = (HEntry) utilityMap.entrySet().iterator().next();

        map.remove("testKey2"); //su più elementi l'ordine di ritorno di next() NON è garantito. Per essere certi di quale valore sia ritornato, serve avere un solo elemento nella mappa / nell'entrySet.

        HIterator it = entrySet.iterator();

        assertEquals("next() deve ritornare l'oggetto successivo all'iterazione, poiché presente", utilityEntry, it.next());
    }

    /**
     * - <b>Summary</b>: Verifica che l'invocazione di {@link myAdapter.HIterator#next()} su un iteratore 
     *   privo di ulteriori elementi provochi il sollevamento dell'eccezione corretta.
     * <p>
     * - <b>Test Case Design</b>: Test orientato alla gestione dei valori limite (i.e. struttura vuota). 
     *   Valida il rispetto del contratto dell'interfaccia quando si tenta di forzare la lettura oltre il limite.
     * <p>
     * - <b>Test Description</b>: Si esegue la pulizia completa della mappa tramite {@code map.clear()}, 
     *   si richiede un iteratore sul set ormai vuoto e si invoca direttamente il metodo {@code next()}.
     * <p>
     * - <b>Pre-Condition</b>: La mappa madre è stata svuotata, rendendo l'{@code entrySet} privo di elementi.
     * <p>
     * - <b>Post-Condition</b>: Lo stato vuoto delle collezioni viene preservato.
     * <p>
     * - <b>Expected Results</b>: Il metodo fallisce immediatamente lanciando una {@code java.util.NoSuchElementException}.
     */
    @Test(expected = java.util.NoSuchElementException.class)
    public void testIteratorNextNoNextElementException()
    {
        map.clear();

        HIterator it = entrySet.iterator();
        it.next();
    }

    /**
     * - <b>Summary</b>: Verifica l'operazione di rimozione sicura di un elemento tramite il metodo 
     *   {@link myAdapter.HIterator#remove()} e il suo impatto bidirezionale.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale d'integrità e di sincronizzazione (backing). Si convalida 
     *   che la rimozione dell'elemento correntemente puntato modifichi sia la vista corrente sia 
     *   la mappa di provenienza.
     * <p>
     * - <b>Test Description</b>: Si avvia l'iterazione effettuando una chiamata a {@code next()}. Viene 
     *   quindi invocato {@code remove()} dall'iteratore. Il test accerta che la entry non sia più presente 
     *   nel set, che la size del set sia decrementata, e che la chiave e il valore associati siano 
     *   stati rimossi specularmente anche dalla {@code HMap} madre con relativo decremento della sua size.
     * <p>
     * - <b>Pre-Condition</b>: L'iteratore è stato regolarmente istanziato e fatto avanzare di una posizione.
     * <p>
     * - <b>Post-Condition</b>: L'elemento rimosso scompare permanentemente da entrambe le strutture dati.
     * <p>
     * - <b>Expected Results</b>: Dimensione di mappa e set ridotta di 1; l'elemento rimosso non è più contenuto nel sistema.
     */
    @Test
    public void testIteratorRemove()
    {
        int oldEntrySize = entrySet.size();
        int oldMapSize = map.size();

        HIterator it = entrySet.iterator();
        HEntry entry = (HEntry) it.next();

        it.remove();
        assertFalse("A seguito di una chiamata a remove() che ha avuto successo, l'elemento precedentemente ritornato da next() NON deve più essere presente nell'entrySet", entrySet.contains(entry));
        assertEquals("A seguito di un remove() che ha avuto successo, la dimensione dell'entrySet DEVE diminuire di 1", oldEntrySize - 1, entrySet.size());

        Object entryKey = entry.getKey();
        assertFalse("La rimozione della chiave della entry deve avvenire anche nella mappa associata", map.containsKey(entryKey));

        Object entryValue = entry.getValue();
        assertFalse("La rimozione del valore della entry deve avvenire anche nella mappa associata", map.containsValue(entryValue));

        assertEquals("Anche la dimensione della mappa deve diminuire di uno", oldMapSize - 1, map.size());
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HIterator#remove()} blocchi l'operazione 
     *   se invocato prima che sia stato effettuato almeno un avanzamento.
     * <p>
     * - <b>Test Case Design</b>: Test basato sul vincolo dello stato logico dell'iteratore. 
     *   Non è possibile rimuovere un elemento se non è ancora stato determinato un elemento "corrente" 
     *   tramite una lettura iniziale.
     * <p>
     * - <b>Test Description</b>: Si richiede un nuovo iteratore dall'{@code entrySet} e si tenta di invocare 
     *   immediatamente il metodo {@code remove()} senza alcuna chiamata preventiva a {@code next()}.
     * <p>
     * - <b>Pre-Condition</b>: L'iteratore è appena stato creato e si trova nella posizione iniziale.
     * <p>
     * - <b>Post-Condition</b>: L'operazione viene respinta e la struttura del Set non subisce alcuna alterazione.
     * <p>
     * - <b>Expected Results</b>: Il metodo lancia obbligatoriamente una {@code IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testIteratorRemoveNoNextCallException()
    {
        HIterator it = entrySet.iterator();
        it.remove();
    }

    /**
     * - <b>Summary</b>: Verifica il divieto di eseguire chiamate consecutive al metodo 
     *   {@link myAdapter.HIterator#remove()} senza un'interposta chiamata di avanzamento.
     * <p>
     * - <b>Test Case Design</b>: Test di robustezza incentrato sulle transizioni di stato vietate. Il contratto 
     *   prevede che ad ogni chiamata di {@code next()} possa corrispondere al massimo una sola operazione di rimozione.
     * <p>
     * - <b>Test Description</b>: Viene invocato {@code next()} per posizionarsi sul primo elemento, dopodiché 
     *   viene eseguita una prima rimozione (lecita) seguita immediatamente da una seconda chiamata a {@code remove()}.
     * <p>
     * - <b>Pre-Condition</b>: L'iteratore è posizionato su un elemento valido ed è già stata eseguita una rimozione su di esso.
     * <p>
     * - <b>Post-Condition</b>: La seconda rimozione fallisce, lasciando inalterato il resto della collezione dopo la prima rimozione.
     * <p>
     * - <b>Expected Results</b>: La seconda chiamata consecutiva a {@code remove()} lancia una {@code IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testIteratorMultipleRemovesException()
    {
        HIterator it = entrySet.iterator();
        it.next();

        it.remove();
        it.remove();
    }

    /**
     * - <b>Summary</b>: Verifica il corretto funzionamento del metodo {@link myAdapter.HSet#remove(Object o)} 
     *   nella gestione di input eterogenei, rimozioni valide e propagazione del backing.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale sui tipi. Verifica il rifiuto di oggetti 
     *   non compatibili, il successo della rimozione di un'associazione esistente, l'effettivo 
     *   aggiornamento della mappa madre e la corretta gestione di tentativi di rimozione di elementi assenti.
     * <p>
     * - <b>Test Description</b>: Dapprima si tenta di rimuovere l'oggetto "chiave" (non istanza di HEntry), 
     *   poi un oggetto totalmente estraneo, verificando che il metodo restituisca {@code false}. 
     *   Successivamente, si invoca la rimozione su un'entry valida: si verifica il ritorno a {@code true}, 
     *   la scomparsa dell'entry dal Set e la scomparsa della chiave dalla mappa associata. Infine, 
     *   si tenta di rimuovere la stessa entry (ormai assente) aspettandosi {@code false}.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} è popolato regolarmente e si possiede un'istanza 
     *   valida di un'entry in esso contenuta.
     * <p>
     * - <b>Post-Condition</b>: L'entry specificata è stata rimossa definitivamente sia dal Set che dalla Mappa.
     * <p>
     * - <b>Expected Results</b>: Ritorna {@code false} per oggetti di tipo errato o non presenti; 
     *   ritorna {@code true} per l'eliminazione andata a buon fine, con propagazione strutturale.
     */
    @Test
    public void testRemove()
    {
        HEntry entry = (HEntry) entrySet.iterator().next();
        Object key = entry.getKey();

        assertFalse("Benché la chiave sia attributo della entry, non essendo istanza entry, la sua rimozione DEVE fallire", entrySet.remove(key));
        assertFalse("Cercare di rimuovere un oggetto di istanza diversa da quella degli elementi della entrySet DEVE ritornare false", entrySet.remove("randomObject"));

        assertTrue("La rimozione di una entry presente nella mappa deve andare a buon fine", entrySet.remove(entry));
        assertFalse("L'elemento rimosso non deve più essere presente nella entrySet", entrySet.contains(entry));
        assertFalse("L'elemento DEVE venire rimosso anche dalla mappa", map.containsKey(key));

        assertFalse("La rimozione di un elemento non presente nella entrySet DEVE ritornare false", entrySet.remove(entry));
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#remove(Object o)} esegua una validazione logica 
     *   rigorosa su chiave e valore prima di autorizzare la rimozione.
     * <p>
     * - <b>Test Case Design</b>: Test focalizzato sull'analisi dei valori limite e della logica condizionale interna 
     *   (copertura dei rami). Si accerta che la rimozione fallisca se l'entry fornita ha una <i>chiave</i> corrispondente 
     *   ma <i>valore</i> diverso, oppure un <i>valore</i> corrispondente ma <i>chiave</i> diversa, rispetto allo stato della mappa.
     * <p>
     * - <b>Test Description</b>: Viene estratta un'entry (<i>"key"-"value"</i>). Modificando il <i>valore</i> nella mappa 
     *   (sovrascrivendolo con "diffValue"), si rende l'entry "obsoleta". Si tenta la rimozione dell'entry 
     *   originaria, che deve fallire. Lo stesso principio viene applicato inserendo una nuova associazione 
     *   con chiave diversa ma stesso valore ("diffKey"-"value"): la rimozione dell'entry originaria fallisce nuovamente.
     * <p>
     * - <b>Pre-Condition</b>: Mappa ed {@code entrySet} instanziati ed estratti in modo coerente.
     * <p>
     * - <b>Post-Condition</b>: Le chiamate a {@code remove()} non alterano la mappa, poiché i match esatti falliscono.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce sempre {@code false} se manca la perfetta corrispondenza 
     *   sia della chiave che del valore associato.
     */
    @Test
    public void testRemoveIfBranches()
    {
        map.clear();
        map.put("key", "value");
        HEntry entry = (HEntry) entrySet.iterator().next();
        map.put("key", "diffValue");

        assertFalse("La rimozione deve fallire se la chiave è presente, ma non il valore associato", entrySet.remove(entry));

        map.clear();
        map.put("diffKey", "value");
        assertFalse("La rimozione deve fallire se il valore è presente, ma non la chiave associata", entrySet.remove(entry));
    }

    /**
     * - <b>Summary</b>: Verifica la corretta gestione delle eccezioni per il passaggio di argomenti {@code null} 
     *   al metodo {@link myAdapter.HSet#remove(Object o)}.
     * <p>
     * - <b>Test Case Design</b>: Test di resilienza. Conformemente alle specifiche implementative dell'Adapter, 
     *   il Set rifiuta ispezioni e rimozioni di elementi {@code null}.
     * <p>
     * - <b>Test Description</b>: Si invoca direttamente il metodo {@code remove} passando {@code null} 
     *   come parametro.
     * <p>
     * - <b>Pre-Condition</b>: {@code entrySet} regolarmente istanziato.
     * <p>
     * - <b>Post-Condition</b>: Nessuna variazione allo stato della collezione.
     * <p>
     * - <b>Expected Results</b>: Viene sollevata un'eccezione {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRemoveNullArgumentException()
    {
        entrySet.remove(null);
    }

    /**
     * - <b>Summary</b>: Verifica che l'invocazione di {@link myAdapter.HSet#removeAll(myAdapter.HCollection c)} 
     *   con una collezione vuota non alteri lo stato della vista e della mappa madre.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale sui valori limite (collezione vuota). Garantisce che 
     *   il metodo non effettui rimozioni improprie e restituisca {@code false}, confermando l'assenza di mutazioni.
     * <p>
     * - <b>Test Description</b>: Si istanzia una mappa vuota e se ne estrae la vista Set. Si invoca poi 
     *   {@code removeAll} passando questo insieme vuoto all'{@code entrySet} in esame. Si verifica 
     *   il valore booleano di ritorno e l'invarianza delle dimensioni di Set e Mappa associata.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test è regolarmente popolato dal {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna modifica apportata alla vista o alla mappa madre; le dimensioni rimangono identiche.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce {@code false} e la size non subisce variazioni.
     */
    @Test
    public void testRemoveAllEmptySet()
    {
        HMap emptyMap = new MapAdapter();
        HSet emptySet = emptyMap.entrySet();

        int oldSize = entrySet.size();

        assertFalse("La rimozione di un entrySet vuoto deve andare a buon fine, ma ritornare false non apportando modifiche", entrySet.removeAll(emptySet));
        assertEquals("Rimuovere un entrySet vuoto non deve modificare l'entrySet invocante removeAll(...)", oldSize, entrySet.size());
        assertEquals("Anche la mappa d'appoggio NON deve modificarsi a seguito della rimozione di un entrySet vuoto", oldSize, map.size());
    }

    /**
     * - <b>Summary</b>: Verifica la corretta rimozione di elementi tramite 
     *   {@link myAdapter.HSet#removeAll(myAdapter.HCollection c)} e l'effettivo aggiornamento in tempo reale del backing.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale complesso sulle intersezioni tra insiemi. Valuta un'operazione 
     *   parzialmente sovrapposta (elementi in comune e non) per accertare che vengano rimossi <i>solo</i> 
     *   gli elementi effettivamente condivisi, propagando le modifiche alla mappa d'origine in modo sicuro.
     * <p>
     * - <b>Test Description</b>: Si crea una collezione di appoggio mista (con entry condivise e del tutto estranee 
     *   all'{@code entrySet}). Si invoca {@code removeAll} e si accerta che restituisca {@code true}. 
     *   Successivamente si verifica il decremento corretto della {@code size}, e, grazie a un ciclo while iterando
     *   sul Set passato come argomento di {@code removeAll()}, l'effettiva assenza degli elementi rimossi, 
     *   e la parallela sparizione di chiavi e valori dalla {@code HMap} madre. Si valuta anche l'invocazione su un set ormai vuoto.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test è popolato con associazioni valide.
     * <p>
     * - <b>Post-Condition</b>: Gli elementi che fanno parte dell'intersezione vengono eliminati definitivamente sia 
     *   dal Set che dalla Mappa. Gli elementi non condivisi vengono ignorati.
     * <p>
     * - <b>Expected Results</b>: Il metodo ritorna {@code true}, riduce specularmente la {@code size} di vista e mappa, 
     *   e fallisce le successive verifiche di {@code contains} per gli elementi espulsi.
     */
    @Test
    public void testRemoveAllNonEmptyEntrySet()
    {
        HMap utilityMap = new MapAdapter();
        utilityMap.put("testKey1", "testValue1");
        utilityMap.put("diffKey", "diffValue");
        utilityMap.put("anotherKey", "anotherValue");

        map.put("anotherKey", "anotherValue");
        int oldSize = entrySet.size();

        HSet utilitySet = utilityMap.entrySet();

        assertTrue("La rimozione di un entrySet con elementi in comune deve ritornare true, essendo state apportate modifiche", entrySet.removeAll(utilitySet));
        assertEquals("La dimensione dell'entrySet DEVE diminuire di tante quante erano le entry in comune", oldSize - 2, entrySet.size());
        assertEquals("La rimozione DEVE propagarsi anche alla mappa d'origine, e dunque la medesima riduzione in dimensione DEVE avvenire", oldSize - 2, map.size());

        HIterator it = utilitySet.iterator();
        while (it.hasNext())
        {
            HEntry entry = (HEntry) it.next();
            assertFalse("Gli elementi presenti nell'utilitySet rimosso dall'entrySet NON devono più essere presenti", entrySet.contains(entry));

            assertFalse("Tali rimozioni DEVONO propagarsi anche alle chiavi della mappa d'appoggio", map.containsKey(entry.getKey()));
            assertFalse("Tali rimozioni DEVONO propagarsi anche ai valori della mappa d'appoggio", map.containsValue(entry.getValue()));
        }

        map.clear();
        assertFalse("La rimozione di un Set su un entrySet vuoto dovrebbe ritornare false, senza causare side-effect", entrySet.removeAll(utilitySet));
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#removeAll(myAdapter.HCollection c)} gestisca 
     *   correttamente il passaggio di un parametro {@code null}.
     * <p>
     * - <b>Test Case Design</b>: Test orientato alla gestione delle eccezioni e alla resilienza. 
     *   Secondo il contratto dell'interfaccia, un riferimento di collezione mancante deve essere respinto a priori.
     * <p>
     * - <b>Test Description</b>: Si invoca esplicitamente il metodo {@code removeAll} passando {@code null} 
     *   all'istanza sotto esame.
     * <p>
     * - <b>Pre-Condition</b>: {@code entrySet} regolarmente istanziato e configurato tramite {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: La struttura dati e i suoi elementi rimangono rigorosamente inalterati.
     * <p>
     * - <b>Expected Results</b>: Il metodo lancia obbligatoriamente un'eccezione {@code NullPointerException}.
     */

    @Test(expected = NullPointerException.class)
    public void testRemoveAllNullArgumentException()
    {
        entrySet.removeAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica che l'invocazione di {@link myAdapter.HSet#retainAll(myAdapter.HCollection c)} 
     *   con una collezione vuota svuoti completamente la vista e, di conseguenza, la mappa madre.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale sui valori limite. Mantiene l'intersezione tra un set pieno 
     *   e uno vuoto, che per definizione logica è l'insieme vuoto. Assicura che la pulizia avvenga 
     *   correttamente propagandosi al backing.
     * <p>
     * - <b>Test Description</b>: Si istanzia una mappa d'appoggio vuota e se ne estrae la vista. Si invoca 
     *   {@code retainAll} passando tale collezione vuota all'{@code entrySet} principale. Si verifica che il metodo 
     *   restituisca {@code true} (confermando la mutazione) e che sia il Set che la HMap madre risultino vuoti.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} di test contiene elementi (almeno uno).
     * <p>
     * - <b>Post-Condition</b>: L'{@code entrySet} e la mappa d'origine vengono completamente svuotati (size = 0).
     * <p>
     * - <b>Expected Results</b>: Ritorna {@code true}, {@code isEmpty()} restituisce {@code true} per la vista e la mappa.
     */
    @Test
    public void testRetainAllEmptyCollection()
    {
        HMap emptyMap = new myAdapter.MapAdapter();
        HSet emptySet = emptyMap.entrySet();
        
        assertTrue("Il metodo DEVE ritornare true poichè la collezione è stata modificata", entrySet.retainAll(emptySet));
        assertTrue("L'entrySet DEVE essere vuoto", entrySet.isEmpty());
        assertTrue("La mappa madre DEVE essere vuota tramite backing", map.isEmpty());
        assertEquals("La size della mappa DEVE essere 0", 0, map.size());
    }

    /**
     * - <b>Summary</b>: Verifica il comportamento di {@link myAdapter.HSet#retainAll(myAdapter.HCollection c)} 
     *   quando si tenta di trattenere elementi che sono già tutti e soli quelli presenti nel Set.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale per l'invarianza dello stato. Passare una collezione identica 
     *   (o un superset) non deve alterare l'insieme chiamante.
     * <p>
     * - <b>Test Description</b>: Si crea una collezione copia esatta dell'{@code entrySet} attuale. Si invoca 
     *   {@code retainAll} passandogli questa copia. Il set contiene già solo gli elementi della copia, 
     *   quindi non c'è nulla da rimuovere.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} è regolarmente popolato e non vuoto.
     * <p>
     * - <b>Post-Condition</b>: Nessuna modifica viene effettuata all'{@code entrySet} o alla mappa madre.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce {@code false} e la dimensione delle strutture dati rimane inalterata.
     */
    @Test
    public void testRetainAllNoChange()
    {
        HMap identicalMap = new MapAdapter();

        identicalMap.put("testKey1", "testValue1"); 
        identicalMap.put("testKey2", "testValue2");
        
        int oldSize = entrySet.size();

        assertFalse("Il metodo deve ritornare false poichè non ci sono state rimozioni", entrySet.retainAll(identicalMap.entrySet()));
        assertEquals("La size dell'entrySet non deve cambiare", oldSize, entrySet.size());
        assertEquals("La size della mappa madre non deve cambiare", oldSize, map.size());
    }

    /**
     * - <b>Summary</b>: Verifica la corretta rimozione selettiva di elementi tramite 
     *   {@link myAdapter.HSet#retainAll(myAdapter.HCollection c)} e il suo riflesso sul backing.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale complesso sulle intersezioni. Si verifica il corretto calcolo 
     *   logico dell'intersezione (elementi non in comune vengono scartati).
     * <p>
     * - <b>Test Description</b>: Si costruisce una collezione parametro contenente solo <i>alcuni</i> degli elementi 
     *   presenti nell'{@code entrySet}, più altri elementi fittizi del tutto estranei. Invocando {@code retainAll}, 
     *   la vista deve conservare solo gli elementi presenti in entrambe le collezioni. Si verifica infine l'espulsione 
     *   degli scartati dalla mappa madre.
     * <p>
     * - <b>Pre-Condition</b>: {@code entrySet} popolato con più elementi (es. Key1, Key2, Key3).
     * <p>
     * - <b>Post-Condition</b>: Il Set e la Mappa madre contengono unicamente l'intersezione tra le due collezioni.
     * <p>
     * - <b>Expected Results</b>: Ritorna {@code true}, le dimensioni scalano coerentemente, e i controlli 
     *   {@code containsKey} sulla mappa confermano l'eliminazione degli elementi non trattenuti.
     */
    @Test
    public void testRetainAllPartialIntersection()
    {
        myAdapter.HMap partialMap = new myAdapter.MapAdapter();

        partialMap.put("testKey1", "testValue1");

        partialMap.put("diffKey", "diffValue");
        
        assertTrue("Il set è stato modificato, deve tornare true", entrySet.retainAll(partialMap.entrySet()));
        assertEquals("Deve rimanere solo 1 elemento nell'entrySet", 1, entrySet.size());
        assertEquals("Deve rimanere solo 1 elemento nella mappa madre", 1, map.size());
        
        assertTrue("La mappa madre deve aver mantenuto l'elemento in comune", map.containsKey("testKey1"));
        assertFalse("La mappa madre deve aver perso gli altri elementi", map.containsKey("testKey2"));
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#retainAll(myAdapter.HCollection c)} impedisca 
     *   il passaggio di un riferimento {@code null} come collezione di confronto.
     * <p>
     * - <b>Test Case Design</b>: Test di validazione degli argomenti invalidi (i.e. {@code null})
     * <p>
     * - <b>Test Description</b>: Invocazione diretta del metodo {@code retainAll} passando esplicitamente 
     *   {@code null} al posto di una collezione valida.
     * <p>
     * - <b>Pre-Condition</b>: {@code entrySet} regolarmente istanziato tramite {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Nessuna mutazione strutturale.
     * <p>
     * - <b>Expected Results</b>: L'immediato sollevamento di una {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testRetainAllNullArgumentException()
    {
        entrySet.retainAll(null);
    }

    /**
     * - <b>Summary</b>: Verifica che {@link myAdapter.HSet#size()} restituisca in ogni momento il numero 
     *   corretto di associazioni presenti e rifletta dinamicamente le variazioni della mappa madre.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale per l'ispezione di stato e la verifica del backing. 
     *   Il test accerta che la vista non mantenga un conteggio stantio, ma risponda in tempo reale alle 
     *   aggiunte e alle rimozioni effettuate sulla struttura dati d'origine.
     * <p>
     * - <b>Test Description</b>: Si confronta la size iniziale dell'{@code entrySet} con quella della mappa. 
     *   Successivamente si inserisce un nuovo elemento direttamente nella mappa madre e si verifica l'incremento 
     *   immediato della size dell'{@code entrySet}. Infine, si svuota la mappa per accertare che la size azzeri.
     * <p>
     * - <b>Pre-Condition</b>: {@code entrySet} e mappa madre regolarmente istanziati e popolati tramite {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: La struttura risulta svuotata a fine test, ma l'integrità del conteggio bidirezionale 
     *   è validata in tutte le fasi (iniziale, incremento, azzeramento).
     * <p>
     * - <b>Expected Results</b>: Le chiamate a {@code size()} sull'{@code entrySet} e sulla mappa 
     *   madre restituiscono valori sempre strettamente equivalenti ({@code N}, {@code N+1}, {@code 0}).
     */
    @Test
    public void testSizeDynamicUpdate()
    {
        int oldSize = map.size();
        
        assertEquals("La size dell'entrySet DEVE coincidere esattamente con quella della mappa madre", oldSize, entrySet.size());
        
        map.put("anotherKey", "anotherValue");
        assertEquals("La size dell'entrySet deve incrementare automaticamente in seguito a un inserimento nella mappa", oldSize + 1, entrySet.size());
        
        map.clear();
        assertEquals("Dopo un clear sulla mappa madre, la size dell'entrySet DEVE essere 0", 0, entrySet.size());
    }

    /**
     * - <b>Summary</b>: Verifica che l'invocazione di {@link myAdapter.HSet#toArray()} su una vista 
     *   vuota restituisca un array istanziato ma privo di elementi.
     * <p>
     * - <b>Test Case Design</b>: Test focalizzato sul limite inferiore della collezione (size = 0). 
     *   L'obiettivo è accertare che il metodo non restituisca {@code null} e che la lunghezza 
     *   dell'array generato rifletta esattamente lo stato di vuoto dell'{@code entrySet}.
     * <p>
     * - <b>Test Description</b>: Si svuota preventivamente la mappa di supporto tramite {@code clear()}, 
     *   si invoca {@code toArray()} sull'{@code entrySet} e si valutano istanziazione e dimensione dell'array.
     * <p>
     * - <b>Pre-Condition</b>: La mappa madre è stata svuotata, azzerando gli elementi della vista.
     * <p>
     * - <b>Post-Condition</b>: Le strutture rimangono invariate.
     * <p>
     * - <b>Expected Results</b>: Il metodo restituisce un array non nullo di lunghezza pari a 0.
     */
    @Test
    public void testToArrayEmptySet()
    {
        map.clear();
        Object[] array = entrySet.toArray();

        assertNotNull("L'array restituito da toArray() NON deve essere null anche se il Set è vuoto", array);
        assertEquals("La lunghezza dell'array di un Set vuoto DEVE essere 0", 0, array.length);
    }

    /**
     * - <b>Summary</b>: Verifica la corretta conversione degli elementi dell'{@code entrySet} 
     *   in un array generico tramite {@link myAdapter.HSet#toArray()}.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale di trasformazione. Si garantisce che tutti gli elementi 
     *   iterabili (e solo essi) vengano estratti e riversati nel nuovo array di tipo {@code Object[]}.
     * <p>
     * - <b>Test Description</b>: Si estrae l'array chiamando {@code toArray()} sull'{@code entrySet} 
     *   popolato. Si accerta l'esatta corrispondenza dimensionale. Successivamente, tramite un 
     *   ciclo condizionale supportato dal metodo {@code contains()}, si verifica l'inclusione 
     *   di ciascun elemento restituito.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} contiene due associazioni inserite dal {@link #setUp()}.
     * <p>
     * - <b>Post-Condition</b>: Le strutture rimangono invariate.
     * <p>
     * - <b>Expected Results</b>: Viene restituito un array contenente i riferimenti di ogni {@code HEntry} presente, 
     *   con una dimensione congruente a quella del Set.
     */
    @Test
    public void testToArrayPopulatedSet()
    {
        Object[] array = entrySet.toArray();

        assertNotNull("L'array restituito da toArray() NON deve essere null", array);
        assertEquals("La dimensione dell'array DEVE coincidere con la size dell'entrySet", entrySet.size(), array.length);

        for (int i = 0; i < array.length; i++)
        {
            assertTrue("Ogni elemento dell'array DEVE essere presente nell'entrySet originario", entrySet.contains(array[i]));
        }
    }

    /**
     * - <b>Summary</b>: Verifica la corretta esecuzione di {@link myAdapter.HSet#toArray(Object[] a)} 
     *   quando riceve un array avente la stessa esatta dimensione del Set corrente.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale e di gestione della memoria. In base al contratto, 
     *   se la dimensione del parametro combacia perfettamente, il metodo è tenuto a ripopolarlo 
     *   e restituirne lo stesso riferimento.
     * <p>
     * - <b>Test Description</b>: Viene inizializzato un nuovo array di tipo {@code Object} con lunghezza 
     *   pari a quella dell'{@code entrySet}. L'array viene fornito al metodo e il riferimento ritornato 
     *   viene confrontato tramite {@code assertSame()}. Si procede poi col controllo di aderenza del contenuto.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} contiene due associazioni (inserite dal {@link #setUp()}).
     * <p>
     * - <b>Post-Condition</b>: L'array passato come argomento riceve gli elementi iterati dal Set.
     * <p>
     * - <b>Expected Results</b>: Il metodo popola l'array senza riallocazioni e lo restituisce. Gli elementi 
     *   sono presenti all'interno dell'array originario fornito.
     */
    @Test
    public void testToArrayWithArrayEqualSize()
    {
        Object[] equalSizeArray = new Object[entrySet.size()];
        Object[] result = entrySet.toArray(equalSizeArray);

        assertSame("Se l'array passato possiede lunghezza pari alla size del Set, il metodo DEVE ritornare l'istanza originale", equalSizeArray, result);
        
        for (int i = 0; i < result.length; i++)
        {
            assertTrue("Gli elementi riversati nell'array fornito DEVONO corrispondere a quelli dell'entrySet", entrySet.contains(result[i]));
        }
    }

    /**
     * - <b>Summary</b>: Verifica la corretta esecuzione di {@link myAdapter.HSet#toArray(Object[] a)} 
     *   nel caso in cui l'array passato sia più ampio del numero totale di elementi contenuti.
     * <p>
     * - <b>Test Case Design</b>: Test funzionale su contratto di marcatura dell'array. Se l'array 
     *   fornito eccede lo spazio necessario, l'elemento allocato esattamente all'indice equivalente alla 
     *   {@code size()} del Set deve essere impostato forzatamente a {@code null}.
     * <p>
     * - <b>Test Description</b>: Si pre-inizializza un array di tipo {@code Object} con lunghezza maggiorata, 
     *   riempiendone la superficie con oggetti riempitivi. Si esegue il riversamento degli elementi e si verifica 
     *   che la posizione equivalente al limite del Set risulti azzerata.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} contiene due associazioni.
     * <p>
     * - <b>Post-Condition</b>: L'array passato in input subisce una riassegnazione parziale, mantenendo inalterati 
     *   i residui posti agli indici superiori alla {@code size()} del Set.
     * <p>
     * - <b>Expected Results</b>: L'array è ripopolato col set, l'elemento d'intersezione diventa {@code null}, 
     *   gli elementi finali rimangono originari.
     */
    @Test
    public void testToArrayWithArrayLargerSize()
    {
        int setSize = entrySet.size();
        Object[] largerArray = new Object[setSize + 2];
        for (int i = 0; i < largerArray.length; i++)
        {
            largerArray[i] = "Placeholder";
        }

        Object[] result = entrySet.toArray(largerArray);

        assertSame("Se l'array passato è più capiente, il metodo DEVE ritornare l'istanza passata per argomento", largerArray, result);
        assertNull("L'elemento allocato all'indice corrispondente a size() DEVE venire settato a null per marcatura", result[setSize]);
        assertEquals("Gli elementi successivi all'indice di marcatura NON DEVONO subire alcuna mutazione", "Placeholder", result[setSize + 1]);
    }

    /**
     * - <b>Summary</b>: Verifica la restrizione imposta in caso 
     *   l'array passato per argomento in {@link myAdapter.HSet#toArray(Object[] a)} risulti troppo piccolo.
     * <p>
     * - <b>Test Case Design</b>: Test orientato all'analisi di limitazioni architettoniche. Vista l'impossibilità 
     *   di utilizzare la Reflection per riallocare array dinamicamente durante il runtime, l'implementazione 
     *   restringe i comportamenti originari e blocca le operazioni inadeguate sollevando apposita eccezione.
     * <p>
     * - <b>Test Description</b>: Si invoca il metodo inserendo come parametro un array la cui dimensione 
     *   è rigidamente inferiore alla capienza registrata dall'{@code entrySet} in test.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} possiede una size superiore rispetto all'array istanziato.
     * <p>
     * - <b>Post-Condition</b>: Nessun side-effect o tentativo di scrittura sull'array si verifica.
     * <p>
     * - <b>Expected Results</b>: Il metodo solleva un'eccezione {@code IllegalArgumentException}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testToArrayWithArraySmallerSizeException()
    {
        Object[] smallerArray = new Object[entrySet.size() - 1];
        entrySet.toArray(smallerArray);
    }

    /**
     * - <b>Summary</b>: Verifica la corretta propagazione di {@code ArrayStoreException} da parte di 
     *   {@link myAdapter.HSet#toArray(Object[] a)} in caso d'incompatibilità strutturale.
     * <p>
     * - <b>Test Case Design</b>: Test di validazione d'incapsulamento dinamico. Tenta d'inserire iterativamente 
     *   elementi di cast incompatibile nell'array passato (in questo caso tenta d'inserire {@code HEntry} all'interno 
     *   di un array di Stringhe).
     * <p>
     * - <b>Test Description</b>: Viene richiesto al metodo d'estrarre gli oggetti dell'{@code entrySet} riversandoli 
     *   in un array formattato col tipo limitante {@code String}.
     * <p>
     * - <b>Pre-Condition</b>: L'{@code entrySet} testato possiede associazioni valide.
     * <p>
     * - <b>Post-Condition</b>: La mancata corrispondenza nei tipi genererà il lancio di un'eccezione in fase di inserimento da 
     *   parte del framework d'esecuzione nativo.
     * <p>
     * - <b>Expected Results</b>: L'architettura java risponde con il lancio nativo di {@code ArrayStoreException}.
     */
    @Test(expected = ArrayStoreException.class)
    public void testToArrayWithArrayIncompatibleTypeException()
    {
        String[] wrongTypeArray = new String[entrySet.size()];
        entrySet.toArray(wrongTypeArray);
    }

    /**
     * - <b>Summary</b>: Verifica la gestione d'ingresso nullo per {@link myAdapter.HSet#toArray(Object[] a)}.
     * <p>
     * - <b>Test Case Design</b>: Test focalizzato sulla gestione delle eccezioni. Un riferimento {@code null} 
     *   fornito come argomento non deve risultare in cadute generiche del sistema.
     * <p>
     * - <b>Test Description</b>: Si invoca il parametro richiedente in modo esplicito fornendo un valore mancante.
     * <p>
     * - <b>Pre-Condition</b>: Nessuna operazione in stallo; {@code entrySet} instanziato.
     * <p>
     * - <b>Post-Condition</b>: Resilienza mantenuta sull'{@code entrySet}.
     * <p>
     * - <b>Expected Results</b>: Viene sollevata l'eccezione {@code NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToArrayWithArrayNullArgumentException()
    {
        entrySet.toArray(null);
    }

    /**
     * - <b>Summary</b>: Verifica che il metodo {@link myAdapter.HMap.HEntry#setValue(Object value)} di {@code HEntry} 
     *   propaghi correttamente la modifica del valore alla mappa di origine.
     * <p>
     * - <b>Test Case Design</b>: Verifica della bidirezionalità del backing in scrittura.
     * <p>
     * - <b>Test Description</b>: Si ottiene un'entry dall'iteratore, si modifica il suo valore e si 
     *   verifica che la mappa rispecchi la modifica.
     * <p>
     * - <b>Pre-Condition</b>: {@code entrySet} istanziato secondo specifiche di {@code setUp}. Fornito un iteratore
     *   per l'entrySet
     * <p>
     * - <b>Post-Condition</b>: il <i>valore</i> dell'associazione estratta dall'iteratore è modificato, sia nell'entrySet
     *   che nella mappa di cui è vista.
     * <p>
     * - <b>Expected Results</b>: La mappa deve contenere il nuovo valore associato alla chiave originaria.
     */
    @Test
    public void testEntrySetValue()
    {
        HIterator it = entrySet.iterator();
        HEntry entry = (HEntry) it.next();
        
        Object oldKey = entry.getKey();
        String newValue = "valoreModificato";
        
        entry.setValue(newValue);
        
        assertEquals("Il valore nell'entry deve essere aggiornato", newValue, entry.getValue());
        assertEquals("La mappa deve riflettere il nuovo valore tramite il backing", newValue, map.get(oldKey));
        assertTrue("La mappa deve contenere il nuovo valore", map.containsValue(newValue));
    }

}