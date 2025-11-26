class Buffer {
    private int dato;               // singolo elemento salvato nel buffer (slot unico)
    private boolean pieno = false;  // stato: true se lo slot contiene un dato

    // produce: metodo sincronizzato per inserire un valore nel buffer
    public synchronized void produce(int x) throws InterruptedException {
        while (pieno) {             // usa while per gestire spurious wakeups
            wait();                // libera il lock e aspetta una notify
        }
        dato = x;                   // scrive il dato nello slot
        pieno = true;               // aggiorna lo stato: ora il buffer è pieno
        notifyAll();                // sveglia i thread in attesa (consumatori + altri produttori)
    }

    // consume: metodo sincronizzato per prelevare il valore dal buffer
    public synchronized int consume() throws InterruptedException {
        while (!pieno) {            // aspetta finché non c'è un dato disponibile
            wait();                // libera il lock e aspetta una notify
        }
        pieno = false;              // segna lo slot come vuoto
        notifyAll();                // sveglia i thread in attesa (produttori + altri consumatori)
        return dato;                // restituisce il valore letto
    }
}

class Produttore implements Runnable {
    private Buffer b;
    Produttore(Buffer b) { this.b = b; } // riceve il buffer condiviso

    public void run() {
        try {
            for (int i = 1; i <= 5; i++) {   // produce 5 valori (1..5)
                b.produce(i);                // inserisce il dato (può bloccare)
                System.out.println("Produttore crea: " + i);
                Thread.sleep(300);           // simula lavoro; può lanciare InterruptedException
            }
        } catch (InterruptedException e) {
		Thread.currentThread().interrupt();
	}          
    }
}

class Consumatore implements Runnable {
    private Buffer b;
    Consumatore(Buffer b) { this.b = b; } // riceve il buffer condiviso

    public void run() {
        try {
            for (int i = 1; i <= 5; i++) {   // consuma 5 valori
                int x = b.consume();         // preleva il dato (può bloccare)
                System.out.println("Consumatore prende: " + x);
                Thread.sleep(500);           // simula consumo
            }
        } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
        }  
    }
}

public class Main {
    public static void main(String[] args) {
        Buffer b = new Buffer();            // crea buffer condiviso (1 slot)

        Thread t1 = new Thread(new Produttore(b));
        Thread t2 = new Thread(new Consumatore(b));

        t1.start();                         // avvia produttore
        t2.start();                         // avvia consumatore
    }
}
