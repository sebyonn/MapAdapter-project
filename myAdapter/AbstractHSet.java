package myAdapter;

/**
 * Fornisce un'implementazione scheletrica dell'interfaccia {@link HSet}, 
 * estendendo la logica di base fornita da {@link AbstractHCollection}.
 * <p>
 * Questa classe non sovrascrive alcuna implementazione derivante da {@code AbstractCollection}, 
 * ma aggiunge le implementazioni specifiche richieste dal contratto di un insieme (Set) 
 * per i metodi {@link #equals(Object)} e {@link #hashCode()}. In questo modo, garantisce 
 * che l'uguaglianza tra due insiemi sia valutata in base al loro contenuto e non al 
 * riferimento dell'oggetto, conformemente alle specifiche standard.
 * <p>
 * Come per la superclasse, le implementazioni concrete devono fornire i metodi 
 * {@code iterator()} e {@code size()}.
 */
abstract class AbstractHSet extends AbstractHCollection implements HSet
{
    /**
     * Costruttore di default. Non viene mai usato, non potento creare istanze di una classe astratta.
     */
    public AbstractHSet()
    {
        //Costruttore vuoto
    }

    /**
     * {@inheritDoc}
     * <p>
     * <b>N.B.</b>: in questa implementazione si da per scontato che non vi siano elementi di tipo {@code null} all'interno
     * di nessuno dei due diversi {@code HSet} confrontati.
     * In ogni caso, essendo queste classi protette, non vi è la possibilita per l'utente di creare tali evenienze, e, pertanto, 
     * non è necessario alcun controllo a monte, potendo dunque fare affidamento ai metodi di ricerca di {@code HCollection}
     * senza alcun rischio.
     */
    public boolean equals(Object o)
    {   
        if(this == o)
        {
            return true;
        }
        if (!(o instanceof HSet))
        {
            return false;
        }

        HSet toComp = (HSet) o;

        if (this.size() != toComp.size())
        {
            return false;
        }

        return this.containsAll(toComp);
    }

    /**
     * {@inheritDoc}
     */
    public int hashCode()
    {
        int hashCode = 0;

        HIterator it = this.iterator();
        while(it.hasNext())
        {
            Object next = it.next();

            /*
                L'adaptee Hashtable non accetta entries di tipo null, da cui si evince che nessun tipo di vista avrà
                modo di ritornare tramite iteratore alcun tipo di oggetto null, sia che si tratti di entry, sia che si
                tratti di chiavi o valori.
                Dunque, il ramo if ( next == null ) del codice, con le attuali implementazioni, sarà impossibile da raggiungere
                in un qualunque tipo di test.
            */
            if (next != null)
            {
                hashCode += next.hashCode();
            }
        }

        return hashCode;
    }

    /**
     * {@inheritDoc}
     */
    public abstract HIterator iterator();

    /**
     * {@inheritDoc}
     */
    public abstract int size();
}
