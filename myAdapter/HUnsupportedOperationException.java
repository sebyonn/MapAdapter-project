package myAdapter;

/**
 * Eccezione da lanciare qualora un'operazione definita in una interfaccia non fosse supportata da una classe che la
 * implementa. Classe custom per mantenere coerenza con il contratto di {@link HMap}, non essendo presente in ambiente
 * CLDC1.1
 */
public class HUnsupportedOperationException extends RuntimeException
{
    /**
     * Costruttore con argomento String. Stampa in output il messaggio specificato dalla stringa passata come argomento.
     * 
     * @param message il messaggio che si vuole stampare in output in caso di lancio eccezione;
     */
    public HUnsupportedOperationException(String message)
    {
        super(message);
    }
}
