package org.example.model;

import java.io.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Modello che rappresenta i preferiti dell’utente.
 * <p>
 * Gestisce due insiemi distinti:
 * <ul>
 *     <li><b>favoriteStops</b> — fermate preferite</li>
 *     <li><b>favoriteLines</b> — linee preferite, con direzione codificata</li>
 * </ul>
 *
 * Il modello può essere salvato e caricato da file di testo.
 */
public class FavoriteUserModel implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Insieme delle fermate preferite (identificate per nome) */
    private Set<String> favoriteStops = new HashSet<>();

    /** Insieme delle linee preferite nel formato "line_<numero>|<direzione>" */
    private Set<String> favoriteLines = new HashSet<>();

    // ============================
    //        METODI FERMATE
    // ============================

    /**
     * Aggiunge una fermata ai preferiti.
     *
     * @param stop nome della fermata
     */
    public void addFavoriteStop(String stop) {
        favoriteStops.add(stop);
    }

    /**
     * Rimuove una fermata dai preferiti.
     *
     * @param stop nome della fermata
     */
    public void removeFavoriteStop(String stop) {
        favoriteStops.remove(stop);
    }

    /**
     * Verifica se una fermata è tra i preferiti.
     *
     * @param stop nome della fermata
     * @return true se la fermata è preferita
     */
    public boolean isFavoriteStop(String stop) {
        return favoriteStops.contains(stop);
    }

    /**
     * Restituisce l’insieme delle fermate preferite.
     *
     * @return set di fermate preferite
     */
    public Set<String> getFavoriteStops() {
        return favoriteStops;
    }

    // ============================
    //        METODI LINEE
    // ============================

    /**
     * Aggiunge una linea ai preferiti, includendo la direzione.
     * <p>
     * La chiave viene salvata nel formato:
     * <pre>line_<numero>|<direzione></pre>
     *
     * @param lineNumber numero della linea
     * @param direction  direzione della linea (se null o vuota → "0")
     */
    public void addFavoriteLine(String lineNumber, String direction) {
        if (direction == null || direction.isEmpty()) {
            direction = "0";
        }
        String key = "line_" + lineNumber + "|" + direction;
        favoriteLines.add(key);
        System.out.println("Salvato nei favoriti: " + key);
    }

    /**
     * Rimuove una linea dai preferiti.
     *
     * @param lineNumber numero della linea
     * @param direction  direzione della linea
     */
    public void removeFavoriteLine(String lineNumber, String direction) {
        String key = "line_" + lineNumber + "|" + direction;
        favoriteLines.remove(key);
        System.out.println("Rimosso dai preferiti: " + key);
    }

    /**
     * Verifica se una linea è tra i preferiti.
     *
     * @param lineNumber numero della linea
     * @param direction  direzione della linea
     * @return true se la linea è preferita
     */
    public boolean isFavoriteLine(String lineNumber, String direction) {
        String key = "line_" + lineNumber + "|" + direction;
        return favoriteLines.contains(key);
    }

    /**
     * Restituisce l’insieme delle linee preferite.
     *
     * @return set di linee preferite
     */
    public Set<String> getFavoriteLines() {
        return favoriteLines;
    }

    // ============================
    //        SALVATAGGIO
    // ============================

    /**
     * Salva i preferiti dell’utente in un file di testo.
     * <p>
     * Il formato è:
     * <pre>
     * STOP:<nome>
     * LINE:<linea>
     * </pre>
     *
     * @param file file di destinazione
     * @throws IOException se si verifica un errore di scrittura
     */
    public void saveToTextFile(File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (String s : favoriteStops) {
                pw.println("STOP:" + s);
            }
            for (String l : favoriteLines) {
                pw.println("LINE:" + l);
            }
        }
    }

    // ============================
    //        CARICAMENTO
    // ============================

    /**
     * Carica i preferiti da un file di testo precedentemente salvato.
     *
     * @param file file da cui leggere i preferiti
     * @return modello popolato con i preferiti letti
     * @throws IOException se si verifica un errore di lettura
     */
    public static FavoriteUserModel loadFromTextFile(File file) throws IOException {
        FavoriteUserModel model = new FavoriteUserModel();
        if (!file.exists()) return model;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                if (line.startsWith("STOP:")) {
                    model.favoriteStops.add(line.substring(5));
                } else if (line.startsWith("LINE:")) {
                    model.favoriteLines.add(line.substring(5));
                }
            }
        }

        return model;
    }
}
