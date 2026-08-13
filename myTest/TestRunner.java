package myTest;

import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

/**
 * Test Runner per l'esecuzione delle Test Suites volte a collaudare il corretto funzionamento di {@link myAdapter.MapAdapter}.
 * <p>
 * <b>TEST SUITES</b>
 * <ul>
 * <li>{@link MapAdapterTest}: Test generali dei metodi dell'interfaccia {@link myAdapter.HMap}. Non sono presenti i test per le tre diverse viste, che hanno invece una loro Test Suite dedicata.</li>
 * <li>{@link MapEntryAdapterTest}: Test sul corretto funzionamento dei metodi di una {@link myAdapter.HMap.HEntry}.</li>
 * <li>{@link MapEntrySetTest}: Test Suite dedicata alla vista su mappa data dal metodo {@link myAdapter.HMap#entrySet()}.</li>
 * <li>{@link MapKeySetTest}: Test Suite dedicata alla vista su mappa data dal metodo {@link myAdapter.HMap#keySet()}.</li>
 * <li>{@link MapValueCollectionTest}: Test Suite dedicata alla vista su mappa data dal metodo {@link myAdapter.HMap#values()}.</li>
 * </ul>
 * <p>
 * Vedere le Test Suites stesse per maggiori dettagli sulla rispettiva implementazione.
 * <p>
 * La versione utilizzata per i vari test è <i>junit-4.13</i>.
 */
public class TestRunner 
{
    /**
     * Metodo main per poter eseguire i vari test definiti dalle TestSuites e i loro rispettivi Test Methods.
     * Il programma stampa su terminale il numero di Test eseguiti, il tempo impiegato per svolgerli, e il conteggio dei loro fallimenti, riportando
     * successivamente i vari messaggi d'errore, specificati dalle asserzioni dei TestMethod stessi.
     * Qualora ogni test andasse a buon fine, un messaggio di successo viene stampato in output.
     * 
     * @param args eventuali parametri da passare direttamente da linea di comando. Verranno ignorati per questo programma nello specifico.
     */
    public static void main(String[] args)
    {
        System.out.println("\nAvvio esecuzione delle varie Test Suites...\n");

        long startTime = System.currentTimeMillis();

        Result result = JUnitCore.runClasses(MapAdapterTest.class, MapEntryAdapterTest.class, MapEntrySetTest.class, MapKeySetTest.class, MapValueCollectionTest.class);

        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        System.out.println("> RISULTATI TEST <");
        System.out.println("Test totali eseguiti: " + result.getRunCount());
        System.out.println("Test falliti:         " + result.getFailureCount());
        System.out.println("Tempo di esecuzione:  " + executionTime + "ms");
        
        if (!result.wasSuccessful())
        {
            System.out.println("\n> DETTAGLI FALLIMENTI <");
            for (Failure failure : result.getFailures())
            {
                System.out.println(failure.toString());
            } 
            System.out.print("\n");
        } else
        {
            System.out.println("\nSUCCESSO: tutti i test sono stati superati correttamente\n");
        }
    }

    /**
     * Istanzia un <i>TestRunner</i> da poter eseguire direttamente da riga di comando.
     * L'istanza creata esegue direttamente tutte le TestSuite e i rispettivi TestMethod creati.
     */
    public TestRunner()
    {
        //Costruttore vuoro.
    }
}
