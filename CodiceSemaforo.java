mport java.util.concurrent.Semaphore;

class Buffer {
    private int dato;                     // singolo elemento condiviso (buffer a 1 slot)

    // Semaforo che indica quanti spazi vuoti ci sono (inizializzato a 1: un posto vuoto)
    private Semaphore vuoto = new Semaphore(1);

    // Semaforo che indica quanti dati ci sono (inizializzato a 0: nessun dato disponibile)
    private Semaphore pieno = new Semaphore(0);

    // Metodo per il produttore: produce un valore nel "buffer"
    public void produce(int x) throws InterruptedException {
        vuoto.acquire();     // se non c'è posto vuoto, il produttore si mette in attesa
        dato = x;            // scrive il dato (operazione protetta dal semaforo vuoto)
        pieno.release();     // segnala al consumatore che ora c'è un dato disponibile
    }

    // Metodo per il consumatore: legge il valore dal "buffer"
    public int consume() throws InterruptedException {
        pieno.acquire();     // se non c'è dato, il consumatore si mette in attesa
        int x = dato;        // legge il dato (operazione protetta dal semaforo pieno)
        vuoto.release();     // segnala che il posto è libero (il produttore può scrivere)
        return x;
    }
}

class Produttore implements Runnable {
    private Buffer b;
    Produttore(Buffer b) { this.b = b; }

    public void run() {
        try {
            for (int i = 1; i <= 5; i++) {   // produce 5 valori (1..5)
                b.produce(i);                // chiama il metodo produce (potrebbe bloccare)
                System.out.println("Produttore crea: " + i);
                Thread.sleep(300);           // pausa per simulare lavoro (può lanciare InterruptedException)
            }
        } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
        }            
    }
}

class Consumatore implements Runnable {
    private Buffer b;
    Consumatore(Buffer b) { this.b = b; }

    public void run() {
        try {
            for (int i = 1; i <= 5; i++) {   // consuma 5 valori
                int x = b.consume();         // potrebbe bloccare se non ci sono dati
                System.out.println("Consumatore prende: " + x);
                Thread.sleep(500);           // pausa per simulare consumo
            }
        } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
        }          
    }
}

public class Main {
    public static void main(String[] args) {
        Buffer b = new Buffer();            // buffer singolo condiviso

        Thread t1 = new Thread(new Produttore(b));
        Thread t2 = new Thread(new Consumatore(b));

        t1.start();                         // avvia produttore
        t2.start();                         // avvia consumatore
    }
}
