package myAdapter;

/**
 * Fornisce un'implementazione scheletrica dell'interfaccia {@link HCollection}, progettata per ridurre al minimo
 * lo sforzo richiesto per implementare tale interfaccia.
 * <p>
 * Per implementare una collezione di base, è sufficiente estendere questa classe e 
 * fornire un'implementazione concreta per i metodi astratti {@link #iterator()} e {@link #size()}.
 * Tutti gli altri metodi di utilità, come {@code isEmpty()}, {@code contains(Object)} e {@code toArray()}, 
 * sono implementati in questa classe astratta basandosi esclusivamente su questi due metodi fondamentali.
 * <p>
 * I metodi {@code equals()} e {@code hashCode()} non richiedono, da contratto, nessuna particolare implementazione
 * per una generica {@code HCollection}. Pertanto, non è necessario sovrascriverli!!!
 */
abstract class AbstractHCollection implements HCollection
{
    /**
     * Costruttore di default. Non viene mai usato, non potendo creare istanze di una classe astratta.
     */
    public AbstractHCollection()
    {
        //Costruttore vuoto.
    }

    /**
     * Come denotato dal contratto di {@link HMap}, nessuna delle tre diverse <i>views</i> è abilitata
     * alle operazioni di aggiunta. Pertanto, viene semplicemente lanciata un'eccezione.
     * 
     * @throws HUnsupportedOperationException operazione non supportata;
     */
    public boolean add(Object o)
    {
        throw new HUnsupportedOperationException("Operazione non supportata dalle viste");
    }

    /**
     * Come denotato dal contratto di {@link HMap}, nessuna delle tre diverse <i>views</i> è abilitata
     * alle operazioni di aggiunta. Pertanto, viene semplicemente lanciata un'eccezione.
     * 
     * @throws HUnsupportedOperationException operazione non supportata;
     */
    public boolean addAll(HCollection c)
    {
        throw new HUnsupportedOperationException("Operazione non supportata dalle viste");
    }

    /**
     * {@inheritDoc}
     */
    public void clear()
    {
        //l'iterator dipenderà dall'implementazione singola delle classi che estendono questa AbstactHCollection
        HIterator it = this.iterator();
        while (it.hasNext())
        {
            it.next();
            it.remove();
        }
    }

    /**
     * {@inheritDoc}
     * La backing {@code HMap} <i>non</i> accetta elementi di tipo {@code null}, ne come <i>chiavi</i>, ne come <i>valori</i>.
     * Pertanto, qualunque sia la vista chiamante, qualora o fosse {@code null}, un'opportuna eccezione verrà lanciata.
     * 
     * @throws NullPointerException se o è di tipo {@code null}
     */
    public boolean contains(Object o)
    {
        if(o == null)
        {
            throw new NullPointerException("La backing map NON accetta elementi di tipo null: ricerca invalida");
        }

        //l'iterator dipenderà dall'implementazione singola delle classi che estendono questa AbstactHCollection
        HIterator it = this.iterator();
        while(it.hasNext())
        {
            if(o.equals(it.next()))
            {
                return true;
            }
        }

        return false;
    }

    /**
     * {@inheritDoc}
     * Poiché la backing map non accetta <i>chiavi</i> o <i>valori</i> di tipo {@code null}, ne consegue che anche le tre viste dovranno
     * lanciare eccezione qualora avvenisse il tentativo di ricerca di un elemento {@code null}
     * 
     * @throws NullPointerException se la {@code HCollection} specificata contiene almeno un elemento {@code null};
     * @throws NullPointerException se la {@code HCollection} specificata è {@code null};
     */
    public boolean containsAll(HCollection c)
    {
        if(c == null)
        {
            throw new NullPointerException("Argomento passato invalido: type null");
        }
        if(this == c)
        {
            return true;
        }

        HIterator cIt = c.iterator();
        while(cIt.hasNext())
        {
            if(!(this.contains(cIt.next()))) //se l'elemento è null sarà contains a lanciare l'eccezione!!!
            {
                return false;
            }
        }

        return true;
    }

    /**
     * {@inheritDoc}
     */
    public boolean isEmpty()
    {
        return this.size() == 0;
    }

    /**
     * {@inheritDoc}
     */
    public abstract HIterator iterator();

    /**
     * {@inheritDoc}
     * Poiché la backing map non accetta <i>chiavi</i> o <i>valori</i> di tipo {@code null}, ne consegue che anche le tre viste dovranno
     * lanciare eccezione qualora avvenisse il tentativo di rimozione di un elemento {@code null}
     * 
     * @throws NullPointerException se l'oggetto specificato è di tipo {@code null};     
     */
    public boolean remove(Object o)
    {
        if (o == null)
        {
            throw new NullPointerException("Argomento passato invalido: type null");
        }

        HIterator it = this.iterator();
        while(it.hasNext())
        {
            if (o.equals(it.next()))
            {
                it.remove(); //elimina l'ultimo elemento ritornato da next(), che dovrebbe essere proprio o
                return true;
            }
        }

        return false;
    }

    /**
     * {@inheritDoc}
     * <p>
     * <b>Attenzione!</b>: So già che le tre viste non avranno oggetti {@code null}, quindi non devo preoccuparmi di lanciare eccezioni!!
     * 
     * @throws NullPointerException se la {@code HCollection} passata è {@code null}.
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
            this.remove(next);
        }

        int newSize = this.size();

        return ( currSize != newSize );
    }

    /**
     * {@inheritDoc}
     * <p>
     * <b>Attenzione!</b>: So già che le tre viste non avranno oggetti {@code null}, quindi non devo preoccuparmi di lanciare eccezioni!!
     * 
     * @throws NullPointerException se la {@code HCollection} passata è {@code null}
     */
    public boolean retainAll(HCollection c)
    {
        if (c == null)
        {
            throw new NullPointerException("Argomento passato invalido: type null");
        }

        int currSize = this.size();

        HIterator it = this.iterator();
        while(it.hasNext())
        {
            if (!(c.contains(it.next())))
            {
                it.remove();
            }
        }

        int newSize = this.size();

        return ( currSize != newSize );
    }

    /**
     * {@inheritDoc}
     */
    public abstract int size();

    /**
     * {@inheritDoc}
     */
    public Object[] toArray()
    {
        Object[] array = new Object[this.size()];

        HIterator it = this.iterator();
        int i = 0;
        while(it.hasNext())
        {
            array[i++] = it.next();
        }

        return array;
    }

    /**
     * {@inheritDoc}
     * <p>
     * <b>Nota per l'implementazione CLDC 1.1</b>: Poiché non è possibile riallocare dinamicamente un array preservandone
     * il tipo a runtime (assenza di Reflection), se l'array specificato ha una lunghezza inferiore alla dimensione
     * della {@code HCollection}, verrà lanciata un'opportuna eccezione.
     * 
     * @throws IllegalArgumentException se l'array specificato è di dimensione troppo piccola;
     * @throws NullPointerException     {@inheritDoc};
     * @throws ArrayStoreException      {@inheritDoc};
     */
    public Object[] toArray(Object[] a)
    {
        if(a == null)
        {
            throw new NullPointerException("Argomento passato invalido: type null");
        }

        int size = this.size();
        if(a.length < size)
        {
            throw new IllegalArgumentException("Dimensione dell'array troppo piccola: le specifiche CLDC1.1 impediscono di usare reflection per creare un nuovo array dello stesso runtime type");
        }

        HIterator it = this.iterator();
        for(int i = 0; i < size; i++)
        {
            a[i] = it.next();
        }

        if(a.length > size)
        {
            a[size] = null;
        }

        return a;
    }
}
