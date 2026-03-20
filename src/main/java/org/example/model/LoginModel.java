package org.example.model;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Modello responsabile della gestione degli utenti registrati.
 * <p>
 * Si occupa di:
 * <ul>
 *     <li>Caricare gli utenti da file all'avvio</li>
 *     <li>Autenticare username e password</li>
 *     <li>Registrare nuovi utenti</li>
 *     <li>Salvare i nuovi utenti senza sovrascrivere i precedenti</li>
 * </ul>
 *
 * Il file utilizzato è:
 * <pre>data/utenti.txt</pre>
 * con formato:
 * <pre>username;password</pre>
 */
public class LoginModel {

    /** Percorso del file che contiene gli utenti registrati */
    private static final String FILE_PATH = "data/utenti.txt";

    /** Mappa username → password caricata da file */
    private Map<String, String> utenti = new HashMap<>();

    /**
     * Costruttore del modello.
     * <p>
     * Crea la cartella <code>data/</code> se non esiste e carica gli utenti dal file.
     */
    public LoginModel() {
        File file = new File(FILE_PATH);
        file.getParentFile().mkdirs(); // crea cartella data se non esiste

        caricaUtenti();
    }

    /**
     * Verifica se username e password corrispondono a un utente registrato.
     *
     * @param username nome utente
     * @param password password
     * @return true se le credenziali sono valide
     */
    public boolean authenticate(String username, String password) {
        return utenti.containsKey(username) && utenti.get(username).equals(password);
    }

    /**
     * Registra un nuovo utente.
     * <p>
     * Se l'utente esiste già, restituisce false.
     * Altrimenti lo aggiunge alla mappa e lo salva su file.
     *
     * @param username nome utente
     * @param password password
     * @return true se la registrazione è avvenuta con successo
     */
    public boolean registraUtente(String username, String password) {
        if (utenti.containsKey(username)) {
            return false; // utente già presente
        }
        utenti.put(username, password);
        salvaUtente(username, password);
        return true;
    }

    /**
     * Carica tutti gli utenti dal file <code>data/utenti.txt</code>.
     * <p>
     * Ogni riga deve essere nel formato:
     * <pre>username;password</pre>
     */
    private void caricaUtenti() {
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            System.out.println("File non trovato, verrà creato al primo salvataggio.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 2) {
                    utenti.put(parts[0], parts[1]);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Salva un nuovo utente in fondo al file senza sovrascrivere gli altri.
     *
     * @param username nome utente
     * @param password password
     */
    private void salvaUtente(String username, String password) {
        File file = new File(FILE_PATH);

        try {
            file.getParentFile().mkdirs();

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write(username + ";" + password);
                bw.newLine();
            }

            System.out.println("💾 Salvato in: " + file.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
