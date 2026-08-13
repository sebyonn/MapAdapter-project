package myAdapter;

/**
 * Implementazione dell'interfaccia annidata {@link HMap.HEntry}. Implementa tutti i metodi definiti nell'interfaccia,
 * esattamente come definiti dal contratto.
 * Essendo utilizzata dal metodo {@link HMap#entrySet()}, ed usando come adaptee per l'adapter {@link MapAdapter} una Hashtable
 * in ambiente CLDC1.1, NON sono validi <i>chiavi</i> o <i>valori</i> di tipo {@code null}.
 * Pertanto, dovute eccezioni verranno lanciate per tali occorrenze.
 * <p>
 * Si noti che la classe NON è public, pertanto NON risulta istanziabile al di fuori del suo package di appartenenza.
 * Dunque, essendo il suo corretto utilizzo compito dei metodi che ne usufruiscono (i.e. {@code entrySet()}), non risultano
 * necessari stretti controlli sull'effettiva presenza della entry nella backing {@code HMap}.
 * Sarà, infatti, l'iteratore a restituire entry necessariamente valide.
 */
class MapEntryAdapter implements HMap.HEntry
{
    /** Campo privato per salvare la <i>chiave</i> della entry di riferimento. */
    private Object key;

    /** Campo privato per salvare il <i>valore</i> della entry di riferimento. */
    private Object value;

    /** Campo privato per salvare la {@code HMap} d'appoggio cui fa riferimento questa entry. Assicura la corretta propagazione di sue eventuali modifiche. */
    private MapAdapter backingMap;

    /**
     * Costruttore con argomenti. È l'unico costruttore previsto per questa implementazione.
     * Istanzia una entry con <i>chiave</i> e <i>valore</i> specificati, associandoli alla backingMap passata come parametro.
     * Essendo parte dell'adapter {@link MapAdapter}, ne eredita l'invalidità di <i>chiavi</i> e <i>valori</i> di tipo {@code null},
     * lanciando eventuali eccezioni se necessario.
     * 
     * @param key   la <i>chiave</i> associante della entry da creare.
     * @param value il <i>valore</i> associato della entry da creare.
     * @param map   la mappa di appartenenza della entry.
     * @throws NullPointerException se <i>chiave</i> o <i>valore</i> specificati sono di tipo {@code null};
     */
    public MapEntryAdapter(Object key, Object value, MapAdapter map)
    {
        //essendo questa classe non pubblica, questo ramo if è fisicamente irraggiungibile da un tester al di fuori del package myAdapter.
        //Dunque non potrà mai ricevere coverage adeguata, poiché il costruttore viene chiamato SOLO dall'iteratore in MapAdapter, che, tramite
        //Enumeration, scorre Hashtable. Ma Hashtable NON può avere chiavi o valori al suo interno, pertanto l'iteratore non ritornerà
        //mai null al costruttore di HEntry.
        //Questa porzione di codice è dunque presente per puro buon senso.
        if (key == null || value == null)
        {
            throw new NullPointerException("Chiavi e valori di tipo null NON sono supportati da questo adapter");
        }
        this.key = key;
        this.value = value;
        this.backingMap = map;
    }

    //IMPLEMENTAZIONE DEI METODI DI HENTRY

    /**
     * {@inheritDoc}
     */
    public boolean equals(Object o)
    {
        if (this == o)
        {
            return true;
        }

        if (!(o instanceof HMap.HEntry))
        {
            return false;
        }

        HMap.HEntry toComp = (HMap.HEntry) o;

        boolean equalKey = this.getKey().equals(toComp.getKey()); //so già che this non ha chiavi null. Qualora toComp avesse null, mettendolo dentro parentesi restituirà false invece che lanciare eccezioni
        boolean equalValue = this.getValue().equals(toComp.getValue());

        return equalKey && equalValue;
    }
    
    /**
     * {@inheritDoc}
     */
    public Object getKey()
    {
        return key;
    }

    /**
     * {@inheritDoc}
     */
    public Object getValue()
    {
        return value;
    }

    /**
     * {@inheritDoc}
     */
    public int hashCode()
    {   
        int keyHashCode = this.getKey().hashCode();
        int valueHashCode = this.getValue().hashCode();
        
        return  keyHashCode ^ valueHashCode; 
    }

    /**
     * {@inheritDoc}
     * 
     * Poiché l'adaptee della {@link MapAdapter} è una Hashtable che NON accetta <i>valori</i> di tipo {@code null}, qualora venisse
     * passato tale <i>valore</i> come argomento, un'opportuna eccezione verrà lanciata.
     * 
     * @throws NullPointerException se il <i>valore</i> specificato è di tipo {@code null};
     */
    public Object setValue(Object value)
    {
        if(value == null)
        {
            throw new NullPointerException("Questo adapter non accetta valori di tipo null");
        }

        Object temp = this.value;

        this.value = value;
        backingMap.put(this.key, value);

        return temp;
    }
}
