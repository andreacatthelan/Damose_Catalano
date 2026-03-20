package org.example.model;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Modello che rappresenta una riga del file GTFS <b>shapes.txt</b>.
 * <p>
 * Ogni shape descrive la geometria di un percorso (polyline) tramite una sequenza ordinata di punti.
 * I campi GTFS sono:
 * <ul>
 *     <li><b>shape_id</b> — identificatore della shape</li>
 *     <li><b>shape_pt_lat</b> — latitudine del punto</li>
 *     <li><b>shape_pt_lon</b> — longitudine del punto</li>
 *     <li><b>shape_pt_sequence</b> — ordine del punto nella shape</li>
 *     <li><b>shape_dist_traveled</b> — distanza cumulativa (opzionale)</li>
 * </ul>
 */
public class Shapes {

    private String shape_id;
    private String shape_pt_lat;
    private String shape_pt_lon;
    private String shape_pt_sequence;
    private String shape_dist_traveled;

    /** Costruttore vuoto richiesto per la creazione dinamica degli oggetti. */
    public Shapes() {}

    // ============================================================
    //                         SETTER
    // ============================================================

    /** Imposta l'ID della shape. */
    public void setShape_id(String shape_id) {
        this.shape_id = shape_id;
    }

    /** Imposta la latitudine del punto della shape. */
    public void setShape_pt_lat(String shape_pt_lat) {
        this.shape_pt_lat = shape_pt_lat;
    }

    /** Imposta la longitudine del punto della shape. */
    public void setShape_pt_lon(String shape_pt_lon) {
        this.shape_pt_lon = shape_pt_lon;
    }

    /** Imposta la sequenza del punto nella shape. */
    public void setShape_pt_sequence(String shape_pt_sequence) {
        this.shape_pt_sequence = shape_pt_sequence;
    }

    /** Imposta la distanza percorsa cumulativa (opzionale). */
    public void setShape_dist_traveled(String shape_dist_traveled) {
        this.shape_dist_traveled = shape_dist_traveled;
    }

    // ============================================================
    //                     LETTURA CSV (InputStream)
    // ============================================================

    /**
     * Legge il file GTFS <b>shapes.txt</b> da un InputStream.
     * <p>
     * Utile quando il file è incluso nel JAR o nelle risorse del progetto.
     *
     * @param inputStream stream del file shapes.txt
     * @return lista di oggetti {@link Shapes}
     */
    public static List<Shapes> readFromCSVFromStream(InputStream inputStream) {
        List<Shapes> shapesList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String[] nextLine;
            reader.readNext(); // salta l'intestazione

            while ((nextLine = reader.readNext()) != null) {
                Shapes shapes = new Shapes();
                shapes.setShape_id(nextLine[0]);
                shapes.setShape_pt_lat(nextLine[1]);
                shapes.setShape_pt_lon(nextLine[2]);
                shapes.setShape_pt_sequence(nextLine[3]);
                shapes.setShape_dist_traveled(nextLine[4]);

                shapesList.add(shapes);
            }

        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Errore lettura shapes.txt", e);
        }

        return shapesList;
    }

    // ============================================================
    //                         GETTER
    // ============================================================

    /** Restituisce l'ID della shape. */
    public String getShape_id() { return this.shape_id; }

    /** Restituisce la latitudine del punto come double. */
    public double getShape_pt_lat() { return Double.parseDouble(shape_pt_lat); }

    /** Restituisce la longitudine del punto come double. */
    public double getShape_pt_lon() { return Double.parseDouble(shape_pt_lon); }

    /** Restituisce la sequenza del punto come intero. */
    public int getShape_pt_sequence() { return Integer.parseInt(shape_pt_sequence); }
}
