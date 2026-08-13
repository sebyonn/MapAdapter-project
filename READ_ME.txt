-------------------------
COMANDI UTILIZZATI         -> COMPILAZIONE TEST_RUNNER: javac -cp ".;JUnit/*" myAdapter/*.java myTest/*.java   
-------------------------  -> ESECUZIONE TEST RUNNER:   java -cp ".;JUnit/*" myTest.TestRunner 
                           -> CREAZIONE JAVADOC:        javadoc -cp ".;JUnit/*" -private -d javadoc myAdapter/*.java myTest/*.java
N.B.:
Avendo svolto questo progetto su dispositivo macOs, in realtà i comandi sopra citati, al posto di ".;JUnit/*", fanno uso di
".:JUnit/*", sostituendo dunque il ";" con ":" 

-------------------------
DOCUMENTAZIONE JAVADOC
-------------------------
La Documentazione viene fornita in formato javadoc, già interamente creata e contenuta in una cartella "javadoc" presente allo stesso
livello delle cartelle dei package e di JUnit.
Si noti che il comando utilizzato per fornire il javadoc presenta l'aggiunta di "-private", così da poter mostrare al suo interno
anche la Documentazione dei campi privati o protected, e quindi anche di tutte le inner classes rappresentanti ciascuna delle
tre viste sulla mappa adattata tramite Hashtable.

-------------------------
ULTERIORI NOTE
-------------------------
La Hashtable usata durante il progetto contiene oggetti non tipizzati, e dunque considerati raw dal compilatore, che, di conseguenza,
lancia diversi warning chiedendo la specifica tramite generics.
I generics, tuttavia, non fanno parte dell'ambiene CLDC 1.1, motivo per il quale tali warning vengono totalmente ignorati.
Allo stesso modo, non vi è presente nemmeno l'annotazione @SuppressWarnings, motivo per cui non è stata utilizzata all'interno di questo
progetto, in modo da rientrare al 100% nelle specifiche richieste.
Ciò vuol dire che non è in alcun modo possibile evitare che i warning vengano stampati su terminale a seguito della compilazione.
