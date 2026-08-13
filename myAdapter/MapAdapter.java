package myAdapter;

import java.util.Hashtable;

/**
 * Implementazione di una Map moderna in un ambiente di lavoro più ristretto e semplificato: Java Micro Edition CLDC1.1.
 * L'adaptee utilizzato è la classe {@code Hashtable} fornita proprio da CLDC1.1
 * <p>
 * Seguendo la stessa filosofia di {@code Hashtable}, qualunque oggetto non-{@code null} può essere utilizzato
 * sia come <i>chiave</i>, sia come <i>valore</i>. Ciò significa che il tentativo di inserire un elemento {@code null}
 * sia come <i>chiave</i> che come <i>valore</i> lancerà inevitabilmente una {@code NullPointerException}.
 * Tutte le operazioni opzionali proposte dal contratto generico dell'interfaccia {@code HMap} sono supportate da questo adapter. 
 * Ergo, non sono previste eccezioni che impediscono la libera fruizione dei 
 * metodi volti a modificare la mappa stessa.
 */
public class MapAdapter implements HMap
{
    //CAMPI D'ISTANZA PRIVATI

    /**
     * La Hashtable che svolge il ruolo di <i>adaptee</i> per questa implementazione di una mappa moderna.
     */
    private Hashtable adaptee;

    //IMPLEMENTAZIONE COSTRUTTORI STANDARD
    /**
     * Costruttore di default. Costruisce una {@code HMap} vuota.
     */
    public MapAdapter()
    {
        adaptee = new Hashtable();
    }

    /**
     * Costruttore di copia. Costruisce una {@code HMap} con le stesse coppie <i>chiave-valore</i> di quella passata come argomento.
     * 
     * @param hMap la {@code HMap} di cui si vogliono copiare le coppie <i>chiave-valore</i>;
     * @throws NullPointerException se la {@code HMap} passata come argomento è {@code null};
     */
    public MapAdapter(HMap hMap)
    {
        if (hMap == null)
        {
            throw new NullPointerException("Argomento del costruttore invalido: type null");
        }

        adaptee = new Hashtable();
        this.putAll(hMap);
    }

    //IMPLEMENTAZIONE METODI HMAP

    /**
     * {@inheritDoc}
     */
    public void clear()
    {
        adaptee.clear();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Come richiesto dal contratto di {@code HMap}, la ricerca di una <i>chiave</i> {@code null} DEVE lanciare
     * esplicitamente un'eccezione qualora non fossero supportate <i>chiavi</i> {@code null}.
     * L'adaptee Hashtable, di fatto, non accetta tali valori. L'implementazione del suo metodo {@code containsKey()}, tuttavia, sorvola
     * il lancio dell'eccezione, a favore di un più blando {@code false} come valore di ritorno.
     * 
     * @throws NullPointerException se la <i>chiave</i> specificata è {@code null};
     */
    public boolean containsKey(Object key)
    {
        if (key == null)
        {
            throw new NullPointerException("Le chiavi di tipo null non sono supportate da questo adapter");
        }

        return adaptee.containsKey(key);
    }

    /**
     * {@inheritDoc}
     * <p>
     * A differenza del metodo {@code containsKey}, l'adaptee Hashtable gestisce già di suo il caso in cui
     * il <i>valore</i> specificato sia {@code null}, lanciando un'eccezione appropriata.
     * 
     * @throws NullPointerException se il <i>valore</i> specificato è {@code null};
     */
    public boolean containsValue(Object value)
    {
        return adaptee.contains(value);
    }

    
    /**
     * {@inheritDoc}
     */
    public HSet entrySet()
    {
        return new EntrySet();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Si noti che qualora venisse passato un oggetto {@code null} come metro di paragone, NON viene lanciata alcuna
     * eccezione. Viene, bensì, ritornato il valore {@code false}, non essendo {@code null} di fatto 
     * un'istanza di {@code HMap}.
     */
    public boolean equals(Object o)
    {
        if (this == o)
        {
            return true;
        }
        
        if (!(o instanceof HMap))
        {
            return false;
        }

        HMap toComp = (HMap) o;

        if (this.size() != toComp.size()) //tolgo subito il caso banale, non appesantendo il codice con confronti inutili
        {
            return false;
        }

        return this.entrySet().equals(toComp.entrySet());
    }
    /**
     * {@inheritDoc}
     * <p>
     * L'adaptee Hashtable e, di conseguenza, questa implementazione di {@code HMap}, non accetta <i>chiavi</i> {@code null}. Pertanto,
     * qualora l'argomento fosse proprio {@code null}, un'eccezione DEVE essere lanciata prima ancora di iniziare la ricerca.
     * Questa gestione è delegata dall'adapter, non essendo già gestita di suo dalla Hashtable.
     * 
     * @throws NullPointerException se la <i>chiave</i> specificata è {@code null};
     */
    public Object get(Object key)
    {
        if (key == null)
        {
            throw new NullPointerException("le chiavi di tipo null non sono supportate da questo adapter");
        }

        return adaptee.get(key);
    }

    /**
     * {@inheritDoc}
     */
    public int hashCode()
    {
        HSet entrySet = this.entrySet();
        return entrySet.hashCode();
    }

    /**
     * {@inheritDoc}
     */
    public boolean isEmpty()
    {
        return adaptee.isEmpty();
    }

    /**
     * {@inheritDoc}
     */
    public HSet keySet()
    {
        return new KeySet();
    }

    /**
     * {@inheritDoc}
     * <p>
     * L'adaptee {@code Hashtable} dell'ambiente CLDC1.1 <b>non</b> accetta <i>chiavi</i> o <i>valori</i> di tipo {@code null}.
     * Pertanto, un'eccezione verrà lanciata qualora si cercasse di inserire {@code null} in uno qualsiasi di questi due campi.
     * 
     * @throws NullPointerException se <i>chiave</i> o <i>valore</i> specificati sono {@code null}
     */
    public Object put(Object key, Object value)
    {
        return adaptee.put(key, value);
    }

    /**
     * {@inheritDoc}
     * <p>
     * L'implementazione per mezzo di una Hashtable come adaptee supporta questa operazione. Gli unici elementi a non venire
     * accettati sono quelli di tipo {@code null}. Segue, pertanto, il lancio di un'opportuna eccezione qualora la
     * {@code HMap} specificata contenesse <i>chiavi</i> o <i>valori</i> di tipo {@code null}.
     * <p>
     * Si noti che, tuttavia, essendo questa l'unica classe a poter creare oggetti di tipo {@code HMap}, il problema di
     * <i>chiavi</i> e <i>valori</i> di tipo {@code null} è risolto a monte, e, pertanto, non potrà mai esistere
     * una {@code HMap} con al suo interno tali riferimenti.
     * L'eccezione per questo specifico caso, dunque, non verrà mai lanciata, o, in casi estremi, verrà gestita dal
     * singolo metodo {@code put()}.
     * 
     * @throws NullPointerException se la {@code HMap} specificata è {@code null}, OPPURE se contiene <i>chiavi</i> o <i>valori</i> di tipo {@code null};
     */
    public void putAll(HMap t)
    {
        if(t == null)
        {
            throw new NullPointerException("Argomento passato invalido: type null");
        }

        HSet tEntrySet = t.entrySet();
        HIterator it = tEntrySet.iterator();
        while(it.hasNext())
        {
            HEntry entry = (HEntry) it.next();

            if( entry == null )
            {
                throw new NullPointerException("Argomento passato invalido, contiene almeno una entry type null");
            }

            Object key = entry.getKey();
            Object value = entry.getValue();
            this.put(key, value); //gestisce le eccezioni qualora key o value fossero type null. Con l'attuale implementazione questa evenienza è impossibile.
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * L'implementazione per mezzo di una Hashtable come adaptee suppporta questa operazione. Allo stesso modo, non vi sono restrizioni sul tipo
     * di <i>chiave</i> o <i>valore</i>, con UNICA eccezione type {@code null}
     * 
     * @throws NullPointerException se la <i>chiave</i> specificata è {@code null};
     */
    public Object remove(Object key)
    {
        if(key == null)
        {
            throw new NullPointerException("Argomento passato invalido: type null");
        }

        return adaptee.remove(key);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Si noti che in ambiente CLDC1.1 è fisicamente impossibile che una Hashtable superi Integer.MAX_VALUE <i>chiavi</i> al suo
     * interno, essendo la massima dimensione del bucket array contenente le chiavi.
     * Dunque, non è necessario per questo adapter il controllo richiesto dal contratto {@code HMap}.
     */
    public int size()
    {
        return adaptee.size();
    }

    /**
     * {@inheritDoc}
     */
    public HCollection values()
    {
        return new ValueCollection();
    }

    //----------------------------------------------
    //INNER CLASSES: IMPLEMENTAZIONE VISTE
    //----------------------------------------------

    /**
     * Vista dell'{@code HSet} delle {@link HMap.HEntry}. Il suo comportamento è quello definito
     * dal metodo {@link MapAdapter#entrySet()}.
     */
    private class EntrySet extends AbstractHSet
    {
        /**
         * Costruttore di default. Istanzia una <i>map view</i> di tipo {@code HSet} delle entry.
         */
        public EntrySet()
        {
            //Costruttore vuoto.
        }

        /**
         * {@inheritDoc}
         * <p>
         * Questa versione implementa una versione ottimizzata rispetto a una view di tipo {@code HCollection},
         * in quanto sfrutta i metodi di Hashtable che hanno ricerca costante O(1).
         * 
         * @throws NullPointerException {@inheritDoc}
         */
        public boolean contains(Object o)
        {
            if(o == null)
            {
                throw new NullPointerException("Argomento passato invalido: type null");
            }

            if(!(o instanceof HMap.HEntry))
            {
                return false;
            }

            HMap.HEntry entry = (HMap.HEntry) o;
            Object key = entry.getKey();
            Object val = entry.getValue();

            return ( MapAdapter.this.containsKey(key) && MapAdapter.this.get(key).equals(val) );
        }

        /**
         * {@inheritDoc}
         */
        public HIterator iterator()
        {
            return new MapIterator(MapIterator.ENTRIES);
        }

        /**
         * {@inheritDoc}
         * <p>
         * Questa versione implementa una versione ottimizzata rispetto a una view di tipo {@code HCollection},
         * in quanto sfrutta i metodi di Hashtable che hanno ricerca costante O(1).
         * 
         * @throws NullPointerException {@inheritDoc}
         */
        public boolean remove(Object o)
        {
            if(o == null)
            {
                throw new NullPointerException("Argomento passato invalido: type null");
            }

            if(!(o instanceof HMap.HEntry))
            {
                return false;
            }

            HMap.HEntry entry = (HMap.HEntry) o;
            Object key = entry.getKey();
            Object val = entry.getValue();

            if(MapAdapter.this.containsKey(key) && MapAdapter.this.get(key).equals(val))
            {
                MapAdapter.this.adaptee.remove(key);
                return true;
            }

            return false;
        }

        /**
         * {@inheritDoc}
         */
        public int size()
        {
            return MapAdapter.this.size();
        }
    }

    /**
     * Vista dell'{@code HSet} delle <i>chiavi</i>. Il suo comportamento è quello definito dal metodo
     * {@link MapAdapter#keySet()}.
     */
    private class KeySet extends AbstractHSet
    {
        /**
         * Costruttore di default. Istanzia una <i>map view</i> di tipo {@code HSet} delle <i>chiavi</i>.
         */
        public KeySet()
        {
            //Costruttore vuoto.
        }

        /**
         * {@inheritDoc}
         * <p>
         * Questa versione implementa una versione ottimizzata rispetto a una view di tipo {@code HCollection},
         * in quanto sfrutta i metodi di Hashtable che hanno ricerca costante O(1).
         * 
         * @throws NullPointerException {@inheritDoc}
         */
        public boolean contains(Object o)
        {
            return MapAdapter.this.containsKey(o);
        }        

        /**
         * {@inheritDoc}
         */
        public HIterator iterator()
        {
            return new MapIterator(MapIterator.KEYS);
        }

        /**
         * {@inheritDoc}
         * <p>
         * Questa versione implementa una versione ottimizzata rispetto a una view di tipo {@code HCollection},
         * in quanto sfrutta i metodi di Hashtable che hanno ricerca costante O(1).
         * 
         * @throws NullPointerException {@inheritDoc}
         */        
        public boolean remove(Object o)
        {
            if(o == null)
            {
                throw new NullPointerException("Argomento passato invalido: type null");
            }

            if (MapAdapter.this.containsKey(o))
            {
                MapAdapter.this.adaptee.remove(o);
                return true;
            }

            return false;
        }

        /**
         * {@inheritDoc}
         */
        public int size()
        {
            return MapAdapter.this.size();
        }
    }

    /**
     * Vista della {@code HCollection} dei <i>valori</i>. Il suo comportamento è quello definito da
     * {@link MapAdapter#values()}.
     */
    private class ValueCollection extends AbstractHCollection
    {
        /**
         * Costruttore di default. Istanzia una <i>map view</i> di tipo {@code HCollection} dei <i>valori</i>.
         */
        public ValueCollection()
        {
            //Costruttore vuoto.
        }

        /**
         * {@inheritDoc}
         */
        public HIterator iterator()
        {
            return new MapIterator(MapIterator.VALUES);
        }
        
        /**
         * {@inheritDoc}
         * 
         * Viene aggiunto un ciclo while(this.contains(it.next())) per poter eliminare ogni singolo <i>valore</i> duplicato
         * nella Collection. Essendo values l'unica vista che permette dublicati, questa aggiunta avviene a questa sola implementazione,
         * per non sacrificare l'efficienza algoritmica delle altre due viste.
         * 
         * @throws NullPointerException {@inheritDoc}
         */
        public boolean removeAll(HCollection c)
        {
            if (c == null)
            {
                throw new NullPointerException("Argomento passato invalido: type null");
            }

            int currSize = this.size();

            HIterator cIt = c.iterator();
            while(cIt.hasNext())
            {
                Object next = cIt.next();
                while(this.contains(next))
                {
                    this.remove(next);
                }
            }

            int newSize = this.size();

            return ( currSize != newSize );
        }

        /**
         * {@inheritDoc}
         */
        public int size()
        {
            return MapAdapter.this.size();
        }
    }

    //----------------------------------------------
    //INNER CLASS: IMPLEMENTAZIONE ITERATORE
    //----------------------------------------------

    /**
     * Iteratore centralizzato e polimorfico che implementa l'interfaccia {@link HIterator}.
     * Agisce come un vero e proprio ponte architetturale tra la vecchia interfaccia {@link java.util.Enumeration} 
     * nativa dell'ambiente CLDC 1.1 e il comportamento atteso da un iteratore conforme a J2SE 1.4.2.
     * <p>
     * Questa classe è il cuore pulsante del meccanismo di <i>backing</i> richiesto dal contratto di {@link HMap}. 
     * Invece di duplicare i dati, l'iteratore opera direttamente sui flussi della {@link Hashtable} originale. 
     * Di conseguenza, qualsiasi modifica strutturale apportata tramite il metodo {@link #remove()} si riflette 
     * istantaneamente sia sulla mappa principale, sia su tutte le altre viste da essa generate.
     * <p>
     * L'iteratore è progettato come una macchina a stati interna: tiene traccia dell'ultimo elemento visitato 
     * e gestisce un "semaforo" logico per garantire che le rimozioni avvengano nel rispetto del protocollo standard, 
     * impedendo chiamate consecutive o non precedute da un'operazione di lettura avanzata.
     * <p>
     * I flag per indicare il tipo di oggetti su cui sta operando l'iteratore sono i seguenti:
     * <ul>
     * <li><b>INT 0</b>: per le <i>chiavi</i>;</li>
     * <li><b>INT 1</b>: per i <i>valori</i>;</li>
     * <li><b>INT 2</b>: per le {@link HMap.HEntry};</li>
     * </ul>
     * <p>
     * Il flag andrà inserito nell'unico costruttore previsto.
     */
    private class MapIterator implements HIterator
    {
        //IDENTIFICATORI VISTA

        /**
         * valore identificativo per la vista sulle <i>chiavi</i>.
         */
        private static final int KEYS = 0;

        /**
         * valore identificativo per la vista sui <i>valori</i>.
         */
        private static final int VALUES = 1;

        /**
         * valore identificativo per la vista sulle {@link HMap.HEntry}
         */
        private static final int ENTRIES = 2;

        //VARIABILI D'ISTANZA
        
        /**
         * Enumeration sulle chiavi della mappa.
         */
        private java.util.Enumeration keyEnum; //si usano le chiavi perché tengono traccia dell'effettiva dimensione della mappa, non potendocene essere di duplicate
        
        /**
         * Ultima chiave ritornata dal metodo {@link next()}.
         */
        private Object lastKey;

        /**
         * Flag identificativo per indicare se una chiamata a {@link remove()} sia legale o meno.
         */
        private boolean legal;

        /**
         * Flag numerico per indicare il tipo di vista sulla MapAdapter a cui fa riferimento questo iteratore.
         */
        private int returnType;

        //IMPLEMENTAZIONE METODI HITERATOR

        /**
         * Costruisce un nuovo {@code MapIterator} configurato per operare sulla specifica vista chiamante.
         * Il costruttore si occupa di agganciare il "motore" di iterazione nativo della {@code Hashtable}
         * (sfruttando l'enumerazione delle sole chiavi) e di azzerare lo stato dei flag di sicurezza, 
         * predisponendo l'iteratore all'inizio della sequenza.
         * 
         * @param returnType un flag numerico che determina la natura del valore restituito 
         * dal metodo {@code next()}
         */
        public MapIterator(int returnType)
        {
            keyEnum = adaptee.keys();
            lastKey = null;
            legal = false;
            this.returnType = returnType;
        }

        /**
         * {@inheritDoc}
         */
        public boolean hasNext()
        {
            return keyEnum.hasMoreElements();
        }

        /**
         * {@inheritDoc}
         * 
         * @throws java.util.NoSuchElementException {@inheritDoc}
         */
        public Object next()
        {
            if (!(hasNext()))
            {
                throw new java.util.NoSuchElementException("Non ci sono ulteriori elementi in questa iterazione");
            }

            lastKey = keyEnum.nextElement();
            legal = true;

            if (returnType == KEYS)
            {
                return lastKey;
            } else if(returnType == VALUES)
            {
                return adaptee.get(lastKey);
            } else //returnType == ENTRIES
            {
                return new MapEntryAdapter(lastKey, adaptee.get(lastKey), MapAdapter.this);
            }
        }

        /**
         * {@inheritDoc}
         * 
         * @throws IllegalStateException {@inheritDoc}
         */
        public void remove()
        {
            if (!legal)
            {
                throw new IllegalStateException("Impossibile chiamare remove() più volte di fila o prima di next()");
            }

            adaptee.remove(lastKey);
            legal = false;
        }
    }
}
