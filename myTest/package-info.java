/**
 * Contiene il TestRunner e tutte le TestSuites eseguite dal suo metodo main.
 * <p>
 * I test sono divisi per categorie, onde evitare un'eccessiva saturazione di una singola TestSuites.
 * Le macro-categorie sono due:
 * <ul>
 * <li><b>Test della Mappa</b>: comprende le TestSuites dedicate alla logica della mappa stessa, i.e. {@code MapAdapterTest} e {@code MapEntryAdapterTest};</li>
 * <li><b>Test delle view della Mappa</b>: comprende le TestSuites dedicate alla corretta gestione del backing tramite viste, i.e. {@code MapEntrySetTest}, {@code MapKeySetTest} e {@code MapValueCollectionTest};</li>
 * </ul>
 * Maggiori approfondimenti vengono forniti nella documentazione delle singole TestSuites.
 */
package myTest;
